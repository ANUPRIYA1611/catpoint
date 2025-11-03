package com.udacity.catpoint.gui;

import com.udacity.catpoint.imageservice.AwsImageService;
import com.udacity.catpoint.imageservice.ImageService;
import com.udacity.catpoint.securityservice.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.File;
import java.nio.file.Files;

public class CatpointGUI extends JFrame {

    private final SecurityRepository repo = new InMemorySecurityRepository();
    private final ImageService imageService = new AwsImageService();
    private final SecurityService service = new SecurityService(repo, imageService);

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> sensorList = new JList<>(listModel);
    private final JLabel armingLabel = new JLabel();
    private final JLabel alarmLabel = new JLabel();
    private final JLabel cameraView = new JLabel();

    public CatpointGUI() {
        super("Catpoint - Security");
        initUI();
        refresh();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900,600);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        JButton armHome = new JButton("Arm Home");
        JButton armAway = new JButton("Arm Away");
        JButton disarm = new JButton("Disarm");
        top.add(armHome); top.add(armAway); top.add(disarm);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1,2));
        JPanel left = new JPanel(new BorderLayout());
        left.add(new JScrollPane(sensorList), BorderLayout.CENTER);
        JPanel leftButtons = new JPanel();
        JButton addSensor = new JButton("Add Sensor");
        JButton toggle = new JButton("Toggle Selected");
        JButton removeSelected = new JButton("Remove Selected");
        leftButtons.add(addSensor); leftButtons.add(toggle); leftButtons.add(removeSelected);
        left.add(leftButtons, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout());
        cameraView.setHorizontalAlignment(SwingConstants.CENTER);
        right.add(cameraView, BorderLayout.CENTER);
        JPanel scanRow = new JPanel();
        JButton scan = new JButton("Scan Image File");
        JButton refresh = new JButton("Refresh Camera");
        scanRow.add(refresh); scanRow.add(scan);
        right.add(scanRow, BorderLayout.SOUTH);

        center.add(left); center.add(right);
        add(center, BorderLayout.CENTER);

        JPanel status = new JPanel(new GridLayout(2,1));
        armingLabel.setOpaque(true);
        alarmLabel.setOpaque(true);
        status.add(armingLabel); status.add(alarmLabel);
        add(status, BorderLayout.SOUTH);

        armHome.addActionListener(e -> { service.setArmingStatus(ArmingStatus.ARMED_HOME); refresh(); });
        armAway.addActionListener(e -> { service.setArmingStatus(ArmingStatus.ARMED_AWAY); refresh(); });
        disarm.addActionListener(e -> { service.disarm(); refresh(); });

        addSensor.addActionListener(e -> {
            String id = "s-" + (repo.getSensors().size() + 1);
            Sensor s = new Sensor(id);
            repo.addSensor(s);
            service.changeSensorActivationStatus(s,false);
            refresh();
        });

        toggle.addActionListener(e -> {
            int i = sensorList.getSelectedIndex();
            if (i>=0) {
                String entry = listModel.get(i);
                String id = entry.split(" ")[0];
                Sensor target = repo.getSensors().stream().filter(ss->ss.getId().equals(id)).findFirst().orElse(null);
                if (target!=null) {
                    service.changeSensorActivationStatus(target, !target.isActive());
                    refresh();
                }
            }
        });

        removeSelected.addActionListener(e -> {
            int i = sensorList.getSelectedIndex();
            if (i>=0) {
                String entry = listModel.get(i);
                String id = entry.split(" ")[0];
                Sensor target = repo.getSensors().stream().filter(ss->ss.getId().equals(id)).findFirst().orElse(null);
                if (target!=null) { repo.removeSensor(target); refresh(); }
            }
        });

        scan.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int res = chooser.showOpenDialog(this);
            if (res==JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                try {
                    byte[] data = Files.readAllBytes(f.toPath());
                    boolean filenameSuggestsCat = f.getName().toLowerCase().contains("cat");
                    service.processImage(data, filenameSuggestsCat);
                    BufferedImage img = ImageIO.read(f);
                    if (img!=null) cameraView.setIcon(new ImageIcon(img.getScaledInstance(400,300, Image.SCALE_SMOOTH)));
                    refresh();
                    JOptionPane.showMessageDialog(this, "Image processed");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Failed: " + ex.getMessage());
                }
            }
        });

        refresh.addActionListener(e -> loadResourceImage("/images/cat.png"));

        loadResourceImage("/images/cat.png");
    }

    private void loadResourceImage(String path) {
        try (InputStream in = CatpointGUI.class.getResourceAsStream(path)) {
            if (in!=null) {
                Image img = ImageIO.read(in);
                cameraView.setIcon(new ImageIcon(img.getScaledInstance(400,300, Image.SCALE_SMOOTH)));
            } else { cameraView.setText("[Camera view — missing resource]"); }
        } catch (Exception e) { cameraView.setText("[Camera view — image failed to load]"); }
    }

    private void refresh() {
        armingLabel.setText("Arming: " + service.getArmingStatus());
        alarmLabel.setText("Alarm: " + service.getAlarmStatus());
        switch (service.getAlarmStatus()) { case NO_ALARM -> alarmLabel.setBackground(Color.GREEN); case PENDING_ALARM -> alarmLabel.setBackground(Color.ORANGE); case ALARM -> alarmLabel.setBackground(Color.RED); }
        armingLabel.setBackground(Color.LIGHT_GRAY);
        listModel.clear(); for (Sensor s : repo.getSensors()) { listModel.addElement(s.getId() + (s.isActive() ? " (active)" : " (inactive)")); }
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> { CatpointGUI ui = new CatpointGUI(); ui.setVisible(true); }); }
}
