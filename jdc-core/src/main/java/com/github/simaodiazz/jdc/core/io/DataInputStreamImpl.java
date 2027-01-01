package com.github.simaodiazz.jdc.core.io;

import java.nio.charset.StandardCharsets;

final class DataInputStreamImpl extends DataInputStream {

    public DataInputStreamImpl(ByteArrayInputStream stream) {
        super(stream);
    }

    @Override
    public boolean readBoolean() {
        return stream.readByte() != 0;
    }

    @Override
    public char readChar() {
        return (char) readShort();
    }

    @Override
    public short readShort() {
        final short value = (short) VarHandles.SHORT.get(stream.arr, stream.pos);
        stream.pos += Short.BYTES;
        return value;
    }

    @Override
    public int readInt() {
        final int value = (int) VarHandles.INT.get(stream.arr, stream.pos);
        stream.pos += Integer.BYTES;
        return value;
    }

    @Override
    public long readLong() {
        final long value = (long) VarHandles.LONG.get(stream.arr, stream.pos);
        stream.pos += Long.BYTES;
        return value;
    }

    @Override
    public float readFloat() {
        final int val = readInt();
        return Float.intBitsToFloat(val);
    }

    @Override
    public double readDouble() {
        final long val = readLong();
        return Double.longBitsToDouble(val);
    }

    @Override
    public String readString() {
        final int n = readInt();
        if (n < 0)
            return null;
        final String value = new String(stream.arr, stream.pos, n, StandardCharsets.UTF_8);
        stream.pos += n;
        return value;
    }

    @Override
    public byte[] readByteArray() {
        final int n = readInt();
        return n < 0 ? null : readBytes(n);
    }

    @Override
    public boolean[] readBooleanArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final boolean[] values = new boolean[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readBoolean();
        return values;
    }

    @Override
    public char[] readCharArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final char[] values = new char[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readChar();
        return values;
    }

    @Override
    public short[] readShortArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final short[] values = new short[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readShort();
        return values;
    }

    @Override
    public int[] readIntArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final int[] values = new int[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readInt();
        return values;
    }

    @Override
    public long[] readLongArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final long[] values = new long[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readLong();
        return values;
    }

    @Override
    public float[] readFloatArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final float[] values = new float[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readFloat();
        return values;
    }

    @Override
    public double[] readDoubleArray() {
        final int n = readInt();
        if (n < 0)
            return null;
        final double[] values = new double[n];
        for (int i = 0; i < values.length; i++)
            values[i] = readDouble();
        return values;
    }
}
