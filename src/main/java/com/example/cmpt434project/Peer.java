package com.example.cmpt434project;

import javafx.geometry.Point2D;

import java.awt.*;
import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.List;

public class Peer {
    int port;
    DatagramSocket socket;

    private List<Integer> peers;
    private String ip;
    private List<String> ips;
    private boolean active = true;
    int[][] gameBoard;

    HashMap<Integer, Direction> directions;
    private HashMap<Integer, LinkedList<Point2D>> snakes;
    private HashSet<Point2D> apples;
    private HashMap<Integer, Boolean> isAlive;

    private Random random;

    public Peer(int port, List<String> ips, List<Integer> peers ){
        // TODO: need to use a list of ips to send to other devices
        try {
            this.socket = new DatagramSocket(port);
        } catch (SocketException e) {
            System.out.println("Socket Creation Failed " + e);
        }

        this.port = port;
        this.ips = ips;
        this.peers = peers;
        directions = new HashMap<>();
        snakes = new HashMap<>();
        apples = new HashSet<>();
        isAlive = new HashMap<>();
        random = new Random();
        gameBoard = new int[40][40];

    }

    public void start(){
        new Thread(()->listenUpdate()).start();
        new Thread(()->runGameClock()).start();
    }

    public void sendUpdate(Direction d){
        ByteBuffer bb = ByteBuffer.allocate(4);
        bb.putInt(d.ordinal());
        byte[] directions = bb.array();

        int i = 0;
        for(int peerPorts : peers) {
            try {
                DatagramPacket packet = new DatagramPacket(directions, directions.length, InetAddress.getByName(ips.get(i)), peerPorts);
                socket.send(packet);
                System.out.println("Direction " + directions + "to: " + peerPorts);

            } catch (UnknownHostException e) {
                System.out.println("Packet Sending Failed " + e);
            } catch (IOException e) { //Keeps erroring if I dont have it
                System.out.println("Packet Sending Failed " + e);
            }
            i++;
        }

    }

    public void listenUpdate() {
        byte[] receive = new byte[1024];
        while (active) {
            try {

                DatagramPacket packet = new DatagramPacket(receive, receive.length);
                socket.receive(packet);

                ByteBuffer bb = ByteBuffer.wrap(packet.getData());
                int direction = bb.getInt();
                int portid = packet.getPort();

                Direction recieved_d = Direction.values()[direction];
                directions.put(portid, recieved_d);

                System.out.println("Direction Recieved " + recieved_d + "to: " + portid);


            } catch (IOException e) {
                System.out.println("Packet Listening Failed " + e);
            }

        }
    }

    public void updateGrid() {
        for (int i = 0; i < gameBoard.length; i++) {
            for (int j = 0; j < gameBoard[0].length; j++) {
                gameBoard[i][j] = 0; // Reset to empty state
            }
        }

        for(Map.Entry<Integer, LinkedList<Point2D>> snake : snakes.entrySet()){
            for(Point2D segment : snake.getValue()){
                int x = (int) segment.getX();
                int y = (int) segment.getY();

                if (x >= 0 && x < gameBoard[0].length && y >= 0 && y < gameBoard.length) {
                    gameBoard[y][x] = snake.getKey();
//                    System.out.println(x + " " + y);
                }
            }
        }

        for (Point2D apple : apples) {
            int x = (int) apple.getX();
            int y = (int) apple.getY();
            gameBoard[y][x] = -1; // Apple representation
        }
    }


    public void move() {
        Point2D[] newHeads = new Point2D[snakes.size()];
        boolean[] growFlags = new boolean[snakes.size()];  // Ensure growFlags is reset for each player
        HashSet<Point2D> occupiedPositions = new HashSet<>();
        HashSet<Integer> deadSnakes = new HashSet<>();

        for(Map.Entry<Integer, Direction> entry : directions.entrySet()){
            int player = entry.getKey();
            Direction direction = entry.getValue();

            LinkedList<Point2D> snake = snakes.get(player);
            if (snake == null || snake.isEmpty()) continue;

            // Calculate new head position based on direction
            Point2D newHead = snake.getFirst();
            switch (directions.get(entry.getKey())) {
                case LEFT -> newHead = newHead.add(-1, 0);
                case RIGHT -> newHead = newHead.add(1, 0);
                case UP -> newHead = newHead.add(0, -1);
                case DOWN -> newHead = newHead.add(0, 1);
            }
            newHeads[player] = newHead;
        }
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            int player = entry.getKey();
            if (!isAlive.get(entry.getKey())) continue;

            Point2D movedHead = newHeads[player];
            int x = (int) movedHead.getX();
            int y = (int) movedHead.getY();

            // Wall Collision
            if (x < 0 || x >= gameBoard[0].length || y < 0 || y >= gameBoard.length) {
                deadSnakes.add(entry.getKey());
                continue;
            }

            // Snake Self Collision (head collides with its own body)
            if (entry.getValue().contains(movedHead)) {
                deadSnakes.add(entry.getKey());
                continue;
            }

            // Snake-to-Snake Collision (head collides with another snake's body)
            if (occupiedPositions.contains(movedHead)) {
                deadSnakes.add(entry.getKey());
                continue;
            }

            // If the snake eats an apple
            if (apples.contains(movedHead)) {
                apples.remove(movedHead);
                growFlags[player] = true;  // Only the snake that eats the apple will grow
                spawnApple();  // Spawn a new apple
            }
        }

        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            int player = entry.getKey();
            if (!isAlive.get(entry.getKey())) continue;

            if (deadSnakes.contains(entry.getKey())) {
                isAlive.put(player, Boolean.FALSE);
                continue;
            }

            // Update snake positions
            entry.getValue().addFirst(newHeads[player]);

            if (!growFlags[player]) {
                entry.getValue().removeLast();
            }
        }
        updateGrid();
    }

    private boolean isOccupied(int x, int y) {
        for (LinkedList<Point2D> snake : snakes.values()) {
            if (snake.contains(new Point2D(x, y))) return true;
        }
        return apples.contains(new Point2D(x, y));
    }

    private void spawnApple() {
        int x, y;
        do {
            x = random.nextInt(gameBoard[0].length);
            y = random.nextInt(gameBoard.length);
        } while (isOccupied(x, y));

        apples.add(new Point2D(x, y));
    }

    private void runGameClock(){
        int timeInterval = 250;
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run(){
                move();
            }
        }, 0, timeInterval);
    }





}








