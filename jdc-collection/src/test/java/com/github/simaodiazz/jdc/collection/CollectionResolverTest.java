package com.github.simaodiazz.jdc.collection;

import com.github.simaodiazz.jdc.collection.model.ContactModel;
import com.github.simaodiazz.jdc.collection.model.ContactsModel;
import com.github.simaodiazz.jdc.collection.model.MapModel;
import com.github.simaodiazz.jdc.collection.model.TagsModel;
import com.github.simaodiazz.jdc.core.io.ByteArrayInputStream;
import com.github.simaodiazz.jdc.core.io.ByteArrayOutputStream;
import com.github.simaodiazz.jdc.core.io.DataInputStream;
import com.github.simaodiazz.jdc.core.io.DataOutputStream;
import com.github.simaodiazz.jdc.core.provider.Codec;
import com.github.simaodiazz.jdc.core.provider.CodecProvider;
import com.github.simaodiazz.jdc.core.provider.ReflectiveCodecProvider;
import com.github.simaodiazz.jdc.core.provider.TypeContext;
import com.github.simaodiazz.jdc.core.provider.resolver.ObjectResolver;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.ChainBindingFactory;
import com.github.simaodiazz.jdc.core.provider.resolver.binding.FlatBindingFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

public final class CollectionResolverTest {

    @Test
    public void writeContactListAndReadIt() {
        final ContactsModel contactsModel = new ContactsModel(
                List.of(
                        new ContactModel("Ana", "910000001")
                ));

        final ContactsModel decoded = writeAndRead(contactsModel);
        Assertions.assertEquals(contactsModel.list.size(), decoded.list.size());
        for (int i = 0; i < contactsModel.list.size(); i++) {
            Assertions.assertEquals(contactsModel.list.get(i).name, decoded.list.get(i).name);
            Assertions.assertEquals(contactsModel.list.get(i).phone, decoded.list.get(i).phone);
        }
    }

    @Test
    public void createsTheCollectionAskedByTheFieldTypeOrAnnotation() {
        final CodecProvider provider = ReflectiveCodecProvider.builder()
                .resolver(p -> CollectionResolver.builder().standards().build(p))
                .resolver(p -> new ObjectResolver(p, FlatBindingFactory.standard(), new ChainBindingFactory()))
                .build();
        final Codec<TagsModel> codec = provider.codecFor(TypeContext.onlyType(TagsModel.class));
        Assertions.assertNotNull(codec);

        final TagsModel tagsModel = new TagsModel();
        tagsModel.linked = List.of("b", "a");
        tagsModel.sorted = Set.of("b", "a");
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(100);
        codec.encode(DataOutputStream.of(bytes), tagsModel);
        final TagsModel decoded = codec.decode(DataInputStream.of(new ByteArrayInputStream(bytes)));

        Assertions.assertInstanceOf(LinkedList.class, decoded.linked);
        Assertions.assertEquals(tagsModel.linked, decoded.linked);
        Assertions.assertInstanceOf(TreeSet.class, decoded.sorted);
        Assertions.assertEquals(tagsModel.sorted, decoded.sorted);
    }

    @Test
    public void writeMapModelAndReadIt() {
        final CodecProvider provider = ReflectiveCodecProvider.builder()
                .resolver(p -> new MapResolver(p, new HashMap<>(MapStandardGenerator.STANDARD)))
                .resolver(p -> new ObjectResolver(p, FlatBindingFactory.standard(), new ChainBindingFactory()))
                .build();
        final TypeContext context = TypeContext.onlyType(MapModel.class);
        final Codec<MapModel> codec = provider.codecFor(context);

        final var map = new MapModel(new HashMap<>(Map.ofEntries(Map.entry("a", "b"))));
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(100);
        codec.encode(DataOutputStream.of(bytes), map);
        final MapModel decoded = codec.decode(DataInputStream.of(new ByteArrayInputStream(bytes)));
    }

    private static <T> T writeAndRead(T value) {
        final CodecProvider provider = ReflectiveCodecProvider.builder()
                .resolver(p -> CollectionResolver.builder().standards().build(p))
                .resolver(p -> new ObjectResolver(p, FlatBindingFactory.standard(), new ChainBindingFactory()))
                .build();
        final TypeContext type = TypeContext.onlyType(ContactsModel.class);
        final Codec<T> codec = provider.codecFor(type);

        final ByteArrayOutputStream byteOutput = new ByteArrayOutputStream(100);
        Assertions.assertNotNull(codec);
        final DataOutputStream output = DataOutputStream.of(byteOutput);
        codec.encode(output, value);

        final ByteArrayInputStream byteInput = new ByteArrayInputStream(byteOutput);
        final DataInputStream input = DataInputStream.of(byteInput);
        return codec.decode(input);
    }
}
