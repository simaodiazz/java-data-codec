package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

final class UuidCodec implements Codec<UUID> {

    @Override
    public void encode(@NotNull DataOutputStream stream, @NotNull UUID value) {
        final long most = value.getMostSignificantBits();
        stream.writeLong(most);
        final long least = value.getLeastSignificantBits();
        stream.writeLong(least);
    }

    @Override
    public UUID decode(@NotNull DataInputStream stream) {
        return new UUID(
                stream.readLong(),
                stream.readLong()
        );
    }
}
