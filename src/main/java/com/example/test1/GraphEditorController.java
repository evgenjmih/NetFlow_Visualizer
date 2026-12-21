package com.example.test1;


import javafx.beans.property.MapProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.shape.*;
import javafx.stage.FileChooser;

import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;

import java.util.*;

public class GraphEditorController {
    @FXML
    private Pane graphPane;

    private Map<Integer, ImageView> vertices = new HashMap<>();
    private Map<Integer, Text> verticesText = new HashMap<>();
    private Map<String, Line> edges = new HashMap<>();
    private Map<Line, Text> edgeWeights = new HashMap<>();
    private Map<ArrayList<Integer>, Map<InformationFlow, Path>> paths = new HashMap<>();
    private Map<NetworkDevice.networkDeviceType, Image> images = new HashMap<>();

    private ImageView selectedVertex = null;
    private boolean edgeCreationMode = false;
    private boolean applicationCreationMode = false;
    private boolean vertexDragging = false;
    private boolean accessMode = false;
    private InterNetwork net = GlobalVariables.net;


    private int vertexIdCounter = 0;

    @FXML
    private void handleImportDevice() {
        FileChooserDialog fileChooserDialog = new FileChooserDialog(primaryStage);
        FileChooserDialog.DialogResult result = fileChooserDialog.showDialog();
        if (result != null) {
            System.out.println("Выбранный файл: " + result.getFile().getAbsolutePath());
            System.out.println("Выбранная ОС: " + result.getSelectedOption());
            ImportNetworkDevice importND = new ImportNetworkDevice();
            NetworkDevice nDev = new NetworkDevice();
            nDev = importND.importNetworkDeviceConfig(result.getFile().getName(), result.getSelectedOption());
            net.addNetworkDevice(nDev);
            net.connectInterfaces();

            ImageView vertex = new ImageView(images.get(nDev.getDeviceType()));
            ColorAdjust nonselected = new ColorAdjust();
            nonselected.setHue(0);
            vertex.setEffect(nonselected);
            double x = 100 + Math.random() * 400;
            double y = 100 + Math.random() * 200;

            // Устанавливаем начальные координаты
            vertex.setX(x); // x-координата
            vertex.setY(y);  // y-координата

            Text label = new Text(x - 30, y + 30, String.valueOf(nDev.getDeviceLabel()));

            //net.addNetworkDeviceList(new NetworkDevice(id, deviceLabel, vendor, typeSW,
            //        versionSW, typeHW, versionHW, partNumber, serialNumber, placement, networkInterfaceList, flagIsFirewall));
            // Обработчики событий для вершины
            vertex.setOnMousePressed(this::handleVertexPressed);
            vertex.setOnMouseDragged(this::handleVertexDragged);
            vertex.setOnMouseReleased(this::handleVertexReleased);

            verticesText.put(net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getDeviceID(), label);
            vertices.put(net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getDeviceID(), vertex);
            graphPane.getChildren().addAll(vertex, label);
            System.out.println(net.getNetworkDeviceList());
            System.out.println("devkist");


            for (NetworkInterface curInt : net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getNetworkInterfaceList()) {
                for (ArrayList<Integer> curCon : curInt.getConnectedDevicesInterfaces()) {
                    int startId = net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getDeviceID();
                    int startIdInt = curInt.getInterfaceID();
                    int endId = curCon.get(0);
                    int endIdInt = curCon.get(1);
                    String edgeKey = startId < endId ? startId + "-" + startIdInt + "-" + endId + "-" + endIdInt : endId + "-" + endIdInt + "-" + startId + "-" + startIdInt;
                    System.out.println(edgeKey);
                    System.out.println(vertices);
                    if (!edges.containsKey(edgeKey)) {
                        System.out.println(vertices.get(startId).getX());
                        System.out.println(vertices.get(startId).getY());
                        System.out.println(vertices.get(endId).getX());
                        System.out.println(vertices.get(endId).getY());
                        System.out.println(vertices.get(startIdInt));
                        Line edge = new Line(
                                vertices.get(startId).getX() + 30, vertices.get(startId).getY() + 30,
                                vertices.get(endId).getX() + 30, vertices.get(endId).getY() + 30
                        );
                        edge.setStrokeWidth(2);

                        edges.put(edgeKey, edge);
                        graphPane.getChildren().addAll(edge);

                        edge.toBack();
                    }
                }
            }


        } else {
            System.out.println("Файл или ОС не выбраны.");
        }

    }

    @FXML
    private void handleIsAccess() {
        if (!accessMode) {
            String content = net.testAndGenerateFirewallRules();
            accessMode = true;
            for (InformationFlow curFlow : net.getInformationFlowList()) {
                ArrayList<Integer> key = new ArrayList<>();
                for (NetworkDevice cD : curFlow.getHopSequence(net)) {
                    key.add(cD.getDeviceID());
                }

                PacketTracer pt = new PacketTracer();
                if (pt.trace(curFlow.getSourceApplication(), curFlow.getDestinationApplication(), net, 0)) {
                    ColorAdjust accessed = new ColorAdjust();
                    accessed.setHue(0.4);
                    vertices.get(key.get(0)).setEffect(accessed);
                    vertices.get(key.get(key.size() - 1)).setEffect(accessed);
                    for (InformationFlow k : paths.get(key).keySet()) {
                        paths.get(key).get(k).setStroke(Color.GREEN);
                    }
                } else {
                    ColorAdjust accessed = new ColorAdjust();
                    accessed.setHue(1);
                    vertices.get(key.get(0)).setEffect(accessed);
                    vertices.get(key.get(key.size() - 1)).setEffect(accessed);
                    for (InformationFlow k : paths.get(key).keySet()) {
                        paths.get(key).get(k).setStroke(Color.RED);
                    }
                }
            }
            FileSaver.saveFile(content, primaryStage);
        } else {
            accessMode = false;
            for (Map.Entry<Integer, ImageView> entry : vertices.entrySet()) {
                ColorAdjust nonselected = new ColorAdjust();
                nonselected.setHue(0);
                entry.getValue().setEffect(nonselected);
            }
            for (Map.Entry<ArrayList<Integer>, Map<InformationFlow, Path>> entry : paths.entrySet()) {
                for (InformationFlow k : entry.getValue().keySet()) {
                    entry.getValue().get(k).setStroke(Color.BLUE);
                }
            }

        }
    }

    @FXML
    private void handleAddApplication(){

        if (selectedVertex != null && !applicationCreationMode) {
            applicationCreationMode = true;
            ColorAdjust selectedandcreation = new ColorAdjust();
            selectedandcreation.setHue(0.9);
            selectedVertex.setEffect(selectedandcreation);


        } else {
            edgeCreationMode = false;
            if (selectedVertex != null) {
                ColorAdjust selectedandcreation = new ColorAdjust();
                selectedandcreation.setHue(0.3);
                selectedVertex.setEffect(selectedandcreation);

            }
        }


    }


    @FXML
    private void handleAddVertex() {

        System.out.println(net.getNetworkDeviceList());
        CustomDialog dialog = new CustomDialog();
        dialog.showAndWait().ifPresent(results -> {
            // Получение данных из results Map

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> networkInterfaceList = (List<Map<String, Object>>) results.get("networkInterfaces");

            String deviceLabel = (String) results.get("deviceLabel");
            String vendor = (String) results.get("vendor");
            String typeSW= (String) results.get("typeSW");
            String versionSW= (String) results.get("versionSW");
            String typeHW= (String) results.get("typeHW");
            String versionHW= (String) results.get("versionHW");
            String partNumber= (String) results.get("partNumber");
            String serialNumber= (String) results.get("serialNumber");
            String placement = (String) results.get("placement");
            Boolean flagIsFirewall = (Boolean) results.get("flagIsFirewall");
            NetworkDevice.networkDeviceType devicetype = (NetworkDevice.networkDeviceType) results.get("devicetype");

            addVertex(100 + Math.random() * 400, 100 + Math.random() * 200, deviceLabel, vendor,
                    typeSW, versionSW, typeHW, versionHW, partNumber, serialNumber, placement, flagIsFirewall,
                    networkInterfaceList, devicetype);
        });


    }

    @FXML
    private void loadSheme(){
        //совпадение адресов сети по адр+маска
        //если да + эдже
        ArrayList<NetworkDevice> devList = new ArrayList<>();
        NetworkDevice dev = new NetworkDevice();
        ImportNetworkDevice importND = new ImportNetworkDevice();
        int i;
        SyslogGenerator syslogTrace = new SyslogGenerator("packet_tracer.log");

        dev = importND.importNetworkDeviceConfig("ADMIN01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("ELITE01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("ELITE02.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("ELITE03.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("MARKET01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("MARKET02.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("MARKET03.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRV1.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRV2.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRV3.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("SRVDMZ.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("FWINT.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        dev = new NetworkDevice();
        dev = importND.importNetworkDeviceConfig("FWBORD.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        devList.add(dev);
        GlobalVariables.net.setNetworkDeviceList(devList);
        GlobalVariables.net.connectInterfaces();

        GlobalVariables.net.print();


        //       System.out.println("Настройки МСЭ FWINT:");

//        for (i=0;i<net.getNetworkDeviceList().get(11).getFirewallRuleList().size();i++){
//            if (net.getNetworkDeviceList().get(11).getFirewallRuleList().get(i).getRuleID()==42) { net.getNetworkDeviceList().get(11).getFirewallRuleList().get(i).print();}
//        }

        //    System.out.println("IPv4 конвертор, IP: " + IPv4.convertIPToString(net.getNetworkDeviceList().get(1).getNetworkInterfaceList().get(0).getAddressIP()));

/*
        dev1 = importND.importNetworkDeviceConfig("ADMIN01.txt", ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        dev1.print();
        dev2 = importND.importNetworkDeviceConfig("dev.txt", ImportNetworkDevice.networkDeviceSystemType.LINUX);
        dev2.print();
        int i;
        System.out.println(dev2.getFirewallRuleList().size());
        for (i=0; i<dev2.getFirewallRuleList().size();i++) {
            System.out.println(dev2.getFirewallRuleList().get(i).toIptablesRule());
        }

        String rule = "iptables -A FORWARD -s 192.168.9.0/24 -d 192.168.11.0/24 -p tcp --sport 60365 --dport 143 -j ACCEPT  # IMAP";
        FirewallRule parsedRule = new FirewallRule();
        parsedRule = parsedRule.parseRule(rule);
        parsedRule.print();
        System.out.println(parsedRule.toIptablesRule());*/
        System.out.println(net.getNetworkDeviceList());


        for (NetworkDevice curDev : net.getNetworkDeviceList()) {
            int id = vertexIdCounter++;
            double x = 100 + Math.random() * 400;
            double y = 100 + Math.random() * 200;


            System.out.println(curDev.getDeviceType());
            ImageView vertex = new ImageView(images.get(curDev.getDeviceType()));

            // Устанавливаем начальные координаты
            vertex.setX(x); // x-координата
            vertex.setY(y);// y-координата
            ColorAdjust nonselected = new ColorAdjust();
            nonselected.setHue(0);
            vertex.setEffect(nonselected);

            Text label = new Text(x - 30, y + 30, String.valueOf(curDev.getDeviceLabel()));
            vertex.setOnMousePressed(this::handleVertexPressed);
            vertex.setOnMouseDragged(this::handleVertexDragged);
            vertex.setOnMouseReleased(this::handleVertexReleased);
            System.out.println(label);
            System.out.println(curDev.getDeviceLabel());
            System.out.println(net.getNetworkDeviceList().get(0).getDeviceLabel());

            verticesText.put(curDev.getDeviceID(), label);
            vertices.put(curDev.getDeviceID(), vertex);
            graphPane.getChildren().addAll(vertex, label);
        }
        for (NetworkDevice curDev : net.getNetworkDeviceList()){
            for (NetworkInterface curInt : curDev.getNetworkInterfaceList()){
                System.out.println(curInt.getConnectedDevicesInterfaces());
                for (ArrayList<Integer> curCon : curInt.getConnectedDevicesInterfaces())
                {
                    int startId = curDev.getDeviceID();
                    int startIdInt = curInt.getInterfaceID();
                    int endId = curCon.get(0);
                    int endIdInt = curCon.get(1);
                    String edgeKey = startId < endId ? startId + "-" + startIdInt + "-" + endId + "-" + endIdInt : endId  + "-" + endIdInt+ "-" + startId+ "-" + startIdInt;
                    System.out.println(edgeKey);
                    System.out.println(vertices);
                    if (!edges.containsKey(edgeKey)) {
                        System.out.println(vertices.get(startId).getX());
                        System.out.println(vertices.get(startId).getY());
                        System.out.println(vertices.get(endId).getX());
                        System.out.println(vertices.get(endId).getY());
                        System.out.println(vertices.get(startIdInt));
                        Line edge = new Line(
                                vertices.get(startId).getX() + 30, vertices.get(startId).getY() + 30,
                                vertices.get(endId).getX() + 30, vertices.get(endId).getY() + 30
                        );
                        edge.setStrokeWidth(2);

                        edges.put(edgeKey, edge);
                        graphPane.getChildren().addAll(edge);

                        edge.toBack();
                    }
                }

            }

        }

    }

    @FXML
    private void importApplications() {
        net.generateReferenceInformationFlowList();

        for (InformationFlow inff : net.getInformationFlowList()) {
            System.out.println("no if");
            ArrayList<Integer> prov = new ArrayList<>();
            for (NetworkDevice curVer : inff.getHopSequence(net)) {
                prov.add(curVer.getDeviceID());
            }
            if (inff.getHopSequence(net) != null && !paths.containsKey(prov)) {
                System.out.println("if");

                ArrayList<double[]> points = new ArrayList<>();
                ArrayList<Integer> way = new ArrayList<>();
                ArrayList<NetworkDevice> applicationVertexes = inff.getHopSequence(net);

                for (NetworkDevice curVer : applicationVertexes) {
                    way.add(curVer.getDeviceID());
                    points.add(new double[]{vertices.get(curVer.getDeviceID()).getX(), vertices.get(curVer.getDeviceID()).getY()});
                }

                Path path = new Path();
                updatePath(points, path);
                System.out.println(way);

                System.out.println(net.getInformationFlowList());

                Map<InformationFlow, Path> curPath = new HashMap<>();
                curPath.put(inff, path);
                System.out.println(way);
                System.out.println(points);
                paths.put(way, curPath);
                graphPane.getChildren().add(path);
                System.out.println("yes");
            }

        }
    }

    @FXML
    private void handleDeleteVertex() {
        if (selectedVertex != null) {
            deleteVertex(selectedVertex);
            selectedVertex = null;
        } else {
            showAlert("Не выбрана вершина", "Пожалуйста, выберите вершину для удаления");
        }
    }

    @FXML
    private void handleAddEdge() {
        if (selectedVertex != null && !edgeCreationMode) {
            edgeCreationMode = true;

            ColorAdjust selectedandcreation = new ColorAdjust();
            selectedandcreation.setHue(0.7);
            selectedVertex.setEffect(selectedandcreation);

        } else {
            edgeCreationMode = false;
            if (selectedVertex != null) {
                ColorAdjust selectedandcreation = new ColorAdjust();
                selectedandcreation.setHue(0.3);
                selectedVertex.setEffect(selectedandcreation);

            }
        }
    }

    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void initialize() {
        System.out.println(1);
        images.put(NetworkDevice.networkDeviceType.UNKNOWN, new Image(getClass().getResourceAsStream("/image.png")));
        images.put(NetworkDevice.networkDeviceType.PC, new Image(getClass().getResourceAsStream("/pc.png")));
        images.put(NetworkDevice.networkDeviceType.FIREWALL, new Image(getClass().getResourceAsStream("/firewall.png")));
        images.put(NetworkDevice.networkDeviceType.L3SWITCH, new Image(getClass().getResourceAsStream("/l3switch.png")));
        images.put(NetworkDevice.networkDeviceType.ROUTER, new Image(getClass().getResourceAsStream("/router.png")));
        images.put(NetworkDevice.networkDeviceType.SERVER, new Image(getClass().getResourceAsStream("/server.png")));



    }


    private void addVertex(double x, double y, String  deviceLabel, String vendor,
                           String typeSW, String versionSW, String typeHW, String versionHW,
                           String partNumber, String serialNumber, String placement, Boolean flagIsFirewall,
                           List<Map<String, Object>> networkInterfaceList, NetworkDevice.networkDeviceType deviceType) {


        System.out.println(net.getNetworkDeviceList());

        ArrayList<NetworkInterface> iList = new ArrayList<>();
        ArrayList <NetworkInterface.NetworkApplication> nApplicationList = new ArrayList<>();
        ArrayList<ArrayList<Integer>> cDevicesInterfaces = new ArrayList<ArrayList<Integer>>();

        networkInterfaceList.forEach(item -> {
            int speed = (int) item.get("speed");
            String inlabel = (String) item.get("interfaceLabel");
            int[] ipAddress = (int[]) item.get("ipAddress");
            int[] ipMask = (int[]) item.get("ipMask");
            int[] dGateway = (int[]) item.get("defaultGateway");
            Boolean flagIsR = (Boolean) item.get("flagIsRoutable");

            iList.add(new NetworkInterface(speed, inlabel, ipAddress, ipMask, dGateway, nApplicationList, flagIsR, cDevicesInterfaces));


        });

        net.addNetworkDevice(new NetworkDevice(deviceLabel, vendor, typeSW, versionSW, typeHW, versionHW, partNumber, serialNumber, placement, iList, flagIsFirewall, deviceType));
        net.connectInterfaces();


        System.out.println("yes");

        ImageView vertex = new ImageView(images.get(deviceType));
        ColorAdjust nonselected = new ColorAdjust();
        nonselected.setHue(0);
        vertex.setEffect(nonselected);

        // Устанавливаем начальные координаты
        vertex.setX(x); // x-координата
        vertex.setY(y);  // y-координата

        Text label = new Text(x -30, y+30, String.valueOf(deviceLabel));

        //net.addNetworkDeviceList(new NetworkDevice(id, deviceLabel, vendor, typeSW,
        //        versionSW, typeHW, versionHW, partNumber, serialNumber, placement, networkInterfaceList, flagIsFirewall));
        // Обработчики событий для вершины
        vertex.setOnMousePressed(this::handleVertexPressed);
        vertex.setOnMouseDragged(this::handleVertexDragged);
        vertex.setOnMouseReleased(this::handleVertexReleased);

        verticesText.put(net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getDeviceID(), label);
        vertices.put(net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getDeviceID(), vertex);
        graphPane.getChildren().addAll(vertex, label);
        System.out.println(net.getNetworkDeviceList());
        System.out.println("devkist");
        for (NetworkInterface curInt : net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getNetworkInterfaceList()) {
            for (ArrayList<Integer> curCon : curInt.getConnectedDevicesInterfaces()) {
                int startId = net.getNetworkDeviceList().get(net.getNetworkDeviceList().size() - 1).getDeviceID();
                int startIdInt = curInt.getInterfaceID();
                int endId = curCon.get(0);
                int endIdInt = curCon.get(1);
                String edgeKey = startId < endId ? startId + "-" + startIdInt + "-" + endId + "-" + endIdInt : endId + "-" + endIdInt + "-" + startId + "-" + startIdInt;
                System.out.println(edgeKey);
                System.out.println(vertices);
                if (!edges.containsKey(edgeKey)) {
                    System.out.println(vertices.get(startId).getX());
                    System.out.println(vertices.get(startId).getY());
                    System.out.println(vertices.get(endId).getX());
                    System.out.println(vertices.get(endId).getY());
                    System.out.println(vertices.get(startIdInt));
                    Line edge = new Line(
                            vertices.get(startId).getX() + 30, vertices.get(startId).getY() + 30,
                            vertices.get(endId).getX() + 30, vertices.get(endId).getY() + 30
                    );
                    edge.setStrokeWidth(2);

                    edges.put(edgeKey, edge);
                    graphPane.getChildren().addAll(edge);

                    edge.toBack();
                }
            }
        }

    }

    private void handleVertexPressed(MouseEvent event) {
        if (!accessMode) {
            if (event.getButton().equals(MouseButton.PRIMARY)) {

                if (event.getClickCount() == 2) {
                    ImageView vertex = (ImageView) event.getSource();

                    CustomDialog dialog = new CustomDialog();

                    dialog.setData(getDevId(getVertexId(vertex))); // Передаем данные объекта в диалог

                    dialog.showAndWait().ifPresent(results -> {
                        // Обновляем объект после закрытия диалога
                        String deviceLabel = (String) results.get("deviceLabel");
                        String vendor = (String) results.get("vendor");
                        String typeSW = (String) results.get("typeSW");
                        String versionSW = (String) results.get("versionSW");
                        String typeHW = (String) results.get("typeHW");
                        String versionHW = (String) results.get("versionHW");
                        String partNumber = (String) results.get("partNumber");
                        String serialNumber = (String) results.get("serialNumber");
                        String placement = (String) results.get("placement");
                        Boolean flagIsFirewall = (Boolean) results.get("flagIsFirewall");
                        NetworkDevice.networkDeviceType devicetype = (NetworkDevice.networkDeviceType) results.get("devicetype");
                        List<Map<String, Object>> networkInterfaceList = (List<Map<String, Object>>) results.get("networkInterfaces");


                        ArrayList<NetworkInterface> iList = new ArrayList<>();
                        ArrayList<NetworkInterface.NetworkApplication> nApplicationList = new ArrayList<>();
                        ArrayList<ArrayList<Integer>> cDevicesInterfaces = new ArrayList<ArrayList<Integer>>();

                        networkInterfaceList.forEach(item -> {
                            int speed = (int) item.get("speed");
                            String inlabel = (String) item.get("interfaceLabel");
                            int[] ipAddress = (int[]) item.get("ipAddress");
                            int[] ipMask = (int[]) item.get("ipMask");
                            int[] dGateway = (int[]) item.get("defaultGateway");
                            Boolean flagIsR = (Boolean) item.get("flagIsRoutable");

                            iList.add(new NetworkInterface(speed, inlabel, ipAddress, ipMask, dGateway, nApplicationList, flagIsR, cDevicesInterfaces));


                        });

                        getDevId(getVertexId(vertex)).setDeviceLabel(deviceLabel);
                        getDevId(getVertexId(vertex)).setVendor(vendor);
                        getDevId(getVertexId(vertex)).setTypeSW(typeSW);
                        getDevId(getVertexId(vertex)).setVersionSW(versionSW);
                        getDevId(getVertexId(vertex)).setTypeHW(typeHW);
                        getDevId(getVertexId(vertex)).setVersionHW(versionHW);
                        getDevId(getVertexId(vertex)).setPartNumber(partNumber);
                        getDevId(getVertexId(vertex)).setSerialNumber(serialNumber);
                        getDevId(getVertexId(vertex)).setPlacement(placement);
                        getDevId(getVertexId(vertex)).setFlagIsFirewall(flagIsFirewall);
                        getDevId(getVertexId(vertex)).setDeviceType(devicetype);
                        getDevId(getVertexId(vertex)).setNetworkInterfaceList(iList);

                        ImageView vertexx = new ImageView(images.get(devicetype));
                        ColorAdjust nonselected = new ColorAdjust();
                        nonselected.setHue(0);
                        vertexx.setEffect(nonselected);

                        // Устанавливаем начальные координаты
                        vertexx.setX(vertex.getX()); // x-координата
                        vertexx.setY(vertex.getY());  // y-координата

                        Text label = new Text(vertex.getX() - 30, vertex.getY() + 30, String.valueOf(deviceLabel));

                        //net.addNetworkDeviceList(new NetworkDevice(id, deviceLabel, vendor, typeSW,
                        //        versionSW, typeHW, versionHW, partNumber, serialNumber, placement, networkInterfaceList, flagIsFirewall));
                        // Обработчики событий для вершины
                        vertexx.setOnMousePressed(this::handleVertexPressed);
                        vertexx.setOnMouseDragged(this::handleVertexDragged);
                        vertexx.setOnMouseReleased(this::handleVertexReleased);
                        graphPane.getChildren().removeAll(vertex, verticesText.get(getVertexId(vertex)));


                        verticesText.replace(getVertexId(vertex), label);
                        vertices.replace(getVertexId(vertex), vertexx);

                        graphPane.getChildren().addAll(vertexx, label);


                    });
                    ArrayList<ArrayList<Integer>> keysToRemove = new ArrayList<>();
                    Map<ArrayList<Integer>, Map<InformationFlow, Path>> mapToAdd = new HashMap<>();

                    net.connectInterfaces();
                    for (NetworkDevice curDev : net.getNetworkDeviceList()) {
                        if (curDev.getDeviceID() == getVertexId(vertex)) {

                            ArrayList<NetworkDevice> curDevs = net.getNetworkDeviceList();
                            curDevs.remove(curDev);
                            net.setNetworkDeviceList(curDevs);

                            for (Map.Entry<ArrayList<Integer>, Map<InformationFlow, Path>> entry : paths.entrySet()) {
                                System.out.println(entry.getKey());
                                if (entry.getKey().contains(getVertexId(vertex))) {
                                    keysToRemove.add(entry.getKey());

                                    System.out.println("fffff");
                                    for (InformationFlow k : entry.getValue().keySet()) {
                                        ArrayList<NetworkDevice> curHops = k.getHopSequence(net);
                                        if (k.getHopSequence(net) != null) {
                                            ArrayList<double[]> points = new ArrayList<>();
                                            ArrayList<Integer> way = new ArrayList<>();

                                            for (NetworkDevice curVer : curHops) {
                                                way.add(curVer.getDeviceID());
                                                points.add(new double[]{vertices.get(curVer.getDeviceID()).getX(), vertices.get(curVer.getDeviceID()).getY()});
                                            }

                                            updatePath(points, entry.getValue().get(k));
                                            mapToAdd.put(way, entry.getValue());
                                        } else {
                                            for (NetworkDevice cD : net.getNetworkDeviceList()) {
                                                for (NetworkInterface cI : cD.getNetworkInterfaceList()) {
                                                    if (cI.getNetworkApplicationList().contains(k.getSourceApplication())) {
                                                        cI.getNetworkApplicationList().remove(k.getSourceApplication());
                                                    }
                                                    if (cI.getNetworkApplicationList().contains(k.getDestinationApplication())) {
                                                        cI.getNetworkApplicationList().remove(k.getDestinationApplication());
                                                    }
                                                }
                                            }
                                            net.removeInformationFlow(k);
                                            graphPane.getChildren().remove(entry.getValue().get(k));
                                            paths.remove(entry);
                                        }
                                    }
                                }

                            }

                            for (ArrayList<Integer> curKey : keysToRemove) {
                                paths.remove(curKey);
                            }

                            for (ArrayList<Integer> k : mapToAdd.keySet()) {
                                paths.put(k, mapToAdd.get(k));
                            }


                            break;
                        }
                    }

                } else {
                    ImageView vertex = (ImageView) event.getSource();

            if (edgeCreationMode && selectedVertex != null && selectedVertex != vertex && !applicationCreationMode) {
                // Создаем ребро между selectedVertex и текущей вершиной
                addEdge(selectedVertex, vertex);
                ColorAdjust nonselected = new ColorAdjust();
                nonselected.setHue(0);
                selectedVertex.setEffect(nonselected);
                selectedVertex = vertex;

                ColorAdjust selected = new ColorAdjust();
                nonselected.setHue(0.3);
                selectedVertex.setEffect(selected);
                edgeCreationMode = false;

            } else if (!applicationCreationMode){
                ColorAdjust selected = new ColorAdjust();
                selected.setHue(0.3);

                ColorAdjust nonselected = new ColorAdjust();
                nonselected.setHue(0);
                // Выбираем вершину
                if (selectedVertex != null) {
                    selectedVertex.setEffect(nonselected);
                }
                selectedVertex = vertex;
                vertex.setEffect(selected);
                System.out.println("selected");

                // Начинаем перетаскивание
                vertexDragging = true;
                event.consume();
            } else{
                System.out.println(vertex);
                System.out.println(selectedVertex);
                DrawApplication(selectedVertex, vertex);
                ColorAdjust nonselected = new ColorAdjust();
                nonselected.setHue(0);
                selectedVertex.setEffect(nonselected);
                selectedVertex = vertex;

                ColorAdjust selected = new ColorAdjust();
                nonselected.setHue(0.3);
                selectedVertex.setEffect(selected);
                applicationCreationMode = false;

            }
                }
            }
        }
    }

    private void handleVertexDragged(MouseEvent event) {
        if (!accessMode) {
        if (vertexDragging && event.getButton() == MouseButton.PRIMARY) {
            ImageView vertex = (ImageView) event.getSource();

            // Обновляем позицию вершины
            vertex.setX(event.getX());
            vertex.setY(event.getY());

            Text node = verticesText.get(getVertexId(vertex));
            ((Text) node).setX(event.getX() - 30);
            ((Text) node).setY(event.getY() + 30);

            // Обновляем позиции связанных рёбер
            updateConnectedEdges(vertex);
            for (Map.Entry<ArrayList<Integer>, Map<InformationFlow, Path>> entry : paths.entrySet()) {
                System.out.println(entry.getKey());
                if (entry.getKey().contains(getVertexId(vertex))) {
                    ArrayList<double[]> points = new ArrayList<>();
                    for (Integer curId: entry.getKey()){

                        points.add(new double[]{vertices.get(curId).getX(), vertices.get(curId).getY()});
                    }
                    for (InformationFlow k : entry.getValue().keySet()) {
                        updatePath(points, entry.getValue().get(k));

                    }
                }
            }
            event.consume();
        }
        }
    }

    private void handleVertexReleased(MouseEvent event) {
        if (!accessMode) {
        vertexDragging = false;
        event.consume();
        }
    }

    private void deleteVertex(ImageView vertex) {
        // Находим ID вершины
        int idToRemove = getVertexId(vertex);
        //ребра, из общей, текст

        if (idToRemove != -1) {
            // Удаляем все связанные рёбра
            edges.entrySet().removeIf(entry -> {
                System.out.println(entry.getKey());
                String[] parts = entry.getKey().split("-");
                int v1 = Integer.parseInt(parts[0]);
                int i1 = Integer.parseInt(parts[1]);
                int i2 = Integer.parseInt(parts[3]);
                int v2 = Integer.parseInt(parts[2]);

                if (v1 == idToRemove || v2 == idToRemove) {
                    graphPane.getChildren().remove(entry.getValue());
                    ArrayList<ArrayList<Integer>> devsStart = getIntId(i1, getDevId(v1)).getConnectedDevicesInterfaces();
                    ArrayList<ArrayList<Integer>> devsEnd = getIntId(i2, getDevId(v2)).getConnectedDevicesInterfaces();
                    ArrayList<Integer> rem1 = new ArrayList<>();
                    ArrayList<Integer> rem2 = new ArrayList<>();
                    rem1.add(v2);
                    rem1.add(i2);
                    rem2.add(v1);
                    rem2.add(i1);
                    devsStart.remove(rem1);
                    devsEnd.add(rem2);
                    getIntId(i1, getDevId(v1)).setConnectedDevicesInterfaces(devsStart);
                    getIntId(i2, getDevId(v2)).setConnectedDevicesInterfaces(devsEnd);

                    return true;
                }
                return false;
            });

            // Удаляем вершину
            vertices.remove(idToRemove);
            Text nodej = verticesText.get(idToRemove);
            ArrayList<ArrayList<Integer>> keysToRemove = new ArrayList<>();
            Map<ArrayList<Integer>, Map<InformationFlow, Path>> mapToAdd = new HashMap<>();
            for (NetworkDevice curDev : net.getNetworkDeviceList()){
                if (curDev.getDeviceID() == idToRemove){

                    ArrayList<NetworkDevice> curDevs = net.getNetworkDeviceList();
                    curDevs.remove(curDev);
                    net.setNetworkDeviceList(curDevs);
                    net.connectInterfaces();

                    for (Map.Entry<ArrayList<Integer>, Map<InformationFlow, Path>> entry : paths.entrySet()) {
                        System.out.println(entry.getKey());
                        if (entry.getKey().contains(idToRemove)){
                            keysToRemove.add(entry.getKey());

                            System.out.println("fffff");
                            for (InformationFlow k : entry.getValue().keySet()) {
                                ArrayList<NetworkDevice> curHops = k.getHopSequence(net);
                                if (k.getHopSequence(net) != null) {
                                    ArrayList<double[]> points = new ArrayList<>();
                                    ArrayList<Integer> way = new ArrayList<>();

                                    for (NetworkDevice curVer : curHops) {
                                        way.add(curVer.getDeviceID());
                                        points.add(new double[]{vertices.get(curVer.getDeviceID()).getX(), vertices.get(curVer.getDeviceID()).getY()});
                                    }

                                    updatePath(points, entry.getValue().get(k));
                                    mapToAdd.put(way, entry.getValue());
                                } else {
                                    for (NetworkDevice cD : net.getNetworkDeviceList()) {
                                        for (NetworkInterface cI : cD.getNetworkInterfaceList()) {
                                            if (cI.getNetworkApplicationList().contains(k.getSourceApplication())) {
                                                cI.getNetworkApplicationList().remove(k.getSourceApplication());
                                            }
                                            if (cI.getNetworkApplicationList().contains(k.getDestinationApplication())) {
                                                cI.getNetworkApplicationList().remove(k.getDestinationApplication());
                                            }
                                        }
                                    }
                                    net.removeInformationFlow(k);
                                    graphPane.getChildren().remove(entry.getValue().get(k));
                                    paths.remove(entry);
                                }
                            }





                        }

                    }

                    for (ArrayList<Integer> curKey : keysToRemove){
                        paths.remove(curKey);
                    }

                    for (ArrayList<Integer> k : mapToAdd.keySet()) {
                        paths.put(k, mapToAdd.get(k));
                    }


                    break;
                }
            }

            verticesText.remove(idToRemove);

            graphPane.getChildren().removeIf(node ->
                    node == vertex || node == nodej);
        }
    }

    private void addEdge(ImageView startVertex, ImageView endVertex) {
        // Находим ID вершин
        int startId = getVertexId(startVertex);
        int endId = getVertexId(endVertex);

        if (startId != -1 && endId != -1) {


                // Запрос веса ребра у пользователя
                CustomDialogForEdges1 dialog = new CustomDialogForEdges1(getDevId(startId).getNetworkInterfaceList(), getDevId(endId).getNetworkInterfaceList());

                dialog.showAndWait().ifPresent(results -> {
                    // Получение данных из results Map

                    String sInt = (String) results.get("sInterface");
                    String dInt = (String) results.get("dInterface");
                    int endIntId = -1;
                    int startIntId = -1;

                    for (int i=0; i < getDevId(startId).getNetworkInterfaceList().size(); i++){
                        if (getDevId(startId).getNetworkInterfaceList().get(i).getInterfaceLabel() == sInt){
                            startIntId = getDevId(startId).getNetworkInterfaceList().get(i).getInterfaceID();
                            break;
                        }
                    }

                    for (int i=0; i < getDevId(endId).getNetworkInterfaceList().size(); i++){
                        if (getDevId(endId).getNetworkInterfaceList().get(i).getInterfaceLabel() == dInt){
                            endIntId = getDevId(endId).getNetworkInterfaceList().get(i).getInterfaceID();
                            break;
                        }
                    }

                    ArrayList<Integer> curConForStart = new ArrayList<>();
                    ArrayList<Integer> curConForEnd = new ArrayList<>();
                    curConForStart.add(endId);
                    curConForStart.add(endIntId);
                    curConForEnd.add(startId);
                    curConForEnd.add(startIntId);
                    ArrayList<ArrayList<Integer>> devsStart = getIntId(startIntId, getDevId(startId)).getConnectedDevicesInterfaces();
                    ArrayList<ArrayList<Integer>> devsEnd = getIntId(endIntId, getDevId(endId)).getConnectedDevicesInterfaces();
                    devsStart.add(curConForStart);
                    devsEnd.add(curConForEnd);
                    getIntId(startIntId, getDevId(startId)).setConnectedDevicesInterfaces(devsStart);
                    getIntId(endIntId, getDevId(endId)).setConnectedDevicesInterfaces(devsEnd);

                });
            int startIdInt = -1;
            int endIdInt = -1;
            for (NetworkInterface devint :getDevId(startId).getNetworkInterfaceList()){
                for (ArrayList<Integer> cur : devint.getConnectedDevicesInterfaces()){
                    if (cur.get(0) == endId){
                        startIdInt = cur.get(1);
                    }
                }
            }
            for (NetworkInterface devint : getDevId(endId).getNetworkInterfaceList()){
                for (ArrayList<Integer> cur : devint.getConnectedDevicesInterfaces()){
                    if (cur.get(0) == startId){
                        endIdInt = cur.get(1);
                    }
                }
            }
            String edgeKey = startId < endId ? startId + "-" + startIdInt + "-" + endId + "-" + endIdInt : endId  + "-" + endIdInt+ "-" + startId+ "-" + startIdInt;
            System.out.println(edgeKey);

            if (!edges.containsKey(edgeKey)) {
                Line edge = new Line(
                        startVertex.getX() + 30, startVertex.getY() + 30,
                        endVertex.getX() + 30, endVertex.getY() + 30
                );
                edge.setStrokeWidth(2);

                // Обработчики событий для ребра
                edge.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.PRIMARY) {
                        //редактирование натроек связи

                    }
                });

                edges.put(edgeKey, edge);
                graphPane.getChildren().addAll(edge);
                edge.toBack();
            } else {
                showAlert("Ребро уже существует", "Между этими вершинами уже есть ребро");
            }
        }
    }

    private void deleteInterface(NetworkInterface nint, int id){
        ArrayList<NetworkDevice> nnetdevs = net.getNetworkDeviceList();
        ArrayList<Integer> lToRemove = new ArrayList<>();
        lToRemove.add(id);
        lToRemove.add(nnetdevs.get(id).getNetworkInterfaceList().indexOf(nint));
        for (ArrayList<Integer> conn : nint.getConnectedDevicesInterfaces())
        {
            NetworkDevice curDev =  nnetdevs.get(conn.get(0));
            curDev.getNetworkInterfaceList().get(conn.get(1)).getConnectedDevicesInterfaces().remove(lToRemove);
            nnetdevs.get(conn.get(0)).setNetworkInterfaceList(curDev.getNetworkInterfaceList());
        }
        nnetdevs.get(id).getNetworkInterfaceList().remove(nint);
        net.setNetworkDeviceList(nnetdevs);
    }

    private void deleteEdge(Line edge) {
        String edgeKeyToRemove = null;
        for (Map.Entry<String, Line> entry : edges.entrySet()) {
            if (entry.getValue() == edge) {
                edgeKeyToRemove = entry.getKey();
                break;
            }
        }

        if (edgeKeyToRemove != null) {
            edges.remove(edgeKeyToRemove);
            graphPane.getChildren().removeAll(edge);
            String[] parts = edgeKeyToRemove.split("-");
            int dev1 = Integer.parseInt(parts[0]);
            int int1 = Integer.parseInt(parts[1]);
            int dev2 = Integer.parseInt(parts[2]);
            int int2 = Integer.parseInt(parts[3]);
            ArrayList<NetworkDevice> nDevs = net.getNetworkDeviceList();

            nDevs.get(dev1).getNetworkInterfaceList().get(int1).getNetworkApplicationList().remove(nDevs.get(dev1).getNetworkInterfaceList().get(int1).getConnectedDevicesInterfaces().indexOf(Arrays.asList(new int[] {dev2, int2})));
            nDevs.get(dev2).getNetworkInterfaceList().get(int2).getNetworkApplicationList().remove(nDevs.get(dev2).getNetworkInterfaceList().get(int2).getConnectedDevicesInterfaces().indexOf(Arrays.asList(new int[] {dev1, int1})));
            nDevs.get(dev1).getNetworkInterfaceList().get(int1).getConnectedDevicesInterfaces().remove(Arrays.asList(new int[] {dev2, int2}));
            nDevs.get(dev2).getNetworkInterfaceList().get(int2).getConnectedDevicesInterfaces().remove(Arrays.asList(new int[] {dev1, int1}));
            for (NetworkDevice nd : net.getNetworkDeviceList()){

                for (NetworkInterface ni : nd.getNetworkInterfaceList()) {
                    System.out.println(ni.getConnectedDevicesInterfaces());

                }
            }
            net.setNetworkDeviceList(nDevs);
            for (NetworkDevice nd : net.getNetworkDeviceList()){

                for (NetworkInterface ni : nd.getNetworkInterfaceList()) {
                    System.out.println(ni.getConnectedDevicesInterfaces());

                }
            }
        }
    }

    private void updateConnectedEdges(ImageView vertex) {
        int vertexId = getVertexId(vertex);

        if (vertexId != -1) {
            // Обновляем все рёбра, связанные с этой вершиной
            for (Map.Entry<String, Line> entry : edges.entrySet()) {
                String[] parts = entry.getKey().split("-");
                int v1 = Integer.parseInt(parts[0]);
                int v2 = Integer.parseInt(parts[2]);

                if (v1 == vertexId || v2 == vertexId) {
                    Line edge = entry.getValue();
                    ImageView otherVertex = v1 == vertexId ? vertices.get(v2) : vertices.get(v1);

                    edge.setStartX(vertex.getX() + 30);
                    edge.setStartY(vertex.getY() + 30);
                    edge.setEndX(otherVertex.getX() + 30);
                    edge.setEndY(otherVertex.getY() + 30);

                    // Обновляем позицию текста с весом
                    Text weightText = edgeWeights.get(edge);
                    if (weightText != null) {
                        weightText.setX((vertex.getX() + otherVertex.getX()) / 2);
                        weightText.setY((vertex.getY() + otherVertex.getY()) / 2);
                    }
                }
            }
        }
    }

    private int getVertexId(ImageView vertex) {
        for (Map.Entry<Integer, ImageView> entry : vertices.entrySet()) {
            if (entry.getValue() == vertex) {
                return entry.getKey();
            }
        }
        return -1;
    }

    private NetworkDevice getDevId(int netdevId){
        for (NetworkDevice curDev : net.getNetworkDeviceList()){
            if (curDev.getDeviceID() == netdevId){
                return curDev;
            }
        }
        return null;
    }

    private NetworkInterface getIntId(int netintId, NetworkDevice curdev) {
        for (NetworkInterface curInt : curdev.getNetworkInterfaceList()) {
            if (curInt.getInterfaceID() == netintId) {
                return curInt;
            }
        }
        return null;
    }

    private void DrawApplication(ImageView startVertex, ImageView endVertex) {

        System.out.println(getVertexId(endVertex));
        System.out.println(getVertexId(startVertex));
        System.out.println(getDevId(getVertexId(endVertex)));
        System.out.println(getDevId(getVertexId(startVertex)));
        CustomDilogForEdges dialog = new CustomDilogForEdges(getDevId(getVertexId(startVertex)).getNetworkInterfaceList(), getDevId(getVertexId(endVertex)).getNetworkInterfaceList());

        dialog.showAndWait().ifPresent(results -> {
            // Получение данных из results Map

            String sInt = (String) results.get("sInterface");
            String dInt = (String) results.get("dInterface");
            int sPort = (int) results.get("sPort");
            int dPort = (int) results.get("dPort");
            NetworkPacket.NetworkProtocol netProt = (NetworkPacket.NetworkProtocol) results.get("networkProtocol");
            String appLabel = (String) results.get("applicationLabel");
            ArrayList<NetworkInterface.NetworkApplication> apps = new ArrayList<>();

            NetworkDevice sourceDevice =
                    getDevId(getVertexId(startVertex));

            NetworkDevice destinationDevice =
                    getDevId(getVertexId(endVertex));

            NetworkInterface sourceInterface = null;
            NetworkInterface destinationInterface = null;

// Ищем исходный интерфейс
            for (NetworkInterface ni :
                    sourceDevice.getNetworkInterfaceList()) {

                if (java.util.Objects.equals(
                        ni.getInterfaceLabel(), sInt)) {
                    sourceInterface = ni;
                    break;
                }
            }

// Ищем интерфейс назначения
            for (NetworkInterface ni :
                    destinationDevice.getNetworkInterfaceList()) {

                if (java.util.Objects.equals(
                        ni.getInterfaceLabel(), dInt)) {
                    destinationInterface = ni;
                    break;
                }
            }

// Проверяем, что оба интерфейса найдены
            if (sourceInterface == null ||
                    destinationInterface == null) {

                System.err.println("Не удалось найти интерфейсы!");

                System.err.println("Исходный интерфейс: " + sInt);
                System.err.println("Интерфейс назначения: " + dInt);

                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR,
                        "Не удалось найти выбранный сетевой интерфейс."
                ).showAndWait();

                return;
            }

// Создаём приложения на обоих интерфейсах
            sourceInterface.addNetworkApplication(
                    sPort, dPort, netProt, appLabel
            );

            destinationInterface.addNetworkApplication(
                    dPort, sPort, netProt, appLabel
            );

// Получаем созданные приложения
            NetworkInterface.NetworkApplication sourceApp =
                    sourceInterface.getNetworkApplicationList().get(
                            sourceInterface.getNetworkApplicationList().size() - 1
                    );

            NetworkInterface.NetworkApplication destinationApp =
                    destinationInterface.getNetworkApplicationList().get(
                            destinationInterface.getNetworkApplicationList().size() - 1
                    );

// Создаём информационный поток
            InformationFlow inff = new InformationFlow(
                    sourceApp,
                    destinationApp,
                    appLabel
            );

            if (inff.getHopSequence(net) != null) {
                ArrayList<double[]> points = new ArrayList<>();
                ArrayList<Integer> way = new ArrayList<>();
                ArrayList<NetworkDevice> applicationVertexes = inff.getHopSequence(net);

                for (NetworkDevice curVer : applicationVertexes) {
                    way.add(curVer.getDeviceID());
                    points.add(new double[]{vertices.get(curVer.getDeviceID()).getX(), vertices.get(curVer.getDeviceID()).getY()});
                }
                if (!paths.containsKey(way)) {
                    Path path = new Path();
                    updatePath(points, path);
                    System.out.println(way);

                    System.out.println(net.getInformationFlowList());

                    Map<InformationFlow, Path> curPath = new HashMap<>();
                    curPath.put(inff, path);
            System.out.println(way);
            System.out.println(points);
            paths.put(way, curPath);
                    graphPane.getChildren().add(path);
                }
                net.addInformationFlow(inff);
            } else {
                showAlert("Невозможно создать взаимодействие", "Данное взаимодействие недопустимо");
            }
        });

    }

    private void updatePath(ArrayList<double[]> points, Path path) {
        path.getElements().clear();

        if (points.isEmpty()) return;

        // Начинаем с первой точки
        double[] firstPoint = points.get(0);
        path.getElements().add(new MoveTo(firstPoint[0], firstPoint[1]));

        // Строим Catmull-Rom сплайн
        for (int i = 1; i < points.size(); i++) {
            double[] prevPrev = (i == 1) ? points.get(0) : points.get(i - 2);
            double[] prev = points.get(i - 1);
            double[] current = points.get(i);
            double[] next = (i == points.size() - 1) ? current : points.get(i + 1);

            // Контрольные точки (можно настроить коэффициенты)
            double tension = 0.5; // Натяжение кривой (0.0 - 1.0)

            double cp1x = prev[0] + (current[0] - prevPrev[0]) * tension;
            double cp1y = prev[1] + (current[1] - prevPrev[1]) * tension;
            double cp2x = current[0] - (next[0] - prev[0]) * tension;
            double cp2y = current[1] - (next[1] - prev[1]) * tension;

            path.getElements().add(new CubicCurveTo(cp1x + 30, cp1y + 30, cp2x + 30, cp2y + 30, current[0], current[1]));
        }

        // Стиль кривой
        path.setStroke(Color.BLUE);
        path.setStrokeWidth(3);
        path.setFill(null);

    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}