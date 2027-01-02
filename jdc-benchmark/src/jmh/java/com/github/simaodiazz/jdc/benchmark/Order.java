package com.github.simaodiazz.jdc.benchmark;

import com.github.simaodiazz.jdc.core.provider.VariableLength;
import com.github.simaodiazz.jdc.collection.DataStruct;

import java.io.Serializable;
import java.util.*;

/** Nested objects, a list of objects, a list of strings and a map. */
public class Order implements Serializable {

    public String id;
    public Customer customer;
    @DataStruct(ArrayList.class)
    public List<Item> items;
    @DataStruct(ArrayList.class)
    public List<String> tags;
    public Map<String, String> attributes;

    public static class Customer implements Serializable {
        public String name;
        @VariableLength
        public int age;
        public Address address;
    }

    public static class Address implements Serializable {
        public String street;
        public String city;
        @VariableLength
        public int number;
    }

    public static class Item implements Serializable {
        public String name;
        @VariableLength
        public int quantity;
        public double price;
    }

    static Order sample() {
        final Order order = new Order();
        order.id = "order-000123";
        order.customer = new Customer();
        order.customer.name = "Ana Silva";
        order.customer.age = 30;
        order.customer.address = new Address();
        order.customer.address.street = "Rua Central";
        order.customer.address.city = "Porto";
        order.customer.address.number = 42;
        order.items = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            final Item item = new Item();
            item.name = "item-" + i;
            item.quantity = i + 1;
            item.price = i * 1.25;
            order.items.add(item);
        }
        order.tags = new ArrayList<>(List.of("new", "priority", "gift"));
        order.attributes = new LinkedHashMap<>();
        for (int i = 0; i < 10; i++)
            order.attributes.put("key-" + i, "value-" + i);
        return order;
    }
}
