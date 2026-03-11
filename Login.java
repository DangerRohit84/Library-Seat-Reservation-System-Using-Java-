import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JFrame implements ActionListener {
    JFrame f = new JFrame("Student Login");
    JPasswordField ppass = new JPasswordField(15);
    JTextField troll = new JTextField(15);
    JButton loginB = new JButton("Login");
    JButton backB = new JButton("Back");

    Login() {
        f.setSize(500, 450);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(UITheme.BG_COLOR);

        // Main Container
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLabel = new JLabel("Student Login");
        UITheme.styleTitle(titleLabel);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 40, 10);
        mainPanel.add(titleLabel, gbc);

        // Reset insets for form fields
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 1;

        // Roll Number
        JLabel rollLabel = new JLabel("Roll Number:");
        rollLabel.setFont(UITheme.SUBTITLE_FONT);
        rollLabel.setForeground(UITheme.TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(rollLabel, gbc);

        UITheme.styleTextField(troll);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(troll, gbc);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(UITheme.SUBTITLE_FONT);
        passLabel.setForeground(UITheme.TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(passLabel, gbc);

        UITheme.styleTextField(ppass);

        // Add Enter key navigation
        JTextField[] fields = { troll, ppass };
        for (JTextField field : fields) {
            field.addActionListener(e -> {
                JTextField firstEmpty = null;
                for (JTextField f : fields) {
                    String text = (f instanceof JPasswordField) ? new String(((JPasswordField) f).getPassword())
                            : f.getText().trim();
                    if (text.isEmpty() && firstEmpty == null) {
                        firstEmpty = f;
                    }
                }
                if (firstEmpty != null) {
                    firstEmpty.requestFocusInWindow();
                } else {
                    loginB.doClick();
                }
            });
        }

        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(ppass, gbc);

        // Button Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);

        UITheme.stylePrimaryButton(loginB);
        loginB.setPreferredSize(new Dimension(100, 40));
        loginB.addActionListener(this);
        btnPanel.add(loginB);

        UITheme.styleSecondaryButton(backB);
        backB.setPreferredSize(new Dimension(100, 40));
        backB.addActionListener(e -> {
            f.dispose();
            new Lanch();
        });
        btnPanel.add(backB);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        mainPanel.add(btnPanel, gbc);

        f.add(mainPanel);
        f.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String user = troll.getText().trim().toUpperCase();
        String password = new String(ppass.getPassword());

        if (user.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(f, "Please enter Roll Number and Password.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (user.equals("ADMIN")) {
            if (password.equals("Admin@123")) {
                JOptionPane.showMessageDialog(f, "Admin Login Successfully");
                f.dispose();
                new AdminDashboard();
            } else {
                JOptionPane.showMessageDialog(f, "Incorrect Admin Password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            try {
                Connection con = sql_connection.getConnection();
                if (con == null) {
                    JOptionPane.showMessageDialog(f, "Database Connection Failed", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String query = "SELECT * FROM student_info WHERE roll_no=? AND password=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, user);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(f, "Login Successful");
                    f.dispose();
                    new StudentDashboard(user);
                } else {
                    JOptionPane.showMessageDialog(f, "Invalid Roll Number or Password", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(f, "Database Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
