// docs:start first-audited-alert
package com.acme.firstaudited;
import com.telamin.fluxtion.runtime.audit.EventLogNode;
import com.telamin.fluxtion.runtime.annotations.OnTrigger;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
public class Alert extends EventLogNode {
    public final Risk risk;
    public Alert(@AssignToField("risk") Risk risk) { this.risk = risk; }
    @OnTrigger public boolean fire() {
        System.out.println("alert " + risk.value);
        auditLog.info("alert", risk.value);
        return true;
    }
}
// docs:end first-audited-alert
