package com.udemy.servlets;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import org.json.JSONObject;

import com.udemy.db.DBUtil;
import com.udemy.util.CommonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/forgot")
public class ForgotServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        try {
            JSONObject json = parseJson(req);
            String email = json.getString("email");
            int otp = CommonUtil.generateOtp();

            Connection con = DBUtil.getConnection();
            PreparedStatement ps = con.prepareStatement("UPDATE users SET otp=? WHERE email=?");
            ps.setInt(1, otp);
            ps.setString(2, email);

            int i = ps.executeUpdate();
            if (i > 0) {
                res.getWriter().write("{\"status\":\"success\",\"message\":\"OTP Sent\",\"otp\":\"" + otp + "\"}");
            } else {
                res.getWriter().write("{\"status\":\"error\",\"message\":\"Email not found\"}");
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
