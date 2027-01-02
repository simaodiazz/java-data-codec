package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Set;

@ApiStatus.Internal
public record TypeToken(@NotNull Type type, @NotNull Set<Annotation> qualifiers) { }
