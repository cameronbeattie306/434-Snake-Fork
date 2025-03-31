package com.example.cmpt434project;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;

public class Client implements GameStateModel {

    int port;
    int serverPort;
    long lastRtt;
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

        } catch (SocketException e) {
            System.out.println("Exception thrown when creating local socket " + e);
            System.exit(1);
        }
        catch(UnknownHostException e){
            System.out.println("Unknown host: " + e);
            System.exit(1);
        }
        catch(Exception e){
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
                long timer = bb.getLong();

                try {
                    ByteBuffer ackBuffer = ByteBuffer.allocate(12);
                    ackBuffer.putInt(1); // sending an ack
                    ackBuffer.putLong(timer);
                    byte[] ackbytes = ackBuffer.array();
                    DatagramPacket ackPacket = new DatagramPacket(ackbytes, ackbytes.length, receivePacket.getAddress(), receivePacket.getPort());
                    mysocket.send(ackPacket);
                }catch (IOException e){
                    throw new IOException("Exception thrown in receiveFromServer: " + e);
                }

            }
            catch(Exception e){
                System.out.println("Error while receiving packet: " + e);
                System.exit(1);
            }
            try{
                updateGameBoard();
                notifySubs();
                lastDirection = direction;
            } catch (Exception e) {
                System.out.println("Error while modifying game state" + e);
                System.exit(1);
            }
        }
    }

    void updateGameBoard() {
        try {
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
        }
        catch(Exception e){
            System.out.println("Error while reading data: " + e);
            System.exit(1);
        }
    }


    private void tellServer() {
        // send to server
        ByteBuffer bb = ByteBuffer.allocate(16);
        System.out.println("SENDING: " + direction + " = " + direction.ordinal());
        bb.putInt(0); // a normal message
        bb.putLong(System.currentTimeMillis());
        bb.putInt(direction.ordinal());

        buf = bb.array();

        try {
            DatagramPacket send = new DatagramPacket(buf, buf.length, ip, serverPort);
            System.out.println(ip.getHostAddress() + ":" + serverPort);
            System.out.println("bytes sent by client: " + buf.length);
            mysocket.send(send);
        } catch (Exception e) {
            System.out.println("Exception thrown when sending direction " + e);
            System.exit(1);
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
        try {
            subscriber.notified();
        }
        catch(Exception e){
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
        byte[] ackBuf = new byte[16];

        while (true) {

            try {
                DatagramPacket ack = new DatagramPacket(ackBuf, ackBuf.length);
                mysocket.receive(ack);

                ByteBuffer bb = ByteBuffer.wrap(ack.getData());
                long ackTime = bb.getLong();
                long rtt = System.currentTimeMillis() - ackTime;

                lastRtt = rtt;

                System.out.println("RTT From Server: " + rtt);




            } catch (IOException e) {
                System.out.println("failed to recieve" + e);
                System.exit(1);
            }


        }


    }
}
