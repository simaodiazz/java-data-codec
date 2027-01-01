package com.github.simaodiazz.jdc.core;

import com.github.simaodiazz.jdc.core.io.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class DataStreamTest {

    @Test
    void writeIntAndReadIt() {
        ByteArrayOutputStream byteArrayOutput = ByteArrayOutputStream.aligned(4);
        DataOutputStream dataOutputStream = DataOutputStream.of(byteArrayOutput);
        dataOutputStream.writeInt(50);
        final byte [] arr = byteArrayOutput.toByteArray();
        ByteArrayInputStream byteArrayInput = ByteArrayInputStream.aligned(arr);
        DataInputStream dataInputStream = DataInputStream.of(byteArrayInput);
        final int readed = dataInputStream.readInt();
        Assertions.assertEquals(50, readed);
    }

    @Test
    void writeDoubleAndReadIt() {
        ByteArrayOutputStream byteArrayOutput = ByteArrayOutputStream.aligned(4);
        DataOutputStream dataOutputStream = DataOutputStream.of(byteArrayOutput);
        dataOutputStream.writeDouble(50.5);
        final byte [] arr = byteArrayOutput.toByteArray();
        ByteArrayInputStream byteArrayInput = ByteArrayInputStream.aligned(arr);
        DataInputStream dataInputStream = DataInputStream.of(byteArrayInput);
        final double readed = dataInputStream.readDouble();
        Assertions.assertEquals(50.5, readed);
    }
}
