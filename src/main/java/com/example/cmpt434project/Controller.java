package com.example.cmpt434project;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.function.Consumer;

public class Controller {
    GameStateModel model;
    private boolean local;

    //Peer-to-peer
    private Consumer<Direction> directionUpdates;

    Controller(boolean local){
        this.local = local;
    }

    public void setModel(GameStateModel model){
        this.model = model;
    }

    public void setDirectionUpdates(Consumer<Direction> directionUpdating){
        this.directionUpdates = directionUpdating;
    }

    public void handleKeyPressed(KeyEvent keyEvent) {

        //peer-to-peer updating variable
        Direction directionChange = null;

        KeyCode key = keyEvent.getCode();

        switch (key) {
            case LEFT:
                if (model.getDirections()[0] != Direction.RIGHT) {
                    if (model.getLastDirections()[0] != Direction.RIGHT) {
                        model.setDirection(0, Direction.LEFT);
                        directionChange = Direction.LEFT;

//                        //Peer-to-peer update
//                        if (directionChange != null) {
//                            model.setDirection(0, directionChange);
//                        }
//                        if (directionUpdates != null) {
//                            directionUpdates.accept(directionChange);
//                        }
                    }
                }
                break;
            case RIGHT:
                if (model.getDirections()[0] != Direction.LEFT) {
                    if (model.getLastDirections()[0] != Direction.LEFT) {
                        model.setDirection(0, Direction.RIGHT);
                        directionChange = Direction.RIGHT;

//                        //Peer-to-peer update
//                        if (directionChange != null) {
//                            model.setDirection(0, directionChange);
//                        }
//                        if (directionUpdates != null) {
//                            directionUpdates.accept(directionChange);
//                        }
                    }
                }
                break;
            case UP:
                if (model.getDirections()[0] != Direction.DOWN) {
                    if (model.getLastDirections()[0] != Direction.DOWN) {
                        model.setDirection(0, Direction.UP);
                        directionChange = Direction.UP;

                        //Peer-to-peer update
//                        if (directionChange != null) {
//                            model.setDirection(0, directionChange);
//                        }
//                        if (directionUpdates != null) {
//                            directionUpdates.accept(directionChange);
//                        }
                    }
                }
                break;
            case DOWN:
                if (model.getDirections()[0] != Direction.UP) {
                    if (model.getLastDirections()[0] != Direction.UP) {
                        model.setDirection(0, Direction.DOWN);
                        directionChange = Direction.DOWN;

//                        //Peer-to-peer update
//                        if (directionChange != null) {
//                            model.setDirection(0, directionChange);
//                        }
//                        if (directionUpdates != null) {
//                            directionUpdates.accept(directionChange);
//                        }
                    }
                }
                break;
            /* player 2 */
            case A:
                if (local) {
                    if (model.getDirections()[1] != Direction.RIGHT) {
                        if (model.getLastDirections()[1] != Direction.RIGHT) {
                            model.setDirection(1, Direction.LEFT);
                        }
                    }
                }
                break;
            case D:
                if (local) {
                    if (model.getDirections()[1] != Direction.LEFT) {
                        if (model.getLastDirections()[1] != Direction.LEFT) {
                            model.setDirection(1, Direction.RIGHT);
                        }
                    }
                }
                break;
            case W:
                if (local) {
                    if (model.getDirections()[1] != Direction.DOWN) {
                        if (model.getLastDirections()[1] != Direction.DOWN) {
                            model.setDirection(1, Direction.UP);
                        }
                    }
                }
                break;
            case S:
                if (local) {
                    if (model.getDirections()[1] != Direction.UP) {
                        if (model.getLastDirections()[1] != Direction.UP) {
                            model.setDirection(1, Direction.DOWN);
                        }
                    }
                }
                break;
        }



    }
}
