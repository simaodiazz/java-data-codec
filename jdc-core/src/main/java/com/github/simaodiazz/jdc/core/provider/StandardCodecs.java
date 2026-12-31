package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Map;

final class StandardCodecs {

    private static final Codec<Boolean> BOOLEAN = Codec.of(DataOutputStream::writeBoolean, DataInputStream::readBoolean);
    private static final Codec<Byte> BYTE = Codec.of(DataOutputStream::writeByte, DataInputStream::readByte);
    private static final Codec<Short> SHORT = Codec.of(DataOutputStream::writeShort, DataInputStream::readShort);
    private static final Codec<Character> CHAR = Codec.of(DataOutputStream::writeChar, DataInputStream::readChar);
    private static final Codec<Integer> INT = Codec.of(DataOutputStream::writeInt, DataInputStream::readInt);
    private static final Codec<Long> LONG = Codec.of(DataOutputStream::writeLong, DataInputStream::readLong);
    private static final Codec<Float> FLOAT = Codec.of(DataOutputStream::writeFloat, DataInputStream::readFloat);
    private static final Codec<Double> DOUBLE = Codec.of(DataOutputStream::writeDouble, DataInputStream::readDouble);
    private static final Codec<String> STRING = Codec.of(StandardCodecs::writeString, StandardCodecs::readString);
    private static final Codec<byte[]> BYTE_ARRAY = Codec.of(DataOutputStream::writeByteArray, DataInputStream::readByteArray);
    private static final Codec<boolean[]> BOOLEAN_ARRAY = Codec.of(DataOutputStream::writeBooleanArray, DataInputStream::readBooleanArray);
    private static final Codec<char[]> CHAR_ARRAY = Codec.of(DataOutputStream::writeCharArray, DataInputStream::readCharArray);
    private static final Codec<short[]> SHORT_ARRAY = Codec.of(DataOutputStream::writeShortArray, DataInputStream::readShortArray);
    private static final Codec<int[]> INT_ARRAY = Codec.of(DataOutputStream::writeIntArray, DataInputStream::readIntArray);
    private static final Codec<long[]> LONG_ARRAY = Codec.of(DataOutputStream::writeLongArray, DataInputStream::readLongArray);
    private static final Codec<float[]> FLOAT_ARRAY = Codec.of(DataOutputStream::writeFloatArray, DataInputStream::readFloatArray);
    private static final Codec<double[]> DOUBLE_ARRAY = Codec.of(DataOutputStream::writeDoubleArray, DataInputStream::readDoubleArray);

    private static final int NULL_STRING_VALUE = Integer.MIN_VALUE;

    public static final Map<Class<?>, Codec<?>> STANDARD = Map.ofEntries(
            Map.entry(boolean.class, BOOLEAN), Map.entry(Boolean.class, BOOLEAN),
            Map.entry(byte.class, BYTE), Map.entry(Byte.class, BYTE),
            Map.entry(short.class, SHORT), Map.entry(Short.class, SHORT),
            Map.entry(char.class, CHAR), Map.entry(Character.class, CHAR),
            Map.entry(int.class, INT), Map.entry(Integer.class, INT),
            Map.entry(long.class, LONG), Map.entry(Long.class, LONG),
            Map.entry(float.class, FLOAT), Map.entry(Float.class, FLOAT),
            Map.entry(double.class, DOUBLE), Map.entry(Double.class, DOUBLE),
            Map.entry(String.class, STRING),
            Map.entry(byte[].class, BYTE_ARRAY),
            Map.entry(boolean[].class, BOOLEAN_ARRAY),
            Map.entry(char[].class, CHAR_ARRAY),
            Map.entry(short[].class, SHORT_ARRAY),
            Map.entry(int[].class, INT_ARRAY),
            Map.entry(long[].class, LONG_ARRAY),
            Map.entry(float[].class, FLOAT_ARRAY),
            Map.entry(double[].class, DOUBLE_ARRAY)
    );

    private StandardCodecs() { }

    private static void writeString(@NotNull DataOutputStream stream, String value) {
        if (value == null) {
            stream.writeInt(NULL_STRING_VALUE);
            return;
        }
        final byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        stream.writeInt(bytes.length);
        stream.writeBytes(bytes);
    }

    private static @Nullable String readString(@NotNull DataInputStream stream) {
        final int length = stream.readInt();
        if (length == NULL_STRING_VALUE)
            return null;
        final byte [] bytes = stream.readBytes(length);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
