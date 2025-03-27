package com.example.cmpt434project;

import javafx.application.Platform;
import javafx.geometry.Point2D;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.*;


public class Host extends Server implements GameStateModel {
    Direction lastDirection;
    Subscriber subscriber;

    public Host(int port) {
        super(port);
        initializeHost();
    }

    private void initializeHost() {
        snakes.put(port, new LinkedList<>());
        snakes.get(port).add(new Point2D(0, 0)); // Start position of the Host
        isAlive.put(port, Boolean.TRUE);
        shouldRespawn.put(port, Boolean.FALSE);
        directions.put(port, Direction.RIGHT);

        updateGrid();  // Ensure the host snake is placed on the grid
    }

    @Override
    public void move() {
        // Call the normal move logic, including the host's movement
        super.move();

        notifySubs();
        lastDirection = directions.get(port);
    }

    @Override
    public void notifyClients() {
        // The host does not need to send packets to itself, as it already has the game state.
        /* need to send byte array of grid to each port */
        byte[] sendBytes = new byte[gameBoard.length * gameBoard[0].length * 4];

        ByteBuffer buffer = ByteBuffer.wrap(sendBytes);
        for (int[] row : gameBoard) {
            for (int value : row) {
                buffer.putInt(value);
            }
        }

        for (Map.Entry<Integer, Direction> entry : directions.entrySet()) {
            // dont need to send port to itself
            if(!entry.getKey().equals(port)) {
                try {
                    DatagramPacket send = new DatagramPacket(sendBytes, sendBytes.length, ips.get(entry.getKey()), entry.getKey());
                    socket.send(send);

                } catch (Exception e) {
                    System.out.println("Exception thrown when sending direction " + e);
                }
            }
        }
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public int[][] getGrid() {
        return gameBoard;
    }

    @Override
    public void notifySubs()
    {
        Platform.runLater(() -> subscriber.notified());
    }

    @Override
    public Direction[] getDirections() {
        return new Direction[]{directions.get(port)};
    }

    @Override
    public Direction[] getLastDirections() {
        return new Direction[]{lastDirection};
    }

    @Override
    public void setDirection(int index, Direction d) {
        directions.put(port, d);


        // dead but gave input... RESPAWN >:)
        if(shouldRespawn.get(port)) {
            System.out.println("RESPAWN\n");
            isAlive.put(port, Boolean.TRUE);
            snakes.put(port, new LinkedList<>());
            snakes.get(port).add(new Point2D(0, 0));
            shouldRespawn.put(port, Boolean.FALSE);
            directions.put(port, Direction.RIGHT);
        }
    }

    @Override
    public void setLastDirection(int index, Direction d) {
        lastDirection = d;
    }

    @Override
    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;
    }
}
