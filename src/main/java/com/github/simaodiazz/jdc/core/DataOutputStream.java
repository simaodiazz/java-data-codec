package com.github.simaodiazz.jdc.core;

public abstract class DataOutputStream extends DelegateOutputStream {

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

}
