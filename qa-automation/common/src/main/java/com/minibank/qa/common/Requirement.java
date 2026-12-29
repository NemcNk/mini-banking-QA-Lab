package com.minibank.qa.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Links a test to a requirement of the SRS (traceability).
 * The traceability report (sprint 10) is built from these annotations.
 * Example: {@code @Requirement(id = "REQ-070", criteria = "AC-4")}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Requirement {
    /**
     * Returns the identifier of the requirement.
     *
     * @return the requirement identifier, for example {@code REQ-070}
     */
    String id();

    /**
     * Returns the acceptance criteria covered by the test.
     *
     * @return the criteria, for example {@code AC-4}; empty if the whole requirement is covered
     */
    String criteria() default "";
}
