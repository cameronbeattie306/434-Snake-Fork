package com.example.cmpt434project;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;

public class Client implements GameStateModel {

    // needs its own direction
    // needs its own understanding of the game
    // a port, socket...
    // needs to be able
    int port;
    int serverPort;
    Direction direction;
    Direction lastDirection;

    DatagramSocket mysocket;
    InetAddress ip;
    byte buf[]; // what we send through

    DatagramPacket receivePacket = null;
    byte[] receive; // game board we receive

    private final int gameW = 40;
    private final int gameH = 40;
    private int[][] grid = new int[gameW][gameH];

    Subscriber subscriber;

    public Client(int port, String ip, int serverPort) {
        this.port = port;
        this.serverPort = serverPort;

        direction = Direction.RIGHT;

        setupSockets(ip);
    }

    private void setupSockets(String stringIP) {
        try {
            mysocket = new DatagramSocket(port);
            ip = InetAddress.getByName(stringIP);
            buf = new byte[1024];

            System.out.println("Client socket done");
            receive = new byte[gameH * gameW * 4];

            System.out.println("Server socket done");
        } catch (Exception e) {
            System.out.println("Exception thrown " + e.toString());
        }
    }


    /* Receives from server in a loop and updates the game board */
    private void receiveFromServer() {
        while (true) {
            try {
                receivePacket = new DatagramPacket(receive, receive.length);
                mysocket.receive(receivePacket);

                updateGameBoard();
                notifySubs();
                lastDirection = direction;
            } catch (Exception e) {
                System.out.println("Error while receiving " + e);
            }
        }
    }

    void updateGameBoard() {
        int rows = grid.length;
        int cols = grid[0].length;

        ByteBuffer buffer = ByteBuffer.wrap(receive);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (buffer.remaining() >= 4) {
                    // Read 4 bytes and convert to int
                    int value = buffer.getInt();
                    grid[i][j] = value;
                }
            }
        }


//        System.out.println("");
//        System.out.println("");
//        System.out.println("");
//        System.out.println("");

//        for(int y = 0; y < grid.length; y++){
//            for(int x = 0; x < grid[0].length; x++){
//                System.out.print(grid[y][x] + " ");
//            }
//            System.out.println("");
//        }
    }


    private void tellServer() {
        // send to server
        ByteBuffer bb = ByteBuffer.allocate(12);
        bb.putInt(direction.ordinal());
        bb.putLong(System.currentTimeMillis());
        buf = bb.array();

        try {
            DatagramPacket send = new DatagramPacket(buf, buf.length, ip, serverPort);
            System.out.println(ip.getHostAddress() + ":" + serverPort);
            mysocket.send(send);
        } catch (Exception e) {
            System.out.println("Exception thrown when sending direction " + e);
        }

        System.out.println("SENT");
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public int[][] getGrid() {
        return grid;
    }

    @Override
    public void notifySubs() {
        subscriber.notified();
    }

    public Direction[] getDirections() {
        return new Direction[]{direction};
    }

    @Override
    public Direction[] getLastDirections() {
        return new Direction[]{lastDirection};
    }

    @Override
    public void setDirection(int index, Direction d) {
        direction = d;
        System.out.println("NEW DIRECTION");

        tellServer();
    }

    @Override
    public void setLastDirection(int index, Direction d) {
        lastDirection = d;
    }

    @Override
    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;
    }

    public void start() {
        new Thread(this::receiveFromServer).start();
        new Thread(this::ackListener).start();

        // send initial position? and direction?
        tellServer();
    }


    private void ackListener() {
        byte[] ackBuf = new byte[8];

        while (true) {

            try {
                DatagramPacket ack = new DatagramPacket(ackBuf, ackBuf.length);
                mysocket.receive(ack);

                ByteBuffer bb = ByteBuffer.wrap(ack.getData());
                long ackTime = bb.getLong();

                long rtt = System.currentTimeMillis() - ackTime;

                System.out.println("Ack Rec'd from " + ack.getPort() + "rtt: " + rtt);


            } catch (IOException e) {
                System.out.println("failed to recieve" + e);
            }


        }


    }
}
