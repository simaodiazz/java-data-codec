package com.github.simaodiazz.jdc.test;

public final class UserModel {

    String name;
    int age;
    InnerModel inner;

    public UserModel() { }

    public UserModel(String name, int age, InnerModel inner) {
        this.name = name;
        this.age = age;
        this.inner = inner;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
