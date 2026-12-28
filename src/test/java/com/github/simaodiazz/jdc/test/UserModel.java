package com.github.simaodiazz.jdc.test;

public final class UserModel {

    String name;
    int age;
    UserModel node;

    public UserModel() { }

    public UserModel(String name, int age, UserModel node) {
        this.name = name;
        this.age = age;
        this.node = node;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
