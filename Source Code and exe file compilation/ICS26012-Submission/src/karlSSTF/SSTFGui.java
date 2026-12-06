package karlSSTF;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SSTFGui extends JFrame {

    private record SampleCase(String name, int initialHead, String requests) {
        @Override
        public String toString() {
            return name;
        }
    }

    private static final SampleCase[] SAMPLE_CASES = {
        new SampleCase("Sample 1: Textbook Classic (Head 53)", 53, "98, 183, 37, 122, 14, 124, 65, 67"),
        new SampleCase("Sample 2: Clustered Mid-Disk (Head 100)", 100, "82, 170, 43, 140, 24, 16, 190"),
        new SampleCase("Sample 3: Edge & Skewed (Head 10)", 10, "195, 25, 150, 5, 110, 40, 180")
    };

    private final JComboBox<SampleCase> sampleCombo = new JComboBox<>(SAMPLE_CASES);
    private final JTextField headField = new JTextField(8);
    private final JTextField requestsField = new JTextField(32);
    private final JLabel orderLabel = new JLabel("-");
    private final JLabel totalSeekLabel = new JLabel("-");
    private final JLabel avgSeekLabel = new JLabel("-");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Step", "From Track", "To Track", "Seek Distance"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final TrackVisualizerPanel visualizerPanel = new TrackVisualizerPanel();

    public SSTFGui() {
        super("SSTF Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildSummaryPanel(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(860, 580));
        setLocationRelativeTo(null);

        // Load first sample and run initial simulation
        applySample(SAMPLE_CASES[0], true);
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Disk Parameters"));

        panel.add(new JLabel("Sample Given:"));
        panel.add(sampleCombo);

        JButton loadSampleButton = new JButton("Load Sample");
        loadSampleButton.addActionListener(e -> {
            SampleCase selected = (SampleCase) sampleCombo.getSelectedItem();
            if (selected != null) {
                applySample(selected, true);
            }
        });
        panel.add(loadSampleButton);

        panel.add(new JLabel("Initial Head:"));
        panel.add(headField);

        panel.add(new JLabel("Request Sequence:"));
        panel.add(requestsField);

        JButton runButton = new JButton("Run SSTF");
        runButton.addActionListener(e -> runSimulation());
        panel.add(runButton);

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearAll());
        panel.add(clearButton);

        return panel;
    }

    private void applySample(SampleCase sample, boolean autoRun) {
        headField.setText(String.valueOf(sample.initialHead()));
        requestsField.setText(sample.requests());
        if (autoRun) {
            runSimulation();
        }
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Execution Steps"));

        visualizerPanel.setBorder(BorderFactory.createTitledBorder("Head Movement Graph"));

        center.add(tableScroll);
        center.add(visualizerPanel);
        return center;
    }

    private JPanel buildSummaryPanel() {
        JPanel summary = new JPanel(new GridLayout(3, 2, 8, 4));
        summary.setBorder(BorderFactory.createTitledBorder("Summary"));

        Font boldFont = orderLabel.getFont().deriveFont(Font.BOLD);
        orderLabel.setFont(boldFont);
        totalSeekLabel.setFont(boldFont);
        avgSeekLabel.setFont(boldFont);

        summary.add(new JLabel("Serviced Sequence:"));
        summary.add(orderLabel);

        summary.add(new JLabel("Total Seek Distance:"));
        summary.add(totalSeekLabel);

        summary.add(new JLabel("Average Seek Distance:"));
        summary.add(avgSeekLabel);

        return summary;
    }

    private void runSimulation() {
        try {
            int currentHead = Integer.parseInt(headField.getText().trim());
            if (currentHead < 0) {
                showError("Starting head position must be non-negative.");
                return;
            }

            String rawSeq = requestsField.getText().trim();
            if (rawSeq.isEmpty()) {
                showError("Please enter at least one disk request.");
                return;
            }

            String[] tokens = rawSeq.split("[,\\s]+");
            List<Integer> remaining = new ArrayList<>();
            for (String token : tokens) {
                int track = Integer.parseInt(token.trim());
                if (track < 0) {
                    showError("Disk track numbers must be non-negative.");
                    return;
                }
                remaining.add(track);
            }

            int totalRequests = remaining.size();
            double totalSeek = 0;
            List<Integer> servicedOrder = new ArrayList<>();
            List<Integer> pathTracks = new ArrayList<>();
            pathTracks.add(currentHead);

            tableModel.setRowCount(0);

            for (int step = 1; step <= totalRequests; step++) {
                int minIndex = 0;
                int minDistance = Math.abs(remaining.get(0) - currentHead);

                for (int i = 1; i < remaining.size(); i++) {
                    int distance = Math.abs(remaining.get(i) - currentHead);
                    if (distance < minDistance) {
                        minDistance = distance;
                        minIndex = i;
                    }
                }

                int nextTrack = remaining.remove(minIndex);
                totalSeek += minDistance;
                servicedOrder.add(nextTrack);
                pathTracks.add(nextTrack);

                tableModel.addRow(new Object[]{
                    step,
                    currentHead,
                    nextTrack,
                    minDistance
                });

                currentHead = nextTrack;
            }

            orderLabel.setText(servicedOrder.toString());
            totalSeekLabel.setText(String.valueOf((int) totalSeek));
            avgSeekLabel.setText(String.format("%.2f", totalSeek / totalRequests));
            visualizerPanel.setPath(pathTracks);

        } catch (NumberFormatException ex) {
            showError("Enter valid integers separated by commas or spaces.");
        }
    }

    private void clearAll() {
        headField.setText("");
        requestsField.setText("");
        orderLabel.setText("-");
        totalSeekLabel.setText("-");
        avgSeekLabel.setText("-");
        tableModel.setRowCount(0);
        visualizerPanel.setPath(List.of());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class TrackVisualizerPanel extends JPanel {
        private List<Integer> path = List.of();

        public void setPath(List<Integer> path) {
            this.path = new ArrayList<>(path);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padLeft = 45;
            int padRight = 25;
            int padTop = 25;
            int padBottom = 35;

            int width = getWidth() - padLeft - padRight;
            int height = getHeight() - padTop - padBottom;
            if (width <= 20 || height <= 20) {
                return;
            }

            // Axes
            g2.setColor(Color.GRAY);
            g2.drawLine(padLeft, padTop, padLeft, padTop + height);
            g2.drawLine(padLeft, padTop + height, padLeft + width, padTop + height);

            if (path.size() < 2) {
                g2.drawString("Run simulation to view head movement", padLeft + 20, padTop + height / 2);
                return;
            }

            int maxTrack = 1;
            for (int t : path) {
                if (t > maxTrack) {
                    maxTrack = t;
                }
            }

            int steps = path.size() - 1;
            g2.setColor(new Color(25, 118, 210));
            g2.setStroke(new BasicStroke(2f));

            int prevX = padLeft;
            int prevY = padTop + height - (int) ((path.get(0) / (double) maxTrack) * height);

            for (int i = 0; i < path.size(); i++) {
                int x = padLeft + (int) ((i / (double) steps) * width);
                int y = padTop + height - (int) ((path.get(i) / (double) maxTrack) * height);

                if (i > 0) {
                    g2.drawLine(prevX, prevY, x, y);
                }

                g2.setColor(i == 0 ? new Color(46, 125, 50) : new Color(211, 47, 47));
                g2.fillOval(x - 4, y - 4, 8, 8);

                g2.setColor(Color.DARK_GRAY);
                g2.drawString(String.valueOf(path.get(i)), x + 5, y - 4);

                g2.setColor(new Color(25, 118, 210));
                prevX = x;
                prevY = y;
            }

            g2.setColor(Color.BLACK);
            g2.drawString("0", padLeft - 18, padTop + height);
            g2.drawString(String.valueOf(maxTrack), padLeft - 28, padTop + 10);
            g2.drawString("Step", padLeft + width / 2 - 12, padTop + height + 25);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SSTFGui().setVisible(true));
    }
}