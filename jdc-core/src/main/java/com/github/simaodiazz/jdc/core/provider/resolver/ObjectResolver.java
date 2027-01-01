package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecMissingException;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ObjectResolver extends ProviderAwareResolver {

    private final ThreadLocal<Map<Type, Codec<?>>> threadLocal = ThreadLocal.withInitial(HashMap::new);

    public ObjectResolver(@NotNull CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull TypeContext context) {
        return context.type() instanceof Class<?>;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        final Type type = context.type();
        final var pendings = threadLocal.get();
        final Codec<?> existing = pendings.get(type);
        if (existing != null)
            return (Codec<T>) existing;
        final Class<T> clazz = (Class<T>) type;
        final CompositeCodec<T> body = new CompositeCodec<>(clazz);
        final CompositeCodec<T> deferred = new CompositeCodec<>(clazz);
        pendings.put(clazz, deferred);
        try {
            for (Class<?> curr = clazz; curr.getSuperclass() != null && curr != Object.class; curr = curr.getSuperclass()) {
                final Field[] fields = curr.getDeclaredFields();
                for (final Field field : fields) {
                    final boolean hasStaticModifier = (field.getModifiers() & Modifier.STATIC) != 0;
                    if (hasStaticModifier)
                        continue;
                    field.setAccessible(true);
                    final Type fieldType = field.getGenericType();
                    FieldBinding binding;
                    if (fieldType == type) {
                        binding = chain(body, field);
                    } else {
                        final TypeContext fieldContext = new FieldContext(fieldType, field);
                        final Codec<?> codec = provider.codecFor(fieldContext);
                        if (codec == null)
                            throw new CodecMissingException(fieldType);
                        binding = flat(codec, field);
                        body.bindings.add(binding);
                    }
                    deferred.bindings.add(binding);
                }
            }
            return deferred;
        } finally {
            pendings.remove(clazz);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static @NotNull FieldBinding flat(@NotNull Codec codec, @NotNull Field field) {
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

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static @NotNull FieldBinding chain(@NotNull Codec codec, @NotNull Field field) {
        return new FieldBinding() {
            @Override
            public void inject(@NotNull DataInputStream stream, @NotNull Object instance) {
                Object curr = instance;
                int n = stream.readInt();
                for (int i = 0; i < n; i++) {
                    try {
                        final var decoded = codec.decode(stream);
                        field.set(curr, decoded);
                        curr = decoded;
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            public void extract(@NotNull DataOutputStream stream, @NotNull Object instance) {
                try {
                    int start = stream.getPosition();
                    int n = 0;
                    stream.writeInt(n); // reserve 4 bytes
                    Object current = field.get(instance);
                    while (current != null) {
                        codec.encode(stream, current);
                        current = field.get(current);
                        n++;
                    }
                    stream.writeInt(start, n);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }

    private static final class CompositeCodec<T> implements Codec<T> {

        private final Class<?> clazz;
        private final Constructor<?> constructor;
        final List<FieldBinding> bindings;

        public CompositeCodec(Class<?> clazz) {
            this.clazz = clazz;
            try {
                this.constructor = clazz.getDeclaredConstructor();
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
            this.bindings = new ArrayList<>();
        }

        @Override
        public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
            bindings.forEach(codec -> codec.extract(stream, value));
        }

        @SuppressWarnings("unchecked")
        @Override
        public T decode(@NotNull DataInputStream stream) {
            try {
                final T instance = (T) constructor.newInstance();
                bindings.forEach(codecs -> codecs.inject(stream, instance));
                return instance;
            } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
