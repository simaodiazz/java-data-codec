package com.github.simaodiazz.jdc.test;

import com.github.simaodiazz.jdc.core.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class DataStreamTest {

    @Test
    void writeIntAndReadIt() {
        ByteArrayOutputStream byteArrayOutput = ByteArrayStream.newOutputStream(4);
        DataOutputStream dataOutputStream = new DataOutputStreamImpl(byteArrayOutput);
        dataOutputStream.writeInt(50);
        final byte [] arr = byteArrayOutput.toByteArray();
        ByteArrayInputStream byteArrayInput = ByteArrayStream.newInputStream(arr);
        DataInputStream dataInputStream = new DataInputStreamImpl(byteArrayInput);
        final int readed = dataInputStream.readInt();
        Assertions.assertEquals(50, readed);
    }

    @Test
    void writeDoubleAndReadIt() {
        ByteArrayOutputStream byteArrayOutput = ByteArrayStream.newOutputStream(4);
        DataOutputStream dataOutputStream = new DataOutputStreamImpl(byteArrayOutput);
        dataOutputStream.writeDouble(50.5);
        final byte [] arr = byteArrayOutput.toByteArray();
        ByteArrayInputStream byteArrayInput = ByteArrayStream.newInputStream(arr);
        DataInputStream dataInputStream = new DataInputStreamImpl(byteArrayInput);
        final double readed = dataInputStream.readDouble();
        Assertions.assertEquals(50.5, readed);
    }
}
