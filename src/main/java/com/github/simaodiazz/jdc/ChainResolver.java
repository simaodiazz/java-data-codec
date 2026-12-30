package com.github.simaodiazz.jdc;

import org.jetbrains.annotationsgit .NotNull;

import java.lang.reflect.Field;
import java.util.*;

public final class ChainResolver extends ObjectResolver {

    private final Set<FieldBindingResolver> resolvers = new HashSet<>(
            List.of(
                    new FlatBindingResolver(),
                    new ChainBindingResolver()
            )
    );

    private final Map<Class<?>, Codec<?>> pendings = new HashMap<>();

    public ChainResolver(@NotNull CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull Class<T> clazz) {
        final Codec<?> existing = pendings.get(clazz);
        if (existing != null)
            return (Codec<T>) existing;
        final ObjectCodec<T> body = new ObjectCodec<>(clazz);
        final ObjectCodec<T> oficial = new ObjectCodec<>(clazz);
        pendings.put(clazz, oficial);
        for (Class<?> curr = clazz; curr.getSuperclass() != null && curr != Object.class; curr = curr.getSuperclass()) {
            final Field [] fields = curr.getDeclaredFields();
            for (final Field field : fields) {
                field.setAccessible(true);

            }
        }

        pendings.remove(clazz);
        return oficial;
    }
}
