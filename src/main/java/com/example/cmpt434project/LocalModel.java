package com.example.cmpt434project;

import javafx.geometry.Point2D;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Random;

public class LocalModel implements GameStateModel {
    private Subscriber subscriber;

    public Direction[] directions;
    private boolean[] isAlive;
    private final int numPlayers = 2;
    public Direction[] lastDirections;

    // Representation of the game board
    private final int gameW = 40;
    private final int gameH = 40;
    private int[][] grid = new int[gameW][gameH];

    private LinkedList<Point2D>[] snakes;
    private HashSet<Point2D> apples = new HashSet<>();
    private Random random = new Random();

    public LocalModel() {
        isAlive = new boolean[numPlayers];
        directions = new Direction[numPlayers];
        lastDirections = new Direction[numPlayers];
        snakes = new LinkedList[numPlayers];

        for (int i = 0; i < numPlayers; i++) {
            snakes[i] = new LinkedList<>();
            isAlive[i] = true;
        }

        // Initial positions
        snakes[0].add(new Point2D(0, 0));
        snakes[1].add(new Point2D(gameW - 1, 0));
        directions[0] = Direction.RIGHT;
        directions[1] = Direction.LEFT;

        spawnApple();
        updateGrid();
    }

    @Override
    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;
    }

    public void notifySubs() {
        subscriber.notified();
    }

    @Override
    public Direction[] getDirections() {
        return directions;
    }

    @Override
    public Direction[] getLastDirections() {
        return lastDirections;
    }

    @Override
    public void setDirection(int index, Direction d) {
        directions[index] = d;
    }

    @Override
    public void setLastDirection(int index, Direction d) {
        lastDirections[index] = d;
    }

    public void updateGrid() {
        for (int i = 0; i < gameH; i++) {
            for (int j = 0; j < gameW; j++) {
                grid[i][j] = 0; // Reset to empty state
            }
        }

        for (int i = 0; i < numPlayers; i++) {
            for (Point2D segment : snakes[i]) {
                int x = (int) segment.getX();
                int y = (int) segment.getY();
                if (x >= 0 && x < grid[0].length && y >= 0 && y < grid.length) {
                    grid[y][x] = i + 1;
                }
            }
        }

        for (Point2D apple : apples) {
            int x = (int) apple.getX();
            int y = (int) apple.getY();
            grid[y][x] = -1; // Apple representation
        }
    }

    public boolean isGameOver() {
        int aliveCount = 0;
        for (boolean alive : isAlive) {
            if (alive) aliveCount++;
        }
        return aliveCount == 0;
    }

    public void move() {
        Point2D[] newHeads = new Point2D[numPlayers];
        boolean[] growFlags = new boolean[numPlayers];  // Ensure growFlags is reset for each player
        HashSet<Point2D> occupiedPositions = new HashSet<>();
        HashSet<Integer> deadSnakes = new HashSet<>();

        for(int i = 0; i < numPlayers; i++){
            lastDirections[i] = directions[i];
        }

        // Add all body segments of all snakes (alive or dead) to the occupied positions set
        for (int i = 0; i < numPlayers; i++) {
            // Include both alive and dead snakes' body segments
            for (Point2D segment : snakes[i]) {
                occupiedPositions.add(segment);
            }
        }

        // Calculate the new heads' positions and check for collisions
        for (int i = 0; i < numPlayers; i++) {
            if (!isAlive[i]) continue;

            // Calculate new head position based on direction
            Point2D newHead = snakes[i].getFirst();
            switch (directions[i]) {
                case LEFT -> newHead = newHead.add(-1, 0);
                case RIGHT -> newHead = newHead.add(1, 0);
                case UP -> newHead = newHead.add(0, -1);
                case DOWN -> newHead = newHead.add(0, 1);
            }
            newHeads[i] = newHead;
        }

        // Check for collisions (wall, self, and snake-to-snake collisions)
        for (int i = 0; i < numPlayers; i++) {
            if (!isAlive[i]) continue;

            Point2D movedHead = newHeads[i];
            int x = (int) movedHead.getX();
            int y = (int) movedHead.getY();

            // Wall Collision
            if (x < 0 || x >= gameW || y < 0 || y >= gameH) {
                deadSnakes.add(i);
                continue;
            }

            // Snake Self Collision (head collides with its own body)
            if (snakes[i].contains(movedHead)) {
                deadSnakes.add(i);
                continue;
            }

            // Snake-to-Snake Collision (head collides with another snake's body)
            if (occupiedPositions.contains(movedHead)) {
                deadSnakes.add(i);
                continue;
            }

            // If the snake eats an apple
            if (apples.contains(movedHead)) {
                apples.remove(movedHead);
                growFlags[i] = true;  // Only the snake that eats the apple will grow
                spawnApple();  // Spawn a new apple
            }
        }

        // Update snakes and handle death
        for (int i = 0; i < numPlayers; i++) {
            if (!isAlive[i]) continue;

            if (deadSnakes.contains(i)) {
                isAlive[i] = false;
                continue;
            }

            // Update snake positions
            snakes[i].addFirst(newHeads[i]);

            if (!growFlags[i]) {
                snakes[i].removeLast();
            }
        }
        updateGrid();
        notifySubs();
    }





    public int[][] getGrid() {
        return grid;
    }

    private void spawnApple() {
        int x, y;
        do {
            x = random.nextInt(gameW);
            y = random.nextInt(gameH);
        } while (isOccupied(x, y));

        apples.add(new Point2D(x, y));
    }

    private boolean isOccupied(int x, int y) {
        for (LinkedList<Point2D> snake : snakes) {
            if (snake.contains(new Point2D(x, y))) return true;
        }
        return apples.contains(new Point2D(x, y));
    }
}
