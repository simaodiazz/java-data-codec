package com.github.simaodiazz.jdc.core.provider;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;

public interface CodecProvider {

    <T> @Nullable CodecRef<T> codecFor(@NotNull TypeContext type);

}
