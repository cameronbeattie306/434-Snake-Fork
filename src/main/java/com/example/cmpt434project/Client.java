package com.example.cmpt434project;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;

public class Client implements GameStateModel {

    private final int gameW = 40;
    private final int gameH = 40;
    private final int[][] grid = new int[gameW][gameH];
    int port;
    int serverPort;
    long lastRtt;
    Direction direction;
    Direction lastDirection;
    DatagramSocket mysocket;
    InetAddress ip;
    byte[] buf; // what we send through
    DatagramPacket receivePacket = null;
    byte[] receive; // game board we receive
    Subscriber subscriber;
    CSVInput csvLogger;

    public Client(int port, String ip, int serverPort) {
        this.port = port;
        this.serverPort = serverPort;
        this.csvLogger = new CSVInput("Client-" + port);

        direction = Direction.RIGHT;

        setupSockets(ip);
    }

    private void setupSockets(String stringIP) {
        try {
            mysocket = new DatagramSocket(port);
            ip = InetAddress.getByName(stringIP);
            buf = new byte[1024];
            receive = new byte[gameH * gameW * 4 + 12];

        } catch (SocketException e) {
            System.out.println("Exception thrown when creating local socket " + e);
            System.exit(1);
        } catch (UnknownHostException e) {
            System.out.println("Unknown host: " + e);
            System.exit(1);
        } catch (Exception e) {
            System.out.println("Exception thrown in setupSockets: " + e);
            System.exit(1);
        }
    }

    /* Receives from server in a loop and updates the game board */
    private void receiveFromServer() {
        while (true) {
            try {
                receivePacket = new DatagramPacket(receive, receive.length);
                mysocket.receive(receivePacket);

                // sending ack
                ByteBuffer bb = ByteBuffer.wrap(receivePacket.getData());
                int messageType = bb.getInt();
                if (messageType == 0) {
                    try {
                        long timer = bb.getLong();

                        try {
                            ByteBuffer ackBuffer = ByteBuffer.allocate(12);
                            ackBuffer.putInt(1); // sending an ack
                            ackBuffer.putLong(timer);
                            byte[] ackbytes = ackBuffer.array();
                            DatagramPacket ackPacket = new DatagramPacket(ackbytes, ackbytes.length, receivePacket.getAddress(), receivePacket.getPort());
                            mysocket.send(ackPacket);
                        } catch (IOException e) {
                            throw new IOException("Exception thrown in receiveFromServer: " + e);
                        }

                    } catch (Exception e) {
                        System.out.println("Error while receiving packet: " + e);
                        System.exit(1);
                    }
                    try {
                        updateGameBoard();
                        notifySubs();
                        lastDirection = direction;
                    } catch (Exception e) {
                        System.out.println("Error while modifying game state" + e);
                        System.exit(1);
                    }
                } else if (messageType == 1) {
                    // received an ack
                    long ackTime = bb.getLong();
                    long rtt = System.currentTimeMillis() - ackTime;

                    csvLogger.log("Client", 1, rtt);

                    lastRtt = rtt;

                    System.out.println("RTT From Server: " + rtt);
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }

    void updateGameBoard() {
        try {
            int rows = grid.length;
            int cols = grid[0].length;

            ByteBuffer buffer = ByteBuffer.wrap(receive);

            // just consume these
            int type = buffer.getInt();
            long timer = buffer.getLong();

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (buffer.remaining() >= 4) {
                        // Read 4 bytes and convert to int
                        int value = buffer.getInt();
                        grid[i][j] = value;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error while reading data: " + e);
            System.exit(1);
        }
    }

    private void tellServer() {
        // send to server
        ByteBuffer bb = ByteBuffer.allocate(16);
        bb.putInt(0); // a normal message
        bb.putLong(System.currentTimeMillis());
        bb.putInt(direction.ordinal());

        buf = bb.array();

        try {
            DatagramPacket send = new DatagramPacket(buf, buf.length, ip, serverPort);
            mysocket.send(send);
        } catch (Exception e) {
            System.out.println("Exception thrown when sending direction " + e);
            System.exit(1);
        }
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
        try {
            subscriber.notified();
        } catch (Exception e) {
            System.out.println("Exception thrown when notifying subs: " + e);
            System.exit(1);
        }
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

        // send initial position? and direction?
        tellServer();
    }
}
