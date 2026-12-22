package com.github.simaodiazz.jdc.test;

import com.github.simaodiazz.jdc.core.ByteArrayStream;
import com.github.simaodiazz.jdc.core.OutputStream;
import org.junit.jupiter.api.Test;

public class DataStreamTest {

    @Test
    void writesIntInBigEndian() {
        OutputStream stream = ByteArrayStream.newOutputStream(4);
    }
}
