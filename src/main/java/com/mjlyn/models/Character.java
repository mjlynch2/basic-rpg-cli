package com.mjlyn.models;

import java.io.Serializable;

public abstract class Character implements Serializable {
    private final String name;
    private int health;
    private final int attack;
    private final int defense;

    public Character(String name, int health, int attack, int defense) {
        this.name = name;
        this.health = health;
        this.attack = attack;
        this.defense = defense;
    }

    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }

    public void setHealth(int health) { this.health = health; }
}

