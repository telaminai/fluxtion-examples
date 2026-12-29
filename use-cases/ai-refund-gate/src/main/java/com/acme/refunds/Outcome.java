package com.acme.refunds;

import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.annotations.OnTrigger;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
import com.telamin.fluxtion.runtime.node.NamedBaseNode;
import com.telamin.fluxtion.runtime.output.SinkPublisher;
import static com.acme.refunds.Events.*;
import static com.acme.refunds.RefundGate.*;

public class Outcome extends NamedBaseNode {
    public final Approvals approvals;
    public SinkPublisher<PaymentRequest> payments = new SinkPublisher<>("payments");
    public SinkPublisher<ApprovalRequest> people = new SinkPublisher<>("approvals");
    public SinkPublisher<String> decisions = new SinkPublisher<>("decisions");
    public Outcome(@AssignToField("approvals") Approvals approvals) { this.approvals = approvals; }

    @OnTrigger public boolean request() {
        Decision decision = approvals.latest;
        Entry entry = approvals.gate.entries.get(decision.id());
        auditLog.info("refundId", String.valueOf(decision.id())).info("reason", decision.reason())
                .info("outcome", decision.status());
        if (decision.pay()) {
            // Mark before output: a failed sink does not roll this state back or imply a payment.
            entry.state = "PAYMENT_REQUESTED";
            payments.publish(new PaymentRequest(decision.id(), entry.pence));
        } else if (decision.ask()) {
            people.publish(new ApprovalRequest(decision.id(), entry.pence));
        }
        decisions.publish(decision.line());
        return true;
    }

    @OnEventHandler public boolean payment(PaymentResult event) {
        Entry entry = approvals.gate.entries.get(event.id());
        String status, reason;
        if (entry == null || !"PAYMENT_REQUESTED".equals(entry.state)) {
            status = "IGNORED"; reason = "no_pending_payment";
        } else {
            status = event.paid() ? "PAID" : "NOT_PAID_NEEDS_PERSON";
            reason = event.paid() ? "payment_confirmed" : "payment_failed";
            entry.state = status;
        }
        auditLog.info("refundId", String.valueOf(event.id())).info("reason", reason).info("outcome", status);
        decisions.publish(event.id() + " " + status + " " + reason);
        return true;
    }
}
