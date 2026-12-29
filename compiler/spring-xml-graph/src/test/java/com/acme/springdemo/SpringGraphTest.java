package com.acme.springdemo;
import com.acme.springdemo.generated.SpringGreetingProcessor;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class SpringGraphTest {
 @Test void selectedBeansAreWiredAndTheOtherHandlerIsAbsent() throws Exception {
  var processor=new SpringGreetingProcessor();
  Greeting greeting=processor.getNodeById("greeting");
  Prefix prefix=processor.getNodeById("prefix");
  assertEquals("Hello",prefix.value);
  assertSame(prefix,greeting.prefix);
  assertThrows(NoSuchFieldException.class,()->processor.getNodeById("unselected"));
  var bytes=new ByteArrayOutputStream();var original=System.out;
  try(var capture=new PrintStream(bytes,true,StandardCharsets.UTF_8)) {
   System.setOut(capture);SpringGraphMain.main(new String[0]);
  } finally {System.setOut(original);}
  assertEquals(List.of("Hello DEMO"),bytes.toString(StandardCharsets.UTF_8).lines().toList());
 }
}
