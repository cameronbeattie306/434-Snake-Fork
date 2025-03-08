package com.example.cmpt434project;

import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import javax.swing.plaf.ColorUIResource;

public class View extends StackPane implements Subscriber {

    Canvas canvas;
    GraphicsContext gc;
    Model model;
    int cellSize = 20;

    Color[] snakeColours = {Color.GREEN, Color.ORANGE, Color.PURPLE, Color.TEAL};
    View(){
        canvas = new Canvas(800, 800);
        gc = canvas.getGraphicsContext2D();

        Platform.runLater(()->{
            canvas.requestFocus();
        });

        this.getChildren().add(canvas);
    }

    public void setModel(Model model){
        this.model = model;
    }

    public void setupEvents(Controller c){
        setOnKeyPressed(c::handleKeyPressed);
    }

    public void notified(){
        draw();
    }

    public void draw(){
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight()); // Clear canvas

        int[][] grid = model.getGrid(); // Assume you add a `getGrid()` method to `Model`

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == -1) { // Draw apple
                    gc.setFill(Color.RED);
                    gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize); // Use oval for apple
                } else if (grid[y][x] != 0) { // Snake segment
                    gc.setFill(snakeColours[grid[y][x]]);
                    gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                } else { // Empty space
                    gc.setStroke(Color.GRAY);
                    gc.strokeRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }
    }
}
