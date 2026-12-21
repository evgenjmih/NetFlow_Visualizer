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

class NetworkRoute {
    // Linux 192.168.12.0/24 dev eth0  proto kernel  scope link  src 192.168.12.101 default via 192.168.12.1 dev eth0
// Windows Сетевой адрес           Маска сети      Адрес шлюза       Интерфейс  Метрика
//          0.0.0.0          0.0.0.0   192.168.50.100   192.168.50.190     25
    private static int count = 0;
    private int routeID;
    private Boolean flagIsLocal;
    private Boolean flagIsConnected;
    private Boolean flagIsUp;
    private Boolean flagIsStatic;
    private Boolean flagIsRIP;
    private Boolean flagIsMobile;
    private Boolean flagIsBGP;
    private int[] netIP = new int[4];
    private int[] maskIP = new int[4];
    private int[] gatewayIP = new int[4];
    private int interfaceID;
    private int metric;
    NetworkRoute(Boolean fIsLocal, Boolean fIsConnected, Boolean fIsStatic, Boolean fIsRIP, Boolean fIsMobile, Boolean fIsBGP, Boolean fIsUp, int[] nIP, int[] mIP, int[] gIP, int iID, int metr) {
        routeID = count++;
        flagIsLocal = fIsLocal;
        flagIsConnected = fIsConnected;
        flagIsStatic = fIsStatic;
        flagIsRIP = fIsRIP;
        flagIsMobile = fIsMobile;
        flagIsBGP = fIsBGP;
        netIP = nIP;
        maskIP = mIP;
        gatewayIP = gIP;
        interfaceID = iID;
        metric = metr;
        flagIsUp = fIsUp;
    }
    Boolean print() {
        System.out.println("Объект NetworkRoute: " + routeID);
        System.out.println("Переменная interfaceID: " + interfaceID);
        System.out.println("Переменная адрес сети: " + Arrays.toString(netIP));
        System.out.println("Переменная маска подсети: " + Arrays.toString(maskIP));
        System.out.println("Переменная шлюз по умолчанию: " + Arrays.toString(gatewayIP));
        System.out.println("Переменная метрика: " + metric);
        System.out.println("Флаг Local: " + flagIsLocal);
        System.out.println("Флаг Connected: " + flagIsConnected);
        System.out.println("Флаг Up: " + flagIsUp);
        System.out.println("Флаг RIP: " + flagIsStatic);
        System.out.println("Флаг RIP: " + flagIsRIP);
        System.out.println("Флаг Mobile: " + flagIsMobile);
        System.out.println("Флаг BGP: " + flagIsBGP + "\n");
        return true;
    }
    //Геттеры и сеттеры
    int getRouteID() {
        return routeID;
    }

    Boolean isLocal() {
        return flagIsLocal;
    }

    Boolean isConnected() {
        return flagIsConnected;
    }

    Boolean isStatic() {
        return flagIsStatic;
    }

    Boolean isRIP() {
        return flagIsRIP;
    }

    Boolean isMobile() {
        return flagIsMobile;
    }

    Boolean isBGP() {
        return flagIsBGP;
    }

    Boolean isUp() {
        return flagIsUp;
    }

    int[] getNetIP() {
        return netIP;
    }

    ;

    int[] getMaskIP() {
        return maskIP;
    }

    int[] getGatewayIP() {
        return gatewayIP;
    }

    int getInterfaceID() {
        return interfaceID;
    }

    int getMetric() {
        return metric;
    }
}
