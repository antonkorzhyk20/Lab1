package ua.karazin.reflectionlab.task1;

import javax.swing.*;
import java.awt.*;

public class ReflectionViewerFrame extends JFrame {
    private final JTextField inputField = new JTextField("java.lang.String");
    private final JTextArea outputArea = new JTextArea();

    public ReflectionViewerFrame() {
        setTitle("Java Reflection Viewer");
        setSize(900, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton analyzeButton = new JButton("Analyze");

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        top.add(new JLabel("Class name:"), BorderLayout.WEST);
        top.add(inputField, BorderLayout.CENTER);
        top.add(analyzeButton, BorderLayout.EAST);

        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        analyzeButton.addActionListener(e -> analyze());
        inputField.addActionListener(e -> analyze());
    }

    private void analyze() {
        try {
            outputArea.setText(ClassDescriptor.describe(inputField.getText().trim()));
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReflectionViewerFrame().setVisible(true));
    }
}
