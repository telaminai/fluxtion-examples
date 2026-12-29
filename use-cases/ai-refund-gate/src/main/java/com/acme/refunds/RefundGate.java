package com.acme.refunds;

import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
import com.telamin.fluxtion.runtime.node.NamedBaseNode;
import java.util.LinkedHashMap;
import java.util.Map;
import static com.acme.refunds.Events.*;

/** In-memory identity and limits. No payment or approval is performed here. */
public class RefundGate extends NamedBaseNode {
    public final long automaticLimitPence;
    public final long maximumPence;
    final transient Map<String, Entry> entries = new LinkedHashMap<>();
    transient Decision latest;

    public RefundGate(@AssignToField("automaticLimitPence") long automaticLimitPence,
                      @AssignToField("maximumPence") long maximumPence) {
        if (automaticLimitPence < 0 || maximumPence < automaticLimitPence)
            throw new IllegalArgumentException("Invalid refund limits");
        this.automaticLimitPence = automaticLimitPence;
        this.maximumPence = maximumPence;
    }

    @OnEventHandler public boolean propose(RefundProposed event) {
        String id = event.id();
        Entry previous = entries.get(id);
        if (id == null || id.isBlank() || event.pence() <= 0) {
            latest = new Decision(id, "REFUSED", "invalid_proposal", false, false);
        } else if (previous != null) {
            latest = new Decision(id, "DUPLICATE", "original=" + previous.state, false, false);
        } else {
            Entry entry = new Entry(event.pence());
            entries.put(id, entry);
            if (event.pence() > maximumPence) {
                entry.state = "REFUSED";
                latest = new Decision(id, "REFUSED", "above_maximum", false, false);
            } else if (event.pence() > automaticLimitPence) {
                entry.state = "WAITING_APPROVAL";
                latest = new Decision(id, "APPROVAL_REQUIRED", "above_automatic_limit", false, true);
            } else {
                entry.state = "READY";
                latest = new Decision(id, "PAYMENT_REQUESTED", "within_automatic_limit", true, false);
            }
        }
        auditLog.info("refundId", String.valueOf(id)).info("pence", event.pence())
                .info("rule", latest.reason()).info("decision", latest.status());
        return true;
    }

    static final class Entry {
        final long pence;
        String state;
        Entry(long pence) { this.pence = pence; }
    }
    record Decision(String id, String status, String reason, boolean pay, boolean ask) {
        String line() { return id + " " + status + " " + reason; }
    }
}
