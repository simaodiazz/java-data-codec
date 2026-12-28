package com.github.simaodiazz.jdc;

import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class StandardTypeResolvers {

    public static final Collection<Function<CodecProvider, TypeResolver>> STANDARD = List.of(
            ArrayTypeResolver::new,
            SimpleTypeResolver::new
    );

    private StandardTypeResolvers() { }
}
