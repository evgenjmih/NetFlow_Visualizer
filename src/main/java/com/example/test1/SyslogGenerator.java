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

class SyslogGenerator {
    private ArrayList <String> logCache = new ArrayList<>();
    private String fileNameLog = "";

    SyslogGenerator(String fileNameLog) {
        fileNameLog=fileNameLog;
    }

    public static String generateSyslogMessage(
            int facility,       // 0-23 (0=kernel, 1=user-level, 3=daemon и т.д.)
            int severity,       // 0-7 (0=Emergency, 6=Info, 7=Debug)
            String hostname,    // Имя хоста
            String appName,     // Название приложения
            String message) {   // Текст сообщения

        // Рассчитываем PRI (приоритет = facility * 8 + severity)
        int priority = facility * 8 + severity;

        // Форматируем timestamp в RFC 3339 (ISO 8601)
        String timestamp = DateTimeFormatter.ISO_LOCAL_DATE_TIME
                .format(LocalDateTime.now())
                .replace("T", " ");

        // Формируем структурированные данные (можно кастомные)
        String structuredData = "-"; // "-" означает отсутствие структурированных данных

        // Собираем полное сообщение
        return String.format(Locale.US,
                "<%d>1 %s %s %s - - %s %s",
                priority,
                timestamp,
                hostname,
                appName,
                structuredData,
                message);
    }
    public void addMessageToBufferedLogCache(String record) {
        logCache.add(record);
    }

    public boolean flushLogCache() {
        System.out.println(logCache);

        try (BufferedWriter writter = new BufferedWriter(new FileWriter(fileNameLog))) {
            for (String line : logCache) {
                writter.write(line + "\n");
                System.out.println("Лог PacketTracer успешно записан в файл: " + fileNameLog);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        /*try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileNameLog), Charset.forName("CP1251")))) {
            for (String line : logCache) {
                writer.write(line);
                writer.newLine(); // Добавляем разделитель строк
            }
            System.out.println("Лог PacketTracer успешно записан в файл: " + fileNameLog);
            return true;
        }
        catch (IOException e) {
            System.err.println("Ошибка при записи лога в файл: " + e.getMessage());
            return false;
        }*/
    }

    public boolean clearLogCache() {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileNameLog, Charset.forName("CP1251"), false))) {
            // Параметр 'false' в FileWriter означает перезапись файла (очистка содержимого)
            // Просто создание BufferedWriter в этом режиме очистит файл

            System.out.println("Содержимое файла " + fileNameLog + " успешно очищено");
            return true;
        } catch (IOException e) {
            System.err.println("Ошибка при очистке файла: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
