package com.example.cmpt434project;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.*;

public class Server {
    // needs state, direction buffer for each snake
    DatagramSocket socket;
    InetAddress ip;
    int port;

    /* maps port to direction */
    HashMap<Integer, Direction> directions;

    int[][] gameBoard;

    Server(int port){
        this.port = port;
        try {
            ip = InetAddress.getLocalHost();
        }catch(Exception e){
            System.out.println("Could not get local host " + e);
        }
        gameBoard = new int[40][40];
        directions = new HashMap<>();
    }

    // uses directions to modify the gamestate
    public void handleMove(){

    }

    // sends game state to clients
    public void updatePositions(){
        /* need to send byte array of grid to each port */
        byte[] sendBytes = new byte[gameBoard.length * gameBoard[0].length * 4];

        ByteBuffer buffer = ByteBuffer.wrap(sendBytes);
        for (int[] row : gameBoard) {
            for (int value : row) {
                buffer.putInt(value);
            }
        }

        for(Map.Entry<Integer, Direction> entry : directions.entrySet()){
            System.out.println("port: " + entry.getKey());
            System.out.println("direction: " + entry.getValue().toString());

            try {
                DatagramPacket send = new DatagramPacket(sendBytes, sendBytes.length, ip, entry.getKey());
                socket.send(send);
                System.out.println("SENT " + new String(sendBytes));
            } catch(Exception e){
                System.out.println("Exception thrown when sending direction " + e);
            }
        }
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
