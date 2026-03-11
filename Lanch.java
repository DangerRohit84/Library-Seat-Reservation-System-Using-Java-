import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class Lanch {
    JFrame f = new JFrame("Library Seat Reservation System");
    JButton lg = new JButton("Login");
    JButton reg = new JButton("Register");
    JLabel tit;

    Lanch() {
        f.setSize(600, 400);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(UITheme.BG_COLOR);

        // Main Panel with GridBagLayout for perfect centering
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 30, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Span across two columns for the title

        tit = new JLabel("Welcome to Library Seat Reservation");
        UITheme.styleTitle(tit);
        mainPanel.add(tit, gbc);

        // Subtitle or small instruction
        JLabel subTit = new JLabel("Please select an option to continue");
        subTit.setFont(UITheme.NORMAL_FONT);
        subTit.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 40, 10);
        mainPanel.add(subTit, gbc);

        // Button Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);

        UITheme.stylePrimaryButton(lg);
        lg.setPreferredSize(new Dimension(120, 40));
        lg.addActionListener(e -> {
            new Login();
            f.dispose();
        });
        btnPanel.add(lg);

        UITheme.styleSecondaryButton(reg);
        reg.setPreferredSize(new Dimension(120, 40));
        reg.addActionListener(e -> {
            new Register();
            f.dispose();
        });
        btnPanel.add(reg);

        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        mainPanel.add(btnPanel, gbc);

        f.add(mainPanel);
        f.setVisible(true);
    }
}
