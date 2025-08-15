import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class AttendanceManagerGUI extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;

    public AttendanceManagerGUI() {
        setTitle("Face Recognition Attendance System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table model with Name and Status columns
        tableModel = new DefaultTableModel(new String[]{"Name", "Status"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Start button
        JButton startButton = new JButton("Start Recognition");
        startButton.addActionListener(e -> startRecognition());
        add(startButton, BorderLayout.SOUTH);
    }

    private void startRecognition() {
        new Thread(() -> {
            try {
                // Replace with the correct Python command on your system
                // On Windows, sometimes "python" might be "python3" or full path to python.exe
                ProcessBuilder pb = new ProcessBuilder("python", "main.py");
                pb.redirectErrorStream(true);
                Process process = pb.start();

                // Read Python script output line-by-line
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    String name = line.trim();
                    SwingUtilities.invokeLater(() ->
                            tableModel.addRow(new Object[]{name, "Present"}));
                }

                process.waitFor();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error starting recognition: " + ex.getMessage());
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AttendanceManagerGUI().setVisible(true));
    }
}
