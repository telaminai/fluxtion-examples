// docs:start first-audited-risk
package com.acme.firstaudited;
import com.telamin.fluxtion.runtime.audit.EventLogNode;
import com.telamin.fluxtion.runtime.annotations.OnTrigger;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
public class Risk extends EventLogNode {
    public final Price price;
    public final Position position;
    public double limit = 100;
    public transient double value;
    public Risk(@AssignToField("price") Price price, @AssignToField("position") Position position) {
        this.price = price;
        this.position = position;
    }
    @OnTrigger public boolean calc() {
        System.out.println("risk");
        value = price.last * position.pos;
        auditLog.info("value", value).info("limit", limit);
        return value > limit;
    }
}
// docs:end first-audited-risk
