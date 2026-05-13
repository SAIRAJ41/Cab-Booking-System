import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class login_page extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginButton;

    public login_page() {
        setTitle("Cab Booking Hub - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        JLabel titleLabel = new JLabel("Admin Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(125, 30, 200, 30);
        add(titleLabel);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(70, 90, 100, 25);
        add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(160, 90, 150, 25);
        add(usernameField);

        JLabel passwordLabel = new JLabel("Password : ");
        passwordLabel.setBounds(70, 130, 100, 25);
        add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(160, 130, 150, 25);
        add(passwordField);

        loginButton = new JButton("Login");
        loginButton.setBounds(145, 180, 100, 30);
        add(loginButton);

        loginButton.addActionListener(e->loginAdmin());
        setVisible(true);
    }

    public void loginAdmin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            Connection con = DBconnection.getConnection();
            String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful!!");
                new dashboard_page();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password");
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error : " + ex.getMessage());
        }
    }
}
