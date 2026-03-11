import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;

public class AdminDashboard extends JFrame implements ActionListener {
    JFrame f = new JFrame("Admin Dashboard");
    JTable table;
    DefaultTableModel model;
    JButton addSeatB, refreshB, addRemarkB, logoutB, randomBookB, changeSeatB, historyB;
    JTextField seatNumberF, rollNumberF;

    public AdminDashboard() {
        f.setSize(1000, 700);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setLayout(new BorderLayout());
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.setBackground(UITheme.PRIMARY_COLOR);

        JLabel seatLabel = new JLabel("Seat No:");
        seatLabel.setFont(UITheme.NORMAL_FONT);
        seatLabel.setForeground(Color.WHITE);
        topPanel.add(seatLabel);

        seatNumberF = new JTextField(6);
        UITheme.styleTextField(seatNumberF);
        topPanel.add(seatNumberF);

        addSeatB = new JButton("Add Seat");
        UITheme.styleSecondaryButton(addSeatB);
        addSeatB.addActionListener(this);
        topPanel.add(addSeatB);

        // Add separator-like spacing
        topPanel.add(Box.createRigidArea(new Dimension(10, 0)));

        JLabel rollLabel = new JLabel("Roll No:");
        rollLabel.setFont(UITheme.NORMAL_FONT);
        rollLabel.setForeground(Color.WHITE);
        topPanel.add(rollLabel);

        rollNumberF = new JTextField(10);
        UITheme.styleTextField(rollNumberF);
        topPanel.add(rollNumberF);

        randomBookB = new JButton("Random Book");
        UITheme.styleSecondaryButton(randomBookB);
        randomBookB.addActionListener(this);
        topPanel.add(randomBookB);

        // Add separator-like spacing
        topPanel.add(Box.createRigidArea(new Dimension(10, 0)));

        refreshB = new JButton("Refresh");
        UITheme.styleSecondaryButton(refreshB);
        refreshB.addActionListener(this);
        topPanel.add(refreshB);

        historyB = new JButton("History");
        UITheme.styleSecondaryButton(historyB);
        historyB.addActionListener(this);
        topPanel.add(historyB);

        logoutB = new JButton("Logout");
        UITheme.styleSecondaryButton(logoutB);
        logoutB.addActionListener(this);
        topPanel.add(logoutB);

        f.add(topPanel, BorderLayout.NORTH);

        // Center Table
        String[] columns = { "Booking ID", "Roll No", "Seat No", "Date", "Time", "Status", "Remarks" };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setReorderingAllowed(false);

        // Custom renderer for Status column
        javax.swing.table.DefaultTableCellRenderer statusRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String status = value.toString();
                    if ("ACTIVE".equals(status)) {
                        c.setForeground(new Color(52, 152, 219)); // Light Blue
                    } else if ("COMPLETED".equals(status)) {
                        c.setForeground(new Color(46, 204, 113)); // Green
                    } else if ("CANCELLED".equals(status)) {
                        c.setForeground(Color.RED); // Red
                    } else {
                        c.setForeground(table.getForeground());
                    }
                }
                // Keep default selected colors
                if (isSelected) {
                    c.setForeground(table.getSelectionForeground());
                }
                return c;
            }
        };
        table.getColumnModel().getColumn(5).setCellRenderer(statusRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.getViewport().setBackground(UITheme.BG_COLOR);
        f.add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel Container
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(UITheme.PRIMARY_COLOR);

        // Left Content: Scan and Mark Attendance
        JPanel bottomLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        bottomLeftPanel.setOpaque(false);

        JLabel scanLabel = new JLabel("Quick Scan Roll No:");
        scanLabel.setForeground(Color.WHITE);
        scanLabel.setFont(UITheme.NORMAL_FONT);
        bottomLeftPanel.add(scanLabel);

        JTextField scanField = new JTextField(12);
        UITheme.styleTextField(scanField);
        // Action listener triggers when the user presses "Enter" (like a barcode
        // scanner does)
        scanField.addActionListener(e -> {
            String scannedRoll = scanField.getText().trim().toUpperCase();
            if (!scannedRoll.isEmpty()) {
                quickScanAttendance(scannedRoll);
                scanField.setText("");
                scanField.requestFocusInWindow();
            }
        });
        bottomLeftPanel.add(scanField);

        bottomLeftPanel.add(Box.createRigidArea(new Dimension(10, 0)));

        addRemarkB = new JButton("Manual Mark / Add Remark");
        UITheme.styleSecondaryButton(addRemarkB);
        addRemarkB.addActionListener(this);
        bottomLeftPanel.add(addRemarkB);

        bottomPanel.add(bottomLeftPanel, BorderLayout.WEST);

        // Right Content: View/Edit Seats
        JPanel bottomRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        bottomRightPanel.setOpaque(false);

        changeSeatB = new JButton("View / Edit Seats");
        UITheme.styleSecondaryButton(changeSeatB);
        changeSeatB.addActionListener(this);
        bottomRightPanel.add(changeSeatB);

        bottomPanel.add(bottomRightPanel, BorderLayout.EAST);

        f.add(bottomPanel, BorderLayout.SOUTH);

        loadBookings();

        // 5-Second Auto-Refresh Timer
        Timer timer = new Timer(5000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Save current selection to restore it if needed
                int selectedRow = table.getSelectedRow();
                loadBookings();
                if (selectedRow != -1 && selectedRow < table.getRowCount()) {
                    table.setRowSelectionInterval(selectedRow, selectedRow);
                }
            }
        });
        timer.start();

        f.getContentPane().setBackground(UITheme.BG_COLOR);
        f.setVisible(true);
    }

    private void loadBookings() {
        model.setRowCount(0);
        try {
            Connection con = sql_connection.getConnection();
            if (con == null)
                return;

            // Only show bookings for TODAY on the main dashboard
            String query = "SELECT b.booking_id, b.roll_no, s.seat_number, b.booking_date, b.time_slot, b.status, b.remarks FROM bookings b JOIN seats s ON b.seat_id = s.seat_id WHERE b.booking_date = CURRENT_DATE() ORDER BY b.time_slot DESC, b.booking_id DESC";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String status = rs.getString("status");
                String date = rs.getString("booking_date");
                String time = rs.getString("time_slot");

                if ("ACTIVE".equals(status) && isTimeSlotPassed(date, time)) {
                    status = "COMPLETED";
                }

                model.addRow(new Object[] {
                        rs.getInt("booking_id"),
                        rs.getString("roll_no"),
                        rs.getString("seat_number"),
                        date,
                        time,
                        status,
                        rs.getString("remarks")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isTimeSlotPassed(String date, String timeSlot) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String today = sdf.format(new Date());

            if (date.compareTo(today) > 0)
                return false;
            if (date.compareTo(today) < 0)
                return true;

            // Extract end time from slot ("... - 10:00 AM")
            String endTimeStr = timeSlot.split(" - ")[1];
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:00 aa");
            Date endTime = timeFormat.parse(endTimeStr);

            Calendar now = Calendar.getInstance();
            Calendar slotTime = Calendar.getInstance();
            slotTime.setTime(endTime);

            slotTime.set(Calendar.YEAR, now.get(Calendar.YEAR));
            slotTime.set(Calendar.MONTH, now.get(Calendar.MONTH));
            slotTime.set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH));

            return now.after(slotTime);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showHistory() {
        JDialog historyDialog = new JDialog(f, "Booking History", true);
        historyDialog.setSize(950, 750);
        historyDialog.setLayout(new BorderLayout());
        historyDialog.setLocationRelativeTo(f);

        // Header and Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        filterPanel.setBackground(UITheme.PRIMARY_COLOR);

        JLabel filterLabel = new JLabel("Filter by Date: ");
        filterLabel.setForeground(Color.WHITE);
        filterLabel.setFont(UITheme.NORMAL_FONT);
        filterPanel.add(filterLabel);

        JComboBox<String> dateFilterCB = new JComboBox<>();
        UITheme.styleComboBox(dateFilterCB);
        dateFilterCB.addItem("All Dates");
        filterPanel.add(dateFilterCB);

        historyDialog.add(filterPanel, BorderLayout.NORTH);

        // History Table
        String[] columns = { "Booking ID", "Roll No", "Seat No", "Date", "Time", "Status", "Remarks" };
        DefaultTableModel historyModel = new DefaultTableModel(columns, 0);
        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(30);
        historyTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.getViewport().setBackground(UITheme.BG_COLOR);
        historyDialog.add(scrollPane, BorderLayout.CENTER);

        try {
            Connection con = sql_connection.getConnection();
            if (con != null) {
                // Populate the Date Filter ComboBox natively from existing dates
                String dateQuery = "SELECT DISTINCT booking_date FROM bookings ORDER BY booking_date DESC";
                Statement dateStmt = con.createStatement();
                ResultSet dateRs = dateStmt.executeQuery(dateQuery);
                while (dateRs.next()) {
                    dateFilterCB.addItem(dateRs.getString("booking_date"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Action Listener to reload table data when filter changes
        ActionListener loadFilteredHistory = e -> {
            historyModel.setRowCount(0);
            String selectedDate = (String) dateFilterCB.getSelectedItem();
            try {
                Connection con = sql_connection.getConnection();
                if (con == null)
                    return;

                String query;
                PreparedStatement ps;
                if ("All Dates".equals(selectedDate)) {
                    query = "SELECT b.booking_id, b.roll_no, s.seat_number, b.booking_date, b.time_slot, b.status, b.remarks FROM bookings b JOIN seats s ON b.seat_id = s.seat_id ORDER BY b.booking_date DESC, b.time_slot DESC, b.booking_id DESC";
                    ps = con.prepareStatement(query);
                } else {
                    query = "SELECT b.booking_id, b.roll_no, s.seat_number, b.booking_date, b.time_slot, b.status, b.remarks FROM bookings b JOIN seats s ON b.seat_id = s.seat_id WHERE b.booking_date = ? ORDER BY b.booking_date DESC, b.time_slot DESC, b.booking_id DESC";
                    ps = con.prepareStatement(query);
                    ps.setString(1, selectedDate);
                }

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String status = rs.getString("status");
                    String date = rs.getString("booking_date");
                    String time = rs.getString("time_slot");
                    if ("ACTIVE".equals(status) && isTimeSlotPassed(date, time)) {
                        status = "COMPLETED";
                    }
                    historyModel.addRow(new Object[] {
                            rs.getInt("booking_id"),
                            rs.getString("roll_no"),
                            rs.getString("seat_number"),
                            date,
                            time,
                            status,
                            rs.getString("remarks")
                    });
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        };

        // Attach listener and trigger it once for initial load
        dateFilterCB.addActionListener(loadFilteredHistory);
        loadFilteredHistory.actionPerformed(null);

        historyDialog.setVisible(true);
    }

    private void addSeat() {
        String seatNum = seatNumberF.getText().trim();
        if (seatNum.isEmpty()) {
            JOptionPane.showMessageDialog(f, "Enter seat number");
            return;
        }
        try {
            Connection con = sql_connection.getConnection();
            if (con == null)
                return;
            String query = "INSERT INTO seats (seat_number, status) VALUES (?, 'AVAILABLE')";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, seatNum);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(f, "Seat Added");
            seatNumberF.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(f, "Error: " + e.getMessage());
        }
    }

    private void addRemark() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(f, "Select a booking first.");
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        String currentRemark = (String) model.getValueAt(selectedRow, 6);
        if (currentRemark == null)
            currentRemark = "";

        String newRemark = JOptionPane.showInputDialog(f, "Has the user attended? (Yes/No / Additional Remarks):",
                currentRemark);
        if (newRemark != null) {
            try {
                Connection con = sql_connection.getConnection();
                if (con == null)
                    return;

                String query = "UPDATE bookings SET remarks = ? WHERE booking_id = ?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, newRemark);
                ps.setInt(2, bookingId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(f, "Remark Updated");
                loadBookings();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(f, "Error: " + e.getMessage());
            }
        }
    }

    private String getCurrentTimeSlot() {
        Calendar cal = Calendar.getInstance();
        int currentHour = cal.get(Calendar.HOUR_OF_DAY);
        if (currentHour == 9)
            return "09:00 AM - 10:00 AM";
        if (currentHour == 10)
            return "10:00 AM - 11:00 AM";
        if (currentHour == 11)
            return "11:00 AM - 12:00 PM";
        if (currentHour == 12)
            return "12:00 PM - 01:00 PM";
        if (currentHour == 13)
            return "01:00 PM - 02:00 PM";
        if (currentHour == 14)
            return "02:00 PM - 03:00 PM";
        if (currentHour == 15)
            return "03:00 PM - 04:00 PM";
        if (currentHour == 16)
            return "04:00 PM - 05:00 PM";
        if (currentHour == 17)
            return "05:00 PM - 06:00 PM";
        return null; // Outside active hours
    }

    private void quickScanAttendance(String rollNo) {
        try {
            Connection con = sql_connection.getConnection();
            if (con == null)
                return;

            String timeSlot = getCurrentTimeSlot();
            if (timeSlot == null) {
                JOptionPane.showMessageDialog(f, "Library is currently outside of active booking hours.", "Scan Failed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd");
            String todayDate = dateFmt.format(new Date());

            // strictly check date AND current time slot
            String findQuery = "SELECT booking_id FROM bookings WHERE roll_no = ? AND booking_date = ? AND time_slot = ? AND status = 'ACTIVE' LIMIT 1";
            PreparedStatement psFind = con.prepareStatement(findQuery);
            psFind.setString(1, rollNo);
            psFind.setString(2, todayDate);
            psFind.setString(3, timeSlot);
            ResultSet rsFind = psFind.executeQuery();

            if (rsFind.next()) {
                int bookingId = rsFind.getInt("booking_id");

                // Update remarks to "Attended"
                String updateQuery = "UPDATE bookings SET remarks = 'Attended' WHERE booking_id = ?";
                PreparedStatement psUpdate = con.prepareStatement(updateQuery);
                psUpdate.setInt(1, bookingId);
                psUpdate.executeUpdate();

                System.out.println("Attendance marked successfully for: " + rollNo + " at " + timeSlot);
                loadBookings();
            } else {
                JOptionPane
                        .showMessageDialog(f,
                                "No active booking found for Roll No " + rollNo
                                        + " strictly during the current time slot (" + timeSlot + ").",
                                "Scan Failed", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(f, "Scan Error: " + e.getMessage());
        }
    }

    private void randomBook() {
        String roll = rollNumberF.getText().trim().toUpperCase();
        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(f, "Enter a valid Roll Number to book.");
            return;
        }

        try {
            Connection con = sql_connection.getConnection();
            if (con == null)
                return;

            // 1. Verify student exists
            String checkStudent = "SELECT name FROM student_info WHERE roll_no = ?";
            PreparedStatement psStud = con.prepareStatement(checkStudent);
            psStud.setString(1, roll);
            ResultSet rsStud = psStud.executeQuery();
            if (!rsStud.next()) {
                JOptionPane.showMessageDialog(f, "Student Roll Number not found.");
                return;
            }

            // 2. Figure out current date and closest exact time slot
            SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd");
            String todayDate = dateFmt.format(new Date());

            String timeSlot = getCurrentTimeSlot();
            if (timeSlot == null) {
                JOptionPane.showMessageDialog(f,
                        "Library is currently outside of active booking hours (09:00 AM - 06:00 PM).",
                        "Outside Schedule", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 3. Check if student already has a booking active for this slot
            String checkBooking = "SELECT booking_id FROM bookings WHERE roll_no = ? AND booking_date = ? AND time_slot = ? AND status = 'ACTIVE'";
            PreparedStatement psCheck = con.prepareStatement(checkBooking);
            psCheck.setString(1, roll);
            psCheck.setString(2, todayDate);
            psCheck.setString(3, timeSlot);
            ResultSet rsCheck = psCheck.executeQuery();
            if (rsCheck.next()) {
                JOptionPane.showMessageDialog(f,
                        "Student already has an active booking for the current time slot (" + timeSlot + ").");
                return;
            }

            // 4. Find universally available seat for this slot
            // Query: Find a seat_id that DOES NOT exist in active bookings for today +
            // timeSlot
            String findSeat = "SELECT seat_id, seat_number FROM seats WHERE seat_id NOT IN (" +
                    "SELECT seat_id FROM bookings WHERE booking_date = ? AND time_slot = ? AND status = 'ACTIVE') " +
                    "LIMIT 1";
            PreparedStatement psFind = con.prepareStatement(findSeat);
            psFind.setString(1, todayDate);
            psFind.setString(2, timeSlot);
            ResultSet rsFind = psFind.executeQuery();

            if (rsFind.next()) {
                int seatIdToBook = rsFind.getInt("seat_id");
                String seatNumB = rsFind.getString("seat_number");

                // 5. Book it!
                String insertQuery = "INSERT INTO bookings (roll_no, seat_id, booking_date, time_slot, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
                PreparedStatement psInsert = con.prepareStatement(insertQuery);
                psInsert.setString(1, roll);
                psInsert.setString(2, String.valueOf(seatIdToBook));
                psInsert.setString(3, todayDate);
                psInsert.setString(4, timeSlot);
                psInsert.executeUpdate();

                JOptionPane.showMessageDialog(f, "Successfully booked Random Seat: " + seatNumB + "\nFor Roll No: "
                        + roll + "\nTime: " + timeSlot);
                rollNumberF.setText(""); // clear
                loadBookings(); // refresh UI
            } else {
                JOptionPane.showMessageDialog(f, "No seats are currently available for time slot: " + timeSlot);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(f, "Error: " + e.getMessage());
        }
    }

    private void loadSeatGrid(JPanel seatPanel, Component parentDialog, String selectedDate, String selectedTime) {
        seatPanel.removeAll();
        try {
            Connection con = sql_connection.getConnection();
            if (con == null)
                return;

            String querySeats = "SELECT seat_id, seat_number FROM seats";
            PreparedStatement psSeats = con.prepareStatement(querySeats);
            ResultSet rsSeats = psSeats.executeQuery();

            while (rsSeats.next()) {
                int seatId = rsSeats.getInt("seat_id");
                String seatNum = rsSeats.getString("seat_number");

                boolean isBooked = false;
                if (selectedDate != null && selectedTime != null) {
                    String checkQuery = "SELECT booking_id FROM bookings WHERE seat_id = ? AND booking_date = ? AND time_slot = ? AND status = 'ACTIVE'";
                    PreparedStatement psCheck = con.prepareStatement(checkQuery);
                    psCheck.setInt(1, seatId);
                    psCheck.setString(2, selectedDate);
                    psCheck.setString(3, selectedTime);
                    ResultSet rsCheck = psCheck.executeQuery();
                    isBooked = rsCheck.next();
                }

                JButton seatBtn = new JButton("Seat " + seatNum);
                seatBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                seatBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                if (isBooked) {
                    seatBtn.setBackground(Color.RED);
                    seatBtn.setForeground(Color.WHITE);
                } else {
                    seatBtn.setBackground(new Color(46, 204, 113)); // Green
                    seatBtn.setForeground(Color.WHITE);
                }

                seatBtn.addActionListener(e -> {
                    String[] options = { "Edit Number", "Delete Seat", "Cancel" };
                    int choice = JOptionPane.showOptionDialog(parentDialog,
                            "Manage Seat: " + seatNum,
                            "Seat Options",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.INFORMATION_MESSAGE,
                            null,
                            options,
                            options[0]);

                    if (choice == 0) { // Edit
                        String newNum = JOptionPane.showInputDialog(parentDialog, "Enter new seat number:", seatNum);
                        if (newNum != null && !newNum.trim().isEmpty()) {
                            try {
                                String updateQuery = "UPDATE seats SET seat_number = ? WHERE seat_id = ?";
                                PreparedStatement psUpdate = con.prepareStatement(updateQuery);
                                psUpdate.setString(1, newNum.trim());
                                psUpdate.setInt(2, seatId);
                                psUpdate.executeUpdate();
                                JOptionPane.showMessageDialog(parentDialog, "Seat Updated to " + newNum.trim());
                                loadSeatGrid(seatPanel, parentDialog, selectedDate, selectedTime); // Reload grid
                                loadBookings();
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(parentDialog, "Error updating seat: " + ex.getMessage());
                            }
                        }
                    } else if (choice == 1) { // Delete
                        int confirmDel = JOptionPane.showConfirmDialog(parentDialog,
                                "Are you sure you want to permanently delete Seat " + seatNum + "?",
                                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        if (confirmDel == JOptionPane.YES_OPTION) {
                            try {
                                String delQuery = "DELETE FROM seats WHERE seat_id = ?";
                                PreparedStatement psDel = con.prepareStatement(delQuery);
                                psDel.setInt(1, seatId);
                                psDel.executeUpdate();
                                JOptionPane.showMessageDialog(parentDialog, "Seat Deleted.");
                                loadSeatGrid(seatPanel, parentDialog, selectedDate, selectedTime); // Reload grid
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(parentDialog, "Error deleting seat.\n" + ex.getMessage());
                            }
                        }
                    }
                });
                seatPanel.add(seatBtn);
            }
            seatPanel.revalidate();
            seatPanel.repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parentDialog, "Error loading seats: " + ex.getMessage());
        }
    }

    private void viewEditSeats() {
        JDialog d = new JDialog(f, "View & Manage All Seats", true);
        d.setSize(950, 750);
        d.setLayout(new BorderLayout());
        d.setLocationRelativeTo(f);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        headerPanel.setBackground(UITheme.PRIMARY_COLOR);

        JLabel titleLabel = new JLabel("Library Seat Management | ");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(UITheme.SUBTITLE_FONT);
        headerPanel.add(titleLabel);

        // Date dropdown
        JLabel dateL = new JLabel("Date:");
        dateL.setForeground(Color.WHITE);
        headerPanel.add(dateL);

        JComboBox<String> dateDropdown = new JComboBox<>();
        UITheme.styleComboBox(dateDropdown);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 3; i++) {
            dateDropdown.addItem(sdf.format(cal.getTime()));
            cal.add(Calendar.DATE, 1);
        }
        headerPanel.add(dateDropdown);

        // Time dropdown
        JLabel timeL = new JLabel("Time:");
        timeL.setForeground(Color.WHITE);
        headerPanel.add(timeL);

        String[] times = {
                "09:00 AM - 10:00 AM", "10:00 AM - 11:00 AM", "11:00 AM - 12:00 PM",
                "12:00 PM - 01:00 PM", "01:00 PM - 02:00 PM", "02:00 PM - 03:00 PM",
                "03:00 PM - 04:00 PM", "04:00 PM - 05:00 PM", "05:00 PM - 06:00 PM"
        };
        JComboBox<String> timeDropdown = new JComboBox<>(times);
        UITheme.styleComboBox(timeDropdown);
        headerPanel.add(timeDropdown);

        d.add(headerPanel, BorderLayout.NORTH);

        JPanel seatPanel = new JPanel();
        seatPanel.setBackground(UITheme.BG_COLOR);
        seatPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        seatPanel.setLayout(new GridLayout(0, 5, 15, 15));

        JScrollPane scrollPane = new JScrollPane(seatPanel);
        scrollPane.setBorder(null);
        d.add(scrollPane, BorderLayout.CENTER);

        // Action listeners to refresh grid when date/time changes
        ActionListener refreshLog = e -> {
            String selectedDate = (String) dateDropdown.getSelectedItem();
            String selectedTime = (String) timeDropdown.getSelectedItem();
            loadSeatGrid(seatPanel, d, selectedDate, selectedTime);
        };

        dateDropdown.addActionListener(refreshLog);
        timeDropdown.addActionListener(refreshLog);

        // Pre-select current time slot if within hours
        String currentSlot = getCurrentTimeSlot();
        if (currentSlot != null) {
            timeDropdown.setSelectedItem(currentSlot);
        }

        // Initial Load
        loadSeatGrid(seatPanel, d, (String) dateDropdown.getSelectedItem(), (String) timeDropdown.getSelectedItem());

        d.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addSeatB) {
            addSeat();
        } else if (e.getSource() == refreshB) {
            loadBookings();
        } else if (e.getSource() == logoutB) {
            f.dispose();
            new Login();
        } else if (e.getSource() == addRemarkB) {
            addRemark();
        } else if (e.getSource() == randomBookB) {
            randomBook();
        } else if (e.getSource() == changeSeatB) {
            viewEditSeats();
        } else if (e.getSource() == historyB) {
            showHistory();
        }
    }
}
