package com.github.simaodiazz.jdc.core.io;

public abstract class DataInputStream extends DelegateInputStream {

    public static DataInputStream of(InputStream stream) {
        return new DataInputStreamImpl(stream);
    }

    public DataInputStream(InputStream stream) {
        super(stream);
    }

    public abstract boolean readBoolean();
    public abstract char readChar();
    public abstract short readShort();
    public abstract int readInt();
    public abstract long readLong();
    public abstract float readFloat();
    public abstract double readDouble();

    public abstract byte[] readByteArray();
    public abstract boolean[] readBooleanArray();
    public abstract char[] readCharArray();
    public abstract short[] readShortArray();
    public abstract int[] readIntArray();
    public abstract long[] readLongArray();
    public abstract float[] readFloatArray();
    public abstract double[] readDoubleArray();

}
