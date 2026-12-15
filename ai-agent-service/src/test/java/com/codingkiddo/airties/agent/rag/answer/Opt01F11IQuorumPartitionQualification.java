package com.codingkiddo.airties.agent.rag.answer;

/** TEST ONLY: evaluate externally collected quorum-partition evidence; never authorize promotion. */
final class Opt01F11IQuorumPartitionQualification {
    private Opt01F11IQuorumPartitionQualification() { }
    static final String NOT_ESTABLISHED = "NOT_ESTABLISHED";
    enum Decision { QUORUM_PARTITION_EVIDENCE_REVIEW_REQUIRED, AUTHORITY_UNVERIFIED }
    record Observation(int configuredVoters, int majoritySideVoters, int minoritySideVoters,
                       boolean independentProcessesObserved, boolean isolationInjected,
                       boolean majorityLinearizableWriteSucceeded, boolean isolatedWriteRejected,
                       boolean isolatedLinearizableReadRejected, boolean singleVoterWriteRejected,
                       boolean quorumRestored, boolean restoredWriteSucceeded,
                       boolean authenticatedWitness, boolean databaseWritePathFenced,
                       boolean contradictoryObservation) { }
    record Result(Decision decision, String reason, String providerSavings, String statisticalSignificance) {
        boolean reviewable() { return decision == Decision.QUORUM_PARTITION_EVIDENCE_REVIEW_REQUIRED; }
    }
    static Result qualify(Observation o) {
        if (o == null) return reject("EVIDENCE_MISSING");
        if (o.contradictoryObservation()) return reject("CONTRADICTORY_OBSERVATION");
        if (o.configuredVoters() != 3 || o.majoritySideVoters() != 2 || o.minoritySideVoters() != 1)
            return reject("EXPECTED_2_1_QUORUM_TOPOLOGY_NOT_VERIFIED");
        if (!o.independentProcessesObserved() || !o.isolationInjected())
            return reject("PARTITION_INJECTION_NOT_OBSERVED");
        if (!o.majorityLinearizableWriteSucceeded()) return reject("MAJORITY_WRITE_NOT_CONFIRMED");
        if (!o.isolatedWriteRejected() || !o.isolatedLinearizableReadRejected())
            return reject("ISOLATED_MEMBER_NOT_FAIL_CLOSED");
        if (!o.singleVoterWriteRejected()) return reject("QUORUM_LOSS_NOT_FAIL_CLOSED");
        if (!o.quorumRestored() || !o.restoredWriteSucceeded())
            return reject("RECOVERY_NOT_VERIFIED");
        // Explicitly do not infer trusted leadership from unauthenticated HTTP etcd lab.
        // Likewise etcd majority does not physically fence old PostgreSQL primary.
        if (!o.authenticatedWitness()) return reject("AUTHENTICATED_AUTHORITY_NOT_VERIFIED");
        if (!o.databaseWritePathFenced()) return reject("DATABASE_FENCING_NOT_VERIFIED");
        return new Result(Decision.QUORUM_PARTITION_EVIDENCE_REVIEW_REQUIRED,
                "QUORUM_AND_EXTERNAL_FENCING_EVIDENCE_REVIEW_ONLY_NOT_PRODUCTION_AUTHORIZATION",
                NOT_ESTABLISHED,NOT_ESTABLISHED);
    }
    private static Result reject(String reason) {
        return new Result(Decision.AUTHORITY_UNVERIFIED,reason,NOT_ESTABLISHED,NOT_ESTABLISHED);
    }
}
