package com.example.cmpt434project;

import javafx.application.Platform;
import javafx.geometry.Point2D;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.*;

public class Peer implements GameStateModel {

    int port;
    Direction direction;
    Direction lastDirection;
    DatagramSocket socket;
    byte[] buf;
    int[][] gameBoard = new int[40][40];
    Subscriber subscriber;
    LinkedList<Point2D> mySnake;
    HashMap<Integer, LinkedList<Point2D>> otherSnakes;
    HashMap<Integer, Direction> peerDirections;
    HashMap<Integer, InetAddress> peerIps;
    boolean isDead = false;
    boolean actuallyDead = false;
    List<Integer> peerPorts;
    Point2D eatenApple;
    HashSet<Point2D> apples;
    Random random;
    CSVInput csvLogger;
    long lastRtt;
    String mode = "Peer";

    /*Constructor to start peer*/
    public Peer(int port, List<String> ips, List<Integer> ports) {

        this.port = port;
        this.direction = Direction.RIGHT;
        this.lastDirection = Direction.RIGHT;

        mySnake = new LinkedList<>();
        mySnake.add(new Point2D(0, 0)); //spawn every player in the corner

        otherSnakes = new HashMap<>();
        peerDirections = new HashMap<>();
        peerIps = new HashMap<>();
        peerPorts = ports;

        apples = new HashSet<>();
        random = new Random(4);

        csvLogger = new CSVInput("Peer-" + port);

        try {
            socket = new DatagramSocket(port);
            buf = new byte[1024];
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
        //get all the ips to put into a list
        for (int i = 0; i < ips.size(); i++) {
            try {
                InetAddress ip = InetAddress.getByName(ips.get(i));
                int portNum = ports.get(i);
                peerIps.put(portNum, ip);
            } catch (UnknownHostException e) {
                throw new RuntimeException(e);
            }
        }
        spawnApple();
    }
    /*Starts the peer functions to run*/
    public void start() {
        new Thread(this::peerListner).start();
        new Thread(this::runGameClock).start();
    }

    /*A ticking game clock to update the state of the game and log results*/
    protected void runGameClock() {
        int timeInterval = 250;
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                move();
                sendUpdate();
                csvLogger.log(mode, 1, lastRtt);
            }
        }, 0, timeInterval);
    }

    /*A function to move the snakes*/
    private void move() {
        Point2D head = mySnake.getFirst();
        Point2D newHead = head;

        //Updating snake location
        if (!isDead) {
            switch (direction) {
                case LEFT:
                    newHead = newHead.add(-1, 0);
                    break;
                case RIGHT:
                    newHead = newHead.add(1, 0);
                    break;
                case UP:
                    newHead = newHead.add(0, -1);
                    break;
                case DOWN:
                    newHead = newHead.add(0, 1);
                    break;
            }

            // check for collisions with other snakes
            double x = newHead.getX();
            double y = newHead.getY();

            // collision with other
            for (Map.Entry<Integer, LinkedList<Point2D>> entry : otherSnakes.entrySet()) {
                if (entry.getValue().contains(newHead)) {
                    isDead = true;
                    return;
                }
            }

            // wall collsion
            if (x < 0 || x >= gameBoard[0].length || y < 0 || y >= gameBoard.length) {
                // kill the snake
                isDead = true;
                return;
            }

            // self collision
            if (mySnake.contains(newHead)) {
                isDead = true;
                return;
            }

            mySnake.addFirst(newHead);

            //Eat the apple, spawn another
            if (apples.contains(newHead)) {
                apples.remove(newHead);
                eatenApple = newHead;
                spawnApple();
            } else {
                mySnake.removeLast();
            }

            //everymove update the game
            updateGrid();
            notifySubs();
            lastDirection = direction;
        }
    }

    /* This function updates the game grid
    Gets location of the Peers snake
    Gets Location of the peers apple
     */
    public void updateGrid() {
        for (int i = 0; i < gameBoard.length; i++) {
            for (int j = 0; j < gameBoard[0].length; j++) {
                gameBoard[i][j] = 0; // Reset to empty state
            }
        }
        //get snake location
        for (int i = 0; i < mySnake.size(); i++) {
            Point2D p = mySnake.get(i);
            int x = (int) p.getX();
            int y = (int) p.getY();
            gameBoard[y][x] = port;
        }

        //get other snakes locations
        for (Map.Entry<Integer, LinkedList<Point2D>> entry : otherSnakes.entrySet()) {
            LinkedList<Point2D> othaSnake = entry.getValue();
            for (int i = 0; i < othaSnake.size(); i++) {
                Point2D p = othaSnake.get(i);
                int x = (int) p.getX();
                int y = (int) p.getY();
                gameBoard[y][x] = entry.getKey();
            }
        }
        //get the apple location
        for (Point2D apple : apples) {
            int x = (int) apple.getX();
            int y = (int) apple.getY();
            gameBoard[y][x] = -1; // Apple representation
        }
    }

    /*This function is to spawn the apple wherever needed*/
    protected void spawnApple() {
        int x, y;
        do {
            x = random.nextInt(gameBoard[0].length);
            y = random.nextInt(gameBoard.length);
        } while (gameBoard[y][x] != 0);
        apples.add(new Point2D(x, y));

        // should update apple positions
        sendUpdate();
    }

    /*This function sends an update to ALL peers about
    The direction of the snake and location
    The acks to each peer
     */
    void sendUpdate() {
        if (!actuallyDead) {
            ByteBuffer bb = ByteBuffer.allocate(2052);
            bb.putInt(0); // Normal Message
            bb.putLong(System.currentTimeMillis());
            bb.putInt(direction.ordinal());
            bb.putInt(mySnake.size()); // number of snake parts

            for (int i = 0; i < mySnake.size(); i++) {
                Point2D snake = mySnake.get(i);
                bb.putInt((int) snake.getX());
                bb.putInt((int) snake.getY());
            }

            // eaten apple
            if (eatenApple != null) {
                bb.putDouble(eatenApple.getX());
                bb.putDouble(eatenApple.getY());
            } else {
                bb.putDouble(-1);
                bb.putDouble(-1);
            }

            bb.putInt(apples.size()); // number of apples
            //get apple location
            for (Point2D apple : apples) {
                bb.putInt((int) apple.getX());
                bb.putInt((int) apple.getY());
            }

            //send the direction packet
            byte[] directions = bb.array();
            for (int i = 0; i < peerPorts.size(); i++) {
                int portNum = peerPorts.get(i);

                if (portNum == port) continue;
                try {
                    DatagramPacket p = new DatagramPacket(directions, directions.length, peerIps.get(portNum), portNum);
                    socket.send(p);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            if (isDead) {
                actuallyDead = true;
            }
        }
    }

    /*This is a constant listener that is taking in
    The snakes location from all peers
    The acks of all the snakes
     */
    private void peerListner() {
        byte[] info = new byte[2052];

        while (true) {
            try {
                //recieve info
                DatagramPacket p = new DatagramPacket(info, info.length);
                socket.receive(p);

                //recieve ack
                ByteBuffer bb = ByteBuffer.wrap(p.getData());
                int messageType = bb.getInt(); // did we receive an ack or normal message?
                if (messageType == 0) {
                    long timer = bb.getLong();

                    try {
                        // SENDING ACK
                        ByteBuffer ack = ByteBuffer.allocate(12);
                        ack.putInt(1); // sending an ack
                        ack.putLong(timer);
                        byte[] ackBytes = ack.array();
                        DatagramPacket ackpack = new DatagramPacket(
                                ackBytes, ackBytes.length, p.getAddress(), p.getPort()
                        );
                        socket.send(ackpack);

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    //get snake direction and location
                    int direction = bb.getInt();
                    int length = bb.getInt();

                    LinkedList<Point2D> snake = new LinkedList<>();

                    for (int i = 0; i < length; i++) {
                        int x = bb.getInt();
                        int y = bb.getInt();
                        snake.add(new Point2D(x, y));
                    }

                    Point2D peerEaten = new Point2D(bb.getDouble(), bb.getDouble());

                    //apple location being recieved
                    int Allapples = bb.getInt();
                    HashSet<Point2D> peerApples = new HashSet<>();
                    for (int i = 0; i < Allapples; i++) {
                        int x = bb.getInt();
                        int y = bb.getInt();

                        Point2D peerApple = new Point2D(x, y);
                        if (!peerApple.equals(eatenApple)) {
                            peerApples.add(peerApple);
                        }
                    }
                    // peer apples may have apples we have already seen...

                    apples.removeIf(a -> a.getX() == peerEaten.getX() && a.getY() == peerEaten.getY());

                    peerApples.forEach(apple -> {
                        apples.add(apple);
                    });

                    int peerPort = p.getPort();
                    Direction otherDir = Direction.values()[direction];

                    //update lists and game states
                    peerDirections.put(peerPort, otherDir);
                    otherSnakes.put(peerPort, snake);
                    peerIps.put(peerPort, p.getAddress());

                    updateGrid();
                    notifySubs();
                } else if (messageType == 1) {
                    // Receive an ACK
                    long ackTime = bb.getLong();

                    long rtt = System.currentTimeMillis() - ackTime;
                    lastRtt = rtt;
                    System.out.println("RTT From Peer:" + rtt);
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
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
    public void notifySubs() {
        try {
            Platform.runLater(() -> {
                subscriber.notified();
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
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

        if (isDead) {
            isDead = false;
            actuallyDead = false;
            mySnake = new LinkedList<>();
            mySnake.add(new Point2D(0, 0));
            move();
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