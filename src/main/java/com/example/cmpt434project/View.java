package com.example.cmpt434project;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class View extends StackPane implements Subscriber {
    private GameStateModel model;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private boolean gameOverDisplayed = false;

    public View() {
        this.canvas = new Canvas(800, 800);
        this.gc = canvas.getGraphicsContext2D();

        Platform.runLater(() -> {
            canvas.requestFocus();
        });

        this.getChildren().add(canvas);
    }

    public void setModel(GameStateModel m) {
        this.model = m;
    }

    @Override
    public void notified() {
        if (!model.isGameOver()) {
            draw();
        }

        if (model.isGameOver() && !gameOverDisplayed) {
            gameOverDisplayed = true;
            showFinalStateThenGameOver();
        }
    }

    public void setupEvents(Controller c) {
        canvas.setOnKeyPressed(c::handleKeyPressed);
    }

    private void draw() {
        int[][] grid = model.getGrid();
        int cellSize = 20;

        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] > 0) {
                    gc.setFill(getSnakeColor(grid[y][x]));
                    gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                } else if (grid[y][x] == -1) {
                    gc.setFill(Color.RED);
                    gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                } else { // Empty space
                    gc.setStroke(Color.GRAY);
                    gc.strokeRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }
    }

    private Color getSnakeColor(int playerNumber) {
        return switch (playerNumber % 6) {
            case 0 -> Color.DARKCYAN;
            case 1 -> Color.ORANGE;
            case 2 -> Color.TEAL;
            case 3 -> Color.PURPLE;
            case 4 -> Color.YELLOW;
            case 5 -> Color.MAGENTA;
            default -> Color.GRAY;
        };
    }

    private void showFinalStateThenGameOver() {
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(event -> showGameOver());
        pause.play();
    }

    private void showGameOver() {
        gc.setFill(Color.BLACK);
        gc.setFont(new Font("Arial", 30));
        gc.fillText("GAME OVER!", canvas.getWidth() / 2 - 75, canvas.getHeight() / 2);
    }
}
