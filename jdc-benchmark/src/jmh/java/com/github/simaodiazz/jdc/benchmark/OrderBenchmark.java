package com.github.simaodiazz.jdc.benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class OrderBenchmark {

    @Param({"jdc", "kryo", "jackson", "gson", "java"})
    public String library;

    private Serializer serializer;
    private Order value;
    private byte[] bytes;

    @Setup
    public void setup() throws Exception {
        serializer = Serializer.of(library);
        value = Order.sample();
        bytes = Serializer.verified(serializer, value);
    }

    @Benchmark
    public byte[] encode() throws Exception {
        return serializer.encode(value);
    }

    @Benchmark
    public Order decode() throws Exception {
        return serializer.decode(bytes, Order.class);
    }
}
