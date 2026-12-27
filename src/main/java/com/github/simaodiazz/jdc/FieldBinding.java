package com.github.simaodiazz.jdc;

import com.github.simaodiazz.jdc.core.DataInputStream;
import com.github.simaodiazz.jdc.core.DataOutputStream;
import org.jetbrains.annotations.NotNull;

public interface FieldBinding {

    void inject(@NotNull DataInputStream stream, Object instance);

    void extract(@NotNull DataOutputStream stream, Object instance);

}
