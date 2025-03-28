package com.example.cmpt434project;

import javafx.geometry.Point2D;

import java.awt.*;
import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.List;

public class Peer implements GameStateModel {
    int port;
    DatagramSocket socket;
    Direction direction;
    Direction lastDirection;

    private List<Integer> peers;
    private String ip;
    private List<String> ips;
    int[][] gameBoard;

    HashMap<Integer, Direction> directions;
    private HashMap<Integer, LinkedList<Point2D>> snakes;
    private HashSet<Point2D> apples;
    private HashMap<Integer, Boolean> isAlive;

    private Random random;

    private final int gameW = 40;
    private final int gameH = 40;
    private int[][] grid = new int[gameW][gameH];

    Subscriber subscriber;

    public Peer(int port, List<String> ips, List<Integer> peers ) {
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
        snakes.put(port, new LinkedList<>());
        snakes.get(port).add(new Point2D(0,0));
        isAlive.put(port, true);
        directions.put(port, Direction.UP);

        sendUpdate(directions.get(port));

        new Thread(()->listenUpdate()).start();
        new Thread(()->runGameClock()).start();
        new Thread(()->ackListener()).start();
    }

    public void sendUpdate(Direction d){
        long timer = System.currentTimeMillis();
        ByteBuffer bb = ByteBuffer.allocate(12);
        bb.putInt(d.ordinal());
        bb.putLong(timer);
        byte[] directions = bb.array();



        int i = 0;
        for(int peerPorts : peers) {
            try {
                DatagramPacket packet = new DatagramPacket(directions, directions.length, InetAddress.getByName(ips.get(i)), peerPorts);
                socket.send(packet);

                for(i = 0; i < 40; i++){
                    for(int j = 0; j < 40; j++) {
                        System.out.print(grid[i][j]);
                    }
                    System.out.println("");
                }

                System.out.println("Direction " + directions + "to: " + peerPorts);
                System.out.println("bytes recived by Server: " + directions.length); //for byte sending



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
        while (true) {
            try {
                DatagramPacket packet = new DatagramPacket(receive, receive.length);
                socket.receive(packet);

                ByteBuffer bb = ByteBuffer.wrap(packet.getData());
                int direction = bb.getInt();
                long ackTimer = bb.getLong();
                int portid = packet.getPort();


                //get the ACK Timestamp and send
                ByteBuffer ack = ByteBuffer.allocate(8);
                ack.putLong(ackTimer);
                byte[] ackerBytes = ack.array();
                DatagramPacket ackPack = new DatagramPacket(ackerBytes, ackerBytes.length, packet.getAddress(), packet.getPort());
                socket.send(ackPack);


                Direction recieved_d = Direction.values()[direction];

                //if directions are sent by new player
                if(!snakes.containsKey(portid)){
                    System.out.println("New Challenger has Appeared " + portid);
                    snakes.put(portid, new LinkedList<>());
                    snakes.get(portid).add(new Point2D(0,0));
                    isAlive.put(portid, true);
                    directions.put(portid, recieved_d);
                }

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
        HashMap<Integer, Point2D> newHeads = new HashMap<>();
        HashSet<Integer> grow = new HashSet<>();  // Ensure growFlags is reset for each player

        HashSet<Point2D> occupiedPositions = new HashSet<>();
        HashSet<Integer> deadSnakes = new HashSet<>();

        for(Map.Entry<Integer, LinkedList<Point2D>> snake : snakes.entrySet()){
            occupiedPositions.addAll(snake.getValue());
        }

        for(Map.Entry<Integer, Direction> entry : directions.entrySet()){
            int player = entry.getKey();
            Direction direction = entry.getValue();

            LinkedList<Point2D> snake = snakes.get(player);

            if(!isAlive.getOrDefault(player, false)) continue;
            if (snake == null || snake.isEmpty()) continue;

            // Calculate new head position based on direction
            Point2D newHead = snake.getFirst();

            switch (direction) {
                case LEFT -> newHead = newHead.add(-1, 0);
                case RIGHT -> newHead = newHead.add(1, 0);
                case UP -> newHead = newHead.add(0, -1);
                case DOWN -> newHead = newHead.add(0, 1);
            }

            newHeads.put(player, newHead);

        }
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            int player = entry.getKey();
            if (!isAlive.get(player)) continue;

            Point2D movedHead = newHeads.get(player);

            int x = (int) movedHead.getX();
            int y = (int) movedHead.getY();

            // Wall Collision
            if (x < 0 || x >= gameBoard[0].length || y < 0 || y >= gameBoard.length) {
                deadSnakes.add(player);
                continue;
            }

            // Snake Self Collision (head collides with its own body)
            if (entry.getValue().contains(movedHead)) {
                deadSnakes.add(player);
                continue;
            }

            // Snake-to-Snake Collision (head collides with another snake's body)
            if (occupiedPositions.contains(movedHead)) {
                deadSnakes.add(player);
                continue;
            }

            // If the snake eats an apple
            if (apples.contains(movedHead)) {
                apples.remove(movedHead);
                grow.add(player); // Only the snake that eats the apple will grow
                spawnApple();  // Spawn a new apple
            }
        }

        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            int player = entry.getKey();
            if (!isAlive.get(player)) continue;

            if (deadSnakes.contains(player)) {
                isAlive.put(player, false);
                continue;
            }

            // Update snake positions
            entry.getValue().addFirst(newHeads.get(player));

            if (!grow.contains(player)) {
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

        if(apples.size() >= 4) return;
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

    private void ackListener(){
        byte[] ackBuf = new byte[8];

        while(true){
            try{
                DatagramPacket ack = new DatagramPacket(ackBuf, ackBuf.length);
                socket.receive(ack);
                ByteBuffer bb = ByteBuffer.wrap(ack.getData());

                long ackTime = bb.getLong();
                long rtt = System.currentTimeMillis() - ackTime;

                System.out.println("Ack Rec'd from " + ack.getPort() + " rtt: " +  rtt);
            } catch (IOException e) {
                System.out.println("failed to recieve" + e);
            }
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
        }
        catch(Exception e){
            System.out.println("Exception thrown when notifying subs: " + e);
            System.exit(1);
        }

    }

    @Override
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
        directions.put(port, d);
        System.out.println("NEW DIRECTION");
        sendUpdate(d);


    }

    @Override
    public void setLastDirection(int index, Direction d) {
        if(index == 0){

            lastDirection = d;
        }
    }

    @Override
    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;

    }
}








