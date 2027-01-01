package com.github.simaodiazz.jdc.core.io;

import org.jetbrains.annotations.NotNull;

public abstract class DataOutputStream implements OutputStream {

    public static DataOutputStream of(ByteArrayOutputStream stream) {
        return new DataOutputStreamImpl(stream);
    }

    protected final ByteArrayOutputStream stream;

    public DataOutputStream(ByteArrayOutputStream stream) {
        this.stream = stream;
    }

    public abstract void writeBoolean(boolean val);
    public abstract void writeChar(char val);
    public abstract void writeShort(short val);
    public abstract void writeInt(int val);
    public abstract void writeLong(long val);
    public abstract void writeFloat(float val);
    public abstract void writeDouble(double val);

    public abstract void writeBoolean(int at, boolean val);
    public abstract void writeChar(int at, char val);
    public abstract void writeShort(int at, short val);
    public abstract void writeInt(int at, int val);
    public abstract void writeLong(int at, long val);
    public abstract void writeFloat(int at, float val);
    public abstract void writeDouble(int at, double val);

    public abstract void writeByteArray(byte[] values);
    public abstract void writeBooleanArray(boolean[] values);
    public abstract void writeCharArray(char[] values);
    public abstract void writeShortArray(short[] values);
    public abstract void writeIntArray(int[] values);
    public abstract void writeLongArray(long[] values);
    public abstract void writeFloatArray(float[] values);
    public abstract void writeDoubleArray(double[] values);

    @Override
    public void writeByte(byte b) {
        stream.writeByte(b);
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes) {
        stream.writeBytes(bytes);
    }

    @Override
    public void writeBytes(int at, byte @NotNull [] bytes) {
        stream.writeBytes(at, bytes);
    }

    @Override
    public void writeBytes(byte @NotNull [] bytes, int offset, int n) {
        stream.writeBytes(bytes, offset, n);
    }

    @Override
    public int getPosition() {
        return stream.getPosition();
    }
}
