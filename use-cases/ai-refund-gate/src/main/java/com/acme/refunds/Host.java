package com.acme.refunds;

import com.acme.refunds.generated.RefundProcessor;
import java.util.ArrayList;
import java.util.List;
import static com.acme.refunds.Events.*;

/** Host adapters sit here, outside the graph. This demo makes no network calls. */
public class Host implements AutoCloseable {
    public final RefundProcessor processor = new RefundProcessor();
    public final List<String> decisions = new ArrayList<>();
    public final List<PaymentRequest> paymentRequests = new ArrayList<>();
    public final List<ApprovalRequest> approvalRequests = new ArrayList<>();
    public final List<String> audit = new ArrayList<>();
    public final List<String> recordedEvents = new ArrayList<>();

    public Host() {
        // Attach the public audit sink before init: init itself is audited.
        // setAuditLogProcessor sends a control event, so it cannot be used before init.
        try {
            processor.<com.telamin.fluxtion.runtime.audit.EventLogManager>getAuditorById(
                    com.telamin.fluxtion.runtime.audit.EventLogManager.NODE_NAME)
                    .setLogSink(record -> audit.add(record.toString()));
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("This example requires its configured audit logger", e);
        }
        processor.init();
        // Replace these collectors with host adapters; retain request.id as the payment idempotency key.
        processor.addSink("payments", (PaymentRequest request) -> paymentRequests.add(request));
        processor.addSink("approvals", (ApprovalRequest request) -> approvalRequests.add(request));
        processor.addSink("decisions", (String decision) -> decisions.add(decision));
        processor.start();
        audit.clear();
    }

    public void accept(String line) {
        if (line.isBlank() || line.startsWith("#")) return;
        String[] parts = line.trim().split("\\s+");
        Object event = switch (parts[0]) {
            case "REFUND" -> {
                require(parts.length == 3);
                // A real assistant adapter supplies only these two fields, never ApprovalGiven/PaymentResult.
                yield new RefundProposed(parts[1], Long.parseLong(parts[2]));
            }
            case "APPROVAL" -> {
                require(parts.length == 4 && (parts[3].equals("YES") || parts[3].equals("NO")));
                // A real host authenticates the named person; an AI-supplied name is not authorisation.
                yield new ApprovalGiven(parts[1], parts[2], parts[3].equals("YES"));
            }
            case "PAYMENT" -> {
                require(parts.length == 3 && (parts[2].equals("PAID") || parts[2].equals("FAILED")));
                // Here the recorded payment fixture answers; a real payment adapter returns its actual result.
                yield new PaymentResult(parts[1], parts[2].equals("PAID"));
            }
            default -> throw new IllegalArgumentException("Unknown recorded event kind");
        };
        recordedEvents.add(line);
        processor.onEvent(event);
    }
    private static void require(boolean condition) {
        if (!condition) throw new IllegalArgumentException("Malformed recorded event");
    }
    @Override public void close() {
        try { processor.stop(); } finally { processor.tearDown(); }
    }
}
