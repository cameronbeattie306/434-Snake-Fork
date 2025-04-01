package com.example.cmpt434project;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.SimpleTimeZone;

public class CSVInput {

    private final String fileName;

    public CSVInput(String title) {
        title = title +"-" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        this.fileName = title + ".csv";


        try {
            FileWriter writer = new FileWriter(fileName, true);
            writer.write("mode,numberOfPlayers,rtt\n");
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public void log(String mode, int numberOfPlayers, double rtt) {

        try {

            FileWriter writer = new FileWriter(fileName, true);

            writer.write(mode + "," + numberOfPlayers + "," + rtt + "\n");
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

}
