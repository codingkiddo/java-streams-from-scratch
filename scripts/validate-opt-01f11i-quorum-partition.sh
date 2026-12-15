#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root"
bash scripts/verify-opt-01e6-freeze.sh
mvn -pl ai-agent-service -am \
  '-Dtest=Opt01F11IQuorumPartitionQualificationTest,Opt01F11HIndependentAuthorityQualificationTest,Opt01F11GFailoverWalQualificationTest,Opt01F11FWriterFencingQualificationTest,Opt01F11FPostgresIntegrationTest,Opt01F11EFencedPrimaryQualificationTest,Opt01F11EPostgresIntegrationTest,Opt01F11DCommitAmbiguityQualificationTest,Opt01F11DPostgresIntegrationTest,Opt01F11CTransactionalReplayQualificationTest,Opt01F11CPostgresIntegrationTest,Opt01F11BDurableReplayQualificationTest,Opt01F11SignedCaptureBindingTest,Opt01F10IndependentCaptureQualificationTest,Opt01F9ExternalLedgerTrustTest,Opt01F8InvocationReconciliationTest,Opt01F7AttemptAccountingTest,Opt01F6QualifiedAnalysisTest,Opt01F5ExperimentReportTest,OfflineLexicalTokenEstimatorTest,Opt01F3GroundedEvidenceContractTest,OfflineContextAbHarnessTest,BenchmarkBaselineExporterTest,BenchmarkBaselineArtifactsTest' \
  '-Dsurefire.failIfNoSpecifiedTests=false' test
git diff --exit-code -- docs/benchmarks/opt-01e/synthetic-baseline-v1.json docs/benchmarks/opt-01e/synthetic-baseline-v1.md
git diff --cached --exit-code -- docs/benchmarks/opt-01e/synthetic-baseline-v1.json docs/benchmarks/opt-01e/synthetic-baseline-v1.md
printf '%s\n' 'OPT-01F.11I offline contract PASS; live 3-member quorum lab separate opt-in; authenticated witness and PostgreSQL fencing NOT VERIFIED; production HOLD'
