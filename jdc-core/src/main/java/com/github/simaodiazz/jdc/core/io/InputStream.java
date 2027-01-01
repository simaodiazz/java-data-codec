package com.github.simaodiazz.jdc.core.io;

public interface    InputStream {

    byte readByte();

    byte [] readBytes(int n);

    byte [] readBytes(int offset, int n);

    byte [] readAllBytes();

    int available();

}
