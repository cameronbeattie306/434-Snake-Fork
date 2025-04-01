#!/bin/bash

# Set JavaFX path

JAVAFX_PATH="src/javafx-sdk-21/lib"


# Run the JavaFX application with arguments
java --module-path "$JAVAFX_PATH" --add-modules ALL-MODULE-PATH -cp . src.com.example.cmpt434project.Main "$@"
