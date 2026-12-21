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

class NetworkInterface {
    private static int count = 0;
    private int interfaceID;
    // Здесь скорость логического интерфейса в Мб/с, если в физическом несколько логических, они должны делить ее между собой
    private int speed;
    // Здесь логический интерфейс, на одном физическом интерфейсе могут быть несколько логических
    private int[] addressIP = new int[4];
    private int[] maskIP = new int[4];
    private int[] defaultGateway = new int[4];
    private String interfaceLabel;
    private ArrayList <NetworkApplication> networkApplicationList = new ArrayList<>();
    private Boolean flagIsRoutable;
    private Boolean flagIsUp;
    // Хранит deviceID и interfaceId
    private ArrayList<ArrayList<Integer>> connectedDevicesInterfaces = new ArrayList<>();
    NetworkInterface() {
        interfaceID = count++;;
        speed=1000;
        for (int i = 0; i <= 2; i++) {addressIP[i] = 1;}
        addressIP[3] = 2;
        for (int i = 0; i <= 2; i++) {maskIP[i] = 255;}
        maskIP[3] = 0;
        for (int i = 0; i <= 3; i++) {defaultGateway[i] = 0;}
        interfaceLabel="Ge0/1";
        // А если нет приложений?
//        networkApplicationList.add(new NetworkApplication());
    }
    class NetworkApplication {
        private static int count = 0;
        private int applicationID;
        private int portIn;
        private int portOut;
        // Приложение может использовать несколько протоколов
        private NetworkPacket.NetworkProtocol networkProtocol;
        private String applicationLabel;
        NetworkApplication() {
            applicationID = count++;;
            portIn=80;
            portOut=80;
            networkProtocol=NetworkPacket.NetworkProtocol.TCP;
            applicationLabel="Web-сервер";
        }
        NetworkApplication(int pIn, int pOut, NetworkPacket.NetworkProtocol nProtocol, String aLabel) {
            applicationID = count++;;
            portIn = pIn;
            portOut = pOut;
            networkProtocol = nProtocol;
            applicationLabel = aLabel;
        }

        // Геттеры и сеттеры
        int getApplicationID() {return applicationID;}
        int getPortIn() {return portIn;}
        int getPortOut() {return portOut;}
        NetworkPacket.NetworkProtocol getNetworkProtocol() {return networkProtocol;}
        String getApplicationLabel() {return applicationLabel;}
        int getInterfaceID() { return NetworkInterface.this.interfaceID; }
        int[] getAddressIP() { return NetworkInterface.this.addressIP; }
//        int[] getNetworkDeviceID() { return NetworkDevice.this.getDeviceID(); }

        Boolean setApplicationID(int aID) {applicationID = aID; return true;}
        Boolean setPortIn(int pIn) {portIn = pIn; return true;}
        Boolean setPortOut(int pOut) {portOut = pOut; return true;}
        Boolean setNetworkProtocol(NetworkPacket.NetworkProtocol nProtocol) {networkProtocol = nProtocol; return true;}
        Boolean setApplicationLabel(String aLabel) {applicationLabel=aLabel; return true;}


        Boolean print() {
            System.out.println("Объект NetworkApplication: " + applicationID);
            System.out.println("Переменная название приложения: " + applicationLabel);
            System.out.println("Переменная входящий порт: " + portIn);
            System.out.println("Переменная исходящий порт: " + portOut);
            System.out.println("Переменная номер сетевого протокола: " + networkProtocol + "\n");
            return true;
        }
    }
    //Класс объектов сетевой интерфейс, существует только в привязке к сетевому устройству
    NetworkInterface(int sp, String iLabel, int[] aIP, int[] mIP, int[] dGateway, ArrayList <NetworkApplication> nApplicationList, Boolean flIsRoutable, ArrayList<ArrayList<Integer>> cDevicesInterfaces) {
        interfaceID = count++;
        speed=sp;
        addressIP = aIP;
        maskIP = mIP;
        defaultGateway = dGateway;
        interfaceLabel = iLabel;
        // А если нет приложений?
        networkApplicationList = nApplicationList;
        flagIsRoutable=flIsRoutable;
        connectedDevicesInterfaces = cDevicesInterfaces;
    }
    // Не использовать (временный)
    NetworkInterface(int iID, int sp, String iLabel, int[] aIP, int[] mIP, int[] dGateway, ArrayList <NetworkApplication> nApplicationList, Boolean flIsRoutable, ArrayList<ArrayList<Integer>> cDevicesInterfaces) {
        interfaceID=iID;
        speed=sp;
        addressIP = aIP;
        maskIP = mIP;
        defaultGateway = dGateway;
        interfaceLabel = iLabel;
        // А если нет приложений?
        networkApplicationList = nApplicationList;
        flagIsRoutable=flIsRoutable;
        connectedDevicesInterfaces = cDevicesInterfaces;
    }
    int getInterfaceID() {return interfaceID;}
    int getSpeed() {return speed;}
    int[] getAddressIP() {return addressIP;}
    int[] getMaskIP() {return maskIP;}
    int[] getDefaultGateway() {return defaultGateway;}
    String getInterfaceLabel() {return interfaceLabel;}
    ArrayList <NetworkApplication> getNetworkApplicationList() {return networkApplicationList;}
    Boolean getFlagIsRoutable() {return flagIsRoutable;}
    Boolean getFlagIsRUp() {return flagIsUp;}
    ArrayList<ArrayList<Integer>> getConnectedDevicesInterfaces() {return connectedDevicesInterfaces;}

    Boolean setSpeed(int sp) {speed=sp; return true;}
    Boolean setAddressIP(int[] aIP) {addressIP=aIP; return true;}
    Boolean setMaskIP(int[] mIP) {maskIP=mIP; return true;}
    Boolean setDefaultGateway(int[] dGateway) {defaultGateway=dGateway; return true;}
    Boolean setInterfaceLabel(String iLabel) {interfaceLabel=iLabel; return true;}
    Boolean setNetworkApplicationList(ArrayList <NetworkApplication> nApplicationList) {networkApplicationList=nApplicationList; return true;}
    Boolean addNetworkApplication(int pIn, int pOut, NetworkPacket.NetworkProtocol nProtocol, String aLabel) {networkApplicationList.add(new NetworkApplication(pIn, pOut, nProtocol, aLabel)); return true;}

    Boolean addNetworkApplication(NetworkApplication nApp) {
        networkApplicationList.add(nApp);
        return true;
    }
    Boolean setFlagIsRoutable(Boolean fIsRoutable) {flagIsRoutable=fIsRoutable; return true;}
    Boolean setFlagIsUp(Boolean fIsUp) {flagIsUp=fIsUp; return true;}
    // Добавить проверку на существование deice и interface, автоматически добавлять обратную связь
    Boolean setConnectedDevicesInterfaces(ArrayList<ArrayList<Integer>> cDevicesInterfaces) {connectedDevicesInterfaces = cDevicesInterfaces; return true;}
    Boolean print() {
        System.out.println("Объект NetworkInterface: " + interfaceID);
        System.out.println("Переменная название интерфейса: " + interfaceLabel);
        System.out.println("Переменная скорость соединения, Мб/с:: " + speed);
        System.out.println("Переменная IP адрес: " + Arrays.toString(addressIP));
        System.out.println("Переменная маска подсети: " + Arrays.toString(maskIP));
        System.out.println("Переменная шлюз (default gateway) по умолчанию: " + Arrays.toString(defaultGateway));
        System.out.println("Флаг Routable: " + flagIsRoutable);
        for (int i = 0; i < networkApplicationList.size(); i++) {
            networkApplicationList.get(i).print();
        }
        for (int i = 0; i < connectedDevicesInterfaces.size(); i++) {
            System.out.println("Элемент connectedDevicesInterfaces: " + connectedDevicesInterfaces.get(i));
        }
        System.out.println("\n");
        return true;
    }
}
