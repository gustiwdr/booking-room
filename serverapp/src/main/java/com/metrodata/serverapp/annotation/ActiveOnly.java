package com.metrodata.serverapp.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE}) // bisa dipasang baik di method maupun class
@Retention(RetentionPolicy.RUNTIME)
public @interface ActiveOnly {
}
