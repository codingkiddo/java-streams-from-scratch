# OPT-01F.11I — Real three-member etcd quorum partition lab (test-only)

**Candidate; not accepted until local gates pass. Production HOLD.** Base: F.11H `d01a837a4ae53fab50d825976d15a7610400002b`. F.4B tokenizer OPEN. Provider savings and statistical significance NOT_ESTABLISHED.

## Scope

This step is deliberately split into two evidence levels:

1. **Offline Java evidence classifier**: rejects missing or contradictory three-member quorum observations, unverified partition, writes from minority, quorum-loss writes, missing recovery, *unauthenticated authority* and *unfenced PostgreSQL writes*. A positive `QUORUM_PARTITION_EVIDENCE_REVIEW_REQUIRED` is NOT promotion or production authorization; it requires separately supplied authenticated witness and database fence observations. The real etcd lab does NOT claim these last two fields.
2. **Opt-in live real etcd lab**: starts three independent `quay.io/coreos/etcd:v3.5.17` voter processes inside isolated disposable Docker containers on a private `--internal` bridge with no published host ports. It seeds a key using a quorum-backed write; partitions member C, checks A/B can still write but C cannot write or serve a linearizable read; then partitions B as well, checks A cannot write without quorum; rejoins B and C and verifies a new write is visible from all three. Uses real Raft consensus, not a mocked Java map. Evidence is saved to the host temporary directory and ephemeral containers/network are deleted on exit.

## IMPORTANT limits

**Not independent *authenticated* authority**: the lab uses plain HTTP without TLS/mTLS, RBAC, signed receipts, authenticated coordinator identities or durable disaster recovery. Separate Docker processes do not guarantee separate physical hosts, fault domains or trustworthy identities. A healthy etcd quorum **does not automatically fence the old PostgreSQL primary** or remove stale JDBC pool connections. The lab does not start PostgreSQL, exercise PostgreSQL writes during network partitions, validate WAL lineage, force a storage/power fence, verify a promotion controller or prove zero data loss. A disconnected etcd node may still serve stale **serializable** reads; only linearizable reads are checked. Never use a local etcd test credential or token as production authority.

The F.11H classifier remains authoritative on the *requirements* for full end-to-end review: independently authenticated term/lease, externally verified infrastructure isolation, new primary WAL ancestry, receipt and both nonces, stale pool drainage. F.11I deliberately does not mark those `VERIFIED`.

## Gates

```bash
unset OPT01F11C_PG_ENABLE OPT01F11D_PG_ENABLE OPT01F11E_PG_ENABLE OPT01F11F_PG_ENABLE
bash scripts/validate-opt-01f11i-quorum-partition.sh
```

Expected **228 tests, 4 skipped**, all remaining tests pass. F.11I's 18 new JUnit tests are offline only. Freeze OPT-01E.6 unchanged.

```bash
OPT01F11I_ENABLE=YES_DISPOSABLE_ETCD_QUORUM_LAB \
  bash scripts/run-opt-01f11i-disposable-etcd-quorum-lab.sh
```

No Docker resources are created without that literal opt-in. Requires Docker daemon and network access for image pull (unless image cached). `OPT01F11I_REPORT` optionally sets evidence report path; otherwise `$TMPDIR` or `/tmp`. The test creates its own uniquely named bridge, three uniquely named containers, and no named volumes. It cleans its own resources on success/failure. Do not run against customer or production etcd; the script provisions a fresh cluster.

**Evidence acceptance**: `two_of_three_write_success=YES`, `isolated_one_of_three_write_rejected=YES`, `isolated_one_of_three_linearizable_read_rejected=YES`, `single_voter_write_rejected=YES`, `quorum_restored=YES`, `restored_write_and_read=PASS`. Must also state `independent_authenticated_authority=NOT_VERIFIED`, `former_postgres_primary_fenced=NOT_VERIFIED` and `production=HOLD`. Do not equate an offline classifier's positive synthetic fixture with a live implementation.

## Follow-up: F.11J

Develop an authenticated TLS/mTLS etcd authority adapter and separate PostgreSQL source/standby write-path gate with physical network/storage isolation, stale pooled-client fault injection, and independently recorded evidence. Add real partition tests validating the old-primary endpoint cannot accept a database commit even when its etcd connection and cached lease state become stale. Before any production claim, isolate multiple failure domains and consider destructive failure testing separately. Real external provider-token savings remains NOT_ESTABLISHED.
