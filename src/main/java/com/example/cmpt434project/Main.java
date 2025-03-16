package com.example.cmpt434project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.w3c.dom.ls.LSOutput;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Main extends Application {


    @Override
    public void start(Stage stage) throws IOException {
        String ip = null;
        int port = 0;
        List<Integer> ports = new ArrayList<>();
        List<String> args = getParameters().getRaw();

        // TODO: input checking
        // if mode == server, should just have port
        // if mode == client, should have port, and serverport
        // if mode == peer, should have port and a list of ports for the number of players

        String mode = args.get(0);

        if (!mode.equals("local")) {
            port = Integer.parseInt(args.get(1));
        }

        if (mode.equals("peer") || mode.equals("client")) {
            ip = args.get(2);
            // getting list of ports
            for(int i = 3; i < args.size(); i++){
                ports.add(Integer.parseInt(args.get(i)));
            }
        }

        MainUI root = new MainUI(mode, ip, port, ports);
        Scene scene = new Scene(root);

        stage.setTitle("Snake!!");
        stage.setScene(scene);

        // if server, dont need to display
        if(!mode.equals("server")){
            stage.show();
        }
    }

    /*
    * Args
    *   mode: peer, client, server
    *   port
    *   port(s) to send to
    *   might need numPlayers
    */
    public static void main(String[] args) {

        // TODO actual input checking
        if(args.length < 1){
            System.out.println("Usage: Main mode myPort <portsToConnect>");
            System.out.println("Modes can be 'local', 'server', 'client', or 'peer'");
        }

        launch(args);
    }
}