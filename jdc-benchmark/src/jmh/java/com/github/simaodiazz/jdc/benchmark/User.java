package com.github.simaodiazz.jdc.benchmark;

import com.github.simaodiazz.jdc.core.provider.VariableLength;
import java.io.Serializable;

public class User implements Serializable {
    public String name;
    @VariableLength
    public int age;
    @VariableLength
    public long id;
    public double score;
    @VariableLength
    public int[] values;

    public static User sample() {
        final User user = new User();
        user.name = "Ana Silva";
        user.age = 30;
        user.id = 123_456_789L;
        user.score = 98.5;
        user.values = new int[] { 1, 2, 3, 4, 5, 6, 7, 8 };
        return user;
    }
}