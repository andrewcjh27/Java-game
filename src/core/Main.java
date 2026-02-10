package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;

import java.awt.*;

public class Main {

    private static final int WIDTH = 80;
    private static final int HEIGHT = 50;
    private static final String SAVE = "save.txt";

    public static void main(String[] args) {
        setupCanvas();
        mainMenu();
    }

    private static void mainMenu() {
        Audio menu = new Audio("music/menu.wav");
        menu.loop();

        while (true) {
            StdDraw.clear(Color.BLACK);
            StdDraw.setPenColor(Color.WHITE);
            StdDraw.setFont(new Font("Monaco", Font.BOLD, 40));
            StdDraw.text(40, 37, "CS61B: BYOW");
            StdDraw.text(40, 28, "(N) New Game");
            StdDraw.text(40, 25, "(L) Load Game");
            StdDraw.text(40, 22, "(Q) Quit");
            StdDraw.show();

            if (!StdDraw.hasNextKeyTyped())
                continue;
            char c = Character.toUpperCase(StdDraw.nextKeyTyped());

            if (c == 'N') {
                menu.stop();
                long seed = SeedInput();
                playGame(seed, "");
            } else if (c == 'L') {
                menu.stop();
                loadGame();
            } else if (c == 'Q') {
                System.exit(0);
            }
        }
    }

    private static long SeedInput() {
        String worldSeed = "";
        while (true) {
            StdDraw.clear(Color.BLACK);
            StdDraw.setPenColor(Color.WHITE);
            StdDraw.setFont(new Font("Monaco", Font.BOLD, 28));
            StdDraw.text(40, 35, "Enter Seed:");
            StdDraw.text(40, 27, worldSeed);
            StdDraw.text(40, 20, "Press S to Start");
            StdDraw.show();

            if (!StdDraw.hasNextKeyTyped())
                continue;

            char curr = StdDraw.nextKeyTyped();
            if (Character.isDigit(curr)) {
                worldSeed += curr;
            }
            if ((curr == 's' || curr == 'S') && !worldSeed.isEmpty()) {
                return Long.parseLong(worldSeed);
            }
        }
    }

    private static void playGame(long seed, String pastMoves) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT + 5);

        World.generateWorld(seed);

        Audio gameMusic = new Audio("music/game.wav");
        gameMusic.loop();
        Audio stepEffect = new Audio("music/walking.wav");

        String movesList = "";

        if (pastMoves != null) {
            for (char move : pastMoves.toCharArray()) {
                World.moveAvatar(move);
                movesList += move;
            }
        }

        boolean colonPressed = false;

        while (true) {

            World.createWorld(ter);

            StdDraw.show();
            StdDraw.pause(20);

            if (!StdDraw.hasNextKeyTyped())
                continue;

            char key = StdDraw.nextKeyTyped();

            // Save + Quit detection (:q)
            if (colonPressed) {
                colonPressed = false;
                if (key == 'q' || key == 'Q') {
                    saveGame(seed, movesList);
                    System.exit(0);
                }
            }

            if (key == ':') {
                colonPressed = true;
                continue;
            }

            char curr = Character.toUpperCase(key);
            if (curr == 'W' || curr == 'A' || curr == 'S' || curr == 'D') {
                World.moveAvatar(curr);
                stepEffect.play();
                movesList += curr;
            }
        }
    }

    private static void saveGame(long seed, String allMoves) {
        try {
            java.io.PrintWriter out = new java.io.PrintWriter(SAVE);
            out.println(seed);
            out.print(allMoves);
            out.close();
        } catch (Exception e) {
            System.out.println("Error saving game.");
        }
    }

    private static void loadGame() {
        java.io.File file = new java.io.File(SAVE);
        if (!file.exists()) {
            System.out.println("No saved game found.");
            return;
        }

        try {
            java.util.Scanner scanner = new java.util.Scanner(file);
            long seed = scanner.nextLong();
            String moves = scanner.hasNext() ? scanner.next() : "";
            scanner.close();
            playGame(seed, moves);
        } catch (Exception e) {
            System.out.println("Error loading game.");
        }
    }

    private static void setupCanvas() {
        StdDraw.setCanvasSize(WIDTH * 16, HEIGHT * 16);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT + 5);
        StdDraw.enableDoubleBuffering();
    }
}
