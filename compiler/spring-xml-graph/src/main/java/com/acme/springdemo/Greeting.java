package com.acme.springdemo;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
public class Greeting {
    public final Prefix prefix;
    public Greeting(@AssignToField("prefix") Prefix prefix) { this.prefix = prefix; }
    @OnEventHandler public boolean greet(String name) { System.out.println(prefix.value + " " + name); return true; }
}
