package com.example.cmpt434project;

import java.util.Timer;
import java.util.TimerTask;

public class GameLoop {
    Model model;
    GameLoop(){

    }

    public void setModel(Model model){
        this.model = model;
    }

    public void start(){
        int timeInterval = 500;

        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run(){
                model.move(false);
            }
        }, 0, timeInterval);
    }
}
