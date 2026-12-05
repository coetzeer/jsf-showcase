package com.jsf.showcase.butterfaces.reducedscope;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Reduced-scope ButterFaces gallery.
 *
 * <p>This module demonstrates the native ButterFaces component library on the
 * JSF 2.3 / javax stack. It intentionally does not implement the full Orchestra
 * application; the full application lives in {@code jsf-butterfaces}.</p>
 */
@SpringBootApplication
public class ButterFacesReducedScopeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ButterFacesReducedScopeApplication.class, args);
    }
}
