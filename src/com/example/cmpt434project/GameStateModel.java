package com.example.cmpt434project;

public interface GameStateModel {
    boolean isGameOver();

    int[][] getGrid();

    void notifySubs();

    Direction[] getDirections();

    Direction[] getLastDirections();

    void setDirection(int index, Direction d);

    void setLastDirection(int index, Direction d);

    void setSubscriber(Subscriber subscriber);
}
