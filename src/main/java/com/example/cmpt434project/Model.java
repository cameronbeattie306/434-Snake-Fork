package com.example.cmpt434project;

import javafx.geometry.Point2D;

import java.util.LinkedList;

public class Model {
    Subscriber subscriber;
    enum Directions {
        LEFT,
        RIGHT,
        UP,
        DOWN
    }
    Directions direction;
    int numPlayers = 2;

    // representation of gameboard
    int gameW = 40;
    int gameH = 40;

    int[][] grid = new int[gameW][gameH];

    // first index is player, second is sequence of snake segments
    private LinkedList<Point2D>[] snakes;
    int snakeLength = 1;
    Model(){
        snakes = new LinkedList[numPlayers];
        for(int i = 0; i < numPlayers; i++){
            snakes[i] = new LinkedList<>();
        }

        snakes[0].add(new Point2D(0, 0));
//        updateGrid();
        direction = Directions.RIGHT;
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

        for (int[] row : grid) {
            for (int value : row) {
                System.out.printf("%4d", value); // Format with spacing
            }
            System.out.println(); // New line for next row
        }

        System.out.println("==========");
    }

    /*
        Moves in the direction I am moving
     */
    public void move(boolean grow){
        Point2D newHead = new Point2D(snakes[0].getFirst().getX(), snakes[0].getFirst().getY());
        Point2D movedHead = null;
        switch(direction){
            case LEFT:
                movedHead = newHead.add(-1, 0);
                break;
            case UP:
                movedHead = newHead.add(0, -1);
                break;
            case DOWN:
                movedHead = newHead.add(0, 1);
                break;
            case RIGHT:
                movedHead = newHead.add(1, 0);
                break;
        }

        if(movedHead != null){
            snakes[0].addFirst(movedHead);
        }

        if(!grow){
            snakes[0].removeLast();
        }

        updateGrid();
        this.notifySubs();
    }

    public int[][] getGrid(){
        return grid;
    }
}
