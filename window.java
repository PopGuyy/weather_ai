import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*; // Standard AWT tools
import java.awt.Insets; // THE MISSING PIECE FOR MARGINS

public class window extends JFrame {

    private JTextField cityInput;
    private JTextArea outputArea;
    private JButton fetchBtn;
    private JLabel statusLabel;

    public window() {
        // --- 1. Window Setup ---
        setTitle("Skyline AI | Weather Intelligence");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // --- 2. Custom Colors ---
        Color bgDark = new Color(18, 18, 18);
        Color sidebarColor = new Color(30, 30, 30);
        Color accentColor = new Color(0, 191, 255); 
        Font titleFont = new Font("Segoe UI", Font.BOLD, 22);
        Font bodyFont = new Font("Segoe UI", Font.PLAIN, 14);

        // --- 3. Main Container ---
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(bgDark);
        setContentPane(mainPanel);

        // --- 4. Sidebar ---
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(60, 0));
        sidebar.setBackground(sidebarColor);
        mainPanel.add(sidebar, BorderLayout.WEST);

        // --- 5. Content Area ---
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(bgDark);
        content.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel header = new JLabel("Global Forecast");
        header.setForeground(Color.WHITE);
        header.setFont(titleFont);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(header);
        content.add(Box.createRigidArea(new Dimension(0, 20)));

        cityInput = new JTextField("Mumbai");
        cityInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        cityInput.setBackground(new Color(45, 45, 45));
        cityInput.setForeground(Color.WHITE);
        cityInput.setCaretColor(Color.WHITE);
        cityInput.setFont(bodyFont);
        cityInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        content.add(cityInput);
        content.add(Box.createRigidArea(new Dimension(0, 15)));

        fetchBtn = new JButton("ANALYZE ATMOSPHERE");
        fetchBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        fetchBtn.setBackground(accentColor);
        fetchBtn.setForeground(Color.BLACK);
        fetchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fetchBtn.setFocusPainted(false);
        fetchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        content.add(fetchBtn);
        content.add(Box.createRigidArea(new Dimension(0, 25)));

        outputArea = new JTextArea();
        outputArea.setBackground(new Color(25, 25, 25));
        outputArea.setForeground(new Color(200, 200, 200));
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setEditable(false);
        
        // FIXED: Using Insets correctly with the proper import
        outputArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50)));
        content.add(scroll);

        statusLabel = new JLabel("System Ready");
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(statusLabel);

        mainPanel.add(content, BorderLayout.CENTER);

        // --- 6. Logic (Link to main.java) ---
        fetchBtn.addActionListener(e -> {
            updateUI(true);
            new Thread(() -> {
                try {
                    String report = main.getAiWeather(cityInput.getText());
                    SwingUtilities.invokeLater(() -> {
                        outputArea.setText(report);
                        statusLabel.setText("Analysis Complete.");
                        updateUI(false);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        outputArea.setText("FAILURE: " + ex.getMessage());
                        statusLabel.setText("Error occurred.");
                        updateUI(false);
                    });
                }
            }).start();
        });
    }

    private void updateUI(boolean loading) {
        fetchBtn.setEnabled(!loading);
        fetchBtn.setText(loading ? "PROCESSING..." : "ANALYZE ATMOSPHERE");
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new window().setVisible(true));
    }
}