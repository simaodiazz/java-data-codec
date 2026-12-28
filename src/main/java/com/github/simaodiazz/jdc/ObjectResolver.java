package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ObjectResolver extends ProviderAwareResolver {

    private final Map<Class<?>, Codec<?>> pendings = new HashMap<>();

    public ObjectResolver(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Codec<T> resolve(@NotNull Class<T> type) {
        final Codec<?> existing = pendings.get(type);
        if (existing != null)
            return (Codec<T>) existing;

        final List<FieldBinding> bindings = new ArrayList<>();
        final ObjectCodec<T> deferred = new ObjectCodec<>(type, bindings);
        pendings.put(type, deferred);

        for (Class<?> clazz = type; clazz.getSuperclass() != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            final Field [] fields = clazz.getDeclaredFields();
            for (final Field field : fields) {
                field.setAccessible(true);
                final Class<?> fieldType = field.getType();
                final Codec<?> codec = provider.codecFor(fieldType);
                if (codec == null)
                    throw new CodecMissingException(fieldType);
                final FieldBinding binding = pendings.containsKey(type) ? node(codec, field) : flat(codec, field);
                bindings.add(binding);
            }
        }

        pendings.remove(type);
        return deferred;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private FieldBinding flat(@NotNull Codec codec, @NotNull Field field) {
        return new FieldBinding() {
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
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private FieldBinding node(@NotNull Codec codec, @NotNull Field field) {
        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
                try {
                    final boolean hasNext = stream.readBoolean();
                    if (hasNext) {
                        final Object object = codec.decode(stream);
                        field.set(instance, object);
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void extract(@NotNull DataOutputStream stream, Object instance) {
                try {
                    final Object object = field.get(instance);
                    if (object != null) {
                        stream.writeBoolean(true);
                        codec.encode(stream, object);
                    } else {
                        stream.writeBoolean(false);
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
