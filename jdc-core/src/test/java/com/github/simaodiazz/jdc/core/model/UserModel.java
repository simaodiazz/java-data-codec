package com.github.simaodiazz.jdc.core.model;

public class UserModel {
    public String name;
    public int age;
    public int[][] scores = new int[0][];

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
