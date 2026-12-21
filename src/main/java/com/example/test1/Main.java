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

public class Main {
    public static void main(String[] args) {
        ArrayList<NetworkDevice> devList = new ArrayList<>();
        InterNetwork net = new InterNetwork();
        NetworkDevice dev = new NetworkDevice();
        ImportNetworkDevice importND = new ImportNetworkDevice();
        int i;
        SyslogGenerator syslogTrace = new SyslogGenerator("packet_tracer.log");

        dev = importND.importNetworkDeviceConfig("ADMIN01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("ELITE01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("ELITE02.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("ELITE03.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("MARKET01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("MARKET02.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("MARKET03.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRV1.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRV2.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRV3.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRVDMZ.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("FWINT.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("FWBORD.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        net.setNetworkDeviceList(devList);
        net.connectInterfaces();

        //    net.print();

        PacketTracer pt = new PacketTracer();
        net.getNetworkDeviceList().get(1).getNetworkInterfaceList().get(0).addNetworkApplication(0, 1600, NetworkPacket.NetworkProtocol.TCP, "Web-client");
        net.getNetworkDeviceList().get(10).getNetworkInterfaceList().get(0).addNetworkApplication(1600, 0, NetworkPacket.NetworkProtocol.TCP, "Web-server");
        // dev.print();

        pt.trace(net.getNetworkDeviceList().get(1).getNetworkInterfaceList().get(0).getNetworkApplicationList().get(0), net.getNetworkDeviceList().get(10).getNetworkInterfaceList().get(0).getNetworkApplicationList().get(0), net, 0);
// Постройка связности для информационных потоков
        InformationFlow infoFlow = new InformationFlow(net.getNetworkDeviceList().get(1).getNetworkInterfaceList().get(0).getNetworkApplicationList().get(0), net.getNetworkDeviceList().get(10).getNetworkInterfaceList().get(0).getNetworkApplicationList().get(0), "Тестовый поток");
        ArrayList<NetworkDevice> devL = infoFlow.getHopSequence(net);
        System.out.println("Последовательность устройств на пути информационного потока");
        for (i = 0; i < devL.size(); i++) {
            System.out.println(i + ". устройство: " + devL.get(i).getDeviceLabel());
        }
// Создаем набор информационных потоков
        net.generateReferenceInformationFlowList();
//Запускаем тест прохождения
        net.testAndGenerateFirewallRules();

//        pt.trace(net.getInformationFlowList().get(22), net, 0);


//        net.getNetworkDeviceList().get(4).getNetworkInterfaceList().get(0).print();
//        System.out.println(net.getNetworkDeviceList().get(4).getNetworkInterfaceList().get(0).getNetworkApplicationList().size());



/*        String message = SyslogGenerator.generateSyslogMessage(10, 6, "тест", "network driver", "тест");
    //    System.out.println(message);
        syslogTrace.addMessageToBufferedLogCache(message);

        //        syslogTrace.flushLogCache();
        String currentDir = System.getProperty("user.dir");
        System.out.println("Current dir using System:" + currentDir);

// Path of the specific directory
        String directoryPath = System.getProperty("user.dir");

        // Using File class create an object for specific directory
        File directory = new File(directoryPath);

        // Using listFiles method we get all the files of a directory
        // return type of listFiles is array
        File[] files = directory.listFiles();

        // Print name of the all files present in that path
        if (files != null) {
            for (File file : files) {
                System.out.println(file.getName());
            }
        }
*/

        //       System.out.println("Настройки МСЭ FWINT:");

//        for (i=0;i<net.getNetworkDeviceList().get(11).getFirewallRuleList().size();i++){
//            if (net.getNetworkDeviceList().get(11).getFirewallRuleList().get(i).getRuleID()==42) { net.getNetworkDeviceList().get(11).getFirewallRuleList().get(i).print();}
//        }

        //    System.out.println("IPv4 конвертор, IP: " + IPv4.convertIPToString(net.getNetworkDeviceList().get(1).getNetworkInterfaceList().get(0).getAddressIP()));

/*
        dev1 = importND.importNetworkDeviceConfig("ADMIN01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        dev1.print();
        dev2 = importND.importNetworkDeviceConfig("dev.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        dev2.print();
        int i;
        System.out.println(dev2.getFirewallRuleList().size());
        for (i=0; i<dev2.getFirewallRuleList().size();i++) {
            System.out.println(dev2.getFirewallRuleList().get(i).toIptablesRule());
        }

        String rule = "iptables -A FORWARD -s 192.168.9.0/24 -d 192.168.11.0/24 -p tcp --sport 60365 --dport 143 -j ACCEPT  # IMAP";
        FirewallRule parsedRule = new FirewallRule();
        parsedRule = parsedRule.parseRule(rule);
        parsedRule.print();
        System.out.println(parsedRule.toIptablesRule());*/

    }
}
