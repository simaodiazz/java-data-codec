package com.github.simaodiazz.jdc.core.io;

public abstract class DataOutputStream extends DelegateOutputStream {

    public static DataOutputStream of(OutputStream stream) {
        return new DataOutputStreamImpl(stream);
    }

    public DataOutputStream(OutputStream stream) {
        super(stream);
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

}
