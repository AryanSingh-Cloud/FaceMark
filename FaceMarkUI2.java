import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class FaceMarkUI2 extends JFrame {
    private JPanel attendancePanel;
    private Process pythonProcess;

    public FaceMarkUI2() {
        setTitle("Face Recognition Attendance System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Menu
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JButton("Dashboard"));
        topPanel.add(new JButton("Reports"));
        topPanel.add(new JButton("Settings"));
        add(topPanel, BorderLayout.NORTH);

        // Camera placeholder
        JPanel cameraPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.GREEN);
                g.drawString("Camera Feed (Python handles video)", 20, 20);
            }
        };
        cameraPanel.setPreferredSize(new Dimension(600, 400));
        add(cameraPanel, BorderLayout.CENTER);

        // Attendance Panel
        attendancePanel = new JPanel();
        attendancePanel.setLayout(new BoxLayout(attendancePanel, BoxLayout.Y_AXIS));
        attendancePanel.setPreferredSize(new Dimension(300, 0));
        add(new JScrollPane(attendancePanel), BorderLayout.EAST);

        // Bottom Controls
        JPanel bottomPanel = new JPanel();
        JButton startBtn = new JButton("Start Recognition");
        JButton stopBtn = new JButton("Stop Recognition");

        startBtn.addActionListener(e -> startPythonScript());
        stopBtn.addActionListener(e -> stopPythonScript());

        bottomPanel.add(startBtn);
        bottomPanel.add(stopBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Attendance row
    private JPanel makeAttendanceRow(String name, String status, Color statusColor) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel nameLabel = new JLabel(name + " - ");
        JLabel statusLabel = new JLabel(status);
        statusLabel.setForeground(statusColor);
        row.add(nameLabel);
        row.add(statusLabel);
        return row;
    }

    // Start Python process
    private void startPythonScript() {
        try {
            ProcessBuilder pb = new ProcessBuilder("python", "main.py"); // change to "python3" if needed
            pythonProcess = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(pythonProcess.getInputStream())
            );

            // Background thread for reading Python output
            new Thread(() -> {
                try {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("Python says: " + line);

                        String name = line;
                        String status = "Present"; // Default

                        if (line.contains(",")) {
                            String[] parts = line.split(",");
                            if (parts.length == 2) {
                                name = parts[0].trim();
                                status = parts[1].trim();
                            }
                        }

                        Color color = Color.BLACK;
                        if (status.equalsIgnoreCase("Present")) color = Color.GREEN;
                        else if (status.equalsIgnoreCase("Absent")) color = Color.RED;
                        else if (status.equalsIgnoreCase("Late")) color = Color.ORANGE;

                        JPanel row = makeAttendanceRow(name, status, color);

                        SwingUtilities.invokeLater(() -> {
                            attendancePanel.add(row);
                            attendancePanel.revalidate();
                            attendancePanel.repaint();
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error starting Python script: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Stop Python process
    private void stopPythonScript() {
        if (pythonProcess != null) {
            pythonProcess.destroy();
            JOptionPane.showMessageDialog(this, "Stopped recognition.");
        }
    }

    public static void main(String[] args) {
        new FaceMarkUI2();
    }
}
