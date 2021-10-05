package com.perfect.scoreconnect.Model;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DashModel {

    private Float Value;
    private String Key;
    private int color;


//    public DashModel(Float value, String key, String color) {
//        Value = value;
//        Key = key;
//        this.color = color;
//    }


    public Float getValue() {
        return Value;
    }

    public void setValue(Float value) {
        Value = value;
    }

    public String getKey() {
        return Key;
    }

    public void setKey(String key) {
        Key = key;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
