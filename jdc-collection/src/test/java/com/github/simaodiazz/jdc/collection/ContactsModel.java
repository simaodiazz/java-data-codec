package com.github.simaodiazz.jdc.collection;

import java.util.ArrayList;
import java.util.List;

public final class ContactsModel {

    @CollectionType(ArrayList.class)
    List<ContactModel> list;

    public ContactsModel() { }

    public ContactsModel(List<ContactModel> list) {
        this.list = list;
    }
}
