package com.acme.refunds;

/** Amounts are GBP pence. Only the host creates these external inputs. */
public final class Events {
    private Events() {}
    public record RefundProposed(String id, long pence) {}
    public record ApprovalGiven(String id, String person, boolean approved) {}
    public record PaymentResult(String id, boolean paid) {}
    public record PaymentRequest(String id, long pence) {}
    public record ApprovalRequest(String id, long pence) {}
}
