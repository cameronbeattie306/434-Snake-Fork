package com.example.cmpt434project;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Controller {
    Model model;
    Controller(){}

    public void setModel(Model model){
        this.model = model;
    }

    public void handleKeyPressed(KeyEvent keyEvent) {

        KeyCode key = keyEvent.getCode();
        switch (key) {
            case LEFT:
                if(model.directions[0] != Model.Directions.RIGHT) {
                    if(model.lastDirections[0] != Model.Directions.RIGHT){
                        model.directions[0] = (Model.Directions.LEFT);
                    }
                }
                break;
            case RIGHT:
                if(model.directions[0] != Model.Directions.LEFT) {
                    if(model.lastDirections[0] != Model.Directions.LEFT){
                        model.directions[0] = (Model.Directions.RIGHT);
                    }
                }
                break;
            case UP:
                if(model.directions[0] != Model.Directions.DOWN) {
                    if(model.lastDirections[0] != Model.Directions.DOWN){
                        model.directions[0] = (Model.Directions.UP);
                    }
                }
                break;
            case DOWN:
                if(model.directions[0] != Model.Directions.UP) {
                    if(model.lastDirections[0] != Model.Directions.UP){
                        model.directions[0] = (Model.Directions.DOWN);
                    }
                }
                break;
                /* player 2 */
            case A:
                if(model.directions[1] != Model.Directions.RIGHT) {
                    if(model.lastDirections[1] != Model.Directions.RIGHT){
                        model.directions[1] = (Model.Directions.LEFT);
                    }
                }
                break;
            case D:
                if(model.directions[1] != Model.Directions.LEFT) {
                    if(model.lastDirections[1] != Model.Directions.LEFT){
                        model.directions[1] = (Model.Directions.RIGHT);
                    }
                }
                break;
            case W:
                if(model.directions[1] != Model.Directions.DOWN) {
                    if(model.lastDirections[1] != Model.Directions.DOWN){
                        model.directions[1] = (Model.Directions.UP);
                    }
                }
                break;
            case S:
                if(model.directions[1] != Model.Directions.UP) {
                    if(model.lastDirections[1] != Model.Directions.UP){
                        model.directions[1] = (Model.Directions.DOWN);
                    }
                }
                break;
        }
    }
}
