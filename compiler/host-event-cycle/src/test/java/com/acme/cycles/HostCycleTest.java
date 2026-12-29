package com.acme.cycles;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class HostCycleTest {
 @Test void closeAndDiscardDistinguishHostFailureFromNodeFailure() throws Exception {
  var result=HostCycleMain.run();
  assertEquals(List.of("edit:success", "action-ended", "afterEvent", "event:queued-success", "afterEvent"),result.success());
  assertEquals(List.of("edit:failure", "afterEvent", "caught:host failed", "event:after-host-failure", "afterEvent"),result.hostFailure(),"failed host action closes normally but discards both action- and close-queued work");
  assertEquals(List.of("event:node-failure", "afterFailedEvent", "caught:node failed", "event:after-node-failure", "afterEvent"),result.nodeFailure(),"node failure skips AfterEvent and discards its queued work");
  assertEquals(2,result.edits(),"a failed action is not a transaction rollback");
 }
}
