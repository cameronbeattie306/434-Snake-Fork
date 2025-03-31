package com.example.cmpt434project;

import javafx.scene.layout.StackPane;

import java.util.List;

public class MainUI extends StackPane {
    MainUI(String mode, List<String> ips, List<Integer> ports){
        // TODO get sockets
        View view;
        Controller controller;
        LocalModel model;
        GameLoop gameLoop;
        System.out.println(mode);

        switch(mode){
            case "server":
                // setup server
                Server server = new Server(ports.get(0));
                server.start();
                break;
            case "client", "guest":
                // set up client
                Client client = new Client(ports.get(0), ips.get(0), ports.get(1));
                view = new View();
                controller = new Controller(false);
                view.setModel(client);

                controller.setModel(client);
                client.setSubscriber(view);

                client.start();

                view.setupEvents(controller);
                this.getChildren().add(view);

                break;
            case "peer":
                System.out.println("IN PEER");
                Peer peer = new Peer(ports.get(0), ips, ports.subList(1, ports.size()));


                view = new View();
                controller = new Controller(false);
                //gameLoop = new GameLoop();

                controller.setModel(peer);
                view.setModel(peer);
                peer.setSubscriber(view);

                view.setupEvents(controller);
                this.getChildren().add(view);

                peer.start();
                peer.notifySubs();

                //gameLoop.start();

                controller.setDirectionUpdates(peer::sendUIUpdates);



                // setup peer
                break;
            case "host":
                // client but with server functionality
                Host host = new Host(ports.get(0));
                view = new View();
                view.setModel(host);

                controller = new Controller(false);

                controller.setModel(host);
                host.setSubscriber(view);

                host.start();
                host.notifySubs();

                view.setupEvents(controller);
                this.getChildren().add(view);

                break;
            case "local":
                // set up to play locally

                view = new View();
                controller = new Controller(true);
                model = new LocalModel();
                gameLoop = new GameLoop();

                gameLoop.setModel(model);
                controller.setModel(model);

                view.setModel(model);
                view.setupEvents(controller);

                model.setSubscriber(view);

                model.notifySubs();

                gameLoop.start();
                this.getChildren().add(view);
                break;
            default:
                System.out.println("Mode not available");
                System.exit(1);
                break;
        }
    }
}
