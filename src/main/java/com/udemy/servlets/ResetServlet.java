package com.udemy.servlets;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import org.json.JSONObject;

import com.udemy.db.DBUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/reset")
public class ResetServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        try {
            JSONObject json = parseJson(req);
            String email = json.getString("email");
            String password = json.getString("password");
            int otp = json.getInt("otp");

            Connection con = DBUtil.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE users SET password=?, otp=NULL WHERE email=? AND otp=?"
            );
            ps.setString(1, password);
            ps.setString(2, email);
            ps.setInt(3, otp);

            int i = ps.executeUpdate();
            if (i > 0) {
                res.getWriter().write("{\"status\":\"success\",\"message\":\"Password Updated\"}");
            } else {
                res.getWriter().write("{\"status\":\"error\",\"message\":\"Invalid OTP or Email\"}");
            }
            con.close();
        } catch (Exception e) {
            res.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    private JSONObject parseJson(HttpServletRequest req) throws IOException {
        BufferedReader reader = req.getReader();
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return new JSONObject(sb.toString());
    }
}
