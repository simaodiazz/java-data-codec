package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;

public interface FieldBindingResolver {

    boolean supports(@NotNull FieldContext context);

    @NotNull FieldBinding create(@NotNull FieldContext context);

}
