package com.blank.project.utils;

public class IntegerSync {
    private int value;

    public void inc() {
        synchronized (this) {
            value++;
        }
    }

    public int incGet() {
        synchronized (this) {
            return ++value;
        }
    }

    public void dec() {
        synchronized (this) {
            value--;
        }
    }

    public int decGet() {
        synchronized (this) {
            return --value;
        }
    }

    public int getSync() {
        synchronized (this) {
            return value;
        }
    }

    public void setSync(int value) {
        synchronized (this) {
            this.value = value;
        }
    }

    public int get() {
        return value;
    }

    public void set(int value) {
        this.value = value;
    }
}