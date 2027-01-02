package com.github.simaodiazz.jdc.core.provider.factory;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.*;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Array;

public final class ArrayFactory extends ProviderAwareFactory {

    @FunctionalInterface
    private interface CodecFactory<T> {
        @NotNull Codec<T> create(Codec<T> codec, @NotNull Class<?> component);
    }

    private static final Codec<byte[]> BYTE_ARRAY = Codec.of(DataOutputStream::writeByteArray, DataInputStream::readByteArray);
    private static final Codec<boolean[]> BOOLEAN_ARRAY = Codec.of(DataOutputStream::writeBooleanArray, DataInputStream::readBooleanArray);
    private static final Codec<char[]> CHAR_ARRAY = Codec.of(DataOutputStream::writeCharArray, DataInputStream::readCharArray);
    private static final Codec<short[]> SHORT_ARRAY = Codec.of(DataOutputStream::writeShortArray, DataInputStream::readShortArray);
    private static final Codec<int[]> INT_ARRAY = Codec.of(DataOutputStream::writeIntArray, DataInputStream::readIntArray);
    private static final Codec<long[]> LONG_ARRAY = Codec.of(DataOutputStream::writeLongArray, DataInputStream::readLongArray);
    private static final Codec<float[]> FLOAT_ARRAY = Codec.of(DataOutputStream::writeFloatArray, DataInputStream::readFloatArray);
    private static final Codec<double[]> DOUBLE_ARRAY = Codec.of(DataOutputStream::writeDoubleArray, DataInputStream::readDoubleArray);

    public ArrayFactory(CodecProvider provider) {
        super(provider);
    }

    @Override
    public boolean supports(@NotNull TypeContext context) {
        return context.type() instanceof Class<?> clazz && clazz.isArray();
    }

    @Override
    public void register(@NotNull CodecRegistry registry) {
        registry.registerIfAbsent(byte[].class, BYTE_ARRAY);
        registry.registerIfAbsent(boolean[].class, BOOLEAN_ARRAY);
        registry.registerIfAbsent(char[].class, CHAR_ARRAY);
        registry.registerIfAbsent(short[].class, SHORT_ARRAY);
        registry.registerIfAbsent(int[].class, INT_ARRAY);
        registry.registerIfAbsent(long[].class, LONG_ARRAY);
        registry.registerIfAbsent(float[].class, FLOAT_ARRAY);
        registry.registerIfAbsent(double[].class, DOUBLE_ARRAY);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> @NotNull Codec<T> resolve(@NotNull TypeContext context) {
        final Class<T> clazz = (Class<T>) context.type();
        final Class<?> component = clazz.getComponentType();
        final TypeContext type = TypeContext.onlyType(component);
        final Codec<?> codec = provider.codecFor(type);
        if (codec == null)
            throw new CodecMissingException(clazz);
        return (Codec<T>) create(codec, component);
    }

    @SuppressWarnings("unchecked")
    private static <T> @NotNull Codec<T> create(@NotNull Codec<T> codec, @NotNull Class<?> component) {
        return new Codec<>() {
            @Override
            public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
                final Object[] array = (Object[]) value;
                final int n = array.length;
                stream.writeVarInt(n);
                for (Object o : array) {
                    final T element = (T) o;
                    codec.encode(stream, element);
                }
            }

            @Override
            public T decode(@NotNull DataInputStream stream) {
                int n = stream.readVarInt();
                final T[] arr = (T[]) Array.newInstance(component, n);
                for (int i = 0; i < n; i++) {
                    T element = codec.decode(stream);
                    arr[i] = element;
                }
                return (T) arr;
            }
        };
    }
}
