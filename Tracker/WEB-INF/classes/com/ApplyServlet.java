package com.tracker;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ApplyServlet")
public class ApplyServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String studentName = request.getParameter("studentName");
        String gender = request.getParameter("gender");
        String driveType = request.getParameter("driveType");
        String company = request.getParameter("company");
        String roleTitle = request.getParameter("roleTitle");
        String deadlineStr = request.getParameter("deadlineDate");
        String status = request.getParameter("status");

        try {
            // OOP Instantiation using polymorphism mapping
            Drive dynamicDrive;
            if ("Internship".equalsIgnoreCase(driveType)) {
                dynamicDrive = new InternshipDrive(studentName, company, roleTitle, deadlineStr);
            } else {
                dynamicDrive = new PlacementDrive(studentName, company, roleTitle, deadlineStr);
            }

            // Write into MySQL Database
            Connection con = ConnectionProvider.getConnection();
            String query = "INSERT INTO applications (student_name, gender, drive_type, company_name, job_role, deadline_date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, studentName);
            ps.setString(2, gender);
            ps.setString(3, dynamicDrive.getDriveCategory());
            ps.setString(4, company);
            ps.setString(5, roleTitle);
            ps.setString(6, deadlineStr);
            ps.setString(7, status);
            ps.executeUpdate();
            ps.close();
            con.close();

            // Synopsis Feature: Local File System backup storage routine
            FileWriter fw = new FileWriter("C:\\apache-tomcat-10.1.63\\webapps\\Tracker\\backup_log.txt", true);
            PrintWriter pw = new PrintWriter(fw);
            pw.println("Backup Entry: Logged student " + studentName + " (" + gender + ") for company " + company);
            pw.close();

            response.sendRedirect("status.jsp");

        } catch (InvalidDriveException e) {
            response.getWriter().println("OOP Validation Exception Blocked Flow: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("System Runtime Error: " + e.getMessage());
        }
    }
}
