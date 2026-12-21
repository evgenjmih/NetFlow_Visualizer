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

class ConnectorToSystem {
    private int deviceID;
    String deviceLabel;
    String vendor;
    String typeSW;
    String versionSW;
    String typeHW;
    String versionHW;
    String partNumber;
    String serialNumber;
    ArrayList <NetworkInterface> networkInterfaceList = new ArrayList<>();
    ArrayList <NetworkRoute> RoutingList = new ArrayList<>();
    // Роли сетевым хостам, признак FW и признак Routing интерфейсам невозможно назначить автоматически, только оператор
    private String placement;
    private NetworkDevice.networkDeviceType deviceType;
    private Boolean flagIsFirewall;
    // Ключи по которым будем искать значения
    ArrayList <HashSectionSettings> hashSSList = new ArrayList<>();
    NetworkDevice ImportFromFile(String fName) {
        return new NetworkDevice();
    }
    String findValueInSection(String fName, String section, String key, String separator, int subSection, String subSectionSeparator) {
        boolean isInCorrectSection = false;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(fName), Charset.forName("CP1251")))) {
            String line;
            int count = 1;
            while ((line = reader.readLine()) != null) {
                line = line.trim(); // Удаляем пробелы в начале и конце строки

                // Проверяем, является ли строка разделом (например, [route])
                if (line.startsWith("[") && line.endsWith("]")) {
                    String currentSection = line.substring(1, line.length() - 1).trim();
                    isInCorrectSection = currentSection.equalsIgnoreCase(section);
                    continue;
                }

                // Если мы в нужном разделе, ищем ключ
                if (isInCorrectSection && line.contains(separator)) {
                    String[] parts = line.split(separator, 2); // Разделяем по первому сепаратору
                    String currentKey = parts[0].trim();
//                    System.out.println(", key1: " + key + " key2: " +currentKey + " in line: " + line);
                    if (currentKey.equalsIgnoreCase(key)) {
//                        System.out.println("found: " + parts[1].trim());
                        if (count++==subSection) {
                            if (parts[1].trim()=="") {
                                return null;
                            }
                            else {
                                return parts[1].trim(); // Возвращаем значение без пробелов
                            }
                        }

                    }
                }
            }
            return null;
        }
        catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
        }
        return null; // Ключ не найден
    }
    ArrayList <String[]> findTableInSection(String fName, String section, String tableHeader, int skipLines, String tableEndKey, String tableSeparator, String columnSeparator, int columnNumber) {
        boolean isInCorrectSection = false;
        boolean isInCorrectTable = false;
        int linesAfterHeader = 0;
        ArrayList <String[]> foundTable = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(fName), Charset.forName("CP1251")))) {
            String line;
            int skip=0;
            while ((line = reader.readLine()) != null) {
                line = line.trim(); // Удаляем пробелы в начале и конце строки
                // Проверяем, является ли строка началом нужного раздела (например, [route])
                if (line.startsWith("[") && line.endsWith("]")) {
                    //System.out.println("section: " + line.substring(1, line.length() - 1).trim());
                    String currentSection = line.substring(1, line.length() - 1).trim();
                    isInCorrectSection = currentSection.equalsIgnoreCase(section);
                    continue;
                }
                // Если мы в нужном разделе, ищем начало таблицы
                if (isInCorrectSection) {
                    // Если мы внутри таблицы
                    System.out.println("in table section: " + section);
                    if (isInCorrectTable) {
                        System.out.println("in table section: " + tableHeader);
                        if (skip >= skipLines) {
                            // Проверяем не является ли строка концом таблицы
                            if (line.matches(tableSeparator + "+")) {
                                return foundTable;
                            } else {
                                String[] row = line.split(columnSeparator + "+");
                                foundTable.add(row);
                                System.out.println("line: " + line);
                            }
                        }
                        else {System.out.println("skipped line: " + line+ ", skip: " + skip); skip++;}
                    }
                    else {
                        isInCorrectTable = line.equalsIgnoreCase(tableHeader);
                        System.out.println("line: " + line + ", tableHeader: " + tableHeader);
                    }

                }
            }
        }
        catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
        }
        return null; // Таблица не найдена
    }
}
//Класс объектов сетевое приложение, существует только в привязке к сетевому интерфейсу
