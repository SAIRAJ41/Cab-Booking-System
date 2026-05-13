import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class customer_page extends JFrame {
    JTextField nameField, phoneField;
    JTextArea addressArea;
    JButton addButton, clearButton, refreshButton;
    JTable customerTable;
    DefaultTableModel tableModel;

    public customer_page() {
        setTitle("Customer Management");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("Customer Management : ");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(230, 20, 300, 30);
        add(titleLabel);

        JLabel nameLabel = new JLabel("Name :");
        nameLabel.setBounds(50, 80, 100, 25);
        add(nameLabel);
        nameField = new JTextField();
        nameField.setBounds(150, 80, 100, 25);
        add(nameField);

        JLabel phoneLabel = new JLabel("Phone : ");
        phoneLabel.setBounds(50, 120, 100, 25);
        add(phoneLabel);
        phoneField = new JTextField();
        phoneField.setBounds(150, 120, 200, 25);
        add(phoneField);

        JLabel addressLabel = new JLabel("Address : ");
        addressLabel.setBounds(50, 160, 100, 25);
        add(addressLabel);
        addressArea = new JTextArea();
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBounds(150, 160, 200, 70);
        add(addressScroll);

        addButton = new JButton("Add Customer");
        addButton.setBounds(50, 260, 140, 30);
        add(addButton);
        clearButton = new JButton("Clear");
        clearButton.setBounds(200, 260, 100, 30);
        add(clearButton);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(310, 260, 100, 30);
        add(refreshButton);

        tableModel = new DefaultTableModel();
        tableModel.setColumnIdentifiers(new String[] { "ID", "Name", "Phone", "Address" });

        customerTable = new JTable(tableModel);

        JScrollPane tableScroll = new JScrollPane(customerTable);
        tableScroll.setBounds(400, 80, 300, 300);
        add(tableScroll);

        addButton.addActionListener(e -> addCustomer());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadCustomers());
        loadCustomers();

        setVisible(true);
    }

    public void addCustomer() {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String address = addressArea.getText();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }
        try {
            Connection con = DBconnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }

            String sql = "INSERT INTO customer(name, phone, address) VALUES(?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, address);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Customer added successfully");
                clearFields();
                loadCustomers();
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        addressArea.setText("");
    }

    public void loadCustomers() {
        tableModel.setRowCount(0);
        try {
            Connection con = DBconnection.getConnection();
            if (con == null) {
                return;
            }
            String sql = "SELECT * FROM customers";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("address")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

}