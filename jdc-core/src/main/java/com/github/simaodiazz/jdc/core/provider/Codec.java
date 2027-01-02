package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Function;

public interface Codec<T> {

    void encode(@NotNull DataOutputStream stream, @Nullable T value);

    T decode(@NotNull DataInputStream stream);

    static <T> Codec<T> of(
            @NotNull BiConsumer<DataOutputStream, T> encoder,
            @NotNull Function<DataInputStream, T> decoder
    ) {
        return new Codec<>() {
            @Override
            public void encode(@NotNull DataOutputStream stream, @Nullable T input) {
                encoder.accept(stream, input);
            }

            @Override
            public T decode(@NotNull DataInputStream stream) {
                return decoder.apply(stream);
            }
        };
    }
}
