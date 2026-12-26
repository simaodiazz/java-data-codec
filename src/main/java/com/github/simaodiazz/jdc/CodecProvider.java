package com.github.simaodiazz.jdc;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CodecProvider {

    <T> @Nullable Codec<T> codecFor(@NotNull Class<T> type);

}
