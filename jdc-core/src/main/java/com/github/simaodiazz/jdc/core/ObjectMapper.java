package com.github.simaodiazz.jdc.core;

import org.jetbrains.annotations.NotNull;

public interface ObjectMapper {

    <T> byte @NotNull [] encode(@NotNull T instance);

    <T> @NotNull T decode(@NotNull Class<T> clazz, byte @NotNull [] encoded);

}
