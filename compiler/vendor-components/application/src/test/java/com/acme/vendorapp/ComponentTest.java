package com.acme.vendorapp;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ComponentTest {
 @Test void outputMatchesTheSelectedSupplierArtifactVersion() {
  String version=System.getProperty("demo.component.version");
  String expected=Map.of("1.0-SNAPSHOT","Hello DEMO","2.0-SNAPSHOT","Welcome DEMO").get(version);
  assertNotNull(expected,"the test must explicitly specify an oracle for each component version");
  var original=System.out;var bytes=new ByteArrayOutputStream();
  try(var output=new PrintStream(bytes,true,StandardCharsets.UTF_8)) {
   System.setOut(output);ComponentMain.main(new String[0]);
  } finally {System.setOut(original);}
  assertEquals(List.of(expected),bytes.toString(StandardCharsets.UTF_8).lines().toList());
 }
}
