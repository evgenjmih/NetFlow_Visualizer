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
import java.nio.file.Path;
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

class ImportNetworkDevice {
    public enum networkDeviceSystemType {
        WINDOWS_RUS, LINUX;
    }
    private networkDeviceSystemType systemType;
    private ConnectorToSystemWindowsRus connectorToWindows = new ConnectorToSystemWindowsRus();
    private ConnectorToSystemLinux connectorToLinux = new ConnectorToSystemLinux();
    private NetworkDevice dev = new NetworkDevice();


    NetworkDevice importNetworkDeviceConfig(
            String fileName,
            networkDeviceSystemType sType
    ) {
        Path path = Paths.get(fileName);

        // Сначала ищем файл непосредственно в рабочем каталоге.
        if (!Files.exists(path)) {
            // Затем проверяем каталог с примерами конфигураций.
            path = Paths.get("examples", "configurations", fileName);
        }

        if (!Files.exists(path)) {
            throw new IllegalArgumentException(
                    "Файл конфигурации не найден: " + fileName
                            + "\nРабочий каталог: "
                            + Paths.get("").toAbsolutePath()
            );
        }

        switch (sType) {
            case WINDOWS_RUS:
                dev = connectorToWindows.ImportFromFile(path.toString());
                break;

            case LINUX:
                dev = connectorToLinux.ImportFromFile(path.toString());
                break;

            default:
                throw new IllegalArgumentException(
                        "Неизвестный тип операционной системы: " + sType
                );
        }

        if (dev == null) {
            throw new IllegalStateException(
                    "Не удалось импортировать устройство: " + fileName
            );
        }

        return dev;
    }
}
