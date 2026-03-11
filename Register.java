import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Register extends JFrame implements ActionListener {
    JFrame f = new JFrame("Student Registration");
    JTextField troll = new JTextField(20);
    JTextField tname = new JTextField(20);
    JTextField tbranch = new JTextField(20);
    JTextField tsection = new JTextField(20);
    JTextField temail = new JTextField(20);
    JPasswordField ppass = new JPasswordField(20);
    JButton registerB = new JButton("Register");
    JButton backB = new JButton("Back");

    Register() {
        f.setSize(600, 650);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(UITheme.BG_COLOR);

        // Main Container
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        // Title
        JLabel titleLabel = new JLabel("Student Registration");
        UITheme.styleTitle(titleLabel);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 30, 10);
        mainPanel.add(titleLabel, gbc);

        // Reset insets for form
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.gridwidth = 1;

        int row = 1;

        // Form Fields Builder Function
        addFormField(mainPanel, gbc, "Roll Number:", troll, row++);
        addFormField(mainPanel, gbc, "Name:", tname, row++);
        addFormField(mainPanel, gbc, "Branch:", tbranch, row++);
        addFormField(mainPanel, gbc, "Section:", tsection, row++);
        addFormField(mainPanel, gbc, "Email:", temail, row++);
        addFormField(mainPanel, gbc, "Password:", ppass, row++);

        // Button Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);

        UITheme.stylePrimaryButton(registerB);
        registerB.setPreferredSize(new Dimension(120, 40));
        registerB.addActionListener(this);
        btnPanel.add(registerB);

        UITheme.styleSecondaryButton(backB);
        backB.setPreferredSize(new Dimension(120, 40));
        backB.addActionListener(e -> {
            f.dispose();
            new Lanch();
        });
        btnPanel.add(backB);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        mainPanel.add(btnPanel, gbc);

        // Add Enter key navigation
        JTextField[] fields = { troll, tname, tbranch, tsection, temail, ppass };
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
                    registerB.doClick();
                }
            });
        }

        f.add(mainPanel);
        f.setVisible(true);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JTextField field, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.SUBTITLE_FONT);
        label.setForeground(UITheme.TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(label, gbc);

        UITheme.styleTextField(field);

        // Let hitting Enter in any field trigger the register button
        field.addActionListener(e -> registerB.doClick());

        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String roll = troll.getText().trim();
        String name = tname.getText().trim();
        String branch = tbranch.getText().trim();
        String sectionStr = tsection.getText().trim();
        String email = temail.getText().trim();
        String password = new String(ppass.getPassword());

        if (roll.isEmpty() || name.isEmpty() || branch.isEmpty() || sectionStr.isEmpty() || email.isEmpty()
                || password.isEmpty()) {
            JOptionPane.showMessageDialog(f, "All fields are required!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int section = Integer.parseInt(sectionStr);
            Connection con = sql_connection.getConnection();
            if (con == null)
                throw new Exception("Database connection failed");

            String query = "INSERT INTO student_info (roll_no, name, Branch, Section, Email, password) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, roll);
            ps.setString(2, name);
            ps.setString(3, branch);
            ps.setInt(4, section);
            ps.setString(5, email);
            ps.setString(6, password);

            int result = ps.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(f, "Registration Successful!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                f.dispose();
                new Login();
            } else {
                JOptionPane.showMessageDialog(f, "Registration Failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(f, "Section must be a valid number.", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(f, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
