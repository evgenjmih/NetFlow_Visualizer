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

class ConnectorToSystemLinux extends ConnectorToSystem {
    ConnectorToSystemLinux() {
        HashSectionSettings hSS = new HashSectionSettings();
        hSS.setSectionName("systeminfo");
        hSS.setSeparator(":");
        hSS.setValue("deviceLabel", "Static hostname");
        hSS.setValue("vendor", "Hardware Vendor");
        hSS.setValue("typeSW", "Operating System");
        hSS.setValue("versionSW", "Kernel");
        hSS.setValue("typeHW", "Hardware Model");
        hSS.setValue("versionHW", "Firmware Version");
        hSS.setValue("partNumber", "");
        hSS.setValue("serialNumber", "");
        hashSSList.add(0, hSS);

        hSS = new HashSectionSettings();
        hSS.setSectionName("ipconfig");
        hSS.setSeparator(":");
        hSS.setValue("interfaceLabel", "Interface");
        hSS.setValue("interfaceState", "State");
        hSS.setValue("interfaceSpeed", "Speed");
        hSS.setValue("addressIP", "IP-address");
        hSS.setValue("maskIP", "Mask");
        hashSSList.add(1, hSS);

        hSS = new HashSectionSettings();
        hSS.setSectionName("route");
        hSS.setSeparator(" ");
        hSS.setValue("netIP", "Destination");
        hSS.setValue("maskIP", "Genmask");
        hSS.setValue("gatewayIP", "Gateway");
        hSS.setValue("interfaceID", "Iface");
        hSS.setValue("metric", "Metric");
        hashSSList.add(2, hSS);
    }
    NetworkDevice ImportFromFile(String fName) {
        NetworkDevice dev = new NetworkDevice();
        ArrayList<NetworkInterface> interfaceList = new ArrayList<>();
        ArrayList<NetworkRoute> routingList = new ArrayList<>();
        String value = "";
        ArrayList<String[]> valueTable = new ArrayList<>();
        Boolean flagValueNotFound = false;
        IPv4 valueIP = new IPv4();

//        System.out.println("params, file: " + fName + ", section: " + hashSSList.get(0).getSectionName() + ", value: " + hashSSList.get(0).getValue("deviceLabel") + ", separator: " + hashSSList.get(0).getSeparator());
// Вытаскивает данные о системе
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("deviceLabel"), hashSSList.get(0).getSeparator(), 1, "");
        System.out.println("Value: " + value + ", fname: " + fName + ", section: " + hashSSList.get(0).getSectionName() + ", hash: " + hashSSList.get(0).getValue("deviceLabel"));

        if (value != null) {
//            System.out.println("deviceLabel: " + value);
            dev.setDeviceLabel(value);
        } else {
            flagValueNotFound = true;
        }
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("vendor"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {
//            System.out.println("vendor: " + value);
            dev.setVendor(value);
        } else {
            flagValueNotFound = true;
        }
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("typeSW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {
//            System.out.println("typeSW: " + value);
            dev.setTypeSW(value);
        } else {
            flagValueNotFound = true;
        }
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("versionSW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {
//            System.out.println("versionSW: " + value);
            dev.setVersionSW(value);
        } else {
            flagValueNotFound = true;
        }
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("typeHW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {
//            System.out.println("typeHW: " + value);
            dev.setTypeHW(value);
        } else {
            flagValueNotFound = true;
        }
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("versionHW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {
//            System.out.println("versionHW: " + value);
            dev.setVersionHW(value);
        } else {
            flagValueNotFound = true;
        }
//Вытаскивает данные о рабочих интерфейсах
        flagValueNotFound = false;
        int ii = 0;
        while (!flagValueNotFound) {
            NetworkInterface inter = new NetworkInterface();
            ii++;
            String iState = "";
            value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("interfaceLabel"), hashSSList.get(1).getSeparator(), ii, "=");
//            System.out.println("Value: " + value + ", fname: " + fName + ", section: " + hashSSList.get(1).getSectionName() + ", hash: " + hashSSList.get(1).getValue("interfaceLabel"));
            if (value != null) {
//                System.out.println("interfaceLabel: " + value);
                inter.setInterfaceLabel(value);
            }
            else {
                flagValueNotFound = true;
            }
            value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("interfaceState"), hashSSList.get(1).getSeparator(), ii, "=");
            if (value==null) {
                iState="";
            }
            else {
                iState = value;
            }
            if (value != null) {
//                System.out.println("interfaceState: " + value);

            }
            else {
                flagValueNotFound = true;
            }
            value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("interfaceSpeed"), hashSSList.get(1).getSeparator(), ii, "=");
            if (value != null) {
                //               System.out.println("interfaceSpeed: " + value);
                inter.setSpeed(Integer.parseInt(value));
            }
            else {
                flagValueNotFound = true;
            }
            value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("addressIP"), hashSSList.get(1).getSeparator(), ii, "=");

//            System.out.println("Value: " + value + ", fname: " + fName + ", section: " + hashSSList.get(1).getSectionName() + ", hash: " + hashSSList.get(1).getValue("addressIP"));
            if (value != null) {
//                System.out.println("addressIP: " + value);
                inter.setAddressIP(IPv4.convertStringToIP(value));
            }
            else {
                flagValueNotFound = true;
            }
            value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("maskIP"), hashSSList.get(1).getSeparator(), ii, "=");
//            System.out.println("Value: " + value + ", fname: " + fName + ", section: " + hashSSList.get(1).getSectionName() + ", hash: " + hashSSList.get(1).getValue("maskIP"));
            if (value != null) {
//                System.out.println("maskIP: " + value);
                inter.setMaskIP(IPv4.convertCIDRToMask(value.substring(2, value.length() - 1).trim()));
            }
            else {
                flagValueNotFound = true;
            }
            inter.setFlagIsRoutable(true);
//            System.out.println("Flag: " + (!flagValueNotFound) + " " +iState.equalsIgnoreCase("UP") +" iState= 0" + iState+"0");
            inter.setFlagIsUp(iState.equalsIgnoreCase("UP"));
            if (!flagValueNotFound) {interfaceList.add(inter);}
        }
        dev.setFlagIsFirewall(true);
        dev.setNetworkInterfaceList(interfaceList);
//Вытаскивает данные о таблице маршрутизации
        valueTable = findTableInSection(fName, "route", "Kernel IP routing table", 1,"=", "=", " ", 8);
//        System.out.println("ValueTable: " + valueTable);
        if (valueTable != null) {
            int i;
            for (i=0;i<valueTable.size();i++) {
                String[] routeStr = new String[8];
                NetworkRoute routeNet;
                routeStr = valueTable.get(i);
//                System.out.println("routeStr: " + routeStr);
                int interfaceID = 0;
                int j;
//                System.out.println("interfaceList.size(): " + interfaceList.size());
                for (j=0;j<interfaceList.size();j++) {
//                    System.out.println("routeStr[7]: " + routeStr[7]);
                    if (routeStr[7].equalsIgnoreCase(interfaceList.get(j).getInterfaceLabel())) {
                        interfaceID = interfaceList.get(j).getInterfaceID();
                    };
                }
                routeNet = new NetworkRoute(false, routeStr[1].equalsIgnoreCase("0.0.0.0"), false, false, false, false, routeStr[2].toUpperCase().contains("U"), IPv4.convertStringToIP(routeStr[0]), IPv4.convertStringToIP(routeStr[2]), IPv4.convertStringToIP(routeStr[1]), interfaceID, Integer.parseInt(routeStr[4]));
                routingList.add(routeNet);
                // Если это маршрут по умолчанию, дописать его в соответствующий сетевой интерфейс
                if ((routeStr[0].equalsIgnoreCase("0.0.0.0")) && (routeStr[2].equalsIgnoreCase("0.0.0.0"))) {
                    for (ii=0;ii<dev.getNetworkInterfaceList().size();ii++) {
                        if (routeStr[7].equalsIgnoreCase(dev.getNetworkInterfaceList().get(ii).getInterfaceLabel())){
                            dev.getNetworkInterfaceList().get(ii).setDefaultGateway(IPv4.convertStringToIP(routeStr[1]));
                        }

                    }
                }
//                routeNet.print();
            }
            dev.setRoutingList(routingList);

        }
        else {flagValueNotFound = true;}
//Вытаскивает данные о таблице фильтрации
        boolean isInCorrectSection = false;
        boolean isFirewall = false;
        ArrayList <FirewallRule> fRuleList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(fName), Charset.forName("CP1251")))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim(); // Удаляем пробелы в начале и конце строки
                if (line != "") {
                    // Проверяем, является ли строка разделом (например, [route])
                    if (line.startsWith("[") && line.endsWith("]")) {
                        String currentSection = line.substring(1, line.length() - 1).trim();
                        isInCorrectSection = currentSection.equalsIgnoreCase("firewall");
                        continue;
                    }
                    // Если мы в нужном разделе, разбираем строку
                    if (isInCorrectSection) {
                        FirewallRule fRule = new FirewallRule();
                        fRule = fRule.parseRule(line);
                        //System.out.println("Поиск пустого: ");
                        //fRule.print();
                        fRuleList.add(fRule);
                        isFirewall = true;
//                    System.out.println("i: " + line);
//                    System.out.println("o: " + fRule.toIptablesRule());
                    }
                }
            }
            if (isFirewall) {
                dev.setFirewallRuleList(fRuleList);
                dev.setFlagIsFirewall(true);
            }
        }
        catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
        }

        return dev;
    }
}
