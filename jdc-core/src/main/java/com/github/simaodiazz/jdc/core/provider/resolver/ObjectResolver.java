package com.github.simaodiazz.jdc.core.provider.resolver;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecMissingException;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.util.ReflectionUtil;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.github.simaodiazz.jdc.core.util.ReflectionUtil.unchecked;

public final class ObjectResolver extends ProviderAwareResolver {

    private static final FieldBindingFactory BOOLEAN = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeBoolean(field.getBoolean(o))))
            .injector(unchecked((s, o) -> field.setBoolean(o, s.readBoolean())))
            .build();

    private static final FieldBindingFactory BYTE = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeByte(field.getByte(o))))
            .injector(unchecked((s, o) -> field.setByte(o, s.readByte())))
            .build();

    private static final FieldBindingFactory CHAR = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeChar(field.getChar(o))))
            .injector(unchecked((s, o) -> field.setChar(o, s.readChar())))
            .build();

    private static final FieldBindingFactory SHORT = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeShort(field.getShort(o))))
            .injector(unchecked((s, o) -> field.setShort(o, s.readShort())))
            .build();

    private static final FieldBindingFactory INT = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeInt(field.getInt(o))))
            .injector(unchecked((s, o) -> field.setInt(o, s.readInt())))
            .build();

    private static final FieldBindingFactory LONG = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeLong(field.getLong(o))))
            .injector(unchecked((s, o) -> field.setLong(o, s.readLong())))
            .build();

    private static final FieldBindingFactory FLOAT = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeFloat(field.getFloat(o))))
            .injector(unchecked((s, o) -> field.setFloat(o, s.readFloat())))
            .build();

    private static final FieldBindingFactory DOUBLE = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeDouble(field.getDouble(o))))
            .injector(unchecked((s, o) -> field.setDouble(o, s.readDouble())))
            .build();

    private static final FieldBindingFactory OBJECT = (codec, field) -> {
        @SuppressWarnings("unchecked") final Codec<Object> typed = (Codec<Object>) codec;
        return FieldBinding
                .builder()
                .extractor(unchecked((o, s) -> typed.encode(s, field.get(o))))
                .injector(unchecked((s, o) -> field.set(o, typed.decode(s))))
                .build();
    };

    private static final Map<Type, FieldBindingFactory> FACTORIES = Map.of(
            boolean.class, BOOLEAN,
            byte.class, BYTE,
            char.class, CHAR,
            short.class, SHORT,
            int.class, INT,
            long.class, LONG,
            float.class, FLOAT,
            double.class, DOUBLE,
            Object.class, OBJECT
    );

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
        final BindingCodec<T> body = new BindingCodec<>(clazz);
        final BindingCodec<T> deferred = new BindingCodec<>(clazz);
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

    private static @NotNull FieldBinding flat(@NotNull Codec<?> codec, @NotNull Field field) {
        final Type type = field.getType();
        return FACTORIES.getOrDefault(type, OBJECT).create(codec, field);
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

            public void extract(@NotNull Object instance, @NotNull DataOutputStream stream) {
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

    private static final class BindingCodec<T> implements Codec<T> {

        private final Supplier<T> supplier;
        final List<FieldBinding> bindings;

        public BindingCodec(@NotNull Class<T> clazz) {
            this.supplier = ReflectionUtil.supplierFor(clazz);
            this.bindings = new ArrayList<>();
        }

        @Override
        public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
            for (final FieldBinding binding : bindings)
                binding.extract(value, stream);
        }

        @Override
        public T decode(@NotNull DataInputStream stream) {
            final T instance = supplier.get();
            for (final FieldBinding binding : bindings)
                binding.inject(stream, instance);
            return instance;
        }
    }
}
