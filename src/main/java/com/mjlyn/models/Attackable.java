package com.mjlyn.models;

public interface Attackable<T extends Character> {
    void attack(T target);
}
