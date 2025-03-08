package com.example.cmpt434project;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Controller {
    Model model;
    Controller(){

    }

    public void setModel(Model model){
        this.model = model;
    }

    public void handleKeyPressed(KeyEvent keyEvent) {

        KeyCode key = keyEvent.getCode();
        switch (key) {
            case LEFT:
                if(model.direction != Model.Directions.RIGHT) {
                    model.direction = (Model.Directions.LEFT);
                }
                break;
            case RIGHT:
                if(model.direction != Model.Directions.LEFT) {
                    model.direction = (Model.Directions.RIGHT);
                }
                break;
            case UP:
                if(model.direction != Model.Directions.DOWN) {
                    model.direction = (Model.Directions.UP);
                }
                break;
            case DOWN:
                if(model.direction != Model.Directions.UP) {
                    model.direction = (Model.Directions.DOWN);
                }
                break;
        }
        System.out.println(model.direction.toString());
    }
}
