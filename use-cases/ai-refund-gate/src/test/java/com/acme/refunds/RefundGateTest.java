package com.acme.refunds;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static com.acme.refunds.Events.*;

class RefundGateTest {
    @Test void documentedCommandPrintsOnlyDecisionsAndReplayConfirmation() throws Exception {
        var captured = new java.io.ByteArrayOutputStream();
        var original = System.out;
        try (var output = new java.io.PrintStream(captured, true, java.nio.charset.StandardCharsets.UTF_8)) {
            System.setOut(output);
            Main.main(new String[0]);
        } finally { System.setOut(original); }
        var expected = new java.util.ArrayList<>(Files.readAllLines(Path.of("data/expected.txt")));
        expected.add("Replay: same decisions and requested actions (no AI or payment calls)");
        assertEquals(expected, captured.toString(java.nio.charset.StandardCharsets.UTF_8).lines().toList());
    }
    @Test void sixRecordedCasesMatchFixedLinesAndOnlyThreePaymentsAreRequested() throws Exception {
        try (var host = new Host()) {
            for (String line : Files.readAllLines(Path.of("data/events.txt"))) host.accept(line);
            assertEquals(Files.readAllLines(Path.of("data/expected.txt")), host.decisions);
            assertEquals(List.of(new PaymentRequest("R1", 4000), new PaymentRequest("R2", 40000),
                    new PaymentRequest("R5", 4000)), host.paymentRequests);
            assertEquals(List.of(new ApprovalRequest("R2", 40000), new ApprovalRequest("R3", 40000)), host.approvalRequests);
        }
    }
    @Test void replayRecordedEventsIntoFreshStateRepeatsDecisionsNotAuditTimes() throws Exception {
        try (var first = new Host(); var replay = new Host()) {
            first.processor.setClockStrategy(() -> 1000L);
            replay.processor.setClockStrategy(() -> 9000L);
            for (String line : Files.readAllLines(Path.of("data/events.txt"))) first.accept(line);
            for (String line : first.recordedEvents) replay.accept(line);
            assertEquals(first.decisions, replay.decisions);
            assertEquals(first.paymentRequests, replay.paymentRequests);
            assertEquals(first.approvalRequests, replay.approvalRequests);
        }
    }
    @Test void auditExplainsRefusalApprovalAndFailureAndIncludesInvocations() throws Exception {
        try (var host = new Host()) {
            for (String line : Files.readAllLines(Path.of("data/events.txt"))) host.accept(line);
            assertTrue(host.audit.stream().anyMatch(s -> s.contains("R4") && s.contains("above_maximum")));
            assertTrue(host.audit.stream().anyMatch(s -> s.contains("R2") && s.contains("approved_by=Alice")));
            assertTrue(host.audit.stream().anyMatch(s -> s.contains("R5") && s.contains("payment_failed") && s.contains("NOT_PAID_NEEDS_PERSON")));
            assertTrue(host.audit.stream().anyMatch(s -> s.contains("propose") && s.contains("OnEventHandler")));
            assertTrue(host.audit.stream().anyMatch(s -> s.contains("request") && s.contains("OnTrigger")));
        }
    }
    @Test void boundariesAndInvalidAmounts() {
        try (var host = new Host()) {
            for (String line : List.of("REFUND ZERO 0", "REFUND NEG -1", "REFUND A 10000", "REFUND B 100000", "REFUND C 100001")) host.accept(line);
            assertEquals(List.of("ZERO REFUSED invalid_proposal", "NEG REFUSED invalid_proposal",
                    "A PAYMENT_REQUESTED within_automatic_limit", "B APPROVAL_REQUIRED above_automatic_limit", "C REFUSED above_maximum"), host.decisions);
            assertEquals(List.of(new PaymentRequest("A", 10000)), host.paymentRequests);
        }
    }
    @Test void repeatedApprovalAndPaymentDoNotRequestAnotherPayment() {
        try (var host = new Host()) {
            for (String line : List.of("REFUND A 40000", "APPROVAL A Alice YES", "APPROVAL A Alice YES", "PAYMENT A PAID", "PAYMENT A PAID", "APPROVAL A Alice NO", "REFUND A 1")) host.accept(line);
            assertEquals(1, host.paymentRequests.size());
            assertEquals("A DUPLICATE original=PAID", host.decisions.getLast());
            assertEquals(1, host.decisions.stream().filter(s -> s.startsWith("A PAID ")).count());
        }
    }
    @Test void unsolicitedResultsAndBlankApproverCannotPay() {
        try (var host = new Host()) {
            host.accept("PAYMENT UNKNOWN PAID"); host.accept("APPROVAL UNKNOWN Alice YES");
            host.accept("REFUND A 40000");host.processor.onEvent(new ApprovalGiven("A", " ", true));
            host.accept("PAYMENT A PAID");
            assertTrue(host.paymentRequests.isEmpty());
            assertFalse(host.decisions.stream().anyMatch(s -> s.contains(" PAID ")));
            assertTrue(host.decisions.contains("A IGNORED person_required"));
        }
    }
    @Test void aThrowingPaymentSinkIsNotReportedPaidAndStateIsNotRolledBack() {
        try (var host = new Host()) {
            host.processor.addSink("payments", (PaymentRequest request) -> { throw new IllegalStateException("payment transport failed"); });
            assertThrows(IllegalStateException.class, () -> host.accept("REFUND A 4000"));
            host.accept("REFUND A 4000");
            assertEquals(List.of("A DUPLICATE original=PAYMENT_REQUESTED"), host.decisions);
        }
    }
}
