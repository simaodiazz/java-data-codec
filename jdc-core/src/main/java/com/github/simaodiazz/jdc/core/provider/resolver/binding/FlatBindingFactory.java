package com.github.simaodiazz.jdc.core.provider.resolver.binding;

import com.github.simaodiazz.jdc.core.provider.CodecRef;
import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;

public interface FlatBindingFactory extends FieldBindingFactory {

    final class Standard implements FlatBindingFactory {
        @SuppressWarnings({"unchecked", "rawtypes"})
        @Override
        public @NotNull FieldBinding create(@NotNull CodecRef codec, @NotNull Field field) {
            return new FieldBinding() {
                @Override
                public void inject(@NotNull DataInputStream stream, @NotNull Object instance) {
                    final Object decoded = codec.decode(stream);
                    try {
                        field.set(instance, decoded);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }

                @Override
                public void extract(@NotNull DataOutputStream stream, @NotNull Object instance) {
                    try {
                        final Object assigned = field.get(instance);
                        codec.encode(stream, assigned);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            };
        }
    }

    static FlatBindingFactory standard() {
        return new Standard();
    }
}
