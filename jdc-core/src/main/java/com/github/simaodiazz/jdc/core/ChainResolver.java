package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public final class ChainResolver extends ObjectResolver {

    private final Map<Type, Codec<?>> pendings = new HashMap<>();

    private final FlatBindingFactory flatBindingFactory;
    private final NodeBindingFactory nodeBindingFactory;

    public ChainResolver(@NotNull CodecProvider provider, @NotNull FlatBindingFactory flatBindingFactory, @NotNull NodeBindingFactory nodeBindingFactory) {
        super(provider);
        this.flatBindingFactory = flatBindingFactory;
        this.nodeBindingFactory = nodeBindingFactory;
    }

    @Override
    public boolean supports(@NotNull Type type) {
        return type instanceof Class<?>;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull Type type) {
        final Codec<?> existing = pendings.get(type);
        if (existing != null)
            return (Codec<T>) existing;
        final Class<T> clazz = (Class<T>) type;
        final ObjectCodec<T> body = new ObjectCodec<>(clazz);
        final ObjectCodec<T> deferred = new ObjectCodec<>(clazz);
        pendings.put(clazz, deferred);
        for (Class<?> curr = clazz; curr.getSuperclass() != null && curr != Object.class; curr = curr.getSuperclass()) {
            final Field[] fields = curr.getDeclaredFields();
            for (final Field field : fields) {
                field.setAccessible(true);
                final Type fieldType = field.getGenericType();
                FieldBinding binding;
                if (fieldType == type) {
                    binding = nodeBindingFactory.create(body, field);
                } else {
                    Codec<?> codec = provider.codecFor(fieldType);
                    if (codec == null)
                        throw new CodecMissingException(fieldType);
                    binding = flatBindingFactory.create(codec, field);
                    body.bindings.add(binding);
                }
                deferred.bindings.add(binding);
            }
        }
        pendings.remove(clazz);
        return deferred;
    }
}
