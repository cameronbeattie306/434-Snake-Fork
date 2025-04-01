package com.example.cmpt434project;

import java.util.Timer;
import java.util.TimerTask;

public class GameLoop {
    LocalModel model;

    GameLoop() {
    }

    public void setModel(LocalModel model) {
        this.model = model;
    }

    public void start() {
        int timeInterval = 250;

        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                model.move();
            }
        }, 0, timeInterval);
    }
}
