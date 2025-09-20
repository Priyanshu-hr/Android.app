package com.android.lostandfound.pojo;

public class Item {

    String itemName, description, location, date, time, personName, phone, email;

    public Item(String itemName, String description, String location, String date, String time, String personName, String phone, String email) {
        this.itemName = itemName;
        this.description = description;
        this.location = location;
        this.date = date;
        this.time = time;
        this.personName = personName;
        this.phone = phone;
        this.email = email;
    }

    public Item() {
    }

    public String getItemName() {
        return itemName;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getPersonName() {
        return personName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}
