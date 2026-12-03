
package interview;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class InterviewResult extends HttpServlet {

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
                "SELECT i.interview_id, j.job_title, " +
                "i.interview_date, i.interview_time, " +
                "i.interview_mode, i.meeting_link, " +
                "i.interview_status " +
                "FROM interviews i " +
                "JOIN applications a " +
                "ON i.application_id = a.application_id " +
                "JOIN candidate_profiles cp " +
                "ON a.candidate_id = cp.candidate_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE cp.user_id = ? " +
                "ORDER BY i.interview_date ASC, i.interview_time ASC";

            statement = con.prepareStatement(sql);

            statement.setInt(1, userId);

            res = statement.executeQuery();

            boolean found = false;
            int count = 0;

            // DARK GREEN AND LIME DESIGN

            writer.println("<style>");

            writer.println("""
                .candidate-interviews {
                    width:100%;
                    font-family:Arial,sans-serif;
                    color:#F4F4ED;
                    box-sizing:border-box;
                }

                .interview-heading {
                    background:linear-gradient(125deg,#003500,#172b17);
                    border:1px solid rgba(157,247,0,.2);
                    border-radius:15px;
                    padding:23px;
                    margin-bottom:22px;
                    display:flex;
                    justify-content:space-between;
                    align-items:center;
                    flex-wrap:wrap;
                    gap:15px;
                }

                .interview-heading h2 {
                    color:#9DF700;
                    font-size:22px;
                    margin:0 0 8px;
                }

                .interview-heading p {
                    color:#B8BDB8;
                    font-size:13px;
                    margin:0;
                    line-height:1.6;
                }

                .interview-count {
                    background:rgba(157,247,0,.12);
                    color:#B9FF54;
                    border:1px solid rgba(157,247,0,.22);
                    padding:9px 15px;
                    border-radius:20px;
                    font-size:12px;
                    font-weight:bold;
                    white-space:nowrap;
                }

                .interviews-container {
                    display:grid;
                    grid-template-columns:repeat(auto-fit,minmax(280px,1fr));
                    gap:19px;
                    padding:5px 0;
                }

                .interview-card {
                    background:#171c18;
                    border:1px solid rgba(225,240,225,.13);
                    border-radius:14px;
                    padding:22px;
                    transition:all .25s ease;
                    position:relative;
                    overflow:hidden;
                    min-width:0;
                    box-sizing:border-box;
                }

                .interview-card:before {
                    content:'';
                    position:absolute;
                    top:0;
                    left:0;
                    width:100%;
                    height:4px;
                    background:linear-gradient(90deg,#9DF700,#4e9c00);
                }

                .interview-card:hover {
                    transform:translateY(-4px);
                    border-color:rgba(157,247,0,.4);
                    box-shadow:0 9px 25px rgba(0,0,0,.18);
                }

                .interview-top {
                    display:flex;
                    justify-content:space-between;
                    align-items:center;
                    gap:10px;
                    margin:5px 0 18px;
                    flex-wrap:wrap;
                }

                .interview-card h3 {
                    color:#F4F4ED;
                    font-size:20px;
                    margin:5px 0 19px;
                    font-weight:700;
                    line-height:1.5;
                    overflow-wrap:anywhere;
                }

                .interview-id {
                    color:#B9FF54;
                    font-size:11px;
                    font-weight:600;
                    background:rgba(157,247,0,.09);
                    border:1px solid rgba(157,247,0,.17);
                    padding:7px 11px;
                    border-radius:20px;
                }

                .interview-status {
                    padding:7px 12px;
                    border-radius:20px;
                    font-size:10px;
                    font-weight:700;
                    letter-spacing:.4px;
                    white-space:nowrap;
                }

                .status-selected {
                    background:rgba(157,247,0,.13);
                    color:#B9FF54;
                    border:1px solid rgba(157,247,0,.2);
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

                .status-default {
                    background:rgba(120,170,255,.12);
                    color:#A9C9FF;
                    border:1px solid rgba(120,170,255,.2);
                }

                .interview-details {
                    border-top:1px solid rgba(225,240,225,.1);
                    padding-top:17px;
                    display:grid;
                    gap:15px;
                }

                .interview-detail {
                    display:flex;
                    align-items:center;
                    gap:12px;
                    color:#B8BDB8;
                    font-size:13px;
                    min-width:0;
                }

                .detail-icon {
                    width:37px;
                    height:37px;
                    min-width:37px;
                    display:flex;
                    align-items:center;
                    justify-content:center;
                    background:#202820;
                    border:1px solid rgba(157,247,0,.12);
                    border-radius:10px;
                    font-size:17px;
                }

                .detail-text {
                    min-width:0;
                    overflow-wrap:anywhere;
                    line-height:1.5;
                }

                .detail-text b {
                    display:block;
                    color:#9DF700;
                    font-size:11px;
                    margin-bottom:3px;
                }

                .join-interview {
                    display:block;
                    text-align:center;
                    margin-top:20px;
                    padding:12px;
                    background:#9DF700;
                    color:#102000 !important;
                    text-decoration:none;
                    border-radius:9px;
                    font-weight:700;
                    font-size:13px;
                    transition:.2s;
                }

                .join-interview:hover {
                    background:#B9FF54;
                    transform:translateY(-2px);
                }

                .empty-state {
                    grid-column:1/-1;
                    text-align:center;
                    padding:50px 20px;
                    background:#171c18;
                    border:1px dashed rgba(157,247,0,.25);
                    border-radius:15px;
                }

                .empty-state-icon {
                    font-size:43px;
                    margin-bottom:13px;
                }

                .empty-state h3 {
                    color:#9DF700;
                    font-size:19px;
                    margin:0 0 9px;
                }

                .empty-state p {
                    color:#B8BDB8;
                    font-size:13px;
                    line-height:1.6;
                }

                @media(max-width:600px) {

                    .interview-heading {
                        padding:18px;
                    }

                    .interview-heading h2 {
                        font-size:19px;
                    }

                    .interview-count {
                        width:100%;
                        text-align:center;
                        box-sizing:border-box;
                    }

                    .interview-card {
                        padding:18px;
                    }

                    .interview-card h3 {
                        font-size:18px;
                    }

                    .interviews-container {
                        grid-template-columns:1fr;
                    }

                }
                """);

            writer.println("</style>");

            writer.println("<div class='candidate-interviews'>");

            // HEADER

            writer.println("<div class='interview-heading'>");

            writer.println("<div>");

            writer.println("<h2>📅 Interview Updates</h2>");

            writer.println(
                "<p>Keep track of your upcoming interviews and recruitment results.</p>"
            );

            writer.println("</div>");

            // Count is updated after reading the database records.

            writer.println(
                "<span class='interview-count' id='interviewCount'>Loading...</span>"
            );

            writer.println("</div>");

            writer.println("<div class='interviews-container'>");

            while (res.next()) {

                found = true;
                count++;

                int interviewId =
                    res.getInt("interview_id");

                String jobTitle =
                    res.getString("job_title");

                String interviewDate =
                    res.getString("interview_date");

                String interviewTime =
                    res.getString("interview_time");

                String interviewMode =
                    res.getString("interview_mode");

                String meetingLink =
                    res.getString("meeting_link");

                String interviewStatus =
                    res.getString("interview_status");

                String status =
                    interviewStatus == null
                    ? "NOT AVAILABLE"
                    : interviewStatus.trim().toUpperCase();

                String statusClass = "status-default";

                if (status.equals("SELECTED")) {

                    statusClass = "status-selected";

                } else if (status.equals("REJECTED")) {

                    statusClass = "status-rejected";

                } else if (status.equals("PENDING")) {

                    statusClass = "status-pending";

                }

                String formattedDate = "Not Available";

                if (res.getDate("interview_date") != null) {

                    formattedDate = new SimpleDateFormat("dd MMM yyyy")
                        .format(res.getDate("interview_date"));

                }

                String formattedTime = "Not Available";

                if (interviewTime != null &&
                    interviewTime.length() >= 5) {

                    formattedTime = interviewTime.substring(0, 5);

                }

                writer.println("<div class='interview-card'>");

                writer.println("<div class='interview-top'>");

                writer.println(
                    "<span class='interview-id'>INTERVIEW #" +
                    interviewId + "</span>"
                );

                writer.println(
                    "<span class='interview-status " +
                    statusClass + "'>" +
                    escapeHtml(status) +
                    "</span>"
                );

                writer.println("</div>");

                writer.println(
                    "<h3>" + escapeHtml(jobTitle) + "</h3>"
                );

                writer.println("<div class='interview-details'>");

                writer.println(
                    "<div class='interview-detail'>" +
                    "<span class='detail-icon'>📅</span>" +
                    "<span class='detail-text'>" +
                    "<b>Interview Date</b>" +
                    escapeHtml(formattedDate) +
                    "</span></div>"
                );

                writer.println(
                    "<div class='interview-detail'>" +
                    "<span class='detail-icon'>🕒</span>" +
                    "<span class='detail-text'>" +
                    "<b>Interview Time</b>" +
                    escapeHtml(formattedTime) +
                    "</span></div>"
                );

                writer.println(
                    "<div class='interview-detail'>" +
                    "<span class='detail-icon'>💻</span>" +
                    "<span class='detail-text'>" +
                    "<b>Interview Mode</b>" +
                    escapeHtml(interviewMode) +
                    "</span></div>"
                );

                writer.println("</div>");

                if (isValidMeetingLink(meetingLink)) {

                    writer.println(
                        "<a class='join-interview' href='" +
                        escapeHtml(meetingLink) +
                        "' target='_blank' rel='noopener noreferrer'>" +
                        "↗ Join Interview</a>"
                    );

                }

                writer.println("</div>");

            }

            if (!found) {

                writer.println("<div class='empty-state'>");

                writer.println(
                    "<div class='empty-state-icon'>📅</div>"
                );

                writer.println("<h3>No Interviews Scheduled</h3>");

                writer.println(
                    "<p>Your interview schedules and results will appear here.</p>"
                );

                writer.println("</div>");

            }

            writer.println("</div>");

            // INTERVIEW COUNT

            writer.println(
                "<script>" +
                "document.getElementById('interviewCount').textContent='" +
                count +
                (count == 1 ? " Interview" : " Interviews") +
                "';" +
                "</script>"
            );

            writer.println("</div>");

        } catch (SQLException e) {

            e.printStackTrace();

            writer.println(
                "<p>Unable to retrieve interview details.</p>"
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

    private boolean isValidMeetingLink(String link) {

        if (link == null || link.trim().isEmpty()) {
            return false;
        }

        String url = link.trim().toLowerCase();

        return url.startsWith("https://") ||
               url.startsWith("http://");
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
