package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import org.jetbrains.annotations.NotNull;

public final class MapCodec<K, V> implements Codec<TupleType<K, V>> {
    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull TupleType<K, V> value) {

    }

    @Override
    public TupleType<K, V> decode(@NotNull DataInputStream stream) {
        return null;
    }
}
