/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studentmanagementsystem4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.sql.*;

public class StudentManagementSystem4 extends JFrame implements ActionListener {

    // Database credentials
    static final String URL = "jdbc:mysql://localhost:3306/student_db";
    static final String USER = "root"; // your MySQL username
    static final String PASSWORD = "root"; // your MySQL password

    Connection conn;
    PreparedStatement pst;
    ResultSet rs;

    // UI components
    JLabel lblId, lblName, lblAge, lblEmail, lblCourse;
    JTextField txtId, txtName, txtAge, txtEmail, txtCourse;
    JButton btnAdd, btnView, btnUpdate, btnDelete, btnClear;
    JTable table;
    DefaultTableModel model;

    public StudentManagementSystem4() {
        setTitle("Student Management System");
        setSize(800, 500);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lblId = new JLabel("ID:");
        lblName = new JLabel("Name:");
        lblAge = new JLabel("Age:");
        lblEmail = new JLabel("Email:");
        lblCourse = new JLabel("Course:");

        lblId.setBounds(30, 30, 80, 25);
        lblName.setBounds(30, 70, 80, 25);
        lblAge.setBounds(30, 110, 80, 25);
        lblEmail.setBounds(30, 150, 80, 25);
        lblCourse.setBounds(30, 190, 80, 25);

        add(lblId); add(lblName); add(lblAge); add(lblEmail); add(lblCourse);

        txtId = new JTextField();
        txtName = new JTextField();
        txtAge = new JTextField();
        txtEmail = new JTextField();
        txtCourse = new JTextField();

        txtId.setBounds(120, 30, 150, 25);
        txtName.setBounds(120, 70, 150, 25);
        txtAge.setBounds(120, 110, 150, 25);
        txtEmail.setBounds(120, 150, 150, 25);
        txtCourse.setBounds(120, 190, 150, 25);

        add(txtId); add(txtName); add(txtAge); add(txtEmail); add(txtCourse);

        btnAdd = new JButton("Add");
        btnView = new JButton("View");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");

        btnAdd.setBounds(30, 240, 100, 30);
        btnView.setBounds(140, 240, 100, 30);
        btnUpdate.setBounds(250, 240, 100, 30);
        btnDelete.setBounds(360, 240, 100, 30);
        btnClear.setBounds(470, 240, 100, 30);

        add(btnAdd); add(btnView); add(btnUpdate); add(btnDelete); add(btnClear);

        table = new JTable();
        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID", "Name", "Age", "Email", "Course"});
        table.setModel(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 290, 720, 150);
        add(scrollPane);

        btnAdd.addActionListener(this);
        btnView.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        connect();
    }

    public void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to MySQL");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) addStudent();
        else if (e.getSource() == btnView) viewStudents();
        else if (e.getSource() == btnUpdate) updateStudent();
        else if (e.getSource() == btnDelete) deleteStudent();
        else if (e.getSource() == btnClear) clearFields();
    }

    public void addStudent() {
        String name = txtName.getText();
        String age = txtAge.getText();
        String email = txtEmail.getText();
        String course = txtCourse.getText();

        if (name.isEmpty() || age.isEmpty() || email.isEmpty() || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        try {
            pst = conn.prepareStatement("INSERT INTO students(name, age, email, course) VALUES(?,?,?,?)");
            pst.setString(1, name);
            pst.setInt(2, Integer.parseInt(age));
            pst.setString(3, email);
            pst.setString(4, course);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Added Successfully");
            clearFields();
            viewStudents();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void viewStudents() {
        try {
            model.setRowCount(0);
            pst = conn.prepareStatement("SELECT * FROM students");
            rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("email"),
                    rs.getString("course")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void updateStudent() {
        String id = txtId.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Student ID to update");
            return;
        }
        try {
            pst = conn.prepareStatement("UPDATE students SET name=?, age=?, email=?, course=? WHERE id=?");
            pst.setString(1, txtName.getText());
            pst.setInt(2, Integer.parseInt(txtAge.getText()));
            pst.setString(3, txtEmail.getText());
            pst.setString(4, txtCourse.getText());
            pst.setInt(5, Integer.parseInt(id));
            int updated = pst.executeUpdate();

            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Student Updated Successfully");
                viewStudents();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void deleteStudent() {
        String id = txtId.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Student ID to delete");
            return;
        }
        try {
            pst = conn.prepareStatement("DELETE FROM students WHERE id=?");
            pst.setInt(1, Integer.parseInt(id));
            int deleted = pst.executeUpdate();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, "Student Deleted Successfully");
                viewStudents();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtEmail.setText("");
        txtCourse.setText("");
    }

    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new StudentManagementSystem4().setVisible(true));
}
}