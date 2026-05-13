import javax.swing.*;
import java.awt.*;

public class dashboard_page extends JFrame {
    JButton customerButton;
    JButton driverButton;
    JButton cabButton;
    JButton bookingButton;
    JButton viewBookingsButton;
    JButton logoutButton;

    public dashboard_page() {
        setTitle("Cab Booking Hub - Dashboard");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);
        setLayout(null);
        JLabel titleLabel = new JLabel("Cab Booking Hub");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBounds(150, 30, 350, 40);
        add(titleLabel);

        JLabel subTitleLabel = new JLabel("Admin Dashboard");
        subTitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subTitleLabel.setBounds(225, 75, 200, 30);
        add(subTitleLabel);

        customerButton = new JButton("Customer Management");
        customerButton.setBounds(180, 130, 220, 35);
        add(customerButton);
        driverButton = new JButton("Driver Management");
        driverButton.setBounds(180, 175, 220, 35);
        add(driverButton);

        cabButton = new JButton("Cab Management");
        cabButton.setBounds(180, 220, 220, 35);
        add(cabButton);

        bookingButton = new JButton("Book Cab");
        bookingButton.setBounds(180, 265, 220, 35);
        add(bookingButton);

        viewBookingsButton = new JButton("View Button");
        viewBookingsButton.setBounds(180, 310, 220, 35);
        add(viewBookingsButton);

        logoutButton = new JButton("Logout");
        logoutButton.setBounds(180, 355, 220, 35);
        add(logoutButton);

        customerButton.addActionListener(e -> {
            new customer_page();
        });

        driverButton.addActionListener(e -> {
            new driver_page();
        });

        cabButton.addActionListener(e -> {
            new cab_page();
        });

        bookingButton.addActionListener(e -> {
            new booking_page();
        });

        viewBookingsButton.addActionListener(e -> {
            new viewBooking_page();
        });

        logoutButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Logged Out Successfully!!");
            new login_page();
            dispose();
        });
        setVisible(true);
    }
}
