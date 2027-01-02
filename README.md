# java-data-codec

Lightweight reflection-based binary serialization library for Java objects.

## Modules

| Module | Contents |
|---|---|
| `jdc-core` | `ObjectMapper`, codecs, codec factories and byte streams |
| `jdc-collection` | Support for collection and map fields |
| `jdc-benchmark` | JMH benchmarks against other libraries |

## Performance

![Benchmarks of jdc before and now against Kryo, Jackson, Gson and Java serialization for a small object, a nested object and a linked chain](docs/benchmark.svg)

Measured on an AMD Ryzen 7 5700X with JDK 25 (median of 3 runs, each with 1 fork and 5 iterations of 1 s), over three shapes: a small flat object, a nested object with lists and a map, and a linked chain of 900 nodes. Kryo is faster on the small and nested objects, and jdc is faster on the chain, both ways. jdc writes fewer bytes than Kryo for the nested object and the chain, and one more for the small object. Gson and Jackson write JSON, which carries field names, so they are not a like-for-like comparison. Results will vary with the shape of your objects.

Run it yourself:

```bash
sh ./gradlew :jdc-benchmark:jmh
```

## Usage

```java
public class User {
    String name;
    int age;
}
```

```java
ObjectMapper mapper = ObjectMapperFactory.create();

byte[] bytes = mapper.encode(user);
User copy = mapper.decode(User.class, bytes);
```

## Variable-length integers

Mark an `int`, `long`, `int[]` or `long[]` field with `@VariableLength` to write small values in fewer bytes:

```java
public class Visit {
    @VariableLength int count;
    @VariableLength long id;
    @VariableLength int[] pages;
    @VariableLength long[] visits;
}
```

Use it for values that are usually small and not negative: a negative value takes 5 bytes as an `int` and 10 as a `long`.

## Configuration

```java
ObjectMapper mapper = ObjectMapperFactory.builder()
        .registry(() -> CodecRegistry.builder()
                .string(StandardCharsets.ISO_8859_1)
                .uuid()
                .codec(Instant.class, instantCodec)
                .build())
        .stream(stream -> stream.initialCapacity(256))
        .build();
```

- The default registry only has `string()`, which writes UTF-8. `registry` replaces it, so add `string()` or `string(charset)` again.
- Arrays are supported without registering anything.

A custom codec is an encoder and a decoder:

```java
Codec<Instant> instantCodec = Codec.of(
        (stream, value) -> {
            stream.writeLong(value.getEpochSecond());
            stream.writeInt(value.getNano());
        },
        stream -> Instant.ofEpochSecond(stream.readLong(), stream.readInt()));
```

## Collections and maps

Both come from `jdc-collection` and are added as factories, which are tried before the default ones:

```java
MapGenerator linked = new MapGenerator() {
    @Override
    public <K, V> IntFunction<Map<K, V>> generateFor(Class<K> key, Class<V> value) {
        return LinkedHashMap::newLinkedHashMap;
    }
};

ObjectMapper mapper = ObjectMapperFactory.builder()
        .resolvers(resolvers -> resolvers
                .add(provider -> CollectionFactory.builder().standards().build(provider))
                .add(provider -> new MapFactory(provider, Map.<Type, MapGenerator>of(Map.class, linked))))
        .build();
```

A collection field needs `@DataStruct` to say which implementation to create:

```java
public class Team {
    @DataStruct(ArrayList.class)
    List<String> members;

    Map<String, String> attributes;
}
```

## Limitations

- The bytes carry no schema: decode with the same classes and configuration that encoded them.
- Classes need a constructor without arguments.
- A field is written by its declared type, so the extra fields of a subclass are lost.
- `null` is accepted in `String` fields, primitive array fields and a field of the class's own type (such as `next` in a linked list), but not in other nested objects, collections or maps.
- Boxed types such as `Integer` have no built-in codec yet.
