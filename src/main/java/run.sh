#!/bin/bash

# Set JavaFX path

JAVAFX_PATH="javafx-sdk-21.0.2/lib"


# Run the JavaFX application with arguments
java --module-path "$JAVAFX_PATH" --add-modules ALL-MODULE-PATH -cp . com.example.cmpt434project.Main "$@"
