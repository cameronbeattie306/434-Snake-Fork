package com.example.cmpt434project;

import javafx.geometry.Point2D;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Random;

public class Model {
    Subscriber subscriber;
    enum Directions {
        LEFT,
        RIGHT,
        UP,
        DOWN
    }
    Directions[] directions;
    int numPlayers = 2;

    // representation of gameboard
    int gameW = 40;
    int gameH = 40;

    int[][] grid = new int[gameW][gameH];

    // first index is player, second is sequence of snake segments
    private LinkedList<Point2D>[] snakes;

    private HashSet<Point2D> apples = new HashSet<>();
    private Random random = new Random();


    Model(){
        directions = new Directions[numPlayers];
        snakes = new LinkedList[numPlayers];

        for(int i = 0; i < numPlayers; i++){
            snakes[i] = new LinkedList<>();
        }

        snakes[0].add(new Point2D(0, 0));
        snakes[1].add(new Point2D(gameW, 0));
        directions[0] = Directions.RIGHT;
        directions[1] = Directions.LEFT;

        spawnApple();
        updateGrid();
    }

    public void addSubscriber(Subscriber subscriber){
        this.subscriber = subscriber;
    }

    public void notifySubs(){
        subscriber.notified();
    }

    public void updateGrid(){
        for (int i = 0; i < gameH; i++) {
            for (int j = 0; j < gameW; j++) {
                grid[i][j] = 0; // Reset to empty state
            }
        }

        for(int i = 0; i < numPlayers; i++){
            for(Point2D segment : snakes[i]){
                int x = (int) segment.getX();
                int y = (int) segment.getY();
                if (x >= 0 && x < grid[0].length && y >= 0 && y < grid.length) {
                    grid[y][x] = i + 1; // Use the specified character to represent the snake
                }
            }
        }

        for (Point2D apple : apples) {
            int x = (int) apple.getX();
            int y = (int) apple.getY();
            grid[y][x] = -1; // Use -1 to represent apples
        }


        /* for (int[] row : grid) {
            for (int value : row) {
                System.out.printf("%4d", value); // Format with spacing
            }
            System.out.println(); // New line for next row
        }

        System.out.println("==========");

         */
    }

    /*
        Moves in the direction I am moving
     */
    public void move(boolean grow) {


        for(int i = 0; i < numPlayers; i++){
            Point2D newHead = snakes[i].getFirst();
            Point2D movedHead = null;

            switch(directions[i]) {
                case LEFT:
                    movedHead = newHead.add(-1, 0);
                    break;
                case RIGHT:
                    movedHead = newHead.add(1, 0);
                    break;
                case UP:
                    movedHead = newHead.add(0, -1);
                    break;
                case DOWN:
                    movedHead = newHead.add(0, 1);
                    break;
            }
            if (movedHead != null) {
                int x = (int) movedHead.getX();
                int y = (int) movedHead.getY();

                // Check if snake goes out of bounds
                if (x < 0 || x >= gameW || y < 0 || y >= gameH) {
                    System.out.println("Game Over! Snake hit the wall.");
                    return; // Stop movement
                }

                // Check if snake collides with itself
                for(int j = 0; j < numPlayers; j++){

                    if (snakes[j].contains(movedHead)) {
                        if(j == i){
                            System.out.println("Game Over! Snake hit itself.");
                        }
                        else{
                            System.out.println("Game Over! Snake hit another snake!");
                        }
                        updateGrid();
                        notifySubs();
                        return;
                    }
                }


                snakes[i].addFirst(movedHead);
            }
            if (apples.contains(movedHead)) {
                apples.remove(movedHead);
                grow = true; // Grow the snake
                spawnApple(); // Spawn a new apple
            }

            if (!grow) {
                snakes[i].removeLast();
            }
            grow = false;
        }


        updateGrid();
        notifySubs();
    }

    public int[][] getGrid(){
        return grid;
    }

    private void spawnApple() {
        int length = 0;
        for(int i = 0; i < numPlayers; i++){
            length += snakes[i].size();
        }
        if (apples.size() >= gameW * gameH - length) return; // Avoid infinite loop

        int x, y;
        do {
            x = random.nextInt(gameW);
            y = random.nextInt(gameH);
        } while (isOccupied(x, y)); // Ensure apple isn't on the snake

        apples.add(new Point2D(x, y));
    }

    private boolean isOccupied(int x, int y) {
        for (LinkedList<Point2D> snake : snakes) {
            if (snake.contains(new Point2D(x, y))) return true;
        }
        return apples.contains(new Point2D(x, y)); // Check apples too
    }


}
