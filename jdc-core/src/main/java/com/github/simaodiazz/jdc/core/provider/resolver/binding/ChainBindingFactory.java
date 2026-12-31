package com.github.simaodiazz.jdc.core.provider.resolver.binding;

import com.github.simaodiazz.jdc.core.provider.CodecRef;
import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public final class ChainBindingFactory implements NodeBindingFactory {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public @NotNull FieldBinding create(@NotNull CodecRef codec, @NotNull Field field) {
        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, @NotNull Object instance) {
                Object curr = instance;
                while (stream.readBoolean()) {
                    try {
                        final Object decoded = codec.decode(stream);
                        field.set(curr, decoded);
                        curr = decoded;
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            public void extract(@NotNull DataOutputStream stream, @NotNull Object instance) {
                try {
                    Object current = field.get(instance);
                    while (current != null) {
                        stream.writeBoolean(true);
                        codec.encode(stream, current);
                        current = field.get(current);
                    }
                    stream.writeBoolean(false);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
