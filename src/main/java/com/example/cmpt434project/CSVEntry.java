package com.example.cmpt434project;

public class CSVEntry {
    String mode;
    long RTT;
    int sendTime;
    CSVEntry(String mode, long RTT, int sendTime){
        this.mode = mode;
        this.RTT = RTT;
        this.sendTime = sendTime;
    }

    public String toString(){
        return new String(this.mode + "," + this.RTT + "," + this.sendTime);
    }
}
