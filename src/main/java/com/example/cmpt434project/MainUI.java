package com.example.cmpt434project;

import javafx.scene.layout.StackPane;

import java.util.List;

public class MainUI extends StackPane {
    MainUI(String mode, int port, List<Integer> ports){
        // TODO get sockets
        if(mode.equals("server")){
            // setup server
        }
        if(mode.equals("client")){
            // set up client
        }
        if(mode.equals("peer")){
            // setup peer
        }


        View view = new View();
        Controller controller = new Controller();
        Model model = new Model();
        GameLoop gameLoop = new GameLoop();

        gameLoop.setModel(model);
        controller.setModel(model);

        view.setModel(model);
        view.setupEvents(controller);

        model.addSubscriber(view);

        model.notifySubs();

        gameLoop.start();
        this.getChildren().add(view);
    }
}
