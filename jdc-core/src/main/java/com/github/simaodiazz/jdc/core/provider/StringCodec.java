package com.github.simaodiazz.jdc.core.provider;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.Charset;

public final class StringCodec implements Codec<String> {

    private final Charset charset;

    public StringCodec(Charset charset) {
        this.charset = charset;
    }

    @Override
    public void encode(@NotNull DataOutputStream stream, @Nullable String value) {
        if (value == null) {
            stream.writeLength(-1);
            return;
        }
        final byte [] bytes = value.getBytes(charset);
        stream.writeByteArray(bytes);
    }

    @Override
    public @Nullable String decode(@NotNull DataInputStream stream) {
        final byte [] bytes = stream.readByteArray();
        return bytes != null ? new String(bytes, charset) : null;
    }
}
