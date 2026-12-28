package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class DeferredCodec<T> implements Codec<T> {

    private Codec<T> codec;

    public DeferredCodec(@Nullable Codec<T> codec) {
        this.codec = codec;
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull T value) {
        codec.encode(stream, value);
    }

    @Override
    public T decode(@NotNull DataInputStream stream) {
        return codec.decode(stream);
    }

    public Codec<T> getCodec() {
        return codec;
    }

    public Codec<T> setCodecIfNull(@NotNull Supplier<Codec<T>> supplier) {
        if (codec == null)
            this.codec = supplier.get();
        return this.codec;
    }
}
