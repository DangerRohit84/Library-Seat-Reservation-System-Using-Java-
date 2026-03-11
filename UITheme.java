import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UITheme {

    // Color Palette - Dark Theme
    public static final Color PRIMARY_COLOR = new Color(0, 150, 136); // Teal
    public static final Color SECONDARY_COLOR = new Color(0, 121, 107); // Darker Teal
    public static final Color BG_COLOR = new Color(30, 30, 30); // Very Dark Gray
    public static final Color PANEL_BG_COLOR = new Color(45, 45, 45); // Dark Gray
    public static final Color TEXT_DARK = new Color(220, 220, 220); // Light Gray for main text
    public static final Color TEXT_LIGHT = Color.WHITE; // White for buttons
    public static final Color SUCCESS_COLOR = new Color(67, 160, 71); // Green
    public static final Color DANGER_COLOR = new Color(229, 57, 53); // Red
    public static final Color DISABLED_BG = new Color(66, 66, 66); // Gray

    // Fonts
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Styles a primary button (e.g., Login, Book).
     */
    public static void stylePrimaryButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(TEXT_LIGHT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                new EmptyBorder(8, 15, 8, 15)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Styles a secondary button (e.g., Back, Cancel).
     */
    public static void styleSecondaryButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(PANEL_BG_COLOR);
        button.setForeground(TEXT_DARK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80), 1),
                new EmptyBorder(8, 15, 8, 15)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Styles a label as a main title.
     */
    public static void styleTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY_COLOR);
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    /**
     * Styles standard text fields.
     */
    public static void styleTextField(JTextField textField) {
        textField.setFont(NORMAL_FONT);
        textField.setBackground(new Color(60, 63, 65));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80), 1),
                new EmptyBorder(5, 5, 5, 5)));
    }

    /**
     * Styles standard combo boxes.
     */
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(NORMAL_FONT);
        comboBox.setBackground(new Color(60, 63, 65));
        comboBox.setForeground(Color.WHITE);
        comboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Applies global UI defaults intended to work smoothly with Nimbus.
     */
    public static void applyGlobalUI() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            // Tweak some Nimbus defaults for Dark Theme
            UIManager.put("control", BG_COLOR);
            UIManager.put("info", BG_COLOR);
            UIManager.put("nimbusBase", new Color(45, 45, 45));
            UIManager.put("nimbusBlueGrey", PANEL_BG_COLOR);
            UIManager.put("nimbusFocus", PRIMARY_COLOR);
            UIManager.put("nimbusLightBackground", PANEL_BG_COLOR);
            UIManager.put("text", TEXT_DARK);
            UIManager.put("nimbusSelectionBackground", PRIMARY_COLOR);
            UIManager.put("nimbusSelectedText", Color.WHITE);

            UIManager.put("Table.font", NORMAL_FONT);
            UIManager.put("TableHeader.font", BUTTON_FONT);
            UIManager.put("Label.font", NORMAL_FONT);
            UIManager.put("TextField.font", NORMAL_FONT);
            UIManager.put("PasswordField.font", NORMAL_FONT);
            UIManager.put("ComboBox.font", NORMAL_FONT);
            UIManager.put("ComboBox.background", PANEL_BG_COLOR);
            UIManager.put("ComboBox.foreground", TEXT_DARK);

        } catch (Exception e) {
            System.err.println("Failed to initialize Nimbus L&F: " + e.getMessage());
        }
    }
}
