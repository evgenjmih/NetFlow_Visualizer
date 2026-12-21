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

class IPv4 {
    private int[] intIP = new int[4];
    private String strIP = "";

    static String convertIPToString(int[] iIP) {
        String str = Integer.toString(iIP[0]) + "." + Integer.toString(iIP[1]) + "." + Integer.toString(iIP[2]) + "." + Integer.toString(iIP[3]);
//        System.out.println("IPv4 конвертор, IP: " + str);
        return (str);
    }

    static int[] convertStringToIP(String sIP) {
        String[] parts = sIP.split("\\.");
        int[] iIP = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            iIP[i] = parseInt(parts[i]);
        }
        return (iIP);
    }

    static int[] convertCIDRToMask(String sCidr) {
        int[] iIP = new int[4];
        int cidr = Integer.parseInt(sCidr);
        if (cidr < 0 || cidr > 32) {
            throw new IllegalArgumentException("CIDR must be between 0 and 32");
        }
        int mask = 0xffffffff << (32 - cidr);
        iIP[0] = (mask >> 24) & 0xff;
        iIP[1] = (mask >> 16) & 0xff;
        iIP[2] = (mask >> 8) & 0xff;
        iIP[3] = mask & 0xff;
        return (iIP);
    }

    static int convertMaskToCidr(int[] mask) {
        int cidr = 0;
        for (int octet : mask) {
            if (octet == 255) {
                cidr += 8;
            } else {
                int m = octet & 0xFF;
                while (m != 0) {
                    cidr++;
                    m <<= 1;
                }
                break;
            }
        }
        return cidr;
    }

    public static int[] calculateSubnet(int[] ip, int[] mask) {
        if (ip == null || mask == null || ip.length != 4 || mask.length != 4) {
            throw new IllegalArgumentException("IP and mask must be non-null int[4] arrays");
        }
        int[] subnet = new int[4];
        for (int i = 0; i < 4; i++) {
            // Проверяем, что значения в допустимом диапазоне
            if (ip[i] < 0 || ip[i] > 255 || mask[i] < 0 || mask[i] > 255) {
                throw new IllegalArgumentException("IP and mask bytes must be in range [0, 255]");
            }
            // Вычисляем подсеть побитовым AND
            subnet[i] = ip[i] & mask[i];
        }
        return subnet;
    }

    static boolean IsAddressEquals(int[] intIP1, int[] intIP2) {
        return Arrays.equals(intIP1, intIP2);
    }

    static boolean IsInTheSameSubnetwork(int[] intIP1, int[] intMask1, int[] intIP2, int[] intMask2) {
        // Проверяем, что маски одинаковые (в 98% случаев иное будет означать ошибку)
        for (int i = 0; i < 4; i++) {
            if (intMask1[i] != intMask2[i]) {
                return false;
            }
        }
        // Вычисляем адреса подсетей для каждого IP
        int[] subnet1 = new int[4];
        int[] subnet2 = new int[4];
        for (int i = 0; i < 4; i++) {
            subnet1[i] = intIP1[i] & intMask1[i];
            subnet2[i] = intIP2[i] & intMask2[i];
        }
        // Сравниваем адреса подсетей
        for (int i = 0; i < 4; i++) {
            if (subnet1[i] != subnet2[i]) {
                return false;
            }
        }
        return true;
    }
    // Проверка нулевого IP
    static boolean isZeroIP(int[] ip) {
        return ip[0] == 0 && ip[1] == 0 && ip[2] == 0 && ip[3] == 0;
    }
    static boolean IsInSubnetwork(int[] intIP, int[] netIP, int[] intMask) {
        // Проверяем, что все массивы имеют длину 4 (IPv4)
        if (intIP.length != 4 || netIP.length != 4 || intMask.length != 4) {
            throw new IllegalArgumentException("IP-адрес, адрес сети и маска должны состоять из 4 октетов");
        }

        // Проверяем, что все октеты в допустимом диапазоне (0-255)
        for (int i = 0; i < 4; i++) {
            if (intIP[i] < 0 || intIP[i] > 255 ||
                    netIP[i] < 0 || netIP[i] > 255 ||
                    intMask[i] < 0 || intMask[i] > 255) {
                throw new IllegalArgumentException("Октеты IP-адреса, адреса сети и маски должны быть в диапазоне 0-255");
            }
        }

        // Вычисляем сетевой адрес для переданного IP и маски
        int[] calculatedNetIP = new int[4];
        for (int i = 0; i < 4; i++) {
            calculatedNetIP[i] = intIP[i] & intMask[i];
        }

        // Сравниваем вычисленный сетевой адрес с переданным
        for (int i = 0; i < 4; i++) {
            if (calculatedNetIP[i] != netIP[i]) {
                return false;
            }
        }

        return true;
    }
}
