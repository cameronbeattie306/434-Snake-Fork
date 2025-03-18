package com.example.cmpt434project;

import javafx.scene.layout.StackPane;

import java.util.List;

public class MainUI extends StackPane {
    MainUI(String mode, String ip, int port, List<Integer> ports){
        // TODO get sockets
        if(mode.equals("server")){
            // setup server
            Server server = new Server(port);
            server.start();
        }
        if(mode.equals("client")){
            // set up client
            Client client = new Client(port, ip, ports.get(0));
            View view = new View();
            Controller controller = new Controller(false);
            view.setModel(client);

            controller.setModel(client);
            client.setSubscriber(view);

            client.start();

            view.setupEvents(controller);
            this.getChildren().add(view);
        }
        if(mode.equals("peer")){
            Peer peer = new Peer(port, ip, ports);
            peer.start();

            View view = new View();
            Controller controller = new Controller(true);
            LocalModel model = new LocalModel();
            GameLoop gameLoop = new GameLoop();

            gameLoop.setModel(model);
            controller.setModel(model);

            view.setModel(model);
            view.setupEvents(controller);
            model.setSubscriber(view);

            model.notifySubs();

            gameLoop.start();

            controller.setDirectionUpdates(direction -> peer.sendUpdate(direction));

            this.getChildren().add(view);
            // setup peer
        }

        if(mode.equals("local")){
            // set up to play locally

            View view = new View();
            Controller controller = new Controller(true);
            LocalModel model = new LocalModel();
            GameLoop gameLoop = new GameLoop();

            gameLoop.setModel(model);
            controller.setModel(model);

            view.setModel(model);
            view.setupEvents(controller);

            model.setSubscriber(view);

            model.notifySubs();

            gameLoop.start();
            this.getChildren().add(view);
        }
    }
}
