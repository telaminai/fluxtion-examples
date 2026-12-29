// docs:start first-audited-price
package com.acme.firstaudited;
import com.telamin.fluxtion.runtime.audit.EventLogNode;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
public class Price extends EventLogNode {
    public transient double last;
    @OnEventHandler public boolean onTick(Tick tick) {
        System.out.println("price");
        boolean changed = tick.price() != last;
        last = tick.price();
        auditLog.info("lastPrice", last);
        return changed;
    }
}
// docs:end first-audited-price
