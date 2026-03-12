package com.shanchi.charles.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface CreatorInfo {

    String name();
    String university();
    String enrollment();

}