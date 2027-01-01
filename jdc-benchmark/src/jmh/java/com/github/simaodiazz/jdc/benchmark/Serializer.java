package com.github.simaodiazz.jdc.benchmark;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.github.simaodiazz.jdc.collection.CollectionResolver;
import com.github.simaodiazz.jdc.collection.MapGenerator;
import com.github.simaodiazz.jdc.collection.MapResolver;
import com.github.simaodiazz.jdc.core.ObjectMapper;
import com.github.simaodiazz.jdc.core.ObjectMapperFactory;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

/** The libraries under comparison, behind one shape so every benchmark runs all of them. */
interface Serializer {

    byte[] encode(Object value) throws Exception;

    <T> T decode(byte[] bytes, Class<T> type) throws Exception;

    static Serializer of(String library) {
        return switch (library) {
            case "jdc" -> jdc();
            case "kryo" -> kryo();
            case "jackson" -> jackson();
            case "gson" -> gson();
            case "java" -> java();
            default -> throw new IllegalArgumentException(library);
        };
    }

    private static Serializer jdc() {
        final MapGenerator linked = new MapGenerator() {
            @Override
            public <K, V> IntFunction<Map<K, V>> generateFor(Class<K> key, Class<V> value) {
                return LinkedHashMap::newLinkedHashMap;
            }
        };
        final ObjectMapper mapper = ObjectMapperFactory.builder()
                .resolvers(resolvers -> resolvers
                        .add(provider -> CollectionResolver.builder().standards().build(provider))
                        .add(provider -> new MapResolver(provider, Map.<Type, MapGenerator>of(Map.class, linked))))
                .build();
        return new Serializer() {
            @Override
            public byte[] encode(Object value) {
                return mapper.encode(value);
            }

            @Override
            public <T> T decode(byte[] bytes, Class<T> type) {
                return mapper.decode(type, bytes);
            }
        };
    }

    private static Serializer kryo() {
        final Kryo kryo = new Kryo();
        kryo.setRegistrationRequired(false);
        return new Serializer() {
            @Override
            public byte[] encode(Object value) {
                final Output output = new Output(256, -1);
                kryo.writeObject(output, value);
                return output.toBytes();
            }

            @Override
            public <T> T decode(byte[] bytes, Class<T> type) {
                return kryo.readObject(new Input(bytes), type);
            }
        };
    }

    private static Serializer jackson() {
        final JsonMapper mapper = new JsonMapper();
        return new Serializer() {
            @Override
            public byte[] encode(Object value) throws IOException {
                return mapper.writeValueAsBytes(value);
            }

            @Override
            public <T> T decode(byte[] bytes, Class<T> type) throws IOException {
                return mapper.readValue(bytes, type);
            }
        };
    }

    private static Serializer gson() {
        final Gson gson = new Gson();
        return new Serializer() {
            @Override
            public byte[] encode(Object value) {
                return gson.toJson(value).getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public <T> T decode(byte[] bytes, Class<T> type) {
                final JsonReader reader = new JsonReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)));
                reader.setNestingLimit(10_000); // the default of 255 rejects long chains
                return gson.fromJson(reader, type);
            }
        };
    }

    private static Serializer java() {
        return new Serializer() {
            @Override
            public byte[] encode(Object value) throws IOException {
                final ByteArrayOutputStream bytes = new ByteArrayOutputStream(256);
                try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
                    output.writeObject(value);
                }
                return bytes.toByteArray();
            }

            @Override
            public <T> T decode(byte[] bytes, Class<T> type) throws Exception {
                try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
                    return type.cast(input.readObject());
                }
            }
        };
    }

    /** Fails the run if a library does not give back what it was given. */
    static byte[] verified(Serializer serializer, Object value) throws Exception {
        final byte[] bytes = serializer.encode(value);
        final Gson gson = new Gson();
        if (!gson.toJson(value).equals(gson.toJson(serializer.decode(bytes, value.getClass()))))
            throw new IllegalStateException("round trip changed the value");
        System.out.println("SIZE " + bytes.length);
        return bytes;
    }
}
