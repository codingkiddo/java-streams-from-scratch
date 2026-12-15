#!/usr/bin/env bash
# TEST ONLY: 3 real etcd voter processes. No TLS/auth or PostgreSQL fencing.
set -euo pipefail
[[ "${OPT01F11I_ENABLE:-}" == "YES_DISPOSABLE_ETCD_QUORUM_LAB" ]] || { echo 'F.11I requires OPT01F11I_ENABLE=YES_DISPOSABLE_ETCD_QUORUM_LAB' >&2; exit 2; }
command -v docker >/dev/null || { echo 'Docker CLI required' >&2; exit 2; }
docker info >/dev/null 2>&1 || { echo 'Docker daemon unavailable' >&2; exit 2; }
run_id="$(date +%s)-$$-$RANDOM"
network="opt11i-net-${run_id}"
a="opt11i-a-${run_id}"; b="opt11i-b-${run_id}"; c="opt11i-c-${run_id}"
image="${OPT01F11I_ETCD_IMAGE:-quay.io/coreos/etcd:v3.5.17}"
report="${OPT01F11I_REPORT:-${TMPDIR:-/tmp}/opt01f11i-quorum-${run_id}.txt}"
created_network=0
log() { printf '%s\n' "$*"; }
cleanup() {
  local rc=$?
  trap - EXIT
  if ((rc != 0)); then
    echo "F.11I quorum lab FAIL (exit=$rc). Diagnostics:" >&2
    for x in "$a" "$b" "$c"; do
      docker inspect -f '{{.Name}} {{.State.Status}} {{.State.ExitCode}}' "$x" 2>/dev/null >&2 || true
      docker logs --tail 35 "$x" 2>&1 >&2 || true
    done
  fi
  for x in "$a" "$b" "$c"; do docker rm -f "$x" >/dev/null 2>&1 || true; done
  if ((created_network)); then docker network rm "$network" >/dev/null 2>&1 || true; fi
  exit "$rc"
}
trap cleanup EXIT
fail() { echo "F.11I LAB FAIL: $*" >&2; exit 1; }
etcdctl() {
  local node="$1"; shift
  docker exec -e ETCDCTL_API=3 "$node" etcdctl \
    --endpoints=http://127.0.0.1:2379 \
    --dial-timeout=2s --command-timeout=4s "$@"
}
wait_ready() {
  local node="$1" label="$2" i
  for ((i=0;i<45;i++)); do
    if etcdctl "$node" endpoint health >/dev/null 2>&1; then return 0; fi
    sleep 2
  done
  fail "timeout checking $label $node"
}
cluster="${a}=http://${a}:2380,${b}=http://${b}:2380,${c}=http://${c}:2380"
docker network create --driver bridge --internal "$network" >/dev/null
created_network=1
for spec in "a:$a" "b:$b" "c:$c"; do
  name="${spec#*:}"; member="${spec%%:*}"
  log "F.11I starting etcd member $member: $name"
  docker run -d --name "$name" --hostname "$name" --network "$network" \
    --network-alias "$name" --entrypoint /usr/local/bin/etcd "$image" \
    --name "$name" --data-dir /etcd-data \
    --listen-client-urls http://0.0.0.0:2379 \
    --advertise-client-urls "http://${name}:2379" \
    --listen-peer-urls http://0.0.0.0:2380 \
    --initial-advertise-peer-urls "http://${name}:2380" \
    --initial-cluster "$cluster" --initial-cluster-token "opt11i-${run_id}" \
    --initial-cluster-state new >/dev/null
done
for x in "$a" "$b" "$c"; do wait_ready "$x" 'initial 3-member quorum'; done
key="/opt01f11i/${run_id}/authority"
etcdctl "$a" put "$key" epoch-1 >/dev/null
[[ "$(etcdctl "$b" get "$key" --print-value-only)" == 'epoch-1' ]] || fail 'initial quorum read mismatch'
log 'F.11I phase 1: isolate one member; 2/3 majority remains'
docker network disconnect -f "$network" "$c"
etcdctl "$a" put "$key" epoch-2 >/dev/null
[[ "$(etcdctl "$b" get "$key" --print-value-only)" == 'epoch-2' ]] || fail 'majority read mismatch'
if etcdctl "$c" put "$key" stale-epoch >/dev/null 2>&1; then fail 'isolated member unexpectedly committed a write'; fi
if etcdctl "$c" get "$key" --consistency=l >/dev/null 2>&1; then fail 'isolated member unexpectedly served linearizable read'; fi
log 'F.11I phase 2: isolate second member; lone voter must reject write'
docker network disconnect -f "$network" "$b"
if etcdctl "$a" put "$key" epoch-3 >/dev/null 2>&1; then fail 'single voter unexpectedly committed without quorum'; fi
log 'F.11I phase 3: reconnect both peers and verify recovery'
docker network connect --alias "$b" "$network" "$b"
docker network connect --alias "$c" "$network" "$c"
for x in "$a" "$b" "$c"; do wait_ready "$x" 'recovered quorum'; done
etcdctl "$a" put "$key" epoch-4 >/dev/null
for x in "$a" "$b" "$c"; do
  [[ "$(etcdctl "$x" get "$key" --print-value-only)" == 'epoch-4' ]] || fail "restored read mismatch on $x"
done
{
  echo 'OPT-01F.11I DISPOSABLE REAL ETCD 3-MEMBER QUORUM LAB — TEST ONLY'
  echo "run_id=$run_id"
  echo 'configured_voters=3'
  echo 'initial_quorum_healthy=YES'
  echo 'partition_injected_via_docker_network_disconnect=YES'
  echo 'two_of_three_write_success=YES'
  echo 'isolated_one_of_three_write_rejected=YES'
  echo 'isolated_one_of_three_linearizable_read_rejected=YES'
  echo 'single_voter_write_rejected=YES'
  echo 'quorum_restored=YES'
  echo 'restored_write_and_read=PASS'
  echo 'etcd_tls_authentication=NOT_CONFIGURED'
  echo 'independent_authenticated_authority=NOT_VERIFIED'
  echo 'former_postgres_primary_fenced=NOT_VERIFIED'
  echo 'postgresql_split_brain_prevention=NOT_VERIFIED'
  echo 'provider_token_savings=NOT_ESTABLISHED'
  echo 'statistical_significance=NOT_ESTABLISHED'
  echo 'production=HOLD'
} > "$report"
log 'OPT-01F.11I disposable quorum partition LAB PASS; PostgreSQL fencing NOT VERIFIED; production HOLD'
log "Evidence: $report"
