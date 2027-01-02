package com.github.simaodiazz.jdc.core.provider.factory;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.*;
import com.github.simaodiazz.jdc.core.util.ReflectionUtil;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static com.github.simaodiazz.jdc.core.util.ReflectionUtil.unchecked;

public final class ObjectFactory extends ProviderAwareFactory {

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

    private static final FieldBindingFactory VAR_INT = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeVarInt(field.getInt(o))))
            .injector(unchecked((s, o) -> field.setInt(o, s.readVarInt())))
            .build();

    private static final FieldBindingFactory LONG = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeLong(field.getLong(o))))
            .injector(unchecked((s, o) -> field.setLong(o, s.readLong())))
            .build();

    private static final FieldBindingFactory VAR_LONG = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeVarLong(field.getLong(o))))
            .injector(unchecked((s, o) -> field.setLong(o, s.readVarLong())))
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

    private static final FieldBindingFactory BOOLEAN_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeBooleanArray((boolean[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readBooleanArray())))
            .build();

    private static final FieldBindingFactory BYTE_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeByteArray((byte[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readByteArray())))
            .build();

    private static final FieldBindingFactory CHAR_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeCharArray((char[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readCharArray())))
            .build();

    private static final FieldBindingFactory SHORT_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeShortArray((short[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readShortArray())))
            .build();

    private static final FieldBindingFactory INT_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeIntArray((int[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readIntArray())))
            .build();

    private static final FieldBindingFactory VAR_INT_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeVarIntArray((int[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readVarIntArray())))
            .build();

    private static final FieldBindingFactory LONG_ARRAY =(_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeLongArray((long[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readLongArray())))
            .build();

    private static final FieldBindingFactory VAR_LONG_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeVarLongArray((long[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readVarLongArray())))
            .build();

    private static final FieldBindingFactory FLOAT_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeFloatArray((float[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readFloatArray())))
            .build();

    private static final FieldBindingFactory DOUBLE_ARRAY = (_, field) -> FieldBinding
            .builder()
            .extractor(unchecked((o, s) -> s.writeDoubleArray((double[]) field.get(o))))
            .injector(unchecked((s, o) -> field.set(o, s.readDoubleArray())))
            .build();

    private static final FieldBindingFactory OBJECT = (codec, field) -> {
        @SuppressWarnings("unchecked") final Codec<Object> typed = (Codec<Object>) codec;
        return FieldBinding
                .builder()
                .extractor(unchecked((o, s) -> typed.encode(s, field.get(o))))
                .injector(unchecked((s, o) -> field.set(o, typed.decode(s))))
                .build();
    };

    private record Rule(Predicate<Field> matches, FieldBindingFactory factory) {
    }

    private static Predicate<Field> ofType(Class<?> type) {
        return field -> field.getType() == type;
    }

    private static Predicate<Field> variableLength(Class<?> type) {
        return ofType(type).and(field -> field.isAnnotationPresent(VariableLength.class));
    }

    private static final List<Rule> RULES = List.of(
            // as anotadas primeiro: ganha a primeira regra que aceitar o campo
            new Rule(variableLength(int.class), VAR_INT),
            new Rule(variableLength(long.class), VAR_LONG),
            new Rule(variableLength(int[].class), VAR_INT_ARRAY),
            new Rule(variableLength(long[].class), VAR_LONG_ARRAY),
            new Rule(ofType(boolean.class), BOOLEAN),
            new Rule(ofType(byte.class), BYTE),
            new Rule(ofType(char.class), CHAR),
            new Rule(ofType(short.class), SHORT),
            new Rule(ofType(int.class), INT),
            new Rule(ofType(long.class), LONG),
            new Rule(ofType(float.class), FLOAT),
            new Rule(ofType(double.class), DOUBLE),
            new Rule(ofType(boolean[].class), BOOLEAN_ARRAY),
            new Rule(ofType(byte[].class), BYTE_ARRAY),
            new Rule(ofType(char[].class), CHAR_ARRAY),
            new Rule(ofType(short[].class), SHORT_ARRAY),
            new Rule(ofType(int[].class), INT_ARRAY),
            new Rule(ofType(long[].class), LONG_ARRAY),
            new Rule(ofType(float[].class), FLOAT_ARRAY),
            new Rule(ofType(double[].class), DOUBLE_ARRAY)
    );

    private final ThreadLocal<Map<Type, Codec<?>>> threadLocal = ThreadLocal.withInitial(HashMap::new);

    public ObjectFactory(@NotNull CodecProvider provider) {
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
                // TODO add polimorfism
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
                        binding = flat(fieldType, field);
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

    /** Só pede um codec quando o binding o usa: os primitivos e os seus arrays falam direto com o stream. */
    private @NotNull FieldBinding flat(@NotNull Type fieldType, @NotNull Field field) {
        final FieldBindingFactory factory = factoryFor(field);
        Codec<?> codec = null;
        if (factory == OBJECT) {
            codec = provider.codecFor(new FieldContext(fieldType, field));
            if (codec == null)
                throw new CodecMissingException(fieldType);
        }
        return factory.create(codec, field);
    }

    private static @NotNull FieldBindingFactory factoryFor(@NotNull Field field) {
        for (final Rule rule : RULES)
            if (rule.matches().test(field))
                return rule.factory();
        return OBJECT;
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
