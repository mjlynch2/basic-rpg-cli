package com.mjlyn.models;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;


public class Game implements Serializable {
    private final PlayerCharacter hero;
    private final World world;
    private boolean isGameOver = false;

    public Game(String heroName) {
        this.world = new World();
        this.hero = createHero(heroName);
    }

    public PlayerCharacter getHero() {
        return hero;
    }

    public void save(String filename) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(this);
        }
    }

    public static Game load(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            return (Game) in.readObject();
        }
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public void setGameOver(boolean gameOver) {
        isGameOver = gameOver;
    }

    private PlayerCharacter createHero(String name) {
        return new PlayerCharacter(name, world.getStartingZone());
    }
}