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

class PacketTracer {

    PacketTracer() {
    }
    public boolean trace(NetworkInterface.NetworkApplication nApp1, NetworkInterface.NetworkApplication nApp2, InterNetwork net, int sNumber) {
        int currentNetworkApplicationID = nApp1.getApplicationID();
        NetworkPacket networkPacket = new NetworkPacket(nApp1.getNetworkProtocol(), nApp1.getAddressIP(), nApp2.getAddressIP(), nApp1.getPortOut(), nApp2.getPortIn(), "Я к вам пишу — чего же боле?");
        NetworkDevice currentNetworkDevice = new NetworkDevice();
        int i;
        System.out.println("трейс запущен");
        networkPacket.setSequenceNumber(sNumber);
        // Получаем устройство на котором находимся
        for (i=0;i<net.getNetworkDeviceList().size();i++) {
            int j;
            for (j=0;j<net.getNetworkDeviceList().get(i).getNetworkInterfaceList().size();j++) {
                if (nApp1.getInterfaceID() == net.getNetworkDeviceList().get(i).getNetworkInterfaceList().get(j).getInterfaceID()) {
                    currentNetworkDevice = net.getNetworkDeviceList().get(i);
                }
            }
        }
        System.out.println("устройство идентифицировано:" + currentNetworkDevice.getDeviceLabel());
        // Устанавливаем у пакета указатель на текущее сетевое устройство и статус отправлено устройству
        networkPacket.setNextNetworkDevice(currentNetworkDevice);
        networkPacket.setIsSent(true);
        // Пока пакет не дойдет или не выйдет TTL
        while (!(networkPacket.isReceived()) && (networkPacket.getTTL()>0)) {
            // Кидаем пакет в интерфейс сетевого устройства
//            System.out.println("пакет ушел в устройство:" + currentNetworkDevice.getDeviceLabel());
            networkPacket = currentNetworkDevice.processNetworkPacket(networkPacket, net);
            // Анализируем ответ сетевого устройства (сброшен, отправлен дальше)
            if (networkPacket.isDropped()) {
                String message = SyslogGenerator.generateSyslogMessage(10, 4, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracer", "Packet is dropped");
                System.out.println(message);

//            syslogTrace.addMessageToBufferedLogCache(message);
                return false;
            }
            else {
                // Определить на какое следующее устройство кидаем пакет
                currentNetworkDevice = networkPacket.getNextNetworkDevice();
                String message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracer", "Packet sent to " +
                        currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                System.out.println(message);
//                syslogTrace.addMessageToBufferedLogCache(message);
            }

        }
        // Пакет дошел до точки, проверяем прямой был ход или обратный
        if (networkPacket.isReceived()) {
            // Прямой ход
            if (networkPacket.getSequenceNumber()==0) {
                networkPacket.setSequenceNumber(1);
                String message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracert / application: " +
                        IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort(), "Packet successfully received by " + currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                System.out.println(message);
                //Если прямой - меняем местами отправителя и получателя и снова запускаем
                return trace(nApp2, nApp1, net, 1);
            }
            //Обратный
            else {
                String message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracert / application: " +
                        IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort(), "Returned packet successfully received by endpoint " + currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                System.out.println(message + "\n");

//                syslogTrace.flushLogCache();
                return true;
            }
        }

//        syslogTrace.flushLogCache();
        return false;
    }

    public boolean trace(InformationFlow infFlow, InterNetwork net, int sNumber) {
        NetworkInterface.NetworkApplication nApp1 = infFlow.getSourceApplication();
        NetworkInterface.NetworkApplication nApp2 = infFlow.getDestinationApplication();
        int currentNetworkApplicationID = nApp1.getApplicationID();
        NetworkPacket networkPacket = new NetworkPacket(nApp1.getNetworkProtocol(), nApp1.getAddressIP(), nApp2.getAddressIP(), nApp1.getPortOut(), nApp2.getPortIn(), "Я к вам пишу — чего же боле?");
        NetworkDevice currentNetworkDevice = new NetworkDevice();
        int i;
        System.out.println("Трейс информационного потока запущен");
        networkPacket.setSequenceNumber(sNumber);
        // Получаем устройство на котором находимся
        for (i = 0; i < net.getNetworkDeviceList().size(); i++) {
            int j;
            for (j = 0; j < net.getNetworkDeviceList().get(i).getNetworkInterfaceList().size(); j++) {
                if (nApp1.getInterfaceID() == net.getNetworkDeviceList().get(i).getNetworkInterfaceList().get(j).getInterfaceID()) {
                    currentNetworkDevice = net.getNetworkDeviceList().get(i);
                }
            }
        }
        System.out.println("устройство идентифицировано:" + currentNetworkDevice.getDeviceLabel());
        // Устанавливаем у пакета указатель на текущее сетевое устройство и статус отправлено устройству
        networkPacket.setNextNetworkDevice(currentNetworkDevice);
        networkPacket.setIsSent(true);
        // Пока пакет не дойдет или не выйдет TTL
        while (!(networkPacket.isReceived()) && (networkPacket.getTTL() > 0)) {
            // Кидаем пакет в интерфейс сетевого устройства
//            System.out.println("пакет ушел в устройство:" + currentNetworkDevice.getDeviceLabel());
            networkPacket = currentNetworkDevice.processNetworkPacket(networkPacket, net);
            // Анализируем ответ сетевого устройства (сброшен, отправлен дальше)
            if (networkPacket.isDropped()) {
                String message = SyslogGenerator.generateSyslogMessage(10, 4, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracer", "Packet is dropped");
                System.out.println(message);
//                System.out.println("SequenceNumber:" + networkPacket.getSequenceNumber());
                if (networkPacket.getSequenceNumber() == 0) {
//                    System.out.println("SequenceNumber:" + networkPacket.getSequenceNumber());
                    infFlow.setFlagIsBackDrop(false);
                } else {
//                    System.out.println("SequenceNumber:" + networkPacket.getSequenceNumber());
                    infFlow.setFlagIsBackDrop(true);
                }
                // Надо проверить, что здесь в случае дропа
//                System.out.println("DroppedConnectionDevice:" + currentNetworkDevice);
                infFlow.setDroppedConnectionDevice(currentNetworkDevice);
//            syslogTrace.addMessageToBufferedLogCache(message);
                return false;
            } else {
                // Определить на какое следующее устройство кидаем пакет
                currentNetworkDevice = networkPacket.getNextNetworkDevice();
                String message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracer", "Packet sent to " +
                        currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                System.out.println(message);
//                syslogTrace.addMessageToBufferedLogCache(message);
            }

        }
        // Пакет дошел до точки, проверяем прямой был ход или обратный
        if (networkPacket.isReceived()) {
            // Прямой ход
            if (networkPacket.getSequenceNumber() == 0) {
                networkPacket.setSequenceNumber(1);
                String message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracert / application: " +
                        IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort(), "Packet successfully received by " + currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                System.out.println(message);
                //Если прямой - меняем местами отправителя и получателя и снова запускаем
/****************************************************/
                nApp2 = infFlow.getSourceApplication();
                nApp1 = infFlow.getDestinationApplication();
                currentNetworkApplicationID = nApp1.getApplicationID();
                networkPacket = new NetworkPacket(nApp1.getNetworkProtocol(), nApp1.getAddressIP(), nApp2.getAddressIP(), nApp1.getPortOut(), nApp2.getPortIn(), "Я к вам пишу — чего же боле?");
                currentNetworkDevice = new NetworkDevice();
                System.out.println("Трейс обратного информационного потока запущен ");
                networkPacket.setSequenceNumber(1);
                // Получаем устройство на котором находимся
                for (i = 0; i < net.getNetworkDeviceList().size(); i++) {
                    int j;
                    for (j = 0; j < net.getNetworkDeviceList().get(i).getNetworkInterfaceList().size(); j++) {
                        if (nApp1.getInterfaceID() == net.getNetworkDeviceList().get(i).getNetworkInterfaceList().get(j).getInterfaceID()) {
                            currentNetworkDevice = net.getNetworkDeviceList().get(i);
                        }
                    }
                }
                System.out.println("устройство идентифицировано:" + currentNetworkDevice.getDeviceLabel());
                // Устанавливаем у пакета указатель на текущее сетевое устройство и статус отправлено устройству
                networkPacket.setNextNetworkDevice(currentNetworkDevice);
                networkPacket.setIsSent(true);
                // Пока пакет не дойдет или не выйдет TTL
                while (!(networkPacket.isReceived()) && (networkPacket.getTTL() > 0)) {
                    // Кидаем пакет в интерфейс сетевого устройства
//            System.out.println("пакет ушел в устройство:" + currentNetworkDevice.getDeviceLabel());
                    networkPacket = currentNetworkDevice.processNetworkPacket(networkPacket, net);
                    // Анализируем ответ сетевого устройства (сброшен, отправлен дальше)
                    if (networkPacket.isDropped()) {
                        message = SyslogGenerator.generateSyslogMessage(10, 4, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracer", "Packet is dropped");
                        System.out.println(message);
//                        System.out.println("SequenceNumber:" + networkPacket.getSequenceNumber());
                        if (networkPacket.getSequenceNumber() == 0) {
//                            System.out.println("SequenceNumber:" + networkPacket.getSequenceNumber());
                            infFlow.setFlagIsBackDrop(false);
                        } else {
//                            System.out.println("SequenceNumber:" + networkPacket.getSequenceNumber());
                            infFlow.setFlagIsBackDrop(true);
                        }
                        // Надо проверить, что здесь в случае дропа
//                        System.out.println("DroppedConnectionDevice:" + currentNetworkDevice);
                        infFlow.setDroppedConnectionDevice(currentNetworkDevice);
//            syslogTrace.addMessageToBufferedLogCache(message);
                        return false;
                    } else {
                        // Определить на какое следующее устройство кидаем пакет
                        currentNetworkDevice = networkPacket.getNextNetworkDevice();
                        message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "Packet tracer", "Packet sent to " +
                                currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                        System.out.println(message);
//                syslogTrace.addMessageToBufferedLogCache(message);
                    }
                }
/***************************************************/
//                return trace(nApp2, nApp1, net, 1);
            }
            //Обратный
            if (networkPacket.isReceived()) {
                String message = SyslogGenerator.generateSyslogMessage(10, 6, currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()), "packet tracert / application: " +
                        IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort(), "Returned packet successfully received by endpoint " + currentNetworkDevice.getDeviceLabel() + "/" + IPv4.convertIPToString(currentNetworkDevice.getNetworkInterfaceList().get(0).getAddressIP()));
                System.out.println(message + "\n");

//                syslogTrace.flushLogCache();
                return true;
            }
        }

//        syslogTrace.flushLogCache();
        return false;
    }

}
