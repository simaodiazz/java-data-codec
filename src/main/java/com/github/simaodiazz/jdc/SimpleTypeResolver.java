package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

public final class SimpleTypeResolver extends ProviderAwareResolver {

    public SimpleTypeResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return true;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public FieldBinding resolve(@NotNull Field field) {
        final Class<?> type = field.getType();
        final Codec codec = provider.codecFor(type);

        if (codec == null)
            throw new CodecMissingException(type);

        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
                final Object decoded = codec.decode(stream);
                try {
                    field.set(instance, decoded);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void extract(@NotNull DataOutputStream stream, Object instance) {
                try {
                    final Object value = field.get(instance);
                    codec.encode(stream, value);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
