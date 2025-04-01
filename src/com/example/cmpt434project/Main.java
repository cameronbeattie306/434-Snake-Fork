package com.example.cmpt434project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Main extends Application {

    LinkedList<Integer> seenPorts = new LinkedList<>();

    /*
     * Args
     *   mode: peer, client, server
     *   port
     *   port(s) to send to
     */
    public static void main(String[] args) {

        // TODO actual input checking
        if (args.length < 1) {
            System.out.println("Usage: Main mode myPort <portsToConnect>");
            System.out.println("Modes can be 'local', 'server', 'client', or 'peer'");
        }

        launch(args);
    }

    public void checkPort(String port) {
        try {
            int numPort = Integer.parseInt(port);
            if (numPort < 1024 || numPort > 65535) {
                System.out.println("Ensure ports are between 1024 and 65535.");
                System.out.println("If you are on the universities Linux machines" +
                        " please ensure ports are between 30000 and 40000");
                System.exit(1);
            }
            if (seenPorts.contains(numPort)) {
                System.out.println("You may not have duplicate ports.");
                System.exit(1);
            }
            seenPorts.add(numPort);
        } catch (Exception e) {
            System.out.println("Error when parsing ports");
            System.exit(1);
        }
    }

    public void checkIP(String ip) {
        try {
            InetAddress.getByName(ip); // Throws exception if invalid
        } catch (UnknownHostException e) {
            System.out.println("Ensure you are providing a valid IP address.");
            System.exit(1);
        }
    }

    @Override
    public void start(Stage stage) throws IOException {
        List<Integer> ports = new ArrayList<>();
        List<String> ips = new ArrayList<>();
        List<String> args = getParameters().getRaw();

        String mode = args.get(0);

        switch (mode) {
            case "peer":
                if (args.size() < 4 || (args.size() - 2) % 2 != 0) {
                    System.out.println("Usage: ./run.sh peer myPort IP1 port1 ...");
                    System.exit(1);
                }
                for (int i = 1; i < args.size(); i++) {
                    if (i % 2 == 0) {
                        checkIP(args.get(i));
                        ips.add(args.get(i));
                    } else {
                        checkPort(args.get(i));
                        ports.add(Integer.parseInt(args.get(i)));
                    }
                }
                break;
            case "client", "guest":
                if (args.size() != 4) {
                    System.out.println("Usage: ./run.sh " + mode + " myPort " +
                            (mode.equals("client") ? "serverIP serverPort" : "hostIP hostPort"));
                    System.exit(1);
                }
                // my port
                checkPort(args.get(1));
                ports.add(Integer.parseInt(args.get(1)));

                // ip to connect
                checkIP(args.get(2));
                ips.add(args.get(2));

                // port to connect
                checkPort(args.get(3));
                ports.add(Integer.parseInt(args.get(3)));
                break;
            case "server", "host":
                if (args.size() != 2) {
                    System.out.println("Usage: ./run.sh " + mode + " myPort");
                    System.exit(1);
                }
                checkPort(args.get(1));
                ports.add(Integer.parseInt(args.get(1)));
                break;
            default:
                System.out.println("Pick a mode");
                System.exit(1);
                break;
        }


        MainUI root = new MainUI(mode, ips, ports);
        Scene scene = new Scene(root);

        stage.setTitle("Snake!!");
        stage.setScene(scene);

        // if server, dont need to display
        if (!mode.equals("server")) {
            stage.show();
        }
    }
}