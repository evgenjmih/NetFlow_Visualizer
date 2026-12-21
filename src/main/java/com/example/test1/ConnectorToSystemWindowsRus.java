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

class ConnectorToSystemWindowsRus extends ConnectorToSystem {

    NetworkDevice ImportFromFile(String fName) {
        NetworkDevice dev = new NetworkDevice();
        NetworkInterface inter = new NetworkInterface();
        ArrayList <NetworkInterface> interfaceList = new ArrayList<>();
        ArrayList <NetworkRoute> routingList = new ArrayList<>();
        String value = "";
        ArrayList <String[]> valueTable = new ArrayList<>();
        Boolean flagValueNotFound = false;
        IPv4 valueIP = new IPv4();

//        System.out.println("params, file: " + fName + ", section: " + hashSSList.get(0).getSectionName() + ", value: " + hashSSList.get(0).getValue("deviceLabel") + ", separator: " + hashSSList.get(0).getSeparator());
// Вытаскивает данные о системе
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("deviceLabel"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setDeviceLabel(value);}
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("vendor"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setVendor(value);}
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("typeSW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setTypeSW(value);}
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("versionSW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setVersionSW(value);}
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("typeHW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setTypeHW(value);}
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("versionHW"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setVersionHW(value);}
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(0).getSectionName(), hashSSList.get(0).getValue("vendor"), hashSSList.get(0).getSeparator(), 1, "");
        if (value != null) {dev.setVendor(value);}
        else {flagValueNotFound = true;}
//Вытаскивает данные о первом из рабочих интерфейсов, дописать
        value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("addressIP"), hashSSList.get(1).getSeparator(), 1, "");
        if (value != null) {
            inter.setAddressIP(IPv4.convertStringToIP(value));
        }
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("maskIP"), hashSSList.get(1).getSeparator(), 1, "");
        if (value != null) {
            inter.setMaskIP(IPv4.convertStringToIP(value));
        }
        else {flagValueNotFound = true;}
        value = findValueInSection(fName, hashSSList.get(1).getSectionName(), hashSSList.get(1).getValue("defaultGateway"), hashSSList.get(1).getSeparator(), 1, "");
        if (value != null) {
            inter.setDefaultGateway(IPv4.convertStringToIP(value));
        }
        else {flagValueNotFound = true;}
        inter.setFlagIsRoutable(false);
        interfaceList.add(inter);
        dev.setNetworkInterfaceList(interfaceList);
//Вытаскивает данные о таблице маршрутизации
        valueTable = findTableInSection(fName, "route", "IPv4 таблица маршрута", 3,"=", "=", "  ", 5);
        if (valueTable != null) {
            int i;
            for (i=0;i<valueTable.size();i++) {
                String[] routeStr = new String[5];
                NetworkRoute routeNet;
                routeStr = valueTable.get(i);
                int interfaceID = 0;
                if (routeStr[2].equalsIgnoreCase("On-link")) {routeStr[2]="0.0.0.0";}
                int j;
                for (j=0;j<interfaceList.size();j++) {
                    if (IPv4.convertStringToIP(routeStr[3]) == interfaceList.get(j).getAddressIP()) {
                        interfaceID = interfaceList.get(j).getInterfaceID();
                    };
                }
                routeNet = new NetworkRoute(false, routeStr[2].equalsIgnoreCase("0.0.0.0"), false, false, false, false, true, IPv4.convertStringToIP(routeStr[0]), IPv4.convertStringToIP(routeStr[1]), IPv4.convertStringToIP(routeStr[2]), interfaceID, Integer.parseInt(routeStr[4]));
//                routeNet.print();
                routingList.add(routeNet);
            }
            dev.setRoutingList(routingList);
        }
        else {flagValueNotFound = true;}
        return dev;
    }
    ConnectorToSystemWindowsRus(){
        HashSectionSettings hSS = new HashSectionSettings();
        hSS.setSectionName("systeminfo");
        hSS.setSeparator(":");
        hSS.setValue("deviceLabel", "Имя узла");
        hSS.setValue("vendor", "Изготовитель системы");
        hSS.setValue("typeSW", "Название ОС");
        hSS.setValue("versionSW", "Версия ОС");
        hSS.setValue("typeHW", "Модель системы");
        hSS.setValue("versionHW", "Версия BIOS");
        hSS.setValue("partNumber", "");
        hSS.setValue("serialNumber", "");
        hashSSList.add(0, hSS);

        hSS = new HashSectionSettings();
        hSS.setSectionName("ipconfig");
        hSS.setSeparator(":");
        hSS.setValue("addressIP","IPv4-адрес. . . . . . . . . . . .");
        hSS.setValue("maskIP","Маска подсети . . . . . . . . . .");
        hSS.setValue("defaultGateway","Основной шлюз. . . . . . . . .");
// Другой разделитель - " "
        hSS.setValue("interfaceLabel","Адаптер Ethernet");
        hashSSList.add(1, hSS);

        hSS = new HashSectionSettings();
        hSS.setSectionName("route");
        hSS.setSeparator("  ");
        hSS.setValue("netIP","Сетевой адрес");
        hSS.setValue("maskIP","Маска подсети");
        hSS.setValue("gatewayIP","Адрес шлюза");
        hSS.setValue("interfaceID","Интерфейс");
        hSS.setValue("metric","Метрика");
        hashSSList.add(2, hSS);
    }
}
