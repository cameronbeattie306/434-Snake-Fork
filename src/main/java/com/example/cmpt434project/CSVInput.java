package com.example.cmpt434project;

import java.io.FileWriter;
import java.io.IOException;

public class CSVInput {

    private String fileName;

    public CSVInput(String fileName) {
        this.fileName = fileName;
        try {
            FileWriter writer = new FileWriter(fileName, true);
            if (new java.io.File(fileName).length() == 0) {
                writer.write("mode,numberOfPlayers,rtt\n");
            }
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public void log(String mode, int numberOfPlayers, double rtt) {

        try{

            FileWriter writer = new FileWriter(fileName, true);
            writer.write(mode + "," + numberOfPlayers + "," + rtt + "\n");
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

}
