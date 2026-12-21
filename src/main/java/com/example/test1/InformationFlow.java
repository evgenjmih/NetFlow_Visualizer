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

class InformationFlow {
    static private int count = 0;
    private int flowID;
    private String flowLabel;
    private NetworkInterface.NetworkApplication sourceApplication;
    private NetworkInterface.NetworkApplication destinationApplication;
    private boolean flagIsAccessable;
    private boolean flagIsTestedConnection;
    private NetworkDevice droppedConnectionDevice;
    private boolean flagIsBackDrop;
    private String connectionTestTimestamp;
    InformationFlow(NetworkInterface.NetworkApplication sApp, NetworkInterface.NetworkApplication dApp, String fLabel) {
        flowID = count++;
        sourceApplication = sApp;
        destinationApplication = dApp;
        flowLabel = fLabel;
        flagIsAccessable = false;
        flagIsTestedConnection = false;
        flagIsBackDrop = false;
        droppedConnectionDevice = null;
        connectionTestTimestamp = "";
    }
    //Геттеры и сеттеры
    NetworkInterface.NetworkApplication getSourceApplication() {
        return sourceApplication;
    }

    NetworkInterface.NetworkApplication getDestinationApplication() {
        return destinationApplication;
    }

    boolean isAccessable() {
        return flagIsAccessable;
    }

    boolean isTestedConnectionn() {
        return flagIsTestedConnection;
    }

    NetworkDevice getDroppedConnectionDevice() {
        return droppedConnectionDevice;
    }

    String getFlowLabel() {
        return flowLabel;
    }

    int getFlowID() {
        return flowID;
    }

    String getConnectionTestTimestamp() {
        return connectionTestTimestamp;
    }

    boolean isBackDrop() {
        return flagIsBackDrop;
    }

    void setSourceApplication(NetworkInterface.NetworkApplication sApplication) {
        sourceApplication = sApplication;
    }

    void setDestinationApplication(NetworkInterface.NetworkApplication dApplication) {
        destinationApplication = dApplication;
    }

    void setFlagIsAccessable(boolean fIsAccessable) {
        flagIsAccessable = fIsAccessable;
    }
    void setFlagIsTestedConnection(boolean fIsTestedConnection, String timestamp) {
        flagIsTestedConnection = fIsTestedConnection;
        connectionTestTimestamp = timestamp;
    }

    void setDroppedConnectionDevice(NetworkDevice dConnectionDevice) {
        droppedConnectionDevice = dConnectionDevice;
    }

    void setFlowLabel(String fLabel) {
        flowLabel = fLabel;
    }

    void setFlagIsBackDrop(boolean fBackDrop) {
        flagIsBackDrop = fBackDrop;
    }

    ArrayList<NetworkDevice> getHopSequence(InterNetwork net) {
        ArrayList<NetworkDevice> hSeq = new ArrayList<>();
        NetworkPacket networkPacket = new NetworkPacket(sourceApplication.getNetworkProtocol(), sourceApplication.getAddressIP(), destinationApplication.getAddressIP(), 0, 0, "Ниоткуда с любовью, надцатого мартобря, дорогой, уважаемый, милая");
        NetworkDevice currentNetworkDevice = new NetworkDevice();
        int i;

        networkPacket.setSequenceNumber(0);
        // Получаем устройство на котором находимся
        for (i = 0; i < net.getNetworkDeviceList().size(); i++) {
            int j;
            for (j = 0; j < net.getNetworkDeviceList().get(i).getNetworkInterfaceList().size(); j++) {
                if (sourceApplication.getInterfaceID() == net.getNetworkDeviceList().get(i).getNetworkInterfaceList().get(j).getInterfaceID()) {
                    currentNetworkDevice = net.getNetworkDeviceList().get(i);
                }
            }
        }
        System.out.println("устройство идентифицировано:" + currentNetworkDevice.getDeviceLabel());
        hSeq.add(currentNetworkDevice);
        // Устанавливаем у пакета указатель на текущее сетевое устройство и статус отправлено устройству
        networkPacket.setNextNetworkDevice(currentNetworkDevice);
        networkPacket.setIsSent(true);
        // Пока пакет не дойдет или не выйдет TTL
        while (!(networkPacket.isReceived()) && (networkPacket.getTTL() > 0)) {
            // Кидаем пакет в интерфейс сетевого устройства
            networkPacket = currentNetworkDevice.processNetworkPacket(networkPacket, net);
            // Анализируем ответ сетевого устройства (сброшен, отправлен дальше)
            if (networkPacket.isDropped()) {
                String message = SyslogGenerator.generateSyslogMessage(10, 4, IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()) + " - " + currentNetworkDevice.getDeviceLabel(), "getHopSequence", "Packet is dropped");
                System.out.println(message);
                return null;
            } else {
                if (networkPacket.isReceived()) {
                    // Определить на какое следующее устройство кидаем пакет
                    currentNetworkDevice = networkPacket.getNextNetworkDevice();
                    String message = SyslogGenerator.generateSyslogMessage(10, 6, IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()) + " - " + currentNetworkDevice.getDeviceLabel(), "getHopSequence", "Packet received by " + currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                    System.out.println(message + "\n");
                } else {
                    currentNetworkDevice = networkPacket.getNextNetworkDevice();
                    String message = SyslogGenerator.generateSyslogMessage(10, 6, IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()) + " - " + currentNetworkDevice.getDeviceLabel(), "getHopSequence", "Packet sent to " + currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                    System.out.println(message);
                    hSeq.add(currentNetworkDevice);
                }
            }
        }
        return hSeq;
    }

    Boolean print() {
        System.out.println("Объект InformationFlow: " + flowID);
        System.out.println("Переменная название информационного потока: " + flowLabel);
        System.out.println("Переменная приложения источник: " + sourceApplication.getApplicationID() + " " + sourceApplication.getApplicationLabel());
        System.out.println("Переменная приложение назначения: " + destinationApplication.getApplicationID() + " " + destinationApplication.getApplicationLabel());
        System.out.println("Переменная информационный поток доступен: " + flagIsAccessable);
        System.out.println("Переменная доступность информационного потока протестирована: " + flagIsTestedConnection);
        System.out.println("Переменная устройство, сбросившее информационный поток: " + droppedConnectionDevice.getDeviceID() + " " + droppedConnectionDevice.getDeviceLabel());
        return true;
    }
}
