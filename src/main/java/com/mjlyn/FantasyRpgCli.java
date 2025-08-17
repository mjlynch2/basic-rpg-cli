package com.mjlyn;

import com.mjlyn.models.Enemy;
import com.mjlyn.models.Game;
import com.mjlyn.models.PlayerCharacter;
import com.mjlyn.models.Zone;
import com.mjlyn.utils.TextWriter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.io.IOException;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static com.mjlyn.utils.TextWriter.BLUE;
import static com.mjlyn.utils.TextWriter.CYAN;
import static com.mjlyn.utils.TextWriter.GREEN;
import static com.mjlyn.utils.TextWriter.PURPLE;
import static com.mjlyn.utils.TextWriter.RED;
import static com.mjlyn.utils.TextWriter.write;

public class FantasyRpgCli {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            runGame(scanner);
        }
    }

    private static void runGame(Scanner scanner) {
        var game = initializeGame(scanner);
        if (game == null) return;

        var gameActions = createGameActions(game, scanner);

        while (!game.isGameOver()) {
            var currentZone = Optional.of(game)
                    .map(Game::getHero)
                    .map(PlayerCharacter::getCurrentZone)
                    .map(Zone::getName)
                    .orElseThrow(() -> new IllegalStateException("Game or Hero not initialized properly."));

            write(String.format("""
                    ============================
                    You are currently in the %s
                    
                    Choose an action:
                    ============================
                    1. Explore the Zone
                    2. View Stats
                    3. Save Game
                    9. Exit Game
                    """, currentZone), PURPLE);

            var action = scanner.nextLine();

            if (gameActions.containsKey(action)) {
                gameActions.get(action).run();
            } else {
                write("Invalid choice. Please try again.", RED);
            }
        }
    }

    private static Game initializeGame(Scanner scanner) {
        write("""
                ============================
                Welcome to Fantasy RPG CLI!
                ============================
                """, CYAN);

        var mainMenuActions = createMainMenuActions(scanner);
        var choice = "";

        while (!Objects.equals(choice, "1") && !Objects.equals(choice, "2") && !Objects.equals(choice, "3")) {
            write("""
                    1. New Game
                    2. Load Game
                    3. Exit
                    
                    Please enter your choice:
                    """, CYAN);
            choice = scanner.hasNextLine() ? scanner.nextLine() : "";

            if (!mainMenuActions.containsKey(choice)) {
                write("Invalid choice. Please try again.", RED);
                continue;
            }
            if (choice.equals("3")) {
                write("Exiting game. Goodbye!", RED);
                System.exit(0); // Exit the program
            }
            return mainMenuActions.get(choice).get();
        }
        return null;
    }

    private static Game createNewGame(Scanner scanner) {
        write("Enter your character's name: ", CYAN);
        var name = scanner.nextLine();
        return new Game(name);
    }

    private static Game loadExistingGame(Scanner scanner) {
        write("Enter save filename: ");
        var filename = scanner.nextLine();
        try {
            var game = Game.load(filename);
            write("Game loaded!", GREEN);
            return game;
        } catch (Exception e) {
            write("Failed to load game.", RED);
            return null;
        }
    }

    private static Map<String, Supplier<Game>> createMainMenuActions(Scanner scanner) {
        Map<String, Supplier<Game>> menuOptions = new HashMap<>();
        menuOptions.put("1", () -> createNewGame(scanner));
        menuOptions.put("2", () -> loadExistingGame(scanner));
        menuOptions.put("3", () -> {
            write("Exiting game. Goodbye!", RED);
            System.exit(0); // Exit the program
            return null;
        });

        return menuOptions;
    }

    private static Map<String, Runnable> createGameActions(Game game, Scanner scanner) {
        Map<String, Runnable> actions = new HashMap<>();

        actions.put("1", () -> exploreZone(game, scanner));
        actions.put("2", () -> viewStats(game));
        actions.put("3", () -> saveGame(game, scanner));
        actions.put("9", () -> saveAndQuit(game, scanner));
        return actions;
    }

    private static void exploreZone(Game game, Scanner scanner) {
        var zone = game.getHero().getCurrentZone();
        write(String.format("""
                You explore the %s.
                """, zone.getName()), CYAN);

        zone.getEnemies().stream()
                .filter(Enemy::isAlive)
                .findAny()
                .ifPresentOrElse(enemy -> fight(enemy, game), () -> changeZone(game, scanner));
    }

    private static void viewStats(Game game) {
        game.getHero().viewStats();
    }

    private static void fight(Enemy enemy, Game game) {
        write(String.format("""
                The %s appears! Prepare for battle!
                """, enemy.getName()), CYAN);

        var hero = game.getHero();

        IntStream.iterate(0, i -> hero.isAlive() && enemy.isAlive(), i -> i + 1)
                .forEach(turn -> {
                    if (turn % 2 == 0) {
                        hero.attack(enemy);
                    } else {
                        enemy.attack(hero);
                    }
                });

        if (hero.isAlive() && !enemy.isAlive()) {
            write(String.format("You defeated the %s!%n", enemy.getName()), GREEN);
            hero.gainExperience(enemy.getExperiencePoints());
            write(String.format("%s has %d enemies remaining in this zone.%n", hero.getCurrentZone().getName(), hero.getCurrentZone().getRemainingEnemies()), CYAN);
        } else if (!hero.isAlive() && enemy.isAlive()) {
            write("You were defeated... Game over!", TextWriter.RED);
            game.setGameOver(true);
        }
    }

    private static void changeZone(Game game, Scanner scanner) {
        write("You have defeated all enemies in this zone. Which zone would you like to travel to?", CYAN);
        var connectedZones = game.getHero().getCurrentZone().getConnectedZones();
        IntStream.range(0, connectedZones.size())
                .forEach(i -> write(String.format("%d %s%n", i + 1, connectedZones.get(i).getName()), BLUE));

        try {
            Optional.of(Integer.parseInt(scanner.nextLine()) - 1)
                    .filter(choice -> choice >= 0 && choice < connectedZones.size())
                    .ifPresentOrElse(
                        choice -> game.getHero().travelTo(connectedZones.get(choice)),
                        () -> write("Invalid choice. Please try again.", RED));
        } catch (NumberFormatException e) {
            write("Invalid input. Please enter a number.", RED);
        }
    }


    private static void saveGame(Game game, Scanner scanner) {
        write("Enter save filename: ");
        var filename = String.format("%s.sav", scanner.nextLine());
        try {
            game.save(filename);
            write("Game saved!", GREEN);
        } catch (IOException e) {
            write("Failed to save game.", RED);
        }
    }

    private static void saveAndQuit(Game game, Scanner scanner) {
        saveGame(game, scanner);
        write("Exiting game. Goodbye!", CYAN);
        game.setGameOver(true);
    }
}