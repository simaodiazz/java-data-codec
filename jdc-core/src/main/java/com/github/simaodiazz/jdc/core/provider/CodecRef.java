package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public final class CodecRef<T> implements Codec<T> {

    private volatile Codec<T> codec;

    public CodecRef(@NotNull Codec<T> codec) {
        this.codec = codec;
    }

    public static <T> @NotNull CodecRef<T> from(@NotNull Codec<T> codec) {
        return new CodecRef<>(codec);
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
        codec.encode(stream, value);
    }

    @Override
    public T decode(@NotNull DataInputStream stream) {
        return codec.decode(stream);
    }

    public void set(@NotNull Codec<T> codec) {
        Codec<T> target = codec;
        while (target instanceof CodecRef<T> ref)
            target = ref.codec;
        this.codec = target;
    }
}
