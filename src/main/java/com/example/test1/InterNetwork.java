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

class InterNetwork {
    private static int count = 1;
    private int networkID;
    private String networkLabel;
    private ArrayList<NetworkDevice> networkDeviceList = new ArrayList<>();
    private ArrayList<InformationFlow> informationFlowList = new ArrayList<>();

    InterNetwork() {
        networkID = count++;
        networkLabel = "";
        networkDeviceList.add(0, new NetworkDevice());
    }

    Boolean loadFromDB(int ID){
        try{
            return (true);
        }
        catch(Exception e) {return (false);}
    }
    Boolean loadFromFile(String fileName){
        try{
            return (true);
        }
        catch(Exception e) {return (false);}
    }
    Boolean saveToDB(){
        try{
            return (true);
        }
        catch(Exception e) {return (false);}
    }
    Boolean saveToFile(String fileName){
        try{
            return (true);
        }
        catch(Exception e) {return (false);}
    }

    // Геттеры и сеттеры
    int getNetworkID() {return networkID;}
    String getNetworkLabel() {return networkLabel;}

    ArrayList<NetworkDevice> getNetworkDeviceList() {
        return networkDeviceList;
    }

    ArrayList<InformationFlow> getInformationFlowList() {
        return informationFlowList;
    }

    Boolean setNetworkLabel(String nLabel) {networkLabel = nLabel; return true;}

    Boolean setNetworkDeviceList(ArrayList<NetworkDevice> nDeviceList) {
        networkDeviceList = nDeviceList;
        return true;
    }

    Boolean addNetworkDevice(NetworkDevice nDevice) {
        networkDeviceList.add(nDevice);
        return true;
    }

    Boolean setInformationFlowList(ArrayList<InformationFlow> iFlowList) {
        informationFlowList = iFlowList;
        return true;
    }

    Boolean addInformationFlow(InformationFlow iFlow) {
        informationFlowList.add(iFlow);
        return true;
    }

    Boolean removeInformationFlow(InformationFlow iFlow) {
        informationFlowList.remove(iFlow);
        return true;
    }

    public String testAndGenerateFirewallRules() {
        boolean firstRule = true;
        String content = "";

        PacketTracer pt = new PacketTracer();
        // Проверяем их доступность и выставляем флаг
        for (int i = 0; i < this.getInformationFlowList().size(); i++) {
            boolean flag = false;
            System.out.println("Проверка доступности потока " + i);
//            this.getInformationFlowList().get(i).getSourceApplication().print();
//            this.getInformationFlowList().get(i).getDestinationApplication().print();
//            flag = pt.trace(net.getInformationFlowList().get(i).getSourceApplication(), net.getInformationFlowList().get(i).getDestinationApplication(), net, 0);
            flag = pt.trace(this.getInformationFlowList().get(i), this, 0);
            System.out.println("Проверка доступности потока: " + flag);
            this.getInformationFlowList().get(i).setFlagIsAccessable(flag);
            String timestamp = DateTimeFormatter.ISO_LOCAL_DATE_TIME
                    .format(LocalDateTime.now())
                    .replace("T", " ");
            this.getInformationFlowList().get(i).setFlagIsTestedConnection(true, timestamp);
        }
// Даем отчет по доступности
        ArrayList<FirewallRule> firewallRuleAddTable = new ArrayList<>();
        content = content + ("\nПроверена доступность " + this.getInformationFlowList().size() + " потоков");
        for (int i = 0; i < this.getInformationFlowList().size(); i++) {
            content = content + ("\nИнформационный поток " + i + " " + this.getInformationFlowList().get(i).getFlowLabel() + ", статус: " + this.getInformationFlowList().get(i).isAccessable() + ", проверка произведена " + this.getInformationFlowList().get(i).isTestedConnectionn() + " " + this.getInformationFlowList().get(i).getConnectionTestTimestamp());
            if (!this.getInformationFlowList().get(i).isAccessable()) {
                content = content + ("\nСброс на обратном пути: " + this.getInformationFlowList().get(i).isBackDrop()/* + ", устройство сбросившее соединение: " + this.getInformationFlowList().get(i).getDroppedConnectionDevice().getDeviceLabel()*/);
            }
        }
        content = content + ("\nСгенерированы правила для межсетевого экрана для исправления проблем с доступом для определенных в системе  информационных потоков");
        for (int i = 0; i < this.getInformationFlowList().size(); i++) {
            if (!(this.getInformationFlowList().get(i).isAccessable())) {
                int[] sAdr = new int[4];
                int[] dAdr = new int[4];
                int[] sMask = new int[4];
                int[] dMask = new int[4];
                int[] tMask = new int[4];
                int sPort = 0;
                int dPort = 0;
                FirewallRule.RuleChain chain = FirewallRule.RuleChain.FORWARD;

                for (int ii = 0; ii < this.getNetworkDeviceList().size(); ii++) {
                    for (int iii = 0; iii < this.getNetworkDeviceList().get(ii).getNetworkInterfaceList().size(); iii++) {
                        if (IPv4.IsAddressEquals(this.getNetworkDeviceList().get(ii).getNetworkInterfaceList().get(iii).getAddressIP(), this.getInformationFlowList().get(i).getSourceApplication().getAddressIP())) {
                            sMask = this.getNetworkDeviceList().get(ii).getNetworkInterfaceList().get(iii).getMaskIP();
                        }
                    }
                }
                for (int ii = 0; ii < this.getNetworkDeviceList().size(); ii++) {
                    for (int iii = 0; iii < this.getNetworkDeviceList().get(ii).getNetworkInterfaceList().size(); iii++) {
                        if (IPv4.IsAddressEquals(this.getNetworkDeviceList().get(ii).getNetworkInterfaceList().get(iii).getAddressIP(), this.getInformationFlowList().get(i).getDestinationApplication().getAddressIP())) {
                            dMask = this.getNetworkDeviceList().get(ii).getNetworkInterfaceList().get(iii).getMaskIP();
                        }
                    }
                }
                //Генерируем правила для МСЭ
                if (!(this.getInformationFlowList().get(i).isBackDrop())) {
                    sAdr = this.getInformationFlowList().get(i).getSourceApplication().getAddressIP();
                    dAdr = this.getInformationFlowList().get(i).getDestinationApplication().getAddressIP();
                    sPort = 0;
                    dPort = this.getInformationFlowList().get(i).getSourceApplication().getPortOut();
                } else {
                    sAdr = this.getInformationFlowList().get(i).getDestinationApplication().getAddressIP();
                    dAdr = this.getInformationFlowList().get(i).getSourceApplication().getAddressIP();
                    tMask = dMask;
                    dMask = sMask;
                    sMask = tMask;
                    sPort = 0;
                    dPort = this.getInformationFlowList().get(i).getSourceApplication().getPortIn();
                }
                if (IPv4.IsAddressEquals(IPv4.calculateSubnet(sAdr, sMask), IPv4.calculateSubnet(dAdr, dMask))) {
                    chain = FirewallRule.RuleChain.INPUT;
                }
                FirewallRule newRule = new FirewallRule(FirewallRule.RuleType.STANDARD, chain, "AUTO", FirewallRule.FWAction.ACCEPT, IPv4.calculateSubnet(sAdr, sMask), IPv4.calculateSubnet(dAdr, dMask), sMask, dMask, sPort, dPort, this.getInformationFlowList().get(i).getDestinationApplication().getNetworkProtocol());

                firewallRuleAddTable.add(newRule);
                content = "\n" + content + (newRule.toIptablesRule());

            }
        }
        return content;
    }

    /* Создает набор информационных потоков согласно требованиям:
    +1. Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по NTP, DNS, SMTP, POP3, IMAP;
    +2. Доступ с АРМ 192.168.1.2 к серверам (192.168.10.0/24) по HTTP, HTTPS, SMB;
    +3. Доступ с АРМ администрирования (192.168.9.2) к серверам (192.168.10.2, 192.168.10.3, 192.168.10.4) по HTTP, HTTPS, SMB, SSH, RDP;
    +4. Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по NTP, DNS, SMTP, POP3, IMAP, HTTP, HTTPS, SSH, RDP;
    +5. Доступ с серверов (192.168.10.2, 192.168.10.3, 192.168.10.4) к серверу DMZ (192.168.11.2) по NTP, DNS;
    +6. Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.9.1, 192.168.11.1) по SSH, HTTPS ;
    +7. Доступ с МСЭ (192.168.9.1, 192.168.11.1) к серверу DMZ (192.168.11.2) по NTP, DNS, SMTP;
    */
    public boolean generateReferenceInformationFlowList() {
        boolean ApplicationIsCreatedSuccessfully = true;
        // Создаем приложения и информационные потоки
/*        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP",IPv4.convertStringToIP("192.168.1.2"), 123, 123, "Клиент NTP", "Доступ с АРМ (192.168.1.2) к серверу DMZ (192.168.11.2) по NTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.1.2"), 53, 53, "Клиент DNS", "Доступ с АРМ (192.168.1.2) к серверу DMZ (192.168.11.2) по DNS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP",IPv4.convertStringToIP("192.168.1.2"), 25, 25, "Клиент SMTP", "Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по SMTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 110, 110, NetworkPacket.NetworkProtocol.TCP, "Сервер POP3",IPv4.convertStringToIP("192.168.1.2"), 110, 110, "Клиент POP3", "Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по POP3");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 143, 143, NetworkPacket.NetworkProtocol.TCP, "Сервер IMAP",IPv4.convertStringToIP("192.168.1.2"), 143, 143, "Клиент IMAP", "Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по IMAP");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP",IPv4.convertStringToIP("192.168.9.2"), 123, 123, "Клиент NTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по NTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.9.2"), 53, 53, "Клиент DNS", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по DNS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP",IPv4.convertStringToIP("192.168.9.2"), 25, 25, "Клиент SMTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по SMTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 110, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер POP3",IPv4.convertStringToIP("192.168.9.2"), 0, 110, "Клиент POP3", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по POP3");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 143, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер IMAP",IPv4.convertStringToIP("192.168.9.2"), 0, 143, "Клиент IMAP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по IMAP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH",IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по SSH");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP",IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по RDP");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ 192.168.1.2 к серверу (192.168.10.2) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ 192.168.1.2 к серверу (192.168.10.2) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB",IPv4.convertStringToIP("192.168.1.2"), 0, 445, "Клиент SMB", "Доступ с АРМ 192.168.1.2 к серверу (192.168.10.2) по SMB");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB",IPv4.convertStringToIP("192.168.9.2"), 0, 445, "Клиент SMB", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по SMB");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH",IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по SSH");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP",IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по RDP");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ 192.168.1.3 к серверу (192.168.10.2) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ 192.168.1.3 к серверу (192.168.10.2) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB",IPv4.convertStringToIP("192.168.1.2"), 0, 445, "Клиент SMB", "Доступ с АРМ 192.168.1.3 к серверу (192.168.10.2) по SMB");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB",IPv4.convertStringToIP("192.168.9.2"), 0, 445, "Клиент SMB", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по SMB");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH",IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по SSH");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP",IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по RDP");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ 192.168.1.4 к серверу (192.168.10.2) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ 192.168.1.4 к серверу (192.168.10.2) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB",IPv4.convertStringToIP("192.168.1.2"), 0, 445, "Клиент SMB", "Доступ с АРМ 192.168.1.4 к серверу (192.168.10.2) по SMB");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.) по HTTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB",IPv4.convertStringToIP("192.168.9.2"), 0, 445, "Клиент SMB", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по SMB");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH",IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по SSH");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP",IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по RDP");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP",IPv4.convertStringToIP("192.168.10.2"), 123, 123, "Клиент NTP", "Доступ с сервера (192.168.10.2) к серверу DMZ (192.168.11.2) по NTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.10.2"), 53, 53, "Клиент DNS", "Доступ с сервера (192.168.10.2) к серверу DMZ (192.168.11.2) по DNS");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP",IPv4.convertStringToIP("192.168.10.3"), 123, 123, "Клиент NTP", "Доступ с сервера (192.168.10.3) к серверу DMZ (192.168.11.2) по NTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.10.3"), 53, 53, "Клиент DNS", "Доступ с сервера (192.168.10.3) к серверу DMZ (192.168.11.2) по DNS");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP",IPv4.convertStringToIP("192.168.10.4"), 123, 123, "Клиент NTP", "Доступ с сервера (192.168.10.4) к серверу DMZ (192.168.11.2) по NTP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.10.4"), 53, 53, "Клиент DNS", "Доступ с сервера (192.168.10.4) к серверу DMZ (192.168.11.2) по DNS");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.9.1"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.9.1) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.9.1"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH",IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.9.1) по SSH");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.1"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS",IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.11.1) по HTTPS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.1"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH",IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.11.1) по SSH");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.9.1"), 53, 53, "Клиент DNS", "Доступ с МСЭ (192.168.9.1) к серверу DMZ (192.168.11.2) по DNS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP",IPv4.convertStringToIP("192.168.9.1"), 25, 25, "Клиент SMTP", "Доступ с МСЭ (192.168.9.1) к серверу DMZ (192.168.11.2) по SMTP");

        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP",IPv4.convertStringToIP("192.168.11.1"), 123, 123, "Клиент NTP", "Доступ с МСЭ (192.168.11.1) к серверу DMZ (192.168.11.2) по RDP");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS",IPv4.convertStringToIP("192.168.11.1"), 53, 53, "Клиент DNS", "Доступ с МСЭ (192.168.11.1) к серверу DMZ (192.168.11.2) по DNS");
        ApplicationIsCreatedSuccessfully=ApplicationIsCreatedSuccessfully && generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP",IPv4.convertStringToIP("192.168.11.1"), 25, 25, "Клиент SMTP", "Доступ с МСЭ (192.168.11.1) к серверу DMZ (192.168.11.2) по SMTP");
*/
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP", IPv4.convertStringToIP("192.168.1.2"), 123, 123, "Клиент NTP", "Доступ с АРМ (192.168.1.2) к серверу DMZ (192.168.11.2) по NTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.1.2"), 53, 53, "Клиент DNS", "Доступ с АРМ (192.168.1.2) к серверу DMZ (192.168.11.2) по DNS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP", IPv4.convertStringToIP("192.168.1.2"), 25, 25, "Клиент SMTP", "Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по SMTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 110, 110, NetworkPacket.NetworkProtocol.TCP, "Сервер POP3", IPv4.convertStringToIP("192.168.1.2"), 110, 110, "Клиент POP3", "Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по POP3");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 143, 143, NetworkPacket.NetworkProtocol.TCP, "Сервер IMAP", IPv4.convertStringToIP("192.168.1.2"), 143, 143, "Клиент IMAP", "Доступ с АРМ 192.168.1.2 к серверу DMZ (192.168.11.2) по IMAP");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP", IPv4.convertStringToIP("192.168.9.2"), 123, 123, "Клиент NTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по NTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.9.2"), 53, 53, "Клиент DNS", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по DNS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP", IPv4.convertStringToIP("192.168.9.2"), 25, 25, "Клиент SMTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по SMTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 110, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер POP3", IPv4.convertStringToIP("192.168.9.2"), 0, 110, "Клиент POP3", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по POP3");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 143, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер IMAP", IPv4.convertStringToIP("192.168.9.2"), 0, 143, "Клиент IMAP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по IMAP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH", IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по SSH");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP", IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу DMZ (192.168.11.2) по RDP");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ 192.168.1.2 к серверу (192.168.10.2) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ 192.168.1.2 к серверу (192.168.10.2) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB", IPv4.convertStringToIP("192.168.1.2"), 0, 445, "Клиент SMB", "Доступ с АРМ 192.168.1.2 к серверу (192.168.10.2) по SMB");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB", IPv4.convertStringToIP("192.168.9.2"), 0, 445, "Клиент SMB", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по SMB");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH", IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по SSH");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.2"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP", IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.2) по RDP");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ 192.168.1.3 к серверу (192.168.10.2) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ 192.168.1.3 к серверу (192.168.10.2) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB", IPv4.convertStringToIP("192.168.1.2"), 0, 445, "Клиент SMB", "Доступ с АРМ 192.168.1.3 к серверу (192.168.10.2) по SMB");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB", IPv4.convertStringToIP("192.168.9.2"), 0, 445, "Клиент SMB", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по SMB");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH", IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по SSH");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.3"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP", IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.3) по RDP");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ 192.168.1.4 к серверу (192.168.10.2) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.1.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ 192.168.1.4 к серверу (192.168.10.2) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB", IPv4.convertStringToIP("192.168.1.2"), 0, 445, "Клиент SMB", "Доступ с АРМ 192.168.1.4 к серверу (192.168.10.2) по SMB");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 80, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTP", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.) по HTTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 445, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SMB", IPv4.convertStringToIP("192.168.9.2"), 0, 445, "Клиент SMB", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по SMB");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH", IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по SSH");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.10.4"), 3389, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер RDP", IPv4.convertStringToIP("192.168.9.2"), 0, 3389, "Клиент RDP", "Доступ с АРМ администрирования (192.168.9.2) к серверу (192.168.10.4) по RDP");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP", IPv4.convertStringToIP("192.168.10.2"), 123, 123, "Клиент NTP", "Доступ с сервера (192.168.10.2) к серверу DMZ (192.168.11.2) по NTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.10.2"), 53, 53, "Клиент DNS", "Доступ с сервера (192.168.10.2) к серверу DMZ (192.168.11.2) по DNS");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP", IPv4.convertStringToIP("192.168.10.3"), 123, 123, "Клиент NTP", "Доступ с сервера (192.168.10.3) к серверу DMZ (192.168.11.2) по NTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.10.3"), 53, 53, "Клиент DNS", "Доступ с сервера (192.168.10.3) к серверу DMZ (192.168.11.2) по DNS");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP", IPv4.convertStringToIP("192.168.10.4"), 123, 123, "Клиент NTP", "Доступ с сервера (192.168.10.4) к серверу DMZ (192.168.11.2) по NTP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.10.4"), 53, 53, "Клиент DNS", "Доступ с сервера (192.168.10.4) к серверу DMZ (192.168.11.2) по DNS");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.9.1"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.9.1) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.9.1"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH", IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.9.1) по SSH");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.1"), 443, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер HTTPS", IPv4.convertStringToIP("192.168.9.2"), 0, 443, "Клиент HTTPS", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.11.1) по HTTPS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.1"), 22, 0, NetworkPacket.NetworkProtocol.TCP, "Сервер SSH", IPv4.convertStringToIP("192.168.9.2"), 0, 22, "Клиент SSH", "Доступ с АРМ администрирования (192.168.9.2) к МСЭ (192.168.11.1) по SSH");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.9.1"), 53, 53, "Клиент DNS", "Доступ с МСЭ (192.168.9.1) к серверу DMZ (192.168.11.2) по DNS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP", IPv4.convertStringToIP("192.168.9.1"), 25, 25, "Клиент SMTP", "Доступ с МСЭ (192.168.9.1) к серверу DMZ (192.168.11.2) по SMTP");

        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 123, 123, NetworkPacket.NetworkProtocol.UDP, "Сервер NTP", IPv4.convertStringToIP("192.168.11.1"), 123, 123, "Клиент NTP", "Доступ с МСЭ (192.168.11.1) к серверу DMZ (192.168.11.2) по RDP");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 53, 53, NetworkPacket.NetworkProtocol.UDP, "Сервер DNS", IPv4.convertStringToIP("192.168.11.1"), 53, 53, "Клиент DNS", "Доступ с МСЭ (192.168.11.1) к серверу DMZ (192.168.11.2) по DNS");
        generateApplicationAndInformationFlow(IPv4.convertStringToIP("192.168.11.2"), 25, 25, NetworkPacket.NetworkProtocol.TCP, "Сервер SMTP", IPv4.convertStringToIP("192.168.11.1"), 25, 25, "Клиент SMTP", "Доступ с МСЭ (192.168.11.1) к серверу DMZ (192.168.11.2) по SMTP");


        System.out.println("Создание информационных потоков: " + ApplicationIsCreatedSuccessfully + ", количество: " + informationFlowList.size());
        return ApplicationIsCreatedSuccessfully;
    }

    private boolean generateApplicationAndInformationFlow(int[] ipAddress1, int pIn1, int pOut1, NetworkPacket.NetworkProtocol nProtocol1, String aLabel1, int[] ipAddress2, int pIn2, int pOut2, String aLabel2, String ifLabel) {
        boolean flag1 = false;
        boolean flag2 = false;
        NetworkInterface iNet = new NetworkInterface();
        NetworkInterface.NetworkApplication sApp = iNet.new NetworkApplication();
        NetworkInterface.NetworkApplication dApp = iNet.new NetworkApplication();

        for (int i = 0; i < networkDeviceList.size(); i++) {
            NetworkDevice dev = networkDeviceList.get(i);
            for (int ii = 0; ii < dev.getNetworkInterfaceList().size(); ii++) {
                if (IPv4.IsAddressEquals(dev.getNetworkInterfaceList().get(ii).getAddressIP(), ipAddress1)) {
                    dApp = dev.getNetworkInterfaceList().get(ii).new NetworkApplication(pIn1, pOut1, nProtocol1, aLabel1);
                    dev.getNetworkInterfaceList().get(ii).addNetworkApplication(dApp);
                    flag1 = true;
                }
            }
        }
        for (int i = 0; i < networkDeviceList.size(); i++) {
            NetworkDevice dev = networkDeviceList.get(i);
            for (int ii = 0; ii < dev.getNetworkInterfaceList().size(); ii++) {
                if (IPv4.IsAddressEquals(dev.getNetworkInterfaceList().get(ii).getAddressIP(), ipAddress2)) {
                    sApp = dev.getNetworkInterfaceList().get(ii).new NetworkApplication(pIn2, pOut2, nProtocol1, aLabel2);
                    dev.getNetworkInterfaceList().get(ii).addNetworkApplication(sApp);
                    flag2 = true;
                }
            }
        }

        System.out.println("Информационный поток: " + ifLabel + " flag 1: " + flag1 + " flag2: " + flag2);

        if ((flag1) && (flag2)) {

            informationFlowList.add(new InformationFlow(sApp, dApp, ifLabel));
            return true;
        }
        return false;
    }

    //Устанавливает соединения между всеми устройствами в NetworkDeviceList
    public void connectInterfaces() {
        // Проходим по всем парам устройств
        for (int i = 0; i < networkDeviceList.size(); i++) {
            NetworkDevice dev1 = networkDeviceList.get(i);
            ArrayList<NetworkInterface> interfaces1 = dev1.getNetworkInterfaceList();

            for (int j = i + 1; j < networkDeviceList.size(); j++) {
                NetworkDevice dev2 = networkDeviceList.get(j);
                ArrayList<NetworkInterface> interfaces2 = dev2.getNetworkInterfaceList();

                // Проверяем все комбинации интерфейсов между двумя устройствами
                for (NetworkInterface if1 : interfaces1) {
                    for (NetworkInterface if2 : interfaces2) {
                        // Проверяем, находятся ли интерфейсы в одной подсети
                        if (areInSameSubnet(if1, if2)) {
                            // Проверяем, является ли один из интерфейсов шлюзом по умолчанию
                            if (isDefaultGateway(if1, if2)) {
                                // Добавляем связь между интерфейсами
                                addConnection(if1, dev1.getDeviceID(), if2, dev2.getDeviceID());
                            }
                        }
                    }
                }
            }
        }
    }

    // Проверяет, является ли один интерфейс шлюзом по умолчанию для другого
    private boolean isDefaultGateway(NetworkInterface iface1, NetworkInterface iface2) {
        int[] defaultGateway1 = iface1.getDefaultGateway();
        int[] defaultGateway2 = iface2.getDefaultGateway();
        int[] addressIP1 = iface1.getAddressIP();
        int[] addressIP2 = iface2.getAddressIP();

        // Шлюз по умолчанию считается установленным, если он не нулевой, адрес, если он не нулевой и не [0,0,0,0]
        if (defaultGateway1 != null && defaultGateway2 != null && addressIP1 != null && addressIP2 != null && !(addressIP1[0] == 0 && addressIP1[1] == 0 && addressIP1[2] == 0 && addressIP1[3] == 0)&& !(addressIP2[0] == 0 && addressIP2[1] == 0 && addressIP2[2] == 0 && addressIP2[3] == 0)) {
            // Адрес одного из интерфейсов совпадает со шлюзом по умолчанию другого
            return ((defaultGateway1[0] == addressIP2[0]) && (defaultGateway1[1] == addressIP2[1]) && (defaultGateway1[2] == addressIP2[2]) && (defaultGateway1[3] == addressIP2[3])||(defaultGateway2[0] == addressIP1[0]) && (defaultGateway2[1] == addressIP1[1]) && (defaultGateway2[2] == addressIP1[2]) && (defaultGateway2[3] == addressIP1[3]));
        }
        return false;
    }

    // Проверяет, находятся ли два интерфейса в одной подсети
    private boolean areInSameSubnet(NetworkInterface if1, NetworkInterface if2) {
        int[] ip1 = if1.getAddressIP();
        int[] ip2 = if2.getAddressIP();
        int[] mask1 = if1.getMaskIP();
        int[] mask2 = if2.getMaskIP();

        // Проверяем, что маски подсети одинаковые
        if (!Arrays.equals(mask1, mask2)) {
            return false;
        }

        // Проверяем, что IP-адреса в одной подсети
        for (int i = 0; i < 4; i++) {
            if ((ip1[i] & mask1[i]) != (ip2[i] & mask1[i])) {
                return false;
            }
        }

        return true;
    }

    // Добавляет связь между двумя интерфейсами
    private void addConnection(NetworkInterface if1, int devId1, NetworkInterface if2, int devId2) {
        // Добавляем связь в первый интерфейс
        ArrayList<ArrayList<Integer>> connections1 = if1.getConnectedDevicesInterfaces();
        ArrayList<Integer> newConnection1 = new ArrayList<>();
        newConnection1.add(devId2);
        newConnection1.add(if2.getInterfaceID());
        connections1.add(newConnection1);

        // Добавляем связь во второй интерфейс
        ArrayList<ArrayList<Integer>> connections2 = if2.getConnectedDevicesInterfaces();
        ArrayList<Integer> newConnection2 = new ArrayList<>();
        newConnection2.add(devId1);
        newConnection2.add(if1.getInterfaceID());
        connections2.add(newConnection2);
    }


    Boolean print() {
        System.out.println("Объект InterNetwork: " + networkID);
        System.out.println("Переменная название сети: " + networkLabel);
        for (int i = 0; i < networkDeviceList.size(); i++) {
            networkDeviceList.get(i).print();
        }
        for (int i = 0; i < informationFlowList.size(); i++) {
            informationFlowList.get(i).print();
        }
        System.out.println("network Device list size: " + networkDeviceList.size() + "\n");
        return true;
    }
}
