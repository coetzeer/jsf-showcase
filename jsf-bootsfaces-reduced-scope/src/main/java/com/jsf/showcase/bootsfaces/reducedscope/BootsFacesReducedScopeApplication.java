package com.jsf.showcase.bootsfaces.reducedscope;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Reduced-scope BootsFaces gallery.
 *
 * <p>This module demonstrates the native BootsFaces component library on the
 * JSF 2.3 / javax stack. It intentionally does not implement the full Orchestra
 * application; the full application lives in {@code jsf-bootsfaces}.</p>
 */
@SpringBootApplication
public class BootsFacesReducedScopeApplication {

    public static void main(String[] args) {
        SpringApplication.run(BootsFacesReducedScopeApplication.class, args);
    }
}
