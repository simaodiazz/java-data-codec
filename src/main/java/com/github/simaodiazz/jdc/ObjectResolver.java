package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public final class ObjectResolver extends ProviderAwareResolver {

    private final Map<Class<?>, Codec<?>> pendings = new HashMap<>();

    public ObjectResolver(@NotNull CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull Class<?> type) {
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull Class<T> type) {
        final Codec<?> existing = pendings.get(type);
        if (existing != null)
            return (Codec<T>) existing;

        final ObjectCodec<T> internal = new ObjectCodec<>(type);
        final ObjectCodec<T> deferred = new ObjectCodec<>(type);

        pendings.put(type, deferred);

        for (Class<?> clazz = type; clazz.getSuperclass() != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            final Field [] fields = clazz.getDeclaredFields();
            for (final Field field : fields) {
                field.setAccessible(true);
                final Class<?> fType = field.getType();
                final Codec<?> codec = provider.codecFor(fType);
                if (codec == null)
                    throw new CodecMissingException(fType);
                FieldBinding binding;
                if (fType != type) {
                    binding = flat(codec, field);
                    internal.bindings.add(binding);
                } else {
                    binding = node(internal, field);
                }
                deferred.bindings.add(binding);
            }
        }

        pendings.remove(type);
        return deferred;
    }

    @SuppressWarnings("unchecked")
    private @NotNull <T> FieldBinding flat(@NotNull Codec<T> codec, @NotNull Field field) {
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
                    final T assigned = (T) field.get(instance);
                    codec.encode(stream, assigned);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private @NotNull FieldBinding node(@NotNull Codec codec, @NotNull Field field) {
        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, Object instance) {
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

            public void extract(@NotNull DataOutputStream stream, Object instance) {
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
