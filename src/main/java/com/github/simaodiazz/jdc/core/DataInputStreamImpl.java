package com.github.simaodiazz.jdc.core;

import java.beans.PropertyEditorManager;

public final class DataInputStreamImpl extends DataInputStream {

    public DataInputStreamImpl(InputStream stream) {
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
        final byte [] bytes = readBytes(Short.BYTES);
        return (short) VarHandles.SHORT.get(bytes, 0);
    }

    @Override
    public int readInt() {
        final byte [] bytes = readBytes(Integer.BYTES);
        return (int) VarHandles.INT.get(bytes, 0);
    }

    @Override
    public long readLong() {
        final byte [] bytes = readBytes(Long.BYTES);
        return (long) VarHandles.LONG.get(bytes, 0);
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
    public byte[] readByteArray() {
        return readBytes(readLength());
    }

    @Override
    public boolean[] readBooleanArray() {
        final boolean[] values = new boolean[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readBoolean();
        return values;
    }

    @Override
    public char[] readCharArray() {
        final char[] values = new char[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readChar();
        return values;
    }

    @Override
    public short[] readShortArray() {
        final short[] values = new short[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readShort();
        return values;
    }

    @Override
    public int[] readIntArray() {
        final int[] values = new int[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readInt();
        return values;
    }

    @Override
    public long[] readLongArray() {
        final long[] values = new long[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readLong();
        return values;
    }

    @Override
    public float[] readFloatArray() {
        final float[] values = new float[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readFloat();
        return values;
    }

    @Override
    public double[] readDoubleArray() {
        final double[] values = new double[readLength()];
        for (int i = 0; i < values.length; i++)
            values[i] = readDouble();
        return values;
    }

    private int readLength() {
        final int length = readInt();
        if (length < 0)
            throw new IllegalStateException("negative array length: " + length);
        return length;
    }
}
