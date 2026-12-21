package com.example.test1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.lang.Integer;
import static java.lang.Integer.parseInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.io.File;

class NetworkPacket {
    public enum NetworkProtocol {
        ANY("any"),
        UDP("udp"),
        TCP("tcp"),
        ICMP("icmp");

        private String label;

        NetworkProtocol(String label) {
            this.label = label;
        }

        public String toString() {
            return label;
        }
    }
    private NetworkProtocol networkProtocol;
    private int sourcePort;
    private int destinationPort;
    private int[] sourceAddress;
    private int[] destinationAddress;
    private int sequenceNumber;
    private String data;
    private int TTL;
    private boolean flagPacketIsDropped;
    private boolean flagPacketIsSent;
    private boolean flagPacketIsReceived;
    private NetworkDevice nextNetworkDevice;


    NetworkPacket(NetworkProtocol nProtokol, int[] sAddress, int[] dAddress, int sPort, int dPort, String d) {
        networkProtocol = nProtokol;
        sourcePort = sPort;
        destinationPort = dPort;
        sourceAddress = sAddress;
        destinationAddress = dAddress;
        data = d;
        TTL=64;
        flagPacketIsDropped = false;
        flagPacketIsSent = false;
        flagPacketIsReceived = false;
        nextNetworkDevice=null;
    }

    // Геттеры и сеттеры
    NetworkProtocol getNetworkProtocol() { return networkProtocol; }
    public int getSourcePort() { return sourcePort; }
    public int getDestinationPort() { return destinationPort; }
    public int[] getSourceAddress() { return sourceAddress; }
    public int[] getDestinationAddress() { return destinationAddress; }
    public String getData() { return data; }
    int getSequenceNumber() {return sequenceNumber;}
    int getTTL() {return TTL;}
    boolean isDropped() {return flagPacketIsDropped;}
    boolean isSent() {return flagPacketIsSent;}
    boolean isReceived() {return flagPacketIsReceived;}
    NetworkDevice getNextNetworkDevice() {return nextNetworkDevice;}

    void setSequenceNumber(int sNumber) {sequenceNumber = sNumber;}
    void setTTL(int ttl) {TTL = ttl;}
    void setIsDropped(boolean fPacketIsDropped) {flagPacketIsDropped=fPacketIsDropped;}
    void setIsSent(boolean fPacketIsSent) {flagPacketIsSent=fPacketIsSent;}
    void setIsReceived(boolean fPacketIsReceived) {flagPacketIsReceived=fPacketIsReceived;}
    void setNextNetworkDevice(NetworkDevice nNetworkDevice) {nextNetworkDevice=nNetworkDevice;}
}
