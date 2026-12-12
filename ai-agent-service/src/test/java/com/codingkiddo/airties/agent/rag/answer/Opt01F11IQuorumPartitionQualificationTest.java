package com.codingkiddo.airties.agent.rag.answer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/** Offline negative-contract tests; no actual etcd or PostgreSQL called. */
class Opt01F11IQuorumPartitionQualificationTest {
    private static Opt01F11IQuorumPartitionQualification.Observation observation(int mutation) {
        return new Opt01F11IQuorumPartitionQualification.Observation(
            mutation==1?5:3, mutation==2?1:2, mutation==3?2:1,
            mutation!=4, mutation!=5, mutation!=6, mutation!=7,
            mutation!=8, mutation!=9, mutation!=10, mutation!=11,
            mutation!=12, mutation!=13, mutation==14);
    }
    private static void reject(int mutation,String expected) {
        var r=Opt01F11IQuorumPartitionQualification.qualify(observation(mutation));
        assertEquals(Opt01F11IQuorumPartitionQualification.Decision.AUTHORITY_UNVERIFIED,r.decision());
        assertEquals(expected,r.reason());
        assertEquals("NOT_ESTABLISHED",r.providerSavings());
        assertEquals("NOT_ESTABLISHED",r.statisticalSignificance());
    }
    @Test void completeSuppliedEvidenceStillReviewOnly() {
        var r=Opt01F11IQuorumPartitionQualification.qualify(observation(0));
        assertTrue(r.reviewable()); assertTrue(r.reason().contains("REVIEW_ONLY"));
    }
    @Test void missingEvidence() { assertEquals("EVIDENCE_MISSING",Opt01F11IQuorumPartitionQualification.qualify(null).reason()); }
    @Test void invalidVoterCount() { reject(1,"EXPECTED_2_1_QUORUM_TOPOLOGY_NOT_VERIFIED"); }
    @Test void wrongMajority() { reject(2,"EXPECTED_2_1_QUORUM_TOPOLOGY_NOT_VERIFIED"); }
    @Test void wrongMinority() { reject(3,"EXPECTED_2_1_QUORUM_TOPOLOGY_NOT_VERIFIED"); }
    @Test void notIndependent() { reject(4,"PARTITION_INJECTION_NOT_OBSERVED"); }
    @Test void noFaultInjection() { reject(5,"PARTITION_INJECTION_NOT_OBSERVED"); }
    @Test void majorityWriteFailed() { reject(6,"MAJORITY_WRITE_NOT_CONFIRMED"); }
    @Test void isolatedWriteSucceeded() { reject(7,"ISOLATED_MEMBER_NOT_FAIL_CLOSED"); }
    @Test void isolatedLinearReadSucceeded() { reject(8,"ISOLATED_MEMBER_NOT_FAIL_CLOSED"); }
    @Test void loneVoterCanCommit() { reject(9,"QUORUM_LOSS_NOT_FAIL_CLOSED"); }
    @Test void quorumNotRestored() { reject(10,"RECOVERY_NOT_VERIFIED"); }
    @Test void restoredWriteFailed() { reject(11,"RECOVERY_NOT_VERIFIED"); }
    @Test void unauthenticatedQuorumLabIsNotTrustedWitness() { reject(12,"AUTHENTICATED_AUTHORITY_NOT_VERIFIED"); }
    @Test void quorumDoesNotMeanDatabaseFencing() { reject(13,"DATABASE_FENCING_NOT_VERIFIED"); }
    @Test void contradictionsAlwaysReject() { reject(14,"CONTRADICTORY_OBSERVATION"); }
    @Test void successfulQuorumOnlyWithoutFenceAlwaysRejected() {
        var o=observation(13);
        assertTrue(o.majorityLinearizableWriteSucceeded());
        assertEquals("DATABASE_FENCING_NOT_VERIFIED",Opt01F11IQuorumPartitionQualification.qualify(o).reason());
    }
    @Test void allNetworkChecksWithoutIdentityFailClosed() {
        assertEquals("AUTHENTICATED_AUTHORITY_NOT_VERIFIED",
            Opt01F11IQuorumPartitionQualification.qualify(observation(12)).reason());
    }
}
