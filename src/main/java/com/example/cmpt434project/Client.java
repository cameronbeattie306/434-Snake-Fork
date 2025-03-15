package com.example.cmpt434project;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Client implements GameStateModel{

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

    DatagramSocket serverSocket;
    DatagramPacket receivePacket = null;
    byte[] receive; // game board we receive

    private final int gameW = 40;
    private final int gameH = 40;
    private int[][] grid = new int[gameW][gameH];

    public Client(int port, int serverPort){
        this.port = port;
        this.serverPort = serverPort;

        setupSockets();
    }

    private void setupSockets(){
        try {
            mysocket = new DatagramSocket(port);
            ip = InetAddress.getLocalHost();
            buf = new byte[1024];

            serverSocket = new DatagramSocket(serverPort);
            receive = new byte[gameH*gameW*4];
        } catch(Exception e){
            System.out.println("Exception thrown " + e.toString());
        }
    }

    /* Receives from server in a loop and updates the game board */
    private void receiveFromServer(){
        while(true){
            try {
                receivePacket = new DatagramPacket(receive, receive.length);
                mysocket.receive(receivePacket);

                System.out.println("Received from server");

                updateGameBoard();
            } catch (Exception e){
                System.out.println("Error while receiving " + e);
            }
        }
    }

    void updateGameBoard(){
        // every byte is an int representing a port for who a cell belongs to.

    }


    private void updateDirection(Direction direction){
        this.direction = direction;

        // send to server
        buf = direction.toString().getBytes();

        try {
            DatagramPacket send = new DatagramPacket(buf, buf.length, ip, serverPort);
            mysocket.send(send);
        } catch(Exception e){
            System.out.println("Exception thrown when sending direction " + e);
        }
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public int[][] getGrid() {
        return new int[0][0];
    }

    @Override
    public void addSubscriber(Subscriber s) {

    }

    @Override
    public void notifySubs() {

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
    }

    @Override
    public void setLastDirection(int index, Direction d) {
        lastDirection = d;
    }
}
