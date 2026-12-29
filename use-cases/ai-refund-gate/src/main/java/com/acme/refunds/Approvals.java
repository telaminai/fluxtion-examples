package com.acme.refunds;

import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.annotations.OnTrigger;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
import com.telamin.fluxtion.runtime.node.NamedBaseNode;
import static com.acme.refunds.Events.*;
import static com.acme.refunds.RefundGate.*;

/** The host authenticates a person before it sends ApprovalGiven. */
public class Approvals extends NamedBaseNode {
    public final RefundGate gate;
    transient Decision latest;
    public Approvals(@AssignToField("gate") RefundGate gate) { this.gate = gate; }

    @OnTrigger public boolean fromProposal() {
        latest = gate.latest;
        auditLog.info("refundId", String.valueOf(latest.id())).info("reason", latest.reason());
        return true;
    }

    @OnEventHandler public boolean approve(ApprovalGiven event) {
        Entry entry = gate.entries.get(event.id());
        if (entry == null || !"WAITING_APPROVAL".equals(entry.state)) {
            latest = new Decision(event.id(), "IGNORED", "no_waiting_approval", false, false);
        } else if (event.person() == null || event.person().isBlank()) {
            latest = new Decision(event.id(), "IGNORED", "person_required", false, false);
        } else {
            entry.state = event.approved() ? "READY" : "REFUSED";
            latest = new Decision(event.id(), event.approved() ? "PAYMENT_REQUESTED" : "REFUSED",
                    (event.approved() ? "approved_by=" : "refused_by=") + event.person(), event.approved(), false);
        }
        auditLog.info("refundId", String.valueOf(event.id())).info("person", String.valueOf(event.person()))
                .info("reason", latest.reason());
        return true;
    }
}
