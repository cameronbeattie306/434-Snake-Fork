package com.example.cmpt434project;

import javafx.scene.layout.StackPane;

public class MainUI extends StackPane {
    MainUI(){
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
