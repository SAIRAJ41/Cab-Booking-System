import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class cab_page extends JFrame {

    JTextField cabNumberField, cabTypeField;
    JComboBox<String> driverComboBox, statusComboBox;
    JButton addButton, clearButton, refreshButton;
    JTable cabTable;
    DefaultTableModel tableModel;

    public cab_page() {

        setTitle("Cab Management");
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("Cab Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(290, 20, 250, 30);
        add(titleLabel);

        JLabel cabNumberLabel = new JLabel("Cab Number:");
        cabNumberLabel.setBounds(50, 80, 120, 25);
        add(cabNumberLabel);

        cabNumberField = new JTextField();
        cabNumberField.setBounds(170, 80, 200, 25);
        add(cabNumberField);

        JLabel cabTypeLabel = new JLabel("Cab Type:");
        cabTypeLabel.setBounds(50, 120, 120, 25);
        add(cabTypeLabel);

        cabTypeField = new JTextField();
        cabTypeField.setBounds(170, 120, 200, 25);
        add(cabTypeField);

        JLabel driverLabel = new JLabel("Driver:");
        driverLabel.setBounds(50, 160, 120, 25);
        add(driverLabel);

        driverComboBox = new JComboBox<>();
        driverComboBox.setBounds(170, 160, 200, 25);
        add(driverComboBox);

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(50, 200, 120, 25);
        add(statusLabel);

        statusComboBox = new JComboBox<>(new String[] { "Available", "Booked", "Under Maintenance" });
        statusComboBox.setBounds(170, 200, 200, 25);
        add(statusComboBox);

        addButton = new JButton("Add Cab");
        addButton.setBounds(50, 260, 100, 30);
        add(addButton);

        clearButton = new JButton("Clear");
        clearButton.setBounds(160, 260, 100, 30);
        add(clearButton);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(270, 260, 100, 30);
        add(refreshButton);

        tableModel = new DefaultTableModel();
        tableModel.setColumnIdentifiers(new String[] { "Cab ID", "Cab Number", "Type", "Driver", "Status" });

        cabTable = new JTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(cabTable);
        tableScroll.setBounds(400, 80, 350, 330);
        add(tableScroll);

        addButton.addActionListener(e -> addCab());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> {
            loadDrivers();
            loadCabs();
        });

        loadDrivers();
        loadCabs();

        setVisible(true);
    }

    public void loadDrivers() {

        driverComboBox.removeAllItems();

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                return;
            }

            String sql = "SELECT driver_id, name FROM drivers";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                driverComboBox.addItem(rs.getInt("driver_id") + " - " + rs.getString("name"));
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void addCab() {

        String cabNumber = cabNumberField.getText();
        String cabType = cabTypeField.getText();
        String status = statusComboBox.getSelectedItem().toString();

        if (driverComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please add driver first");
            return;
        }

        String selectedDriver = driverComboBox.getSelectedItem().toString();

        int driverId = Integer.parseInt(selectedDriver.split(" - ")[0]);

        if (cabNumber.isEmpty() || cabType.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }

            String sql = "INSERT INTO cabs(cab_number, cab_type, driver_id, status) VALUES (?, ?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, cabNumber);
            pst.setString(2, cabType);
            pst.setInt(3, driverId);
            pst.setString(4, status);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Cab added successfully");
                clearFields();
                loadCabs();
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void loadCabs() {

        tableModel.setRowCount(0);

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                return;
            }

            String sql = "SELECT c.cab_id, c.cab_number, c.cab_type, d.name, c.status " +
                    "FROM cabs c LEFT JOIN drivers d ON c.driver_id = d.driver_id";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("cab_id"),
                        rs.getString("cab_number"),
                        rs.getString("cab_type"),
                        rs.getString("name"),
                        rs.getString("status")
                });
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void clearFields() {
        cabNumberField.setText("");
        cabTypeField.setText("");
        statusComboBox.setSelectedIndex(0);
    }
}