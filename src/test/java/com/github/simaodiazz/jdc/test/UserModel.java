package com.github.simaodiazz.jdc.test;

public final class UserModel {

    String name;
    int age;

    public UserModel() { }

    public UserModel(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
