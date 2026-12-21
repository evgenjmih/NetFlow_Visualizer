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

class IPNetwork {
    private static int count = 1;
    int[] netIP = new int[4];
    int[] maskIP = new int[4];
    IPNetwork (int[] nIP, int[] mIP) {
        netIP = nIP;
        maskIP = mIP;
    }
    Boolean IsAddresBelongsToNetwork(int[] nIP, int[] mIP) {
        for (int i = 0; i < 4; i++) {
            // Применяем маску к IP-адресу и сравниваем с сетью
            if ((nIP[i] & mIP[i]) != (netIP[i] & maskIP[i])) {
                return false;
            }
        }
        return true;
    }
}
