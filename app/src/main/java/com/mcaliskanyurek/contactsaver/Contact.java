package com.mcaliskanyurek.contactsaver;

public final class Contact {

    private String Name;
    private String Number;

    public Contact(String name, String number) {
        Name = name;
        Number = number;
    }

    public String getNumber() {
        return Number;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        this.Name = name;
    }

    public void setNumber(String number) {
        this.Number = number;
    }

    @Override
    public String toString() {
        return Name+":"+Number;
    }
}
