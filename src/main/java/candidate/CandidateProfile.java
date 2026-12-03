
package candidate;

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

public class CandidateProfile extends HttpServlet {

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

            // CHECK LOGIN SESSION

            HttpSession session = req.getSession(false);

            if (session == null ||
                session.getAttribute("user_id") == null ||
                !"CANDIDATE".equals(session.getAttribute("role"))) {

                resp.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Please login as a candidate!"
                );

                return;
            }

            int userId = (Integer) session.getAttribute("user_id");

            // RETRIEVE CANDIDATE PROFILE DETAILS

            String query =
                "SELECT u.full_name, u.email, u.phone, " +
                "cp.qualification, cp.specialization, " +
                "cp.experience_years, cp.location, cp.portfolio_url " +
                "FROM users u " +
                "JOIN candidate_profiles cp ON u.user_id = cp.user_id " +
                "WHERE u.user_id = ? AND u.role = ?";

            statement = con.prepareStatement(query);

            statement.setInt(1, userId);
            statement.setString(2, "CANDIDATE");

            res = statement.executeQuery();

            writer = resp.getWriter();

            if (res.next()) {

                String name = res.getString("full_name");
                String email = res.getString("email");
                String phone = res.getString("phone");
                String qualification = res.getString("qualification");
                String specialization = res.getString("specialization");
                int experience = res.getInt("experience_years");
                String location = res.getString("location");
                String portfolio = res.getString("portfolio_url");

                String initials = "C";

                if (name != null && !name.trim().isEmpty()) {

                    String[] words = name.trim().split("\\s+");

                    initials = words[0].substring(0, 1).toUpperCase();

                    if (words.length > 1) {

                        initials += words[words.length - 1]
                            .substring(0, 1).toUpperCase();

                    }
                }

                // DARK GREEN AND LIME PROFILE DESIGN

                writer.println("<style>");

                writer.println("""
                    .candidate-profile {
                        width:100%;
                        color:#F4F4ED;
                        font-family:Arial,sans-serif;
                        box-sizing:border-box;
                    }

                    .profile-hero {
                        background:linear-gradient(125deg,#003500,#172b17);
                        padding:30px;
                        border-radius:16px;
                        border:1px solid rgba(157,247,0,.2);
                        color:#F4F4ED;
                        display:flex;
                        align-items:center;
                        gap:23px;
                        margin-bottom:28px;
                        position:relative;
                        overflow:hidden;
                    }

                    .profile-hero:after {
                        content:'';
                        position:absolute;
                        width:190px;
                        height:190px;
                        border-radius:50%;
                        background:rgba(157,247,0,.06);
                        right:-55px;
                        top:-85px;
                    }

                    .profile-avatar {
                        width:88px;
                        height:88px;
                        min-width:88px;
                        border-radius:50%;
                        background:#9DF700;
                        color:#003500;
                        display:flex;
                        align-items:center;
                        justify-content:center;
                        font-size:28px;
                        font-weight:bold;
                        border:4px solid rgba(255,255,255,.2);
                        position:relative;
                        z-index:1;
                    }

                    .profile-hero-content {
                        min-width:0;
                        position:relative;
                        z-index:1;
                    }

                    .profile-hero h2 {
                        font-size:25px;
                        color:#9DF700;
                        margin:0 0 10px;
                        overflow-wrap:anywhere;
                    }

                    .profile-hero p {
                        color:#D0D8CC;
                        font-size:13px;
                        margin:7px 0;
                        line-height:1.5;
                        overflow-wrap:anywhere;
                    }

                    .profile-role-tag {
                        display:inline-block;
                        color:#B9FF54;
                        background:rgba(157,247,0,.1);
                        border:1px solid rgba(157,247,0,.2);
                        padding:6px 11px;
                        border-radius:20px;
                        font-size:11px;
                        font-weight:bold;
                        margin-bottom:8px;
                    }

                    .profile-section-title {
                        font-size:18px;
                        color:#9DF700;
                        margin:28px 0 15px;
                        padding-left:12px;
                        border-left:3px solid #9DF700;
                    }

                    .profile-details-grid {
                        display:grid;
                        grid-template-columns:repeat(2,minmax(0,1fr));
                        gap:15px;
                    }

                    .profile-info-card {
                        background:#171c18;
                        border:1px solid rgba(225,240,225,.13);
                        border-radius:12px;
                        padding:20px;
                        transition:all .25s ease;
                        min-width:0;
                        box-sizing:border-box;
                    }

                    .profile-info-card:hover {
                        transform:translateY(-3px);
                        border-color:rgba(157,247,0,.4);
                    }

                    .profile-info-label {
                        font-size:11px;
                        color:#929B91;
                        margin-bottom:10px;
                        font-weight:bold;
                        text-transform:uppercase;
                        letter-spacing:.6px;
                    }

                    .profile-info-value {
                        font-size:14px;
                        color:#F4F4ED;
                        font-weight:600;
                        overflow-wrap:anywhere;
                        line-height:1.6;
                    }

                    .profile-experience {
                        background:linear-gradient(110deg,#003500,#172b17);
                        border:1px solid rgba(157,247,0,.22);
                        border-radius:14px;
                        padding:23px;
                        margin-top:20px;
                        display:flex;
                        justify-content:space-between;
                        align-items:center;
                        gap:15px;
                    }

                    .profile-experience h3 {
                        color:#9DF700;
                        font-size:29px;
                        margin:0 0 6px;
                    }

                    .profile-experience p {
                        color:#C2CEBD;
                        font-size:13px;
                        margin:0;
                    }

                    .profile-experience-icon {
                        font-size:36px;
                        background:rgba(157,247,0,.1);
                        border-radius:12px;
                        padding:12px;
                    }

                    .profile-portfolio {
                        display:inline-block;
                        color:#B9FF54;
                        text-decoration:none;
                        font-weight:bold;
                        font-size:14px;
                        overflow-wrap:anywhere;
                        line-height:1.7;
                    }

                    .profile-portfolio:hover {
                        color:#9DF700;
                        text-decoration:underline;
                    }

                    .profile-unavailable {
                        color:#929B91;
                        font-size:13px;
                        font-weight:normal;
                        font-style:italic;
                    }

                    .profile-empty {
                        background:#171c18;
                        border:1px dashed rgba(157,247,0,.25);
                        border-radius:14px;
                        padding:40px 20px;
                        text-align:center;
                    }

                    .profile-empty h3 {
                        color:#9DF700;
                        margin:0 0 10px;
                    }

                    .profile-empty p {
                        color:#B8BDB8;
                        font-size:13px;
                    }

                    @media(max-width:650px) {

                        .profile-hero {
                            padding:22px;
                            gap:15px;
                        }

                        .profile-avatar {
                            width:68px;
                            height:68px;
                            min-width:68px;
                            font-size:22px;
                        }

                        .profile-hero h2 {
                            font-size:20px;
                        }

                        .profile-details-grid {
                            grid-template-columns:1fr;
                        }

                        .profile-info-card {
                            padding:17px;
                        }

                        .profile-experience {
                            padding:18px;
                        }

                    }

                    @media(max-width:380px) {

                        .profile-hero {
                            flex-direction:column;
                            align-items:flex-start;
                        }

                    }
                    """);

                writer.println("</style>");

                writer.println("<div class='candidate-profile'>");

                // PROFILE HEADER

                writer.println("<div class='profile-hero'>");

                writer.println(
                    "<div class='profile-avatar'>" +
                    escapeHtml(initials) +
                    "</div>"
                );

                writer.println("<div class='profile-hero-content'>");

                writer.println(
                    "<span class='profile-role-tag'>CANDIDATE PROFILE</span>"
                );

                writer.println(
                    "<h2>" + escapeHtml(name) + "</h2>"
                );

                writer.println(
                    "<p>✉ " + escapeHtml(email) + "</p>"
                );

                writer.println(
                    "<p>📍 " + escapeHtml(location) + "</p>"
                );

                writer.println("</div>");

                writer.println("</div>");

                // PERSONAL INFORMATION

                writer.println(
                    "<h3 class='profile-section-title'>" +
                    "Personal Information</h3>"
                );

                writer.println("<div class='profile-details-grid'>");

                displayDetail("Full Name", name);
                displayDetail("Email Address", email);
                displayDetail("Phone Number", phone);
                displayDetail("Location", location);

                writer.println("</div>");

                // EDUCATION AND PROFESSIONAL DETAILS

                writer.println(
                    "<h3 class='profile-section-title'>" +
                    "Education & Professional Details</h3>"
                );

                writer.println("<div class='profile-details-grid'>");

                displayDetail("Qualification", qualification);
                displayDetail("Specialization", specialization);

                writer.println("</div>");

                // EXPERIENCE

                writer.println("<div class='profile-experience'>");

                writer.println("<div>");

                writer.println(
                    "<h3>" + experience + " Years</h3>"
                );

                writer.println(
                    "<p>Professional Experience</p>"
                );

                writer.println("</div>");

                writer.println(
                    "<div class='profile-experience-icon'>💼</div>"
                );

                writer.println("</div>");

                // PORTFOLIO

                writer.println(
                    "<h3 class='profile-section-title'>" +
                    "Portfolio & Links</h3>"
                );

                writer.println("<div class='profile-info-card'>");

                writer.println(
                    "<div class='profile-info-label'>Portfolio URL</div>"
                );

                if (isValidPortfolio(portfolio)) {

                    String safePortfolio = escapeHtml(portfolio);

                    writer.println(
                        "<a class='profile-portfolio' href='" +
                        safePortfolio +
                        "' target='_blank' rel='noopener noreferrer'>" +
                        safePortfolio +
                        " ↗</a>"
                    );

                } else {

                    writer.println(
                        "<span class='profile-unavailable'>" +
                        "Portfolio not added yet</span>"
                    );

                }

                writer.println("</div>");

                writer.println("</div>");

            } else {

                writer.println("<div class='profile-empty'>");

                writer.println("<h3>Candidate Profile Not Found</h3>");

                writer.println(
                    "<p>Your profile information is currently unavailable.</p>"
                );

                writer.println("</div>");

            }

        } catch (SQLException e) {

            e.printStackTrace();

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to retrieve candidate profile!"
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

    // DISPLAY PROFILE DETAIL CARD

    private void displayDetail(String label, String value) {

        writer.println("<div class='profile-info-card'>");

        writer.println(
            "<div class='profile-info-label'>" +
            escapeHtml(label) + "</div>"
        );

        writer.println(
            "<div class='profile-info-value'>" +
            escapeHtml(value) + "</div>"
        );

        writer.println("</div>");
    }

    // VALIDATE PORTFOLIO URL

    private boolean isValidPortfolio(String value) {

        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        String url = value.trim().toLowerCase();

        return url.startsWith("https://") ||
               url.startsWith("http://");
    }

    // HTML ESCAPING

    private String escapeHtml(String value) {

        if (value == null || value.trim().isEmpty()) {
            return "Not Available";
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

            if (con != null) {
                con.close();
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

        super.destroy();
    }
}
