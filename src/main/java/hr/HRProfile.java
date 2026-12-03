
package hr;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class HRProfile extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
    ResultSet res = null;
    PrintWriter writer = null;

    @Override
    public void init() throws ServletException {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ai_recruitment",
                "root",
                "Adhil@04102005"
            );

            System.out.println("Database Connected Successfully!");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        try {

            // CHECK DATABASE CONNECTION

            if (con == null || con.isClosed()) {

                resp.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database connection failed!"
                );

                return;
            }

            // CHECK HR LOGIN SESSION

            HttpSession session = req.getSession(false);

            if (session == null ||
                session.getAttribute("user_id") == null ||
                !"HR".equals(session.getAttribute("role"))) {

                resp.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Please login as HR!"
                );

                return;
            }

            int userId = (Integer) session.getAttribute("user_id");

            // RETRIEVE HR PROFILE DETAILS

            String query =
                "SELECT u.full_name, u.email, u.phone, " +
                "hp.company_name, hp.designation, hp.department " +
                "FROM users u " +
                "JOIN hr_profiles hp ON u.user_id = hp.user_id " +
                "WHERE u.user_id = ? AND u.role = ?";

            statement = con.prepareStatement(query);

            statement.setInt(1, userId);
            statement.setString(2, "HR");

            res = statement.executeQuery();

            writer = resp.getWriter();

            if (res.next()) {

                String name = escapeHtml(res.getString("full_name"));
                String email = escapeHtml(res.getString("email"));
                String phone = escapeHtml(res.getString("phone"));
                String company = escapeHtml(res.getString("company_name"));
                String designation = escapeHtml(res.getString("designation"));
                String department = escapeHtml(res.getString("department"));

                // DARK GREEN AND LIME PROFILE DESIGN

                writer.println("<style>");

                writer.println(".hr-profile{font-family:Arial,sans-serif;color:#F4F4ED;width:100%;}");

                // Profile Banner

                writer.println(".profile-banner{background:linear-gradient(125deg,#171f18,#202d20);border:1px solid rgba(157,247,0,.24);border-radius:18px;padding:28px;display:flex;align-items:center;gap:20px;margin-bottom:25px;position:relative;overflow:hidden;box-shadow:0 10px 28px rgba(0,0,0,.18);}");

                writer.println(".profile-banner:after{content:'';position:absolute;width:180px;height:180px;right:-55px;top:-90px;border-radius:50%;background:rgba(157,247,0,.07);}");

                writer.println(".profile-avatar{width:72px;height:72px;border-radius:19px;background:rgba(157,247,0,.12);border:1px solid rgba(157,247,0,.3);color:#9DF700;display:flex;align-items:center;justify-content:center;font-size:27px;font-weight:800;flex-shrink:0;position:relative;z-index:1;}");

                writer.println(".profile-banner-content{position:relative;z-index:1;min-width:0;}");

                writer.println(".profile-banner h2{margin:0 0 8px;font-size:23px;color:#F4F4ED;font-weight:700;overflow-wrap:anywhere;}");

                writer.println(".profile-banner p{margin:0;color:#B8BDB8;font-size:14px;line-height:1.6;}");

                writer.println(".profile-account-tag{display:inline-flex;align-items:center;gap:7px;margin-top:13px;background:rgba(157,247,0,.10);border:1px solid rgba(157,247,0,.2);color:#9DF700;padding:7px 12px;border-radius:30px;font-size:11px;font-weight:700;letter-spacing:.4px;}");

                // Profile Grid

                writer.println(".profile-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:20px;}");

                // Profile Cards

                writer.println(".profile-card{background:#171c18;border:1px solid rgba(225,240,225,.13);border-radius:16px;padding:23px;transition:all .25s ease;min-width:0;}");

                writer.println(".profile-card:hover{border-color:rgba(157,247,0,.3);box-shadow:0 9px 25px rgba(0,0,0,.16);}");

                writer.println(".profile-card h3{color:#9DF700;font-size:17px;margin:0 0 20px;padding-bottom:14px;border-bottom:1px solid rgba(225,240,225,.10);display:flex;align-items:center;gap:9px;}");

                // Profile Fields

                writer.println(".profile-field{background:#202820;border:1px solid rgba(225,240,225,.08);padding:14px 15px;border-radius:11px;margin-bottom:13px;transition:background .2s;}");

                writer.println(".profile-field:last-child{margin-bottom:0;}");

                writer.println(".profile-field:hover{background:#263126;}");

                writer.println(".profile-label{color:#B8BDB8;font-size:12px;margin-bottom:8px;display:block;font-weight:500;}");

                writer.println(".profile-value{color:#F4F4ED;font-size:14px;font-weight:600;overflow-wrap:anywhere;line-height:1.6;display:block;}");

                writer.println(".profile-value .value-icon{color:#9DF700;margin-right:6px;}");

                // Responsive

                writer.println("@media(max-width:750px){.profile-grid{grid-template-columns:1fr;}.profile-banner{padding:22px;}}");

                writer.println("@media(max-width:480px){.profile-banner{padding:18px;gap:14px;}.profile-avatar{width:57px;height:57px;font-size:22px;border-radius:15px;}.profile-banner h2{font-size:19px;}.profile-card{padding:18px;}.profile-card h3{font-size:16px;}}");

                writer.println("</style>");

                writer.println("<div class='hr-profile'>");

                // PROFILE HEADER

                writer.println("<div class='profile-banner'>");

                writer.println("<div class='profile-avatar'>HR</div>");

                writer.println("<div class='profile-banner-content'>");

                writer.println("<h2>" + name + "</h2>");

                writer.println("<p>Manage and view your HR account and company information.</p>");

                writer.println("<span class='profile-account-tag'>● HR ACCOUNT</span>");

                writer.println("</div>");

                writer.println("</div>");

                // PROFILE INFORMATION CARDS

                writer.println("<div class='profile-grid'>");

                // HR ACCOUNT CARD

                writer.println("<div class='profile-card'>");

                writer.println("<h3>👤 HR Account Information</h3>");

                writer.println("<div class='profile-field'>");

                writer.println("<span class='profile-label'>Full Name</span>");

                writer.println("<span class='profile-value'>" + name + "</span>");

                writer.println("</div>");

                writer.println("<div class='profile-field'>");

                writer.println("<span class='profile-label'>Email Address</span>");

                writer.println("<span class='profile-value'><span class='value-icon'>✉</span>" + email + "</span>");

                writer.println("</div>");

                writer.println("<div class='profile-field'>");

                writer.println("<span class='profile-label'>Phone Number</span>");

                writer.println("<span class='profile-value'><span class='value-icon'>☎</span>" + phone + "</span>");

                writer.println("</div>");

                writer.println("</div>");

                // COMPANY INFORMATION CARD

                writer.println("<div class='profile-card'>");

                writer.println("<h3>🏢 Company Information</h3>");

                writer.println("<div class='profile-field'>");

                writer.println("<span class='profile-label'>Company Name</span>");

                writer.println("<span class='profile-value'>" + company + "</span>");

                writer.println("</div>");

                writer.println("<div class='profile-field'>");

                writer.println("<span class='profile-label'>Designation</span>");

                writer.println("<span class='profile-value'>" + designation + "</span>");

                writer.println("</div>");

                writer.println("<div class='profile-field'>");

                writer.println("<span class='profile-label'>Department</span>");

                writer.println("<span class='profile-value'>" + department + "</span>");

                writer.println("</div>");

                writer.println("</div>");

                writer.println("</div>");

                writer.println("</div>");

            } else {

                writer.println("<div style='background:#171c18;border:1px solid rgba(225,240,225,.13);color:#B8BDB8;padding:20px;border-radius:12px;'>");
                writer.println("<h3 style='color:#9DF700;'>HR Profile Not Found</h3>");
                writer.println("<p>Your HR profile information could not be found.</p>");
                writer.println("</div>");

            }

        } catch (SQLException e) {

            e.printStackTrace();

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to retrieve HR profile!"
            );

        } catch (Exception e) {

            e.printStackTrace();

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Something went wrong!"
            );

        } finally {

            try {

                if (res != null) {
                    res.close();
                    res = null;
                }

                if (statement != null) {
                    statement.close();
                    statement = null;
                }

            } catch (SQLException e) {

                e.printStackTrace();

            }
        }
    }

    // HTML ESCAPE METHOD

    public String escapeHtml(String value) {

        if (value == null) {
            return "Not Provided";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    @Override
    public void destroy() {

        try {

            if (res != null) {
                res.close();
            }

            if (statement != null) {
                statement.close();
            }

            if (con != null) {
                con.close();
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

        super.destroy();
    }
}
