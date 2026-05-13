import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class booking_page extends JFrame {

    JComboBox<String> customerComboBox, cabComboBox;
    JTextField pickupField, dropField, dateField, fareField;
    JComboBox<String> statusComboBox;
    JButton bookButton, clearButton, refreshButton;

    public booking_page() {

        setTitle("Book Cab");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("Book Cab");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(210, 20, 200, 30);
        add(titleLabel);

        JLabel customerLabel = new JLabel("Customer:");
        customerLabel.setBounds(70, 80, 120, 25);
        add(customerLabel);

        customerComboBox = new JComboBox<>();
        customerComboBox.setBounds(220, 80, 220, 25);
        add(customerComboBox);

        JLabel cabLabel = new JLabel("Available Cab:");
        cabLabel.setBounds(70, 120, 120, 25);
        add(cabLabel);

        cabComboBox = new JComboBox<>();
        cabComboBox.setBounds(220, 120, 220, 25);
        add(cabComboBox);

        JLabel pickupLabel = new JLabel("Pickup Location:");
        pickupLabel.setBounds(70, 160, 120, 25);
        add(pickupLabel);

        pickupField = new JTextField();
        pickupField.setBounds(220, 160, 220, 25);
        add(pickupField);

        JLabel dropLabel = new JLabel("Drop Location:");
        dropLabel.setBounds(70, 200, 120, 25);
        add(dropLabel);

        dropField = new JTextField();
        dropField.setBounds(220, 200, 220, 25);
        add(dropField);

        JLabel dateLabel = new JLabel("Booking Date:");
        dateLabel.setBounds(70, 240, 120, 25);
        add(dateLabel);

        dateField = new JTextField();
        dateField.setBounds(220, 240, 220, 25);
        add(dateField);

        JLabel dateHint = new JLabel("Format: YYYY-MM-DD");
        dateHint.setBounds(220, 265, 220, 20);
        add(dateHint);

        JLabel fareLabel = new JLabel("Fare:");
        fareLabel.setBounds(70, 300, 120, 25);
        add(fareLabel);

        fareField = new JTextField();
        fareField.setBounds(220, 300, 220, 25);
        add(fareField);

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(70, 340, 120, 25);
        add(statusLabel);

        statusComboBox = new JComboBox<>(new String[] { "Confirmed", "Pending" });
        statusComboBox.setBounds(220, 340, 220, 25);
        add(statusComboBox);

        bookButton = new JButton("Book Cab");
        bookButton.setBounds(90, 400, 120, 30);
        add(bookButton);

        clearButton = new JButton("Clear");
        clearButton.setBounds(220, 400, 100, 30);
        add(clearButton);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(330, 400, 110, 30);
        add(refreshButton);

        bookButton.addActionListener(e -> bookCab());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> {
            loadCustomers();
            loadAvailableCabs();
        });

        loadCustomers();
        loadAvailableCabs();

        setVisible(true);
    }

    public void loadCustomers() {

        customerComboBox.removeAllItems();

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                return;
            }

            String sql = "SELECT customer_id, name FROM customers";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                customerComboBox.addItem(rs.getInt("customer_id") + " - " + rs.getString("name"));
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void loadAvailableCabs() {

        cabComboBox.removeAllItems();

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                return;
            }

            String sql = "SELECT cab_id, cab_number, cab_type FROM cabs WHERE status = 'Available'";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                cabComboBox.addItem(
                        rs.getInt("cab_id") + " - " +
                                rs.getString("cab_number") + " - " +
                                rs.getString("cab_type"));
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void bookCab() {

        if (customerComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please add customer first");
            return;
        }

        if (cabComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No available cab found");
            return;
        }

        String selectedCustomer = customerComboBox.getSelectedItem().toString();
        int customerId = Integer.parseInt(selectedCustomer.split(" - ")[0]);

        String selectedCab = cabComboBox.getSelectedItem().toString();
        int cabId = Integer.parseInt(selectedCab.split(" - ")[0]);

        String pickup = pickupField.getText();
        String drop = dropField.getText();
        String bookingDate = dateField.getText();
        String fareText = fareField.getText();
        String status = statusComboBox.getSelectedItem().toString();

        if (pickup.isEmpty() || drop.isEmpty() || bookingDate.isEmpty() || fareText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try {
            double fare = Double.parseDouble(fareText);

            Date sqlDate = Date.valueOf(bookingDate);

            Connection con = DBconnection.getConnection();

            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }

            String bookingSql = "INSERT INTO bookings(customer_id, cab_id, pickup_location, drop_location, booking_date, fare, status) "
                    +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(bookingSql);

            pst.setInt(1, customerId);
            pst.setInt(2, cabId);
            pst.setString(3, pickup);
            pst.setString(4, drop);
            pst.setDate(5, sqlDate);
            pst.setDouble(6, fare);
            pst.setString(7, status);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                String updateCabSql = "UPDATE cabs SET status = 'Booked' WHERE cab_id = ?";

                PreparedStatement updatePst = con.prepareStatement(updateCabSql);
                updatePst.setInt(1, cabId);
                updatePst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Cab booked successfully");

                clearFields();
                loadAvailableCabs();
            }

            con.close();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date or fare format");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void clearFields() {
        pickupField.setText("");
        dropField.setText("");
        dateField.setText("");
        fareField.setText("");
        statusComboBox.setSelectedIndex(0);
    }
}