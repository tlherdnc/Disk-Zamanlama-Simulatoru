import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Disk Zamanlama Algoritmaları Simülatörü – ana pencere.
 * Kullanıcı istek kuyruğunu, kafa konumunu, disk boyutunu ve yönü girer;
 * seçilen algoritmanın kafa hareketi grafikte, adımları tabloda gösterilir,
 * tüm algoritmalar da alttaki grafikte karşılaştırılır.
 */
public class DiskSchedulerApp extends JFrame {

    private final JTextField requestField = new JTextField("98, 183, 37, 122, 14, 124, 65, 67", 26);
    private final JSpinner headSpinner = new JSpinner(new SpinnerNumberModel(53, 0, 100000, 1));
    private final JSpinner diskSizeSpinner = new JSpinner(new SpinnerNumberModel(200, 2, 100000, 10));
    private final JComboBox<String> directionBox =
            new JComboBox<>(new String[]{"Yukarı (büyük silindir)", "Aşağı (küçük silindir)"});
    private final JComboBox<String> algorithmBox = new JComboBox<>(DiskSchedulingAlgorithms.NAMES);

    private final HeadMovementPanel graphPanel = new HeadMovementPanel();
    private final ComparisonPanel comparisonPanel = new ComparisonPanel();
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Adım", "Silindir", "Hareket"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable stepTable = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ");

    private Timer animationTimer;
    private ScheduleResult currentResult;

    public DiskSchedulerApp() {
        super("Disk Zamanlama Algoritmaları Simülatörü");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildControlPanel(), BorderLayout.NORTH);

        stepTable.setRowHeight(22);
        stepTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane tableScroll = new JScrollPane(stepTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Hizmet sırası"));
        tableScroll.setPreferredSize(new Dimension(260, 400));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, graphPanel, tableScroll);
        split.setResizeWeight(1.0);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.add(comparisonPanel, BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(241, 245, 249));
        south.add(statusLabel, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        setSize(1240, 820);
        setLocationRelativeTo(null);
        runSimulation(false);
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.add(row1, BorderLayout.NORTH);
        panel.add(row2, BorderLayout.SOUTH);

        row1.add(new JLabel("İstek kuyruğu:"));
        requestField.setColumns(34);
        row1.add(requestField);
        row1.add(new JLabel("Kafa konumu:"));
        headSpinner.setPreferredSize(new Dimension(80, 26));
        row1.add(headSpinner);
        row1.add(new JLabel("Silindir sayısı:"));
        diskSizeSpinner.setPreferredSize(new Dimension(85, 26));
        row1.add(diskSizeSpinner);

        row2.add(new JLabel("Yön:"));
        row2.add(directionBox);
        row2.add(new JLabel("Algoritma:"));
        row2.add(algorithmBox);

        JButton runButton = new JButton("Çalıştır");
        runButton.addActionListener(e -> runSimulation(false));
        JButton animateButton = new JButton("Adım adım oynat");
        animateButton.addActionListener(e -> runSimulation(true));
        JButton randomButton = new JButton("Rastgele kuyruk");
        randomButton.addActionListener(e -> fillRandomQueue());
        row2.add(runButton);
        row2.add(animateButton);
        row2.add(randomButton);

        algorithmBox.addActionListener(e -> runSimulation(false));
        directionBox.addActionListener(e -> runSimulation(false));
        return panel;
    }

    /** Girdileri okur, algoritmaları çalıştırır ve ekranı günceller. */
    private void runSimulation(boolean animate) {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        int diskSize = (Integer) diskSizeSpinner.getValue();
        int head = (Integer) headSpinner.getValue();
        boolean up = directionBox.getSelectedIndex() == 0;
        List<Integer> requests;
        try {
            requests = parseRequests(requestField.getText(), diskSize);
            if (head >= diskSize) {
                throw new IllegalArgumentException("Kafa konumu 0 ile " + (diskSize - 1) + " arasında olmalı.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Geçersiz giriş", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selected = (String) algorithmBox.getSelectedItem();
        List<ScheduleResult> all = new ArrayList<>();
        for (String name : DiskSchedulingAlgorithms.NAMES) {
            ScheduleResult r = DiskSchedulingAlgorithms.run(name, requests, head, diskSize, up);
            all.add(r);
            if (name.equals(selected)) {
                currentResult = r;
            }
        }
        comparisonPanel.setResults(all, selected);
        graphPanel.setResult(currentResult, diskSize);

        int total = currentResult.getTotalMovement();
        statusLabel.setText(String.format(
                "%s  |  Toplam kafa hareketi: %d silindir  |  İstek başına ortalama: %.2f silindir  |  İstek sayısı: %d",
                selected, total, (double) total / requests.size(), requests.size()));

        if (animate) {
            tableModel.setRowCount(0);
            graphPanel.setVisibleSteps(0);
            addTableRow(0);
            final int[] step = {0};
            animationTimer = new Timer(550, e -> {
                step[0]++;
                graphPanel.setVisibleSteps(step[0]);
                addTableRow(step[0]);
                if (step[0] >= currentResult.getPath().size() - 1) {
                    ((Timer) e.getSource()).stop();
                }
            });
            animationTimer.start();
        } else {
            tableModel.setRowCount(0);
            for (int i = 0; i < currentResult.getPath().size(); i++) {
                addTableRow(i);
            }
        }
    }

    private void addTableRow(int i) {
        String movement;
        if (i == 0) {
            movement = "başlangıç";
        } else {
            movement = currentResult.distanceAt(i) + (currentResult.isJump(i) ? " (dönüş)" : "");
        }
        tableModel.addRow(new Object[]{i, currentResult.getPath().get(i), movement});
        int last = tableModel.getRowCount() - 1;
        stepTable.scrollRectToVisible(stepTable.getCellRect(last, 0, true));
    }

    private List<Integer> parseRequests(String text, int diskSize) {
        List<Integer> list = new ArrayList<>();
        for (String part : text.split("[,;\\s]+")) {
            if (part.isBlank()) {
                continue;
            }
            int value;
            try {
                value = Integer.parseInt(part.trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Geçersiz sayı: " + part);
            }
            if (value < 0 || value >= diskSize) {
                throw new IllegalArgumentException(
                        "İstek " + value + " disk sınırları dışında (0 - " + (diskSize - 1) + ").");
            }
            list.add(value);
        }
        if (list.isEmpty()) {
            throw new IllegalArgumentException("En az bir istek girmelisiniz.");
        }
        return list;
    }

    private void fillRandomQueue() {
        int diskSize = (Integer) diskSizeSpinner.getValue();
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        int count = 8 + random.nextInt(5);
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(random.nextInt(diskSize));
        }
        requestField.setText(sb.toString());
        headSpinner.setValue(random.nextInt(diskSize));
        runSimulation(false);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Nimbus yoksa varsayılan görünüm kullanılır
        }
        SwingUtilities.invokeLater(() -> new DiskSchedulerApp().setVisible(true));
    }
}
