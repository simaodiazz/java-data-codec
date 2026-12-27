package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class CodecRegistryImpl implements CodecRegistry {

    static final Codec<Boolean> BOOLEAN_CODEC = Codec.of(DataOutputStream::writeBoolean, DataInputStream::readBoolean);
    static final Codec<Byte> BYTE_CODEC = Codec.of(DataOutputStream::writeByte, DataInputStream::readByte);
    static final Codec<Character> CHAR_CODEC = Codec.of(DataOutputStream::writeChar, DataInputStream::readChar);
    static final Codec<Short> SHORT_CODEC = Codec.of(DataOutputStream::writeShort, DataInputStream::readShort);
    static final Codec<Integer> INTEGER_CODEC = Codec.of(DataOutputStream::writeInt, DataInputStream::readInt);
    static final Codec<Long> LONG_CODEC = Codec.of(DataOutputStream::writeLong, DataInputStream::readLong);
    static final Codec<Float> FLOAT_CODEC = Codec.of(DataOutputStream::writeFloat, DataInputStream::readFloat);
    static final Codec<Double> DOUBLE_CODEC = Codec.of(DataOutputStream::writeDouble, DataInputStream::readDouble);

    private final Map<Class<?>, Codec<?>> map;

    public CodecRegistryImpl(Map<Class<?>, Codec<?>> map) {
        this.map = map;
    }

    /**
     * @throws ClassCastException cast object with Codec<T>
     */
    @Override
    @SuppressWarnings("unchecked")
    public @Nullable <T> Codec<T> codecFor(@NotNull Class<T> type) {
        return (Codec<T>) map.get(type);
    }

    @Override
    public <T> void register(@NotNull Class<T> type, @NotNull Codec<T> codec) {
        map.put(type, codec);
    }

    @Override
    public <T> void unregister(@NotNull Class<T> type) {
        map.remove(type);
    }
    

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final Map<Class<?>, Codec<?>> map = new HashMap<>();

        private Builder() { }

        public <T> Builder addCodec(@NotNull Class<T> type, @NotNull Codec<T> codec) {
            map.put(type, codec);
            return this;
        }

        public @NotNull Builder standards() {
            map.putAll(StandardCodecs.STANDARD);
            return this;
        }

        public @NotNull CodecRegistryImpl build() {
            return new CodecRegistryImpl(map);
        }
    }
}
