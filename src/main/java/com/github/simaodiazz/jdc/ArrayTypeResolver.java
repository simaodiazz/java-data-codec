package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Array;
import java.lang.reflect.Field;

public final class ArrayTypeResolver extends ProviderAwareResolver {

    public ArrayTypeResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return type.isArray();
    }

    @Override
    public FieldBinding resolve(@NotNull Field field) {
        final Class<?> component = field.getType().getComponentType();
        final Codec<?> codec = provider.codecFor(component);

        if (codec == null)
            throw new CodecMissingException(component);

        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
                final int n = stream.readInt();
                try {
                    Object[] arr = new Object[n];
                    for (int i = 0; i < n; i++)
                        arr[i] = codec.decode(stream);
                    field.set(instance, arr);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            @SuppressWarnings({"rawtypes", "unchecked"})
            @Override
            public void extract(@NotNull DataOutputStream stream, Object instance) {
                final Class<?> type = field.getType().getComponentType();
                final Codec codec = provider.codecFor(type);

                if (codec == null)
                    throw new CodecMissingException(type);

                try {
                    final Object array = field.get(instance);
                    final int n = Array.getLength(array);

                    stream.writeInt(n);
                    for (int i = 0; i < n; i++) {
                        final Object element = Array.get(array, i);
                        codec.encode(stream, element);
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
