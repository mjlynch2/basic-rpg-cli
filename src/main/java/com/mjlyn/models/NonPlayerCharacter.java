package com.mjlyn.models;

import java.io.Serializable;

public class NonPlayerCharacter extends Character implements Serializable {
    // No special attributes for now, but can be extended later
    public NonPlayerCharacter(String name, int health, int attack, int defense) {
        super(name, health, attack, defense);
    }
}
