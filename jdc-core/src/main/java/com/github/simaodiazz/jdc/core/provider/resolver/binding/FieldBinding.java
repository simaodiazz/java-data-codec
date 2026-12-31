package com.github.simaodiazz.jdc.core.provider.resolver.binding;

import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public interface FieldBinding {

    void inject(@NotNull DataInputStream stream, @NotNull Object instance);

    void extract(@NotNull DataOutputStream stream, @NotNull Object instance);

}
