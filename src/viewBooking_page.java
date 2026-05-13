import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class viewBooking_page extends JFrame {

    JTable bookingTable;
    DefaultTableModel tableModel;
    JButton refreshButton, cancelButton;

    public viewBooking_page() {

        setTitle("View Bookings");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("All Cab Bookings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(340, 20, 250, 30);
        add(titleLabel);

        tableModel = new DefaultTableModel();

        tableModel.setColumnIdentifiers(new String[]{
                "Booking ID",
                "Customer",
                "Cab Number",
                "Pickup",
                "Drop",
                "Date",
                "Fare",
                "Status"
        });

        bookingTable = new JTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(bookingTable);
        tableScroll.setBounds(30, 80, 830, 300);
        add(tableScroll);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(300, 400, 120, 30);
        add(refreshButton);

        cancelButton = new JButton("Cancel Selected Booking");
        cancelButton.setBounds(440, 400, 200, 30);
        add(cancelButton);

        refreshButton.addActionListener(e -> loadBookings());
        cancelButton.addActionListener(e -> cancelBooking());

        loadBookings();

        setVisible(true);
    }

    public void loadBookings() {

        tableModel.setRowCount(0);

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }

            String sql = "SELECT b.booking_id, cu.name, c.cab_number, " +
                    "b.pickup_location, b.drop_location, b.booking_date, b.fare, b.status " +
                    "FROM bookings b " +
                    "JOIN customers cu ON b.customer_id = cu.customer_id " +
                    "JOIN cabs c ON b.cab_id = c.cab_id";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getString("name"),
                        rs.getString("cab_number"),
                        rs.getString("pickup_location"),
                        rs.getString("drop_location"),
                        rs.getDate("booking_date"),
                        rs.getDouble("fare"),
                        rs.getString("status")
                });
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void cancelBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel");
            return;
        }

        int bookingId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this booking?",
                "Confirm Cancel",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }

            String getCabSql = "SELECT cab_id FROM bookings WHERE booking_id = ?";

            PreparedStatement getCabPst = con.prepareStatement(getCabSql);
            getCabPst.setInt(1, bookingId);

            ResultSet rs = getCabPst.executeQuery();

            int cabId = 0;

            if (rs.next()) {
                cabId = rs.getInt("cab_id");
            }

            String cancelSql = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ?";

            PreparedStatement cancelPst = con.prepareStatement(cancelSql);
            cancelPst.setInt(1, bookingId);
            cancelPst.executeUpdate();

            String updateCabSql = "UPDATE cabs SET status = 'Available' WHERE cab_id = ?";

            PreparedStatement updateCabPst = con.prepareStatement(updateCabSql);
            updateCabPst.setInt(1, cabId);
            updateCabPst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Booking cancelled successfully");

            loadBookings();

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}