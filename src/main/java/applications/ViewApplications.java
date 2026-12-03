
package applications;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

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

public class ViewApplications extends HttpServlet {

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

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        writer = resp.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"CANDIDATE".equals(session.getAttribute("role"))) {

            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            writer.println("<p>Please login as a candidate.</p>");
            return;
        }

        if (con == null) {

            writer.println("<p>Database connection failed.</p>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        try {

            String sql =
                "SELECT a.application_id, j.job_title, " +
                "j.job_location, j.job_type, " +
                "a.application_status, a.applied_date " +
                "FROM applications a " +
                "JOIN candidate_profiles cp " +
                "ON a.candidate_id = cp.candidate_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE cp.user_id = ? " +
                "ORDER BY a.applied_date DESC";

            statement = con.prepareStatement(sql);

            statement.setInt(1, userId);

            res = statement.executeQuery();

            // Store results before displaying the count

            List<String[]> applicationList =
                new ArrayList<String[]>();

            while (res.next()) {

                applicationList.add(new String[] {

                    res.getString("application_id"),
                    res.getString("job_title"),
                    res.getString("job_location"),
                    res.getString("job_type"),
                    res.getString("application_status"),
                    res.getString("applied_date")

                });

            }

            int count = applicationList.size();

            // DARK GREEN AND LIME DESIGN

            writer.println("""
                <style>

                .my-applications {
                    width:100%;
                    font-family:Arial,sans-serif;
                    color:#F4F4ED;
                    box-sizing:border-box;
                }

                .application-heading {
                    display:flex;
                    justify-content:space-between;
                    align-items:center;
                    flex-wrap:wrap;
                    gap:14px;
                    margin-bottom:22px;
                    background:linear-gradient(135deg,#003500,#172b17);
                    border:1px solid rgba(157,247,0,.2);
                    border-radius:15px;
                    padding:23px;
                }

                .application-heading h3 {
                    color:#9DF700;
                    font-size:22px;
                    margin:0;
                }

                .application-heading p {
                    color:#B8BDB8;
                    font-size:13px;
                    margin:8px 0 0;
                    line-height:1.6;
                }

                .application-count {
                    background:rgba(157,247,0,.12);
                    color:#B9FF54;
                    border:1px solid rgba(157,247,0,.22);
                    padding:9px 15px;
                    border-radius:20px;
                    font-size:12px;
                    font-weight:bold;
                    white-space:nowrap;
                }

                .application-grid {
                    display:grid;
                    grid-template-columns:repeat(auto-fit,minmax(270px,1fr));
                    gap:17px;
                    margin-top:18px;
                }

                .application-card {
                    background:#171c18;
                    border:1px solid rgba(225,240,225,.13);
                    border-left:4px solid #9DF700;
                    border-radius:13px;
                    padding:21px;
                    position:relative;
                    overflow:hidden;
                    transition:all .25s ease;
                    box-sizing:border-box;
                }

                .application-card:hover {
                    transform:translateY(-3px);
                    border-color:rgba(157,247,0,.4);
                    box-shadow:0 8px 24px rgba(0,0,0,.17);
                }

                .application-card h4 {
                    font-size:18px;
                    color:#F4F4ED;
                    margin:0 0 11px;
                    line-height:1.5;
                    overflow-wrap:anywhere;
                }

                .application-id {
                    display:inline-block;
                    font-size:11px;
                    color:#B9FF54;
                    background:rgba(157,247,0,.09);
                    border:1px solid rgba(157,247,0,.16);
                    padding:6px 10px;
                    border-radius:7px;
                    margin-bottom:17px;
                }

                .application-detail {
                    display:flex;
                    align-items:flex-start;
                    gap:9px;
                    font-size:12px;
                    color:#B8BDB8;
                    margin:13px 0;
                    line-height:1.6;
                    overflow-wrap:anywhere;
                }

                .application-detail strong {
                    color:#E5EDDF;
                    font-weight:600;
                }

                .application-detail span {
                    min-width:18px;
                }

                .application-status-row {
                    display:flex;
                    justify-content:space-between;
                    align-items:center;
                    flex-wrap:wrap;
                    gap:10px;
                    margin-top:19px;
                    padding-top:16px;
                    border-top:1px solid rgba(225,240,225,.1);
                }

                .status-label {
                    font-size:10px;
                    color:#929B91;
                    font-weight:bold;
                    letter-spacing:.5px;
                }

                .status-badge {
                    display:inline-block;
                    padding:7px 12px;
                    border-radius:20px;
                    font-size:10px;
                    font-weight:bold;
                    text-transform:uppercase;
                    letter-spacing:.3px;
                }

                .status-selected {
                    background:rgba(157,247,0,.13);
                    color:#B9FF54;
                    border:1px solid rgba(157,247,0,.22);
                }

                .status-rejected {
                    background:rgba(255,119,119,.12);
                    color:#FF9999;
                    border:1px solid rgba(255,119,119,.2);
                }

                .status-pending {
                    background:rgba(255,190,70,.12);
                    color:#FFD17A;
                    border:1px solid rgba(255,190,70,.2);
                }

                .status-other {
                    background:rgba(120,170,255,.12);
                    color:#A9C9FF;
                    border:1px solid rgba(120,170,255,.2);
                }

                .application-empty {
                    background:#171c18;
                    border:1px dashed rgba(157,247,0,.25);
                    border-radius:14px;
                    padding:50px 20px;
                    text-align:center;
                    margin-top:15px;
                }

                .application-empty-icon {
                    font-size:42px;
                    margin-bottom:15px;
                }

                .application-empty h3 {
                    color:#9DF700;
                    font-size:19px;
                    margin:0 0 10px;
                }

                .application-empty p {
                    color:#B8BDB8;
                    font-size:13px;
                    line-height:1.7;
                    max-width:450px;
                    margin:0 auto;
                }

                @media(max-width:600px) {

                    .application-heading {
                        padding:18px;
                    }

                    .application-heading h3 {
                        font-size:19px;
                    }

                    .application-count {
                        width:100%;
                        text-align:center;
                        box-sizing:border-box;
                    }

                    .application-grid {
                        grid-template-columns:1fr;
                    }

                    .application-card {
                        padding:17px;
                    }

                }

                </style>
                """);

            writer.println("<div class='my-applications'>");

            writer.println("<div class='application-heading'>");

            writer.println("<div>");

            writer.println("<h3>📄 My Applications</h3>");

            writer.println(
                "<p>Track your job applications and stay updated on your recruitment journey.</p>"
            );

            writer.println("</div>");

            writer.println(
                "<span class='application-count'>" +
                count +
                (count == 1 ? " Application" : " Applications") +
                "</span>"
            );

            writer.println("</div>");

            if (count == 0) {

                writer.println("<div class='application-empty'>");

                writer.println(
                    "<div class='application-empty-icon'>📄</div>"
                );

                writer.println("<h3>No Applications Yet</h3>");

                writer.println(
                    "<p>You haven't applied for any jobs yet. " +
                    "Explore available opportunities and apply for your dream job!</p>"
                );

                writer.println("</div>");

            } else {

                writer.println("<div class='application-grid'>");

                for (String[] application : applicationList) {

                    int applicationId =
                        Integer.parseInt(application[0]);

                    String jobTitle = escapeHtml(application[1]);

                    String location = escapeHtml(application[2]);

                    String jobType = escapeHtml(application[3]);

                    String status = application[4];

                    String appliedDate = escapeHtml(application[5]);

                    writer.println("<div class='application-card'>");

                    writer.println(
                        "<h4>" + jobTitle + "</h4>"
                    );

                    writer.println(
                        "<span class='application-id'>Application ID: #" +
                        applicationId + "</span>"
                    );

                    writer.println(
                        "<div class='application-detail'>" +
                        "<span>📍</span> <strong>Location:</strong> " +
                        location +
                        "</div>"
                    );

                    writer.println(
                        "<div class='application-detail'>" +
                        "<span>💼</span> <strong>Job Type:</strong> " +
                        jobType +
                        "</div>"
                    );

                    writer.println(
                        "<div class='application-detail'>" +
                        "<span>📅</span> <strong>Applied:</strong> " +
                        appliedDate +
                        "</div>"
                    );

                    writer.println(
                        "<div class='application-status-row'>"
                    );

                    writer.println(
                        "<span class='status-label'>APPLICATION STATUS</span>"
                    );

                    writer.println(
                        "<span class='status-badge " +
                        getStatusClass(status) + "'>" +
                        escapeHtml(status) +
                        "</span>"
                    );

                    writer.println("</div>");

                    writer.println("</div>");

                }

                writer.println("</div>");

            }

            writer.println("</div>");

        } catch (SQLException e) {

            e.printStackTrace();

            writer.println(
                "<p>Unable to retrieve your applications.</p>"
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

    private String getStatusClass(String status) {

        if (status == null) {
            return "status-other";
        }

        String value = status.trim().toUpperCase();

        if (value.equals("SELECTED")) {
            return "status-selected";
        }

        if (value.equals("REJECTED")) {
            return "status-rejected";
        }

        if (value.equals("PENDING")) {
            return "status-pending";
        }

        return "status-other";
    }

    private String escapeHtml(String value) {

        if (value == null) {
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
