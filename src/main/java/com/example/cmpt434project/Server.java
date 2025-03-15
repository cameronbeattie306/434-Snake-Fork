package com.example.cmpt434project;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;

public class Server {
    // needs state, direction buffer for each snake
    DatagramSocket socket;
    int port;

    /* maps port to direction */
    HashMap<Integer, Direction> directions;

    int[][] gameBoard;

    Server(int port){
        this.port = port;

        gameBoard = new int[40][40];
        directions = new HashMap<>();
    }

    // uses directions to modify the gamestate
    public void handleMove(){

    }

    // sends game state to clients
    public void updatePositions(){

    }

    private void startSocket(int port){
        try{
            byte[] receive = new byte[1024];

            socket = new DatagramSocket(port);

            System.out.println("Server listening on port " + port);


            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receive, receive.length);
                socket.receive(receivePacket);

                String message = new String(receivePacket.getData(), 0, receivePacket.getLength());
                System.out.println("Received: " + message + " from " + receivePacket.getPort());

                try{
                    Direction direction = Direction.valueOf(message);
                    directions.put(receivePacket.getPort(), direction);
                } catch(Exception e){
                    System.out.println("Exception thrown when getting direction" + e.toString());
                }


                receive = new byte[1024];
            }
        } catch (IOException e){
            System.out.println(e.toString());
        }
    }

    private void runGameClock(){
        int timeInterval = 250;
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run(){
                handleMove();
                updatePositions();
            }
        }, 0, timeInterval);
    }

    public void start(){
        new Thread(()->startSocket(port)).start();

        new Thread(()->runGameClock()).start();

    }
}
