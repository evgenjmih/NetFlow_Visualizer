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

class NetworkDevice {
    private static int count = 0;
    public enum networkDeviceType {
        UNKNOWN("Неизвестное устройство"),
        SERVER("Сервер"),
        PC("АРМ"),
        ROUTER("Маршрутизатор"),
        L3SWITCH("L3 коммутатор"),
        FIREWALL("МСЭ");

        private String label;

        networkDeviceType(String label) {
            this.label = label;
        }

        public String toString() {
            return label;
        }
    }

    private int deviceID;
    private String deviceLabel;
    private String vendor;
    private String typeSW;
    private String versionSW;
    private String typeHW;
    private String versionHW;
    private String partNumber;
    private String serialNumber;
    private String placement;
    private ArrayList <NetworkInterface> networkInterfaceList = new ArrayList<>();
    private Boolean flagIsFirewall;
    private networkDeviceType deviceType;
    private ArrayList <NetworkRoute> RoutingList = new ArrayList<>();
    private ArrayList <FirewallRule> firewallRuleList = new ArrayList<>();


    NetworkDevice()
    {
        deviceID=count++;
        deviceLabel="";
        vendor="";
        typeSW="";
        versionSW="";
        typeHW="";
        versionHW="";
        partNumber="";
        serialNumber="";
        placement="";

        networkInterfaceList.add(new NetworkInterface());
        flagIsFirewall = false;
        deviceType = networkDeviceType.UNKNOWN;
    }
    NetworkDevice(String dLabel, String ven, String tSW, String vSW, String tHW, String vHW, String pNumber, String sNumber, String pl, ArrayList <NetworkInterface> nInterfaceList, Boolean fFirewall, networkDeviceType dType)
    {
        deviceID=count++;
        deviceLabel=dLabel;
        vendor=ven;
        typeSW=tSW;
        versionSW=vSW;
        typeHW=tHW;
        versionHW=vHW;
        partNumber=pNumber;
        serialNumber=sNumber;
        placement=pl;
        networkInterfaceList = nInterfaceList;
        flagIsFirewall = fFirewall;
        deviceType=dType;
    }
    // Не использовать (временный)
    NetworkDevice(int dID, String dLabel, String ven, String tSW, String vSW, String tHW, String vHW, String pNumber, String sNumber, String pl, ArrayList <NetworkInterface> nInterfaceList, Boolean fFirewall, networkDeviceType dType)
    {
        deviceID=dID;
        deviceLabel=dLabel;
        vendor=ven;
        typeSW=tSW;
        versionSW=vSW;
        typeHW=tHW;
        versionHW=vHW;
        partNumber=pNumber;
        serialNumber=sNumber;
        placement=pl;
        networkInterfaceList = nInterfaceList;
        flagIsFirewall = fFirewall;
        deviceType=dType;
    }
    NetworkPacket processNetworkPacket(NetworkPacket networkPacket, InterNetwork net) {
        int i;
        String message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " received");
        System.out.println(message);
        //        syslogTrace.addMessageToBufferedLogCache(message);

        networkPacket.setIsReceived(false);
        networkPacket.setIsSent(false);
        networkPacket.setIsDropped(false);

        //Если это устройство - отправитель
        if (IsAddressOnDevice(networkPacket.getSourceAddress())) {
            // Проверяем, что устройство является МСЭ
            if (flagIsFirewall) {
                //Применяем правила фильтрации
                if (!(applyFilterChainRules(networkPacket, firewallRuleList, FirewallRule.RuleChain.OUTPUT))) {
                    System.out.println((applyFilterChainRules(networkPacket, firewallRuleList, FirewallRule.RuleChain.OUTPUT)));
                    networkPacket.setIsDropped(true);
                    message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is dropped, filtered by firewall");
                    System.out.println(message);
                    //        syslogTrace.addMessageToBufferedLogCache(message);
                }
            }
            //Выполняем роутинг
            if (getNextHop(networkPacket, net.getNetworkDeviceList()) == null) {
                networkPacket.setIsDropped(true);
                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is dropped, no route to host");
                System.out.println(message);
                //        syslogTrace.addMessageToBufferedLogCache(message);
            } else {
                networkPacket.setNextNetworkDevice(getNextHop(networkPacket, net.getNetworkDeviceList()));
                networkPacket.setIsSent(true);
                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is sent to next hop: " + networkPacket.getNextNetworkDevice().getDeviceLabel());
                System.out.println(message);
                //        syslogTrace.addMessageToBufferedLogCache(message);
            }
        }
        else {
            //Выполняем роутинг
            if (getNextHop(networkPacket, net.getNetworkDeviceList()) == null) {
                networkPacket.setIsDropped(true);
                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is dropped, no route to host");
                System.out.println(message);
                //        syslogTrace.addMessageToBufferedLogCache(message);
            } else {
                networkPacket.setNextNetworkDevice(getNextHop(networkPacket, net.getNetworkDeviceList()));
                networkPacket.setIsSent(true);
                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is sent to next hop: " + networkPacket.getNextNetworkDevice().getDeviceLabel());
                System.out.println(message);
                //        syslogTrace.addMessageToBufferedLogCache(message);
            }
            //Если это устройство - получатель
            if (IsAddressOnDevice(networkPacket.getDestinationAddress())) {
                // Проверяем, что устройство является МСЭ
                if (flagIsFirewall) {
                    //Если это устройство - МСЭ, применяем правила фильтрации
                    if (!(applyFilterChainRules(networkPacket, firewallRuleList, FirewallRule.RuleChain.INPUT))) {
                        networkPacket.setIsDropped(true);
                        message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is dropped, filtered by firewall");
                        System.out.println(message);
                        //        syslogTrace.addMessageToBufferedLogCache(message);
                    }
                    else {
                        networkPacket.setIsReceived(true);
                    }
                }
            }
            else {
                // Проверяем, что устройство является МСЭ
                if (flagIsFirewall) {
                    //Если это промежуточное устройство, применяем правила фильтрации
//                    System.out.println("МСЭ: " + deviceLabel);
                    if (!(applyFilterChainRules(networkPacket, firewallRuleList, FirewallRule.RuleChain.FORWARD))) {
                        networkPacket.setIsDropped(true);
                        message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "network driver", "Packet addressed to " + IPv4.convertIPToString(networkPacket.getDestinationAddress()) + ":" + networkPacket.getDestinationPort() + " is dropped, filtered by firewall");
                        System.out.println(message);
                        //        syslogTrace.addMessageToBufferedLogCache(message);
                    }
                    else {
                        networkPacket.setIsSent(true);
                    }
                }
            }
        }

        networkPacket.setTTL(networkPacket.getTTL()-1);
        return networkPacket;
    }

    private boolean IsAddressOnDevice(int[] iIP) {
        int i;
        for (i = 0; i < this.networkInterfaceList.size(); i++) {
            if (IPv4.IsAddressEquals(iIP, this.networkInterfaceList.get(i).getAddressIP())) {
                return true;
            }
        }
        return false;
    }

    private boolean applyFilterChainRules(NetworkPacket nPacket, ArrayList<FirewallRule> ruleTable, FirewallRule.RuleChain chainName) {
        String message;
        FirewallRule.FWAction ChainPolicy = FirewallRule.FWAction.DROP;
//        System.out.println("applyFilterChainRules");
        // Виртуальные пакеты для проверки и построения инфопотоков
        if ((nPacket.getSourcePort() == 0) && (nPacket.getDestinationPort() == 0)) {
            return true;
        }
        // Пакеты в рамках установленных TCP сессий
        if ((nPacket.getNetworkProtocol() == NetworkPacket.NetworkProtocol.TCP) && (nPacket.getSequenceNumber() > 0)) {
            message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                    "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is passed thru as an established TCP session firewall on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
            System.out.println(message);
            return true;
        }
        for (int i = 0; i < ruleTable.size(); i++) {
            //System.out.println("Перебираем правила" + i);
            //System.out.println("Цепочка: " + chainName+ " политика по умолчанию найдена: " + (ruleTable.get(i).getChain())+"/"+chainName);
            //System.out.println("Цепочка: " + chainName+ " политика по умолчанию найдена: "+(ruleTable.get(i).getChain()==chainName));
            // не соответствует


            if (ruleTable.get(i).getChain() == chainName) {
                if (ruleTable.get(i).getRuleType() == FirewallRule.RuleType.POLICY) {
                    ChainPolicy = ruleTable.get(i).getRuleAction();
//                    System.out.println("Политика по умолчанию: " + ChainPolicy);
                    message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                            "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " processes by " + ruleTable.get(i).getChain() + " chain, default policy is set to : " + ruleTable.get(i).getRuleAction());
                    System.out.println(message);
                    //        syslogTrace.addMessageToBufferedLogCache(message);
                } else {
//                        ruleTable.get(i).print();
                    if (IsPacketMatchRule(nPacket, ruleTable.get(i))) {
                        switch (ruleTable.get(i).getRuleAction()) {
                            case FirewallRule.FWAction.ACCEPT:
                                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                                        "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is passed thru by ACCEPT action of firewall rule: " + ruleTable.get(i).getRuleID() + "/" + ruleTable.get(i).getRuleLabel() + " on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
                                System.out.println(message);
                                return true;
                            case FirewallRule.FWAction.DROP:
                                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                                        "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is dropped by DROP action of firewall rule: " + ruleTable.get(i).getRuleID() + "/" + ruleTable.get(i).getRuleLabel() + " on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
                                System.out.println(message);
                                return false;
                            case FirewallRule.FWAction.REJECT:
                                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                                        "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is dropped by REJECT action of firewall rule: " + ruleTable.get(i).getRuleID() + "/" + ruleTable.get(i).getRuleLabel() + " on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
                                System.out.println(message);
                                return false;
                            case FirewallRule.FWAction.RETURN:
                                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                                        "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is dropped by RETURN action of firewall rule: " + ruleTable.get(i).getRuleID() + "/" + ruleTable.get(i).getRuleLabel() + " on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
                                System.out.println(message);
                                return false;
                            case FirewallRule.FWAction.LOG:
                                message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                                        "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is passed thru by LOG action of firewall rule: " + ruleTable.get(i).getRuleID() + "/" + ruleTable.get(i).getRuleLabel() + " on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
                                System.out.println(message);
                                //        syslogTrace.addMessageToBufferedLogCache(message);
                                return true;

                        }
                    }
                }
            }
        }
        if (ChainPolicy == FirewallRule.FWAction.ACCEPT) {
            message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                    "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is passed thru by default firewall policy on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
            System.out.println(message);
            //        syslogTrace.addMessageToBufferedLogCache(message);
            return true;
        } else {
            message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "firewall",
                    "Packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " is dropped by default firewall policy on : " + nPacket.getNextNetworkDevice().getDeviceLabel());
            System.out.println(message);
            //        syslogTrace.addMessageToBufferedLogCache(message);
            return false;
        }
    }
    //Проверяем соответствие пакет правилу МСЭ
    private boolean IsPacketMatchRule(NetworkPacket nPacket, FirewallRule rule) {
        if (!((IPv4.IsInSubnetwork(nPacket.getSourceAddress(), rule.getSourceAddress(), rule.getSourceMask()) || (IPv4.isZeroIP(rule.getSourceAddress()))))) {
            return false;
        }
//            else {System.out.println(IPv4.convertIPToString(nPacket.getSourceAddress())+"="+IPv4.convertIPToString(rule.getSourceAddress())+" "+IPv4.convertIPToString(rule.getSourceMask()));}
        if (!((IPv4.IsInSubnetwork(nPacket.getDestinationAddress(), rule.getDestinationAddress(), rule.getDestinationMask()) || (IPv4.isZeroIP(rule.getDestinationAddress()))))) {
            return false;
        }
//          else {System.out.println(IPv4.convertIPToString(nPacket.getDestinationAddress())+"="+IPv4.convertIPToString(rule.getDestinationAddress())+" "+IPv4.convertIPToString(rule.getDestinationMask()));}
        if (!((nPacket.getSourcePort() == rule.getSourcePort()) || (rule.getSourcePort() == 0))) {
            return false;
        }
//            else {System.out.println(nPacket.getSourcePort()+"="+rule.getSourcePort());}
        if (!((nPacket.getDestinationPort() == rule.getDestinationPort()) || (rule.getDestinationPort() == 0))) {
            return false;
        }
//            else {System.out.println(nPacket.getDestinationPort()+"= rule destination port"+rule.getDestinationPort());}
        if (!(nPacket.getNetworkProtocol() == rule.getProtocol()) || (rule.getProtocol() == NetworkPacket.NetworkProtocol.ANY)) {
            return false;
        }
        return true;


    }
    public NetworkDevice getNextHop(NetworkPacket nPacket, ArrayList<NetworkDevice> deviceList) {
        int[] destAddress = nPacket.getDestinationAddress();
        String message;
        // 1. Проверяем, не является ли адрес назначения локальным для этого устройства

        if (IsAddressOnDevice(nPacket.getDestinationAddress())) {
            nPacket.setIsReceived(true);
            return this; // пакет достиг конечного устройства (этого устройства)
        }

        // 2. Ищем лучший маршрут в таблице маршрутизации
        NetworkRoute bestRoute = findBestRoute(destAddress);
        message = SyslogGenerator.generateSyslogMessage(10, 6, deviceLabel + "/" + IPv4.convertIPToString(networkInterfaceList.get(0).getAddressIP()), "routing module", "For packet addressed to " + IPv4.convertIPToString(nPacket.getDestinationAddress()) + ":" + nPacket.getDestinationPort() + " found route: " + IPv4.convertIPToString(bestRoute.getNetIP()) + "/" + IPv4.convertIPToString(bestRoute.getMaskIP()) + "/" + bestRoute.isConnected());
        System.out.println(message);

        if (bestRoute == null) {
            return null; // маршрут не найден
        }

        // 3. Если маршрут локальный (доставка на интерфейс)
        //    if (bestRoute.isLocal()) {
        //       // Ищем устройство, подключенное к этому интерфейсу
        //      return findDeviceConnectedToInterface(bestRoute.getInterfaceID(), deviceList);
        //    }

        // 4. Если маршрут подключенный (connected), ищем устройство в той же сети
        // 3. Если маршрут локальный/подключенный (connected), ищем устройство в той же сети
        if (bestRoute.isConnected()) {
            return findDeviceInNetwork(destAddress, bestRoute.getNetIP(),
                    bestRoute.getMaskIP(), deviceList);
        } else {
            // 4. Если указан шлюз, ищем устройство с таким IP
            if (!IPv4.isZeroIP(bestRoute.getGatewayIP())) {
                return findDeviceByIP(bestRoute.getGatewayIP(), deviceList);
            }

        }

        // 5. Если ничего не найдено, возвращаем null
        return null;
    }

    // Вспомогательный метод для поиска маршрута
    private NetworkRoute findBestRoute(int[] destAddress) {
        NetworkRoute bestRoute = null;
        int i;

        for (i = 0; i < this.RoutingList.size(); i++) {
            // Проверяем, находится ли адрес назначения в сети с прямым подключением
            if (IPv4.IsInTheSameSubnetwork(destAddress, RoutingList.get(i).getMaskIP(), RoutingList.get(i).getNetIP(), RoutingList.get(i).getMaskIP()) && (RoutingList.get(i).isConnected())) {
                bestRoute = RoutingList.get(i);
            }
        }
        if (bestRoute == null) {
            for (i = 0; i < this.RoutingList.size(); i++) {
                // Проверяем, находится ли адрес назначения в сети доступной через шлюз
                if (IPv4.IsInTheSameSubnetwork(destAddress, RoutingList.get(i).getMaskIP(), RoutingList.get(i).getNetIP(), RoutingList.get(i).getMaskIP()) && (!RoutingList.get(i).isConnected())) {
                    bestRoute = RoutingList.get(i);
                }
            }
        }
        if (bestRoute == null) {
            for (i = 0; i < this.RoutingList.size(); i++) {
                // Проверяем, есть ли шлюз по умолчанию и выбираем его
                if ((IPv4.isZeroIP(RoutingList.get(i).getMaskIP()) && (IPv4.isZeroIP(RoutingList.get(i).getNetIP())))) {
                    bestRoute = RoutingList.get(i);
                }
            }
        }
        return bestRoute;
    }

    // Вспомогательный метод для поиска устройства в сети
    private NetworkDevice findDeviceInNetwork(int[] destAddress, int[] netIP, int[] maskIP,
                                              ArrayList<NetworkDevice> deviceList) {
        for (NetworkDevice device : deviceList) {
            // Пропускаем текущее устройства
            if (!(device == this)) {
                // Если интерфейс устройство имеет адрес destination и принадлежит запрошенной сети
                for (int i = 0; i < device.getNetworkInterfaceList().size(); i++) {
                    if (IPv4.IsAddressEquals(device.getNetworkInterfaceList().get(i).getAddressIP(), destAddress) && (IPv4.IsInSubnetwork(destAddress, netIP, maskIP))) {
                        return device;
                    }
                }
            }
        }
        return null;
    }

    // Вспомогательный метод для поиска устройства по IP
    private NetworkDevice findDeviceByIP(int[] ipAddress, ArrayList<NetworkDevice> deviceList) {
        for (NetworkDevice device : deviceList) {
            // Пропускаем текущее устройство
            if (device == this) continue;

            for (NetworkInterface intf : device.getNetworkInterfaceList()) {
                if (Arrays.equals(intf.getAddressIP(), ipAddress)) {
                    return device;
                }
            }
        }
        return null;
    }

    // Вспомогательный метод для поиска устройства, подключенного к интерфейсу
    private NetworkDevice findDeviceConnectedToInterface(int interfaceID,
                                                         ArrayList<NetworkDevice> deviceList) {
        for (NetworkDevice device : deviceList) {
            if (device != this) {
                return device;
            }
        }
        return null;
    }


    void getNetworkPacketState() {

    }
    Boolean loadFromDB(int ID){
        try {
            deviceID =ID;
            deviceLabel = "PT NGFW node 1";
            vendor = "Positive Technologies";
            typeSW = "PT NGFW";
            versionSW = "1.0.0";
            typeHW = "1010";
            versionHW = "1.0.0";
            partNumber = "001-000001";
            serialNumber = "00000001";
            placement = "ЦОД 1, шкаф 1, 1U";
            System.out.println("networkInterfaceList size: " + networkInterfaceList.size() + "\n");
            networkInterfaceList.set(0, new NetworkInterface());
            System.out.println("networkInterfaceList size: " + networkInterfaceList.size() + "\n");
            networkInterfaceList.add(new NetworkInterface());
            System.out.println("networkInterfaceList size: " + networkInterfaceList.size() + "\n");
            flagIsFirewall = false;
            return (true);
        }
        catch(Exception e) {return (false);}
    }
    Boolean loadFromFile(String fileName){
        try{
            deviceID=1;
            deviceLabel="PT NGFW node 1";
            vendor="Positive Technologies";
            typeSW="PT NGFW";
            versionSW="1.0.0";
            typeHW="1010";
            versionHW="1.0.0";
            partNumber="001-000001";
            serialNumber="00000001";
            placement="ЦОД 1, шкаф 1, 1U";
            networkInterfaceList.set(0, new NetworkInterface());;
            networkInterfaceList.add(new NetworkInterface());
            flagIsFirewall = false;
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
    int getDeviceID() {return deviceID;}
    String getVendor() {return vendor;}
    String getDeviceLabel(){return deviceLabel;}
    String getTypeSW() {return typeSW;}
    String getVersionSW() {return versionSW;}
    String getTypeHW() {return typeHW;}
    String getVersionHW() {return versionHW;}
    String getPartNumber() {return partNumber;}
    String getSerialNumber() {return serialNumber;}
    String getPlacement() {return placement;}
    ArrayList <NetworkInterface> getNetworkInterfaceList() {return networkInterfaceList;}
    Boolean getFlagIsFirewall() {return flagIsFirewall;}
    ArrayList <NetworkRoute> getRoutingList(){return RoutingList;}
    ArrayList <FirewallRule> getFirewallRuleList(){return firewallRuleList;}

    NetworkDevice.networkDeviceType getDeviceType() {
        return deviceType;
    }

    Boolean setVendor(String ven) {vendor = ven; return true;}
    Boolean setDeviceLabel(String dLabel){deviceLabel = dLabel; return true;}
    Boolean setTypeSW(String tSW) {typeSW = tSW; return true;}
    Boolean setVersionSW(String vSW) {versionSW = vSW; return true;}
    Boolean setTypeHW(String tHW) {typeHW = tHW; return true;}
    Boolean setVersionHW(String vHW) {versionHW = vHW; return true;}
    Boolean setPartNumber(String pNumber) {partNumber = pNumber;return true;}
    Boolean setSerialNumber(String sNumber) {serialNumber = sNumber; return true;}
    Boolean setPlacement(String pl) {placement = pl; return true;}
    Boolean setNetworkInterfaceList(ArrayList <NetworkInterface> nInterfaceList) {networkInterfaceList = nInterfaceList; return true;}
    Boolean setFlagIsFirewall(Boolean fIsFirewall) {flagIsFirewall = fIsFirewall; return true;}
    Boolean setRoutingList(ArrayList <NetworkRoute> rList) {RoutingList = rList; return true;}
    Boolean setFirewallRuleList(ArrayList <FirewallRule> rList) {firewallRuleList = rList; return true;}

    Boolean setDeviceType(NetworkDevice.networkDeviceType dType) {
        deviceType = dType;
        return true;
    }

    Boolean print() {
        System.out.println("Объект NetworkDevice: " + deviceID);
        System.out.println("Переменная название устройства: " + deviceLabel);
        System.out.println("Переменная производитель устройства: " + vendor);
        System.out.println("Переменная модель устройства: " + typeHW);
        System.out.println("Переменная версия устройства: " + versionHW);
        System.out.println("Переменная операционная система: " + typeSW);
        System.out.println("Переменная версия операционной системы: " + versionSW);
        System.out.println("Переменная part номер: " + partNumber);
        System.out.println("Переменная серийный номер: " + serialNumber);
        System.out.println("Переменная место размещения устройства: " + placement);
        System.out.println("Переменная тип устройства: " + deviceType);
        System.out.println("Флаг Firewall: " + flagIsFirewall);
        for (int i = 0; i < networkInterfaceList.size(); i++) {
            networkInterfaceList.get(i).print();
        }
        for (int i = 0; i < RoutingList.size(); i++) {
            RoutingList.get(i).print();
        }
        for (int i = 0; i < firewallRuleList.size(); i++) {
            firewallRuleList.get(i).print();
        }
        System.out.println("\n");
        return true;
    }
}
// Класс объектов сеть, предполагается существование одного только объекта
