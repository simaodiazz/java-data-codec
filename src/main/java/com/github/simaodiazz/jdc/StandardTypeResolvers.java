package com.github.simaodiazz.jdc;

import java.util.List;
import java.util.function.Function;

public final class StandardTypeResolvers {

    public static final List<Function<CodecProvider, TypeResolver>> STANDARD = List.of(
            ArrayTypeResolver::new
    );

    private StandardTypeResolvers() { }
}
