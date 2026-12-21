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

class HashSectionSettings  {
    private HashMap<String, String> hash = new HashMap<>();
    private String sectionName;
    private String separator;

    // Геттеры и сеттеры
    String getSectionName() {
        return sectionName;
    }
    Boolean setSectionName(String sName) {
        sectionName=sName;
        return true;
    }
    String getSeparator() {
        return separator;
    }
    Boolean setSeparator(String sep) {
        separator=sep;
        return true;
    }
    String getValue(String ha) {
        return hash.get(ha);
    }
    Boolean setValue(String ha, String val) {
        hash.put(ha, val);
        return true;
    }
    HashSectionSettings() {
        sectionName="";
        separator="";
    }
}
