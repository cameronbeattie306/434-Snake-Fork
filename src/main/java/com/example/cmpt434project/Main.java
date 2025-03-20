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
        List<Integer> ports = new ArrayList<>();
        List<String> ips = new ArrayList<>();
        List<String> args = getParameters().getRaw();

        // TODO: input checking
        // if mode == server, should just have port
        // if mode == client, should have port, and serverport
        // if mode == peer, should have port and a list of ports for the number of players

        String mode = args.get(0);

        switch(mode){
            case "peer":
                for(int i = 1; i < args.size(); i++){
                    if(i % 2 == 0){
                        ips.add(args.get(i));
                    }
                    else{
                        ports.add(Integer.parseInt(args.get(i)));
                    }
                }
                break;
            case "client":
                // my port
                ports.add(Integer.parseInt(args.get(1)));

                // ip to connect
                ips.add(args.get(2));

                // port to connect
                ports.add(Integer.parseInt(args.get(3)));
                break;
            case "server":
                ports.add(Integer.parseInt(args.get(1)));
                break;
            case "host":
                break;
            case "guest":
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