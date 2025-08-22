CREATE DATABASE vehicle_service;
USE vehicle_service;

CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(50)
);

INSERT INTO admin (username, password) VALUES ('admin', 'admin123');

CREATE TABLE customer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    contact VARCHAR(15),
    address VARCHAR(255),
    email VARCHAR(100),
    username VARCHAR(50) UNIQUE,
    password VARCHAR(50)
);

CREATE TABLE mechanic (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    gender VARCHAR(10),
    mobile VARCHAR(15),
    email VARCHAR(100),
    address VARCHAR(255),
    password VARCHAR(50)
);

CREATE TABLE service_cost (
    id INT AUTO_INCREMENT PRIMARY KEY,
    service_type VARCHAR(100),
    cost DOUBLE
);

CREATE TABLE booking (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT,
    mechanic_id INT,
    service_type VARCHAR(100),
    vehicle_details VARCHAR(255),
    status VARCHAR(50),
    FOREIGN KEY (customer_id) REFERENCES customer(id),
    FOREIGN KEY (mechanic_id) REFERENCES mechanic(id)
);

CREATE TABLE feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT,
    feedback TEXT,
    FOREIGN KEY (booking_id) REFERENCES booking(id)
);

CREATE TABLE offer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(50), -- Special or Common
    description TEXT
);

CREATE TABLE payment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT,
    amount DOUBLE,
    status VARCHAR(50),
    FOREIGN KEY (booking_id) REFERENCES booking(id)
);

CREATE TABLE attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    mechanic_id INT,
    date DATE,
    status VARCHAR(50),
    FOREIGN KEY (mechanic_id) REFERENCES mechanic(id)
);

CREATE TABLE salary (
    id INT AUTO_INCREMENT PRIMARY KEY,
    mechanic_id INT,
    month VARCHAR(20),
    amount DOUBLE,
    FOREIGN KEY (mechanic_id) REFERENCES mechanic(id)
);
package com.vsmc.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/vehicle_service";
    private static final String USER = "root"; // Change to your MySQL user
    private static final String PASS = "root"; // Change to your MySQL password

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
package com.vsmc.model;

public class Booking {
    private int id;
    private int customerId;
    private int mechanicId;
    private String serviceType;
    private String vehicleDetails;
    private String status;

    // Constructors, Getters, Setters
    public Booking() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getMechanicId() {
        return mechanicId;
    }

    public void setMechanicId(int mechanicId) {
        this.mechanicId = mechanicId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getVehicleDetails() {
        return vehicleDetails;
    }

    public void setVehicleDetails(String vehicleDetails) {
        this.vehicleDetails = vehicleDetails;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
package com.vsmc.dao;

import com.vsmc.model.Booking;
import com.vsmc.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    public void addBooking(Booking booking) {
        String sql = "INSERT INTO booking (customer_id, service_type, vehicle_details, status) VALUES (?, ?, ?, 'Pending')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, booking.getCustomerId());
            ps.setString(2, booking.getServiceType());
            ps.setString(3, booking.getVehicleDetails());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Booking> getBookingsByCustomer(int customerId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM booking WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Booking booking = new Booking();
                booking.setId(rs.getInt("id"));
                booking.setCustomerId(rs.getInt("customer_id"));
                booking.setMechanicId(rs.getInt("mechanic_id"));
                booking.setServiceType(rs.getString("service_type"));
                booking.setVehicleDetails(rs.getString("vehicle_details"));
                booking.setStatus(rs.getString("status"));
                bookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // Add methods for update status, assign mechanic, etc.
}
package com.vsmc.servlet;

import com.vsmc.dao.CustomerDAO;
import com.vsmc.model.Customer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/customerLogin")
public class CustomerLoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        CustomerDAO dao = new CustomerDAO();
        Customer customer = dao.login(username, password);

        if (customer != null) {
            HttpSession session = request.getSession();
            session.setAttribute("customer", customer);
            response.sendRedirect("customerDashboard.jsp");
        } else {
            request.setAttribute("error", "Invalid credentials");
            request.getRequestDispatcher("customerLogin.jsp").forward(request, response);
        }
    }
}
package com.vsmc.servlet;

import com.vsmc.dao.BookingDAO;
import com.vsmc.model.Booking;
import com.vsmc.model.Customer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/makeRequest")
public class MakeRequestServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Customer customer = (Customer) session.getAttribute("customer");
        if (customer == null) {
            response.sendRedirect("customerLogin.jsp");
            return;
        }

        String serviceType = request.getParameter("serviceType");
        String vehicleDetails = request.getParameter("vehicleDetails");

        Booking booking = new Booking();
        booking.setCustomerId(customer.getId());
        booking.setServiceType(serviceType);
        booking.setVehicleDetails(vehicleDetails);

        BookingDAO dao = new BookingDAO();
        dao.addBooking(booking);

        response.sendRedirect("customerDashboard.jsp");
    }
}
