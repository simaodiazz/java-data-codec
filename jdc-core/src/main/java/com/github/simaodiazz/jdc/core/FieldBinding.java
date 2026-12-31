package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public interface FieldBinding {

    void inject(@NotNull DataInputStream stream, @NotNull Object instance);

    void extract(@NotNull DataOutputStream stream, @NotNull Object instance);

}
