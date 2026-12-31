package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.DataOutputStream;
import com.github.simaodiazz.jdc.core.DelegateOutputStream;
import org.jetbrains.annotations.NotNull;

public abstract class CodecOutputStream extends DelegateOutputStream {

    public CodecOutputStream(@NotNull DataOutputStream stream) {
        super(stream);
    }
}
