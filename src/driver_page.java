import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class driver_page extends JFrame {

    JTextField nameField, phoneField, licenseField;

    JButton addButton, clearButton, refreshButton;

    JTable driverTable;
    DefaultTableModel tableModel;

    public driver_page() {
        setTitle("Driver Management");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("Driver Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(250, 20, 300, 30);
        add(titleLabel);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 80, 100, 25);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(160, 80, 200, 25);
        add(nameField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(50, 120, 100, 25);
        add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setBounds(160, 120, 200, 25);
        add(phoneField);

        JLabel licenseLabel = new JLabel("License No:");
        licenseLabel.setBounds(50, 160, 100, 25);
        add(licenseLabel);

        licenseField = new JTextField();
        licenseField.setBounds(160, 160, 200, 25);
        add(licenseField);

        addButton = new JButton("Add Driver");
        addButton.setBounds(50, 220, 130, 30);
        add(addButton);

        clearButton = new JButton("Clear");
        clearButton.setBounds(190, 220, 100, 30);
        add(clearButton);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(300, 220, 100, 30);
        add(refreshButton);

        tableModel = new DefaultTableModel();
        tableModel.setColumnIdentifiers(new String[] { "ID", "Name", "Phone", "License No" });
        driverTable = new JTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(driverTable);
        tableScroll.setBounds(400, 80, 300, 300);
        add(tableScroll);

        addButton.addActionListener(e -> addDriver());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadDrivers());

        loadDrivers();

        setVisible(true);
    }

    public void addDriver() {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String licenseNo = licenseField.getText();

        if (name.isEmpty() || phone.isEmpty() || licenseNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }
            String sql = "INSERT INTO drivers(name, phone, license_no) VALUES (?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, licenseNo);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Driver added successfully");
                clearFields();
                loadDrivers();
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void loadDrivers() {
        tableModel.setRowCount(0);

        try {
            Connection con = DBconnection.getConnection();

            if (con == null) {
                return;
            }
            String sql = "SELECT * FROM drivers";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("driver_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("license_no")
                });
            }

            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        licenseField.setText("");
    }
}