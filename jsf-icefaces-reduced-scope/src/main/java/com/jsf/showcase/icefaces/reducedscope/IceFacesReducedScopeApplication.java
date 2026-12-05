package com.jsf.showcase.icefaces.reducedscope;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Reduced-scope ICEfaces ACE gallery.
 *
 * <p>This module demonstrates the native ICEfaces ACE component library on the
 * JSF 2.3 / javax stack. It intentionally does not implement the full Orchestra
 * application; the full application lives in {@code jsf-icefaces}.</p>
 */
@SpringBootApplication
public class IceFacesReducedScopeApplication {

    public static void main(String[] args) {
        SpringApplication.run(IceFacesReducedScopeApplication.class, args);
    }
}
