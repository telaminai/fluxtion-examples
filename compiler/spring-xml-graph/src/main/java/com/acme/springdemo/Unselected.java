package com.acme.springdemo;
import com.telamin.fluxtion.runtime.annotations.OnEventHandler;
/** Present in the Spring context, deliberately absent from the processor graph. */
public class Unselected {
    @OnEventHandler public boolean greet(String name) { System.out.println("UNSELECTED " + name); return true; }
}
