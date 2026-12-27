package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class StandardCodecs {

    private static final Codec<Boolean> BOOLEAN = Codec.of(DataOutputStream::writeBoolean, DataInputStream::readBoolean);
    private static final Codec<Byte> BYTE = Codec.of(DataOutputStream::writeByte, DataInputStream::readByte);
    private static final Codec<Short> SHORT = Codec.of(DataOutputStream::writeShort, DataInputStream::readShort);
    private static final Codec<Character> CHAR = Codec.of(DataOutputStream::writeChar, DataInputStream::readChar);
    private static final Codec<Integer> INT = Codec.of(DataOutputStream::writeInt, DataInputStream::readInt);
    private static final Codec<Long> LONG = Codec.of(DataOutputStream::writeLong, DataInputStream::readLong);
    private static final Codec<Float> FLOAT = Codec.of(DataOutputStream::writeFloat, DataInputStream::readFloat);
    private static final Codec<Double> DOUBLE = Codec.of(DataOutputStream::writeDouble, DataInputStream::readDouble);
    private static final Codec<String> STRING = Codec.of(StandardCodecs::writeString, StandardCodecs::readString);

    public static final Map<Class<?>, Codec<?>> STANDARD = Map.ofEntries(
            Map.entry(boolean.class, BOOLEAN), Map.entry(Boolean.class, BOOLEAN),
            Map.entry(byte.class, BYTE), Map.entry(Byte.class, BYTE),
            Map.entry(short.class, SHORT), Map.entry(Short.class, SHORT),
            Map.entry(char.class, CHAR), Map.entry(Character.class, CHAR),
            Map.entry(int.class, INT), Map.entry(Integer.class, INT),
            Map.entry(long.class, LONG), Map.entry(Long.class, LONG),
            Map.entry(float.class, FLOAT), Map.entry(Float.class, FLOAT),
            Map.entry(double.class, DOUBLE), Map.entry(Double.class, DOUBLE),
            Map.entry(String.class, STRING)
    );

    private StandardCodecs() { }

    private static void writeString(@NotNull DataOutputStream stream, @NotNull String value) {
        final byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        stream.writeInt(bytes.length);
        stream.writeBytes(bytes);
    }

    private static @NotNull String readString(@NotNull DataInputStream stream) {
        final int length = stream.readInt();
        if (length < 0)
            throw new IllegalStateException("negative string length: " + length);
        final byte [] bytes = stream.readBytes(length);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
