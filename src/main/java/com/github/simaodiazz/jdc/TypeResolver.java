package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public interface TypeResolver {

    boolean supports(@NotNull Field field);

    FieldBinding resolve(@NotNull Field field);

}
