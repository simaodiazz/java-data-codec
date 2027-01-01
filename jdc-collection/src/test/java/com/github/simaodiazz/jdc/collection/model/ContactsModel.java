package com.github.simaodiazz.jdc.collection.model;

import com.github.simaodiazz.jdc.collection.DataStruct;

import java.util.ArrayList;
import java.util.List;

public final class ContactsModel {

    @DataStruct(ArrayList.class)
    public List<ContactModel> list;

    public ContactsModel() { }

    public ContactsModel(List<ContactModel> list) {
        this.list = list;
    }
}
