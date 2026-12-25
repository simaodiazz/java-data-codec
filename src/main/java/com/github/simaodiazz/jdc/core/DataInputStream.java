package com.github.simaodiazz.jdc.core;

public abstract class DataInputStream extends DelegateInputStream {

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

}
