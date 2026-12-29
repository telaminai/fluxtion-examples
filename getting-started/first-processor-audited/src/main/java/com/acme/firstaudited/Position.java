// docs:start first-audited-position
package com.acme.firstaudited;
import com.telamin.fluxtion.runtime.audit.EventLogNode;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
public class Position extends EventLogNode {
    public transient int pos;
    @OnEventHandler public boolean onTrade(Trade trade) {
        System.out.println("position");
        pos += trade.qty();
        auditLog.info("position", pos);
        return trade.qty() != 0;
    }
}
// docs:end first-audited-position
