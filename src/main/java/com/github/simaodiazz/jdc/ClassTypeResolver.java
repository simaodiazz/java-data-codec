package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class ClassTypeResolver extends ProviderAwareResolver {

    public ClassTypeResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return true; // todo
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public <T> Codec<T> resolve(@NotNull Class<T> type) {
        final List<FieldBinding> bindings = new ArrayList<>();
        for (Class<?> clazz = type; clazz.getSuperclass() != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            final Field [] fields = clazz.getDeclaredFields();
            for (final Field field : fields) {
                final Class<?> fieldType = field.getType();
                final Codec codec = provider.codecFor(fieldType);
                if (codec == null)
                    throw new CodecMissingException(fieldType);
                final FieldBinding binding = new FieldBinding() {
                    @Override
                    public void inject(@NotNull DataInputStream stream, Object instance) {
                        try {
                            final Object object = codec.decode(stream);
                            field.set(instance, object);
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    @Override
                    public void extract(@NotNull DataOutputStream stream, Object instance) {
                        try {
                            final Object object = field.get(instance);
                            codec.encode(stream, object);
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException(e);
                        }
                    }
                };
                bindings.add(binding);
            }
        }
        return new ClassCodec<>(type, bindings);
    }
}
