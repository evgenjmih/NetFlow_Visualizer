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

class FirewallRule {
    public enum FWAction {
        ACCEPT,
        DROP,
        REJECT,
        RETURN,
        LOG
    }

    public enum FWConnectionState {
        NEW,
        ESTABLISHED,
        RELATED,
        INVALID,
        UNTRACKED,
        ANY
    }

    public enum RuleType {
        STANDARD,  // Обычное правило (-A)
        POLICY     // Политика по умолчанию (-P)
    }

    public enum RuleChain {
        INPUT,
        FORWARD,
        OUTPUT
    }


    private RuleType ruleType = RuleType.STANDARD;
    private RuleChain chain = RuleChain.FORWARD;
    private String ruleLabel;
    private int[] sourceAddress = new int[4];
    private int[] destinationAddress = new int[4];
    private int[] sourceMask = new int[4];
    private int[] destinationMask = new int[4];
    private int sourcePort = 0;
    private int destinationPort = 0;
    private NetworkPacket.NetworkProtocol protocol = NetworkPacket.NetworkProtocol.TCP;
    private FWAction action;
    private FWConnectionState connectionState = FWConnectionState.ANY;
    private int ruleID = 0;
    private static int count = 1;

    // Конструкторы
    FirewallRule(RuleType ruleType, RuleChain chain, String rLabel, FWAction action, int[] sAddress, int[] dAddress, int[] sMask, int[] dMask, int sPort, int dPort, NetworkPacket.NetworkProtocol proto) {
        this.ruleType = ruleType;
        this.chain = chain;
        this.ruleLabel = rLabel;
        this.action = action;
        this.sourceAddress = sAddress;
        this.destinationAddress = dAddress;
        this.sourceMask = sMask;
        this.destinationMask = dMask;
        this.sourcePort = sPort;
        this.destinationPort = dPort;
        this.protocol = proto;
        this.connectionState = FWConnectionState.ANY;
        ruleID = count++;
    }
    // Конструкторы
    FirewallRule(RuleType ruleType, RuleChain chain, String rLabel, FWAction action) {
        this.ruleType = ruleType;
        this.chain = chain;
        this.ruleLabel = rLabel;
        this.action = action;
        ruleID = count++;
    }
    FirewallRule() {
        ruleID = count++;
    }

    // Геттеры и сеттеры
    public RuleType getRuleType() { return ruleType; }

    public RuleChain getChain() {
        return chain;
    }
    public int getRuleID() { return ruleID; }

    public FWAction getRuleAction() {
        return action;
    }

    public String getRuleLabel() {
        return ruleLabel;
    }

    public int[] getSourceAddress() {
        return sourceAddress;
    }

    public int[] getDestinationAddress() {
        return destinationAddress;
    }

    public int[] getSourceMask() {
        return sourceMask;
    }

    public int[] getDestinationMask() {
        return destinationMask;
    }

    public int getSourcePort() {
        return sourcePort;
    }

    public int getDestinationPort() {
        return destinationPort;
    }

    public NetworkPacket.NetworkProtocol getProtocol() {
        return protocol;
    }

    public FWConnectionState getConnectionState() {
        return connectionState;
    }
    public void setRuleType(RuleType ruleType) { this.ruleType = ruleType; }

    public void setChain(RuleChain chain) {
        this.chain = chain;
    }

    public boolean IsEqual(FirewallRule fRule) {
        if (fRule != null) {
            return (this.ruleType == fRule.getRuleType()) && (this.chain == fRule.getChain()) && (this.ruleLabel == getRuleLabel()) &&
                    (this.action == fRule.getRuleAction()) && (this.sourceAddress == fRule.getSourceAddress()) && (this.destinationAddress == fRule.getDestinationAddress()) &&
                    (this.sourceMask == fRule.getSourceMask()) && (this.destinationMask == fRule.getDestinationMask()) && (this.sourcePort == fRule.getSourcePort()) &&
                    (this.destinationPort == fRule.getDestinationPort()) && (this.protocol == fRule.getProtocol()) && (this.connectionState == fRule.getConnectionState());
        }
        return false;
    }

    @Override
    public String toString() {
        if (ruleType == RuleType.POLICY) {
            return "FirewallPolicy{" +
                    "\n  chain='" + chain + '\'' +
                    ",\n  action=" + action +
                    ",\n  ruleLabel='" + ruleLabel + '\'' +
                    "\n}";
        }

        return "FirewallRule{" +
                "\n  chain='" + chain + '\'' +
                ",\n  ruleLabel='" + ruleLabel + '\'' +
                ",\n  sourceAddress=" + Arrays.toString(sourceAddress) +
                ",\n  sourceMask=" + Arrays.toString(sourceMask) +
                ",\n  destinationAddress=" + Arrays.toString(destinationAddress) +
                ",\n  destinationMask=" + Arrays.toString(destinationMask) +
                ",\n  sourcePort=" + sourcePort +
                ",\n  destinationPort=" + destinationPort +
                ",\n  protocol='" + protocol + '\'' +
                ",\n  action=" + action +
                ",\n  state=" + connectionState +
                "\n}";
    }

    public String toIptablesRule() {
        if (ruleType == RuleType.POLICY) {
            return String.format("iptables -P %s %s%s",
                    chain,
                    action.name(),
                    ruleLabel != null && !ruleLabel.isEmpty() ? "  # " + ruleLabel : "");
        }

        StringBuilder sb = new StringBuilder("iptables -A ").append(chain);
//        IPv4 adr = new IPv4();

        // Добавляем исходный адрес с маской
        if (!isZeroAddress(sourceAddress)) {
            sb.append(" -s ").append(joinAddress(sourceAddress));
            int srcMask = IPv4.convertMaskToCidr(sourceMask);
            if (srcMask != 32) {
                sb.append("/").append(srcMask);
            }
        }

        // Добавляем адрес назначения с маской
        if (!isZeroAddress(destinationAddress)) {
            sb.append(" -d ").append(joinAddress(destinationAddress));
            int dstMask = IPv4.convertMaskToCidr(destinationMask);
            if (dstMask != 32) {
                sb.append("/").append(dstMask);
            }
        }

        // Добавляем протокол (если не ANY)
        if (!(protocol == NetworkPacket.NetworkProtocol.ANY)) {
            sb.append(" -p ").append(protocol.toString());
        }

        // Добавляем порт источника (если указан)
        if (sourcePort > 0) {
            sb.append(" --sport ").append(sourcePort);
        }

        // Добавляем порт назначения (если указан)
        if (destinationPort > 0) {
            sb.append(" --dport ").append(destinationPort);
        }

        // Добавляем состояние соединения (если не ANY)
        if (connectionState != FWConnectionState.ANY) {
            sb.append(" -m state --state ").append(connectionState.name());
        }

        // Добавляем действие
        sb.append(" -j ").append(action.name());

        // Добавляем комментарий (если есть)
        if (ruleLabel != null && !ruleLabel.isEmpty()) {
            sb.append("  # ").append(ruleLabel);
        }

        return sb.toString();
    }

    // Вспомогательные методы
    private String joinAddress(int[] address) {
        return address[0] + "." + address[1] + "." + address[2] + "." + address[3];
    }

    private boolean isZeroAddress(int[] address) {
        return address[0] == 0 && address[1] == 0 && address[2] == 0 && address[3] == 0;
    }

    public static FirewallRule parseRule(String ruleLine) {
        // Сначала проверяем, является ли правило политикой (-P)
        Pattern policyPattern = Pattern.compile("iptables\\s+-P\\s+(\\w+)\\s+(ACCEPT|DROP|REJECT|RETURN|LOG)(?:\\s+#\\s*(.*))?");
        Matcher policyMatcher = policyPattern.matcher(ruleLine);
//        System.out.println("Поиск признака политики: " + policyMatcher.find());
        if (policyMatcher.find()) {
//            System.out.println("Поиск признака политики: " + policyMatcher.find());
            FirewallRule rule = new FirewallRule();

            rule.ruleType = RuleType.POLICY;

            String c = policyMatcher.group(1);
            switch (c) {
                case "INPUT":
                    rule.chain = RuleChain.INPUT;
                    break;
                case "OUTPUT":
                    rule.chain = RuleChain.OUTPUT;
                    break;
                case "FORWARD":
                    rule.chain = RuleChain.FORWARD;
                    break;
            }

//            rule.chain = policyMatcher.group(1);

            rule.action = FWAction.valueOf(policyMatcher.group(2));
            if (policyMatcher.group(3) != null) {
                rule.ruleLabel = policyMatcher.group(3).trim();
            }
//            rule.print();
            return rule;
        }

        // Обработка обычного правила (-A)
        FirewallRule rule = new FirewallRule();
        rule.ruleType = RuleType.STANDARD;
        IPv4 adr = new IPv4();

        // Извлечение цепочки
        Pattern chainPattern = Pattern.compile("-A\\s+(\\w+)");
        Matcher chainMatcher = chainPattern.matcher(ruleLine);
        if (chainMatcher.find()) {
            String c = chainMatcher.group(1);
            switch (c.toUpperCase()) {
                case "INPUT":
                    rule.chain = RuleChain.INPUT;
                    break;
                case "OUTPUT":
                    rule.chain = RuleChain.OUTPUT;
                    break;
                case "FORWARD":
                    rule.chain = RuleChain.FORWARD;
                    break;
            }

//            rule.chain = chainMatcher.group(1);
        }

        // Извлечение комментария (label)
        Pattern commentPattern = Pattern.compile("#\\s*(.*)$");
        Matcher commentMatcher = commentPattern.matcher(ruleLine);
        if (commentMatcher.find()) {
            rule.ruleLabel = commentMatcher.group(1).trim();
        }

        // Извлечение действия
        Pattern actionPattern = Pattern.compile("-j\\s+(ACCEPT|DROP|REJECT|RETURN|LOG)");
        Matcher actionMatcher = actionPattern.matcher(ruleLine);
        if (actionMatcher.find()) {
            rule.action = FWAction.valueOf(actionMatcher.group(1));
        }

        // Извлечение исходного адреса
        parseAddress(ruleLine, "-s", rule.sourceAddress,
                val -> rule.sourceMask = IPv4.convertCIDRToMask(val));

        // Извлечение адреса назначения
        parseAddress(ruleLine, "-d", rule.destinationAddress,
                val -> rule.destinationMask = IPv4.convertCIDRToMask(val));

        // Извлечение протокола
        Pattern protoPattern = Pattern.compile("-p\\s+(\\w+)");
        Matcher protoMatcher = protoPattern.matcher(ruleLine);
        if (protoMatcher.find()) {
            String c = protoMatcher.group(1);
            switch (c.toLowerCase()) {
                case "any":
                    rule.protocol = NetworkPacket.NetworkProtocol.ANY;
                    break;
                case "tcp":
                    rule.protocol = NetworkPacket.NetworkProtocol.TCP;
                    break;
                case "udp":
                    rule.protocol = NetworkPacket.NetworkProtocol.UDP;
                    break;
                case "icmp":
                    rule.protocol = NetworkPacket.NetworkProtocol.ICMP;
                    break;
            }
//            rule.protocol = protoMatcher.group(1).toLowerCase();
        }

        // Извлечение порта источника
        Pattern sportPattern = Pattern.compile("--sport\\s+(\\d+)");
        Matcher sportMatcher = sportPattern.matcher(ruleLine);
        if (sportMatcher.find()) {
            rule.sourcePort = Integer.parseInt(sportMatcher.group(1));
        }

        // Извлечение порта назначения
        Pattern dportPattern = Pattern.compile("--dport\\s+(\\d+)");
        Matcher dportMatcher = dportPattern.matcher(ruleLine);
        if (dportMatcher.find()) {
            rule.destinationPort = Integer.parseInt(dportMatcher.group(1));
        }

        // Извлечение состояния соединения
        parseConnectionState(ruleLine, rule);

        return rule;
    }

    private static void parseAddress(String input, String flag, int[] address,
                                     java.util.function.Consumer<String> maskConsumer) {
        Pattern pattern = Pattern.compile(flag + "\\s+(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})(?:/(\\d{1,2}))?");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            String[] parts = matcher.group(1).split("\\.");
            for (int i = 0; i < 4; i++) {
                address[i] = Integer.parseInt(parts[i]);
            }
            if (matcher.group(2) != null) {
                maskConsumer.accept(matcher.group(2));
            }
        }
    }

    private static void parseConnectionState(String input, FirewallRule rule) {
        Pattern statePattern = Pattern.compile("-m\\s+state\\s+--state\\s+([\\w,]+)");
        Matcher stateMatcher = statePattern.matcher(input);
        if (stateMatcher.find()) {
            String states = stateMatcher.group(1);
            if (states.contains("NEW")) {
                rule.connectionState = FWConnectionState.NEW;
            } else if (states.contains("ESTABLISHED")) {
                rule.connectionState = FWConnectionState.ESTABLISHED;
            } else if (states.contains("RELATED")) {
                rule.connectionState = FWConnectionState.RELATED;
            }
        }
    }

    Boolean print() {
        if (ruleType == RuleType.POLICY) {
            System.out.println("Номер: " + ruleID);
            System.out.println("Тип: Политика по умолчанию");
            System.out.println("Цепочка: " + chain);
            System.out.println("Действие: " + action);
            System.out.println("Описание: " + (ruleLabel != null ? ruleLabel : "нет"));
            System.out.println("\n");
            return true;
        }

        System.out.println("Номер: " + ruleID);
        System.out.println("Тип: Стандартное правило");
        System.out.println("Цепочка: " + chain);
        System.out.println("Название правила: " + ruleLabel);
        System.out.println("Адрес источника: " + joinAddress(sourceAddress));
        System.out.println("Маска источника: " + joinAddress(sourceMask));
        System.out.println("Адрес назначения: " + joinAddress(destinationAddress));
        System.out.println("Маска назначения: " + joinAddress(destinationMask));
        System.out.println("Порт источника: " + sourcePort);
        System.out.println("Порт назначения: " + destinationPort);
        System.out.println("Протокол: " + protocol);
        System.out.println("Действие: " + action);
        System.out.println("Состояние: " + connectionState);
        System.out.println("\n");
        return true;
    }
}

//Класс объектов сетевое устройство
