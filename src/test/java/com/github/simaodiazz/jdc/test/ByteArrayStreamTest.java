package com.github.simaodiazz.jdc.test;

import com.github.simaodiazz.jdc.core.ByteArrayInputStream;
import com.github.simaodiazz.jdc.core.ByteArrayOutputStream;
import com.github.simaodiazz.jdc.core.ByteArrayStream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ByteArrayStreamTest {

    private static final byte VALUE = 10;
    private static final byte[] VALUES = { 10, 20, 30, 40 };
    private static final byte[] VALUES_WITH_2_OFFSET = { 30, 40 };

    @Test
    void writeByteAndReadIt() {
        final ByteArrayOutputStream output = ByteArrayStream.newOutputStream(1);
        output.writeByte(VALUE);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayStream.newInputStream(arr);
        byte readed = input.readByte();
        Assertions.assertEquals(VALUE, readed);
    }

    @Test
    void writeBytesAndReadThem() {
        final ByteArrayOutputStream output = ByteArrayStream.newOutputStream(4);
        output.writeBytes(VALUES);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayStream.newInputStream(arr);
        byte [] readed = input.readAllBytes();
        Assertions.assertArrayEquals(VALUES, readed);
    }

    @Test
    void writeBytesWithOffsetAndReadThem() {
        final ByteArrayOutputStream output = ByteArrayStream.newOutputStream(4);
        output.writeBytes(VALUES, 2, VALUES.length);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayStream.newInputStream(arr);
        byte [] readed = input.readAllBytes();
        Assertions.assertArrayEquals(VALUES_WITH_2_OFFSET, readed);
    }

    @Test
    void writeBytesAndSequentialReadThem() {
        final ByteArrayOutputStream output = ByteArrayStream.newOutputStream(4);
        output.writeBytes(VALUES);
        final byte [] arr = output.toByteArray();
        final ByteArrayInputStream input = ByteArrayStream.newInputStream(arr);
        for (final byte value : VALUES)
            Assertions.assertEquals(value, input.readByte());
        Assertions.assertThrows(IndexOutOfBoundsException.class, input::readByte);
    }

    @Test
    void exceedMaximumCapacityOutputBuffer() {
        Assertions.assertThrowsExactly(IllegalStateException.class,
                () -> ByteArrayStream.newOutputStream(ByteArrayOutputStream.DEFAULT_MAX_ARRAY_SIZE + 1));
    }
}
