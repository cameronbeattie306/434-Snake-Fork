package com.example.cmpt434project;

import javafx.geometry.Point2D;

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
    long lastRtt;
    /* maps port to direction */
    HashMap<Integer, Direction> directions;
    HashMap<Integer, InetAddress> ips;

    int[][] gameBoard;
    protected HashMap<Integer, LinkedList<Point2D>> snakes;
    protected HashSet<Point2D> apples = new HashSet<>();
    protected Random random;
    protected HashMap<Integer, Boolean> isAlive;
    protected HashMap<Integer, Boolean> shouldRespawn;

    Server(int port) {
        this.port = port;
        try {
            ip = InetAddress.getLocalHost();
        } catch (Exception e) {
            System.out.println("Could not get local host " + e);
        }
        gameBoard = new int[40][40];
        directions = new HashMap<>();
        snakes = new HashMap<>(); // TODO: new linked list of points on new port
        apples = new HashSet<>();
        random = new Random();
        isAlive = new HashMap<>();
        ips = new HashMap<>();
        shouldRespawn = new HashMap<>();

        spawnApple();
    }

    public void updateGrid() {
        for (int i = 0; i < gameBoard.length; i++) {
            for (int j = 0; j < gameBoard[0].length; j++) {
                gameBoard[i][j] = 0; // Reset to empty state
            }
        }

        for (Map.Entry<Integer, LinkedList<Point2D>> snake : snakes.entrySet()) {
            for (Point2D segment : snake.getValue()) {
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


        // Add all body segments of all snakes (alive or dead) to the occupied positions set
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            // Include both alive and dead snakes' body segments
            occupiedPositions.addAll(entry.getValue());
        }

        // Calculate the new heads' positions and check for collisions
        int i = 0;
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            if (!isAlive.get(entry.getKey())) continue;

            // Calculate new head position based on direction
            Point2D newHead = entry.getValue().getFirst();
            switch (directions.get(entry.getKey())) {
                case LEFT -> newHead = newHead.add(-1, 0);
                case RIGHT -> newHead = newHead.add(1, 0);
                case UP -> newHead = newHead.add(0, -1);
                case DOWN -> newHead = newHead.add(0, 1);
            }
            newHeads[i] = newHead;
            i++;
        }

        // Check for collisions (wall, self, and snake-to-snake collisions)
        i = 0;
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            if (!isAlive.get(entry.getKey())) continue;

            Point2D movedHead = newHeads[i];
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
                growFlags[i] = true;  // Only the snake that eats the apple will grow
                spawnApple();  // Spawn a new apple
            }
            i++;
        }

        // Update snakes and handle death
        i = 0;
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : snakes.entrySet()) {
            if (!isAlive.get(entry.getKey())) continue;

            if (deadSnakes.contains(entry.getKey())) {
                isAlive.put(entry.getKey(), Boolean.FALSE);
                shouldRespawn.put(entry.getKey(), Boolean.TRUE);
                continue;
            }

            // Update snake positions
            entry.getValue().addFirst(newHeads[i]);

            if (!growFlags[i]) {
                entry.getValue().removeLast();
            }
            i++;
        }
        updateGrid();
    }


    // sends game state to clients
    public void notifyClients() {
        /* need to send byte array of grid to each port */
        byte[] sendBytes = new byte[gameBoard.length * gameBoard[0].length * 4];

        ByteBuffer buffer = ByteBuffer.wrap(sendBytes);
        for (int[] row : gameBoard) {
            for (int value : row) {
                buffer.putInt(value);
            }
        }

        for (Map.Entry<Integer, Direction> entry : directions.entrySet()) {

            try {
                DatagramPacket send = new DatagramPacket(sendBytes, sendBytes.length, ips.get(entry.getKey()), entry.getKey());
                socket.send(send);

            } catch (Exception e) {
                System.out.println("Exception thrown when sending direction " + e);
            }
        }
    }

    protected void startSocket(int port) {
        try {
            byte[] receive = new byte[1024];
            socket = new DatagramSocket(port);

            System.out.println("Server listening on port " + port);

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receive, receive.length);
                socket.receive(receivePacket);

                // getting data
                ByteBuffer bb = ByteBuffer.wrap(receivePacket.getData());
                ByteBuffer ack = ByteBuffer.allocate(12);

                int msgtype = bb.getInt();

                // message
                if(msgtype == 0){
                    long timer = bb.getLong();

                    try {
                        // sending ack
                        ack.putLong(timer);
                        byte[] ackbytes = ack.array();
                        DatagramPacket ackPacket = new DatagramPacket(ackbytes, ackbytes.length, receivePacket.getAddress(), receivePacket.getPort());
                        socket.send(ackPacket);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                    int getdirection = bb.getInt();

                    Direction direction1 = Direction.values()[getdirection];
                    System.out.println("RECEIVED: " + direction1.toString());

                    System.out.println("Bytes recived by Server: " + receive.length);


                    try {
                        Direction direction = direction1;

                        // RECEIVED MESSAGE FROM NEW CLIENT
                        if (!directions.containsKey(receivePacket.getPort())) {
                            isAlive.put(receivePacket.getPort(), Boolean.TRUE);
                            snakes.put(receivePacket.getPort(), new LinkedList<>());
                            snakes.get(receivePacket.getPort()).add(new Point2D(0, 0));
                            ips.put(receivePacket.getPort(), receivePacket.getAddress());
                            shouldRespawn.put(receivePacket.getPort(), Boolean.FALSE);
                        }

                        // dead but gave input... RESPAWN >:)
                        if (shouldRespawn.get(receivePacket.getPort())) {
                            System.out.println("RESPAWN\n");
                            isAlive.put(receivePacket.getPort(), Boolean.TRUE);
                            snakes.put(receivePacket.getPort(), new LinkedList<>());
                            snakes.get(receivePacket.getPort()).add(new Point2D(0, 0));
                            shouldRespawn.put(receivePacket.getPort(), Boolean.FALSE);
                        }

                        directions.put(receivePacket.getPort(), direction);
                    } catch (Exception e) {
                        System.out.println("Exception thrown when getting direction: " + e.toString());
                    }
                    receive = new byte[1024];
                }
                // ack
                else if(msgtype == 1){

                }

            }
        } catch (IOException e) {
            System.out.println(e);
        }
    }

    protected boolean isOccupied(int x, int y) {
        for (LinkedList<Point2D> snake : snakes.values()) {
            if (snake.contains(new Point2D(x, y))) return true;
        }
        return apples.contains(new Point2D(x, y));
    }

    protected void spawnApple() {
        int x, y;
        do {
            x = random.nextInt(gameBoard[0].length);
            y = random.nextInt(gameBoard.length);
        } while (isOccupied(x, y));
        apples.add(new Point2D(x, y));
    }

    protected void runGameClock() {
        int timeInterval = 250;
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                move();
                notifyClients();
            }
        }, 0, timeInterval);
    }

    public void start() {
        new Thread(() -> startSocket(port)).start();
        new Thread(() -> ackListener());
        new Thread(this::runGameClock).start();

    }

    private void ackListener() {
        byte[] ackBuf = new byte[16];

        while (true) {

            try {
                DatagramPacket ack = new DatagramPacket(ackBuf, ackBuf.length);
                socket.receive(ack);


                ByteBuffer bb = ByteBuffer.wrap(ack.getData());
                int msgtype = bb.getInt();
                if(msgtype == 1) {
                    long ackTime = bb.getLong();

                    long rtt = System.currentTimeMillis() - ackTime;
                    lastRtt = rtt;
                    System.out.println("RTT From Server back to Client: " + rtt);
                }
            } catch (IOException e) {
                System.out.println("failed to recieve" + e);
                System.exit(1);
            }


        }
    }
}

