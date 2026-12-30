package com.github.simaodiazz.jdc;

import java.lang.reflect.Field;

public record FieldContext(
        Class<?> type,
        Field field,
        @SuppressWarnings("rawtypes") Codec codec
) { }
