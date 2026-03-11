import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;

public class StudentDashboard extends JFrame implements ActionListener {
    JFrame f = new JFrame("Student Dashboard");
    String rollNo;
    JPanel seatPanel;
    JButton logoutB, myBookingsB;
    JComboBox<String> dateCB, timeCB;

    public StudentDashboard(String rollNo) {
        this.rollNo = rollNo;
        f.setSize(950, 750);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setLayout(new BorderLayout());
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        topPanel.setBackground(UITheme.PRIMARY_COLOR);

        JLabel welcomeL = new JLabel("Welcome, " + rollNo + " | ");
        welcomeL.setFont(UITheme.SUBTITLE_FONT);
        welcomeL.setForeground(Color.WHITE);
        topPanel.add(welcomeL);

        // Date Selection (Next 3 Days)
        String[] dates = getNext3Days();
        dateCB = new JComboBox<>(dates);
        dateCB.addActionListener(e -> loadSeats());
        dateCB.setFont(UITheme.NORMAL_FONT);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setFont(UITheme.NORMAL_FONT);
        topPanel.add(dateLabel);
        topPanel.add(dateCB);

        // Time Slot Selection (12-hour format)
        String[] timeSlots = {
                "09:00 AM - 10:00 AM", "10:00 AM - 11:00 AM", "11:00 AM - 12:00 PM",
                "12:00 PM - 01:00 PM", "01:00 PM - 02:00 PM", "02:00 PM - 03:00 PM",
                "03:00 PM - 04:00 PM", "04:00 PM - 05:00 PM", "05:00 PM - 06:00 PM"
        };
        timeCB = new JComboBox<>(timeSlots);
        timeCB.addActionListener(e -> loadSeats());
        timeCB.setFont(UITheme.NORMAL_FONT);

        JLabel timeLabel = new JLabel("Time:");
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setFont(UITheme.NORMAL_FONT);
        topPanel.add(timeLabel);
        topPanel.add(timeCB);

        myBookingsB = new JButton("My Bookings");
        UITheme.styleSecondaryButton(myBookingsB);
        myBookingsB.addActionListener(this);
        topPanel.add(myBookingsB);

        logoutB = new JButton("Logout");
        UITheme.styleSecondaryButton(logoutB);
        logoutB.addActionListener(this);
        topPanel.add(logoutB);

        f.add(topPanel, BorderLayout.NORTH);

        // Center Panel (Seats)
        seatPanel = new JPanel();
        seatPanel.setBackground(UITheme.BG_COLOR);
        seatPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        seatPanel.setLayout(new GridLayout(0, 5, 15, 15));

        JScrollPane scrollPane = new JScrollPane(seatPanel);
        scrollPane.setBorder(null);
        f.add(scrollPane, BorderLayout.CENTER);

        String currentSlot = getCurrentTimeSlot();
        if (currentSlot != null) {
            timeCB.setSelectedItem(currentSlot);
        }

        loadSeats();

        f.setVisible(true);
    }

    private String[] getNext3Days() {
        String[] dates = new String[3];
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 3; i++) {
            dates[i] = sdf.format(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }

    private boolean isTimeSlotPassed(String date, String timeSlot) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String today = sdf.format(new Date());

            // If selected date is in the future, slot hasn't passed
            if (date.compareTo(today) > 0)
                return false;
            // If selected date is in the past, slot has passed
            if (date.compareTo(today) < 0)
                return true;

            // Date is today, check time
            // Extract end time from slot ("... - 10:00 AM")
            String endTimeStr = timeSlot.split(" - ")[1];
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:00 aa");
            Date endTime = timeFormat.parse(endTimeStr);

            // Current Time (rounded to hour for easier comparison or just strict
            // comparison)
            Calendar now = Calendar.getInstance();
            Calendar slotTime = Calendar.getInstance();
            slotTime.setTime(endTime);

            // Set slot calendar to today's date + slot time
            slotTime.set(Calendar.YEAR, now.get(Calendar.YEAR));
            slotTime.set(Calendar.MONTH, now.get(Calendar.MONTH));
            slotTime.set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH));

            return now.after(slotTime);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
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

    private void loadSeats() {
        seatPanel.removeAll();
        String selectedDate = (String) dateCB.getSelectedItem();
        String selectedTime = (String) timeCB.getSelectedItem();

        boolean slotPassed = isTimeSlotPassed(selectedDate, selectedTime);

        if (slotPassed) {
            JLabel msg = new JLabel("Time slot has passed.", SwingConstants.CENTER);
            msg.setFont(new Font("Arial", Font.BOLD, 20));
            seatPanel.add(msg);
            seatPanel.revalidate();
            seatPanel.repaint();
            return;
        }

        try {
            Connection con = sql_connection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(f, "Database connection failed.");
                return;
            }

            // Get all seats
            String querySeats = "SELECT seat_id, seat_number FROM seats";
            PreparedStatement psSeats = con.prepareStatement(querySeats);
            ResultSet rsSeats = psSeats.executeQuery();

            while (rsSeats.next()) {
                int seatId = rsSeats.getInt("seat_id");
                String seatNum = rsSeats.getString("seat_number");
                boolean isBooked = checkAvailability(con, seatId, selectedDate, selectedTime);

                JButton seatBtn = new JButton("Seat " + seatNum);
                seatBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                seatBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                if (isBooked) {
                    seatBtn.setBackground(Color.RED);
                    seatBtn.setForeground(Color.WHITE);
                    seatBtn.setEnabled(false);
                } else {
                    seatBtn.setBackground(new Color(46, 204, 113)); // A better original-like green
                    seatBtn.setForeground(Color.WHITE);
                    seatBtn.addActionListener(e -> bookSeat(seatId, seatNum, selectedDate, selectedTime));
                }
                seatPanel.add(seatBtn);
            }

            seatPanel.revalidate();
            seatPanel.repaint();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(f, "Error loading seats: " + e.getMessage());
        }
    }

    private boolean checkAvailability(Connection con, int seatId, String date, String time) {
        try {
            String query = "SELECT booking_id FROM bookings WHERE seat_id = ? AND booking_date = ? AND time_slot = ? AND status = 'ACTIVE'";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, seatId);
            ps.setString(2, date);
            ps.setString(3, time);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    private void bookSeat(int seatId, String seatNum, String date, String time) {
        if (isTimeSlotPassed(date, time)) {
            JOptionPane.showMessageDialog(f, "Cannot book past time slots.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(f, "Book seat " + seatNum + " for " + date + " (" + time + ")?",
                "Confirm Booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            Connection con = sql_connection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(f, "Database Connection Failed");
                return;
            }

            // Check if student already has a booking for this slot
            String checkQuery = "SELECT booking_id FROM bookings WHERE roll_no = ? AND booking_date = ? AND time_slot = ? AND status = 'ACTIVE'";
            PreparedStatement psCheck = con.prepareStatement(checkQuery);
            psCheck.setString(1, rollNo);
            psCheck.setString(2, date);
            psCheck.setString(3, time);
            ResultSet rsCheck = psCheck.executeQuery();
            if (rsCheck.next()) {
                JOptionPane.showMessageDialog(f, "You already have a booking for this time slot.");
                return;
            }

            // Check availability again
            if (checkAvailability(con, seatId, date, time)) {
                JOptionPane.showMessageDialog(f, "Seat was just booked by someone else.");
                loadSeats();
                return;
            }

            String insertQuery = "INSERT INTO bookings (roll_no, seat_id, booking_date, time_slot, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
            PreparedStatement psInsert = con.prepareStatement(insertQuery);
            psInsert.setString(1, rollNo);
            psInsert.setInt(2, seatId);
            psInsert.setString(3, date);
            psInsert.setString(4, time);
            psInsert.executeUpdate();

            JOptionPane.showMessageDialog(f, "Seat booked successfully!");
            loadSeats();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(f, "Booking failed: " + e.getMessage());
        }
    }

    private void showMyBookings() {
        JDialog d = new JDialog(f, "My Bookings", true);
        d.setSize(750, 550);
        d.setLayout(new BorderLayout());
        d.getContentPane().setBackground(UITheme.BG_COLOR);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UITheme.BG_COLOR);
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        d.add(scroll, BorderLayout.CENTER);

        try {
            Connection con = sql_connection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(f, "Database Connection Failed");
                return;
            }
            String query = "SELECT b.booking_id, s.seat_number, b.booking_date, b.time_slot, b.status, b.remarks FROM bookings b JOIN seats s ON b.seat_id = s.seat_id WHERE b.roll_no = ? ORDER BY b.booking_date DESC, b.time_slot DESC, b.booking_id DESC";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int bookingId = rs.getInt("booking_id");
                String seat = rs.getString("seat_number");
                String date = rs.getString("booking_date");
                String time = rs.getString("time_slot");
                String status = rs.getString("status");
                String remarks = rs.getString("remarks");
                if (remarks == null)
                    remarks = "-";

                // Check if completed
                if ("ACTIVE".equals(status) && isTimeSlotPassed(date, time)) {
                    status = "COMPLETED";
                }

                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
                row.setBackground(UITheme.PANEL_BG_COLOR);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(80, 80, 80), 1),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

                String labelText = String.format(
                        "<html><div style='font-family:Segoe UI; font-size:14px; color:#dcdcdc'>" +
                                "<b>Seat:</b> %s &nbsp;&nbsp;|&nbsp;&nbsp; <b>Date:</b> %s &nbsp;&nbsp;|&nbsp;&nbsp; <b>Time:</b> %s<br>"
                                +
                                "<b>Status:</b> <span style='color:%s'>%s</span> &nbsp;&nbsp;|&nbsp;&nbsp; <b>Remarks:</b> %s"
                                +
                                "</div></html>",
                        seat, date, time,
                        ("COMPLETED".equals(status) ? "#27ae60" : ("CANCELLED".equals(status) ? "#e74c3c" : "#2980b9")),
                        status, remarks);

                JLabel infoLabel = new JLabel(labelText);
                row.add(infoLabel);

                boolean isAttended = "Attended".equalsIgnoreCase(remarks);

                if ("ACTIVE".equals(status) && !isAttended) {
                    JButton cancelB = new JButton("Cancel");
                    UITheme.styleSecondaryButton(cancelB);
                    cancelB.setForeground(UITheme.DANGER_COLOR);
                    cancelB.addActionListener(e -> {
                        cancelBooking(bookingId);
                        d.dispose();
                        showMyBookings();
                        loadSeats();
                    });
                    row.add(cancelB);
                }
                listPanel.add(row);
                listPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacing between rows
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        d.setVisible(true);
    }

    private void cancelBooking(int bookingId) {
        int confirm = JOptionPane.showConfirmDialog(f, "Cancel this booking?", "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            Connection con = sql_connection.getConnection();
            if (con == null)
                return;
            String query = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, bookingId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(f, "Booking Cancelled");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(f, "Error: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutB) {
            f.dispose();
            new Login();
        } else if (e.getSource() == myBookingsB) {
            showMyBookings();
        }
    }
}
