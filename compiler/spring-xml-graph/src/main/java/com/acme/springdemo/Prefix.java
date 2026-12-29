package com.acme.springdemo;
import com.telamin.fluxtion.runtime.annotations.builder.AssignToField;
public class Prefix {
    public final String value;
    public Prefix(@AssignToField("value") String value) { this.value = value; }
}
