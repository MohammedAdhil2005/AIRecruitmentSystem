
package reports;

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

public class RecruitmentReports extends HttpServlet {

    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    PrintWriter out = null;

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

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        out = response.getWriter();

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            out.println("<h3>Please login as HR to view recruitment reports.</h3>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        try {

            int hrId = 0;

            ps = con.prepareStatement(
                "SELECT hr_id FROM hr_profiles WHERE user_id = ?"
            );

            ps.setInt(1, userId);

            rs = ps.executeQuery();

            if (rs.next()) {

                hrId = rs.getInt("hr_id");

            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            if (hrId == 0) {

                out.println("<h3>HR profile not found.</h3>");
                return;

            }

            int totalJobs = 0;
            int totalApplications = 0;
            int selectedCandidates = 0;
            int rejectedCandidates = 0;
            int totalOffers = 0;

            int appliedCandidates = 0;
            int onHoldCandidates = 0;

            // Total Jobs

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM jobs WHERE hr_id = ?"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                totalJobs = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // Total Applications

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM applications a " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ?"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                totalApplications = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // Selected Candidates

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM applications a " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ? AND a.application_status = 'SELECTED'"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                selectedCandidates = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // Rejected Candidates

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM applications a " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ? AND a.application_status = 'REJECTED'"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                rejectedCandidates = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // Total Offers

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM offers o " +
                "JOIN applications a ON o.application_id = a.application_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ?"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                totalOffers = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // Applied Candidates

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM applications a " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ? AND a.application_status = 'APPLIED'"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                appliedCandidates = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // On Hold Candidates

            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM applications a " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ? AND a.application_status = 'ON_HOLD'"
            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            if (rs.next()) {
                onHoldCandidates = rs.getInt(1);
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // Calculate Chart Percentages

            double appliedPercentage = 0;
            double selectedPercentage = 0;
            double rejectedPercentage = 0;
            double onHoldPercentage = 0;

            if (totalApplications > 0) {

                appliedPercentage =
                    (appliedCandidates * 100.0) / totalApplications;

                selectedPercentage =
                    (selectedCandidates * 100.0) / totalApplications;

                rejectedPercentage =
                    (rejectedCandidates * 100.0) / totalApplications;

                onHoldPercentage =
                    (onHoldCandidates * 100.0) / totalApplications;

            }

            // Reports UI

            out.println("<style>");

            out.println(".report-container{font-family:Arial,sans-serif;color:#F4F4ED;width:100%;}");
            out.println(".report-heading{margin-bottom:25px;}");
            out.println(".report-heading h2{color:#9DF700;margin:0 0 9px;font-size:24px;font-weight:700;}");
            out.println(".report-heading p{color:#B8BDB8;margin:0;font-size:14px;line-height:1.6;}");

            // Summary Cards

            out.println(".report-cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:17px;margin-bottom:25px;}");

            out.println(".report-card{background:#171c18;border:1px solid rgba(225,240,225,.13);border-radius:15px;padding:21px;transition:all .25s ease;}");
            out.println(".report-card:hover{transform:translateY(-4px);border-color:rgba(157,247,0,.35);box-shadow:0 10px 25px rgba(0,0,0,.18);}");

            out.println(".report-card .symbol{width:43px;height:43px;display:flex;align-items:center;justify-content:center;background:rgba(157,247,0,.10);border:1px solid rgba(157,247,0,.18);border-radius:12px;font-size:21px;margin-bottom:17px;}");
            out.println(".report-card .label{font-size:13px;color:#B8BDB8;margin-bottom:9px;}");
            out.println(".report-card .number{font-size:30px;font-weight:800;color:#9DF700;line-height:1.2;}");

            // Report Sections

            out.println(".report-section{background:#171c18;border:1px solid rgba(225,240,225,.13);border-radius:16px;padding:23px;margin-bottom:22px;}");
            out.println(".report-section h3{color:#9DF700;margin:0 0 10px;font-size:18px;font-weight:700;}");
            out.println(".report-description{color:#B8BDB8;font-size:13px;line-height:1.6;margin:0 0 25px;}");

            // Hiring Statistics Chart

            out.println(".chart-row{margin-bottom:23px;}");
            out.println(".chart-row:last-child{margin-bottom:0;}");

            out.println(".chart-info{display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:10px;font-size:13px;font-weight:600;color:#F4F4ED;}");
            out.println(".chart-info span:last-child{color:#B8BDB8;text-align:right;font-variant-numeric:tabular-nums;}");

            out.println(".chart-track{width:100%;height:13px;background:#101310;border:1px solid rgba(225,240,225,.08);border-radius:20px;overflow:hidden;}");
            out.println(".chart-bar{height:100%;border-radius:20px;min-width:0;transition:width .5s ease;}");

            out.println(".applied-bar{background:#69a9ff;}");
            out.println(".selected-bar{background:#9DF700;}");
            out.println(".rejected-bar{background:#ff7777;}");
            out.println(".onhold-bar{background:#f4b84d;}");

            out.println(".chart-empty{text-align:center;color:#B8BDB8;padding:30px 15px;background:#202820;border:1px dashed rgba(225,240,225,.15);border-radius:12px;font-size:14px;}");

            // Job-wise Table

            out.println(".report-table-wrapper{width:100%;overflow-x:auto;border:1px solid rgba(225,240,225,.10);border-radius:11px;margin-top:17px;}");
            out.println(".report-table{width:100%;min-width:650px;border-collapse:collapse;}");
            out.println(".report-table th,.report-table td{padding:15px 14px;text-align:left;border-bottom:1px solid rgba(225,240,225,.09);font-size:13px;white-space:nowrap;}");
            out.println(".report-table th{background:#202820;color:#9DF700;font-weight:700;}");
            out.println(".report-table td{color:#D6DDD6;}");
            out.println(".report-table tr:last-child td{border-bottom:none;}");
            out.println(".report-table tbody tr{transition:background .2s;}");
            out.println(".report-table tbody tr:hover{background:rgba(157,247,0,.035);}");

            out.println(".report-status{display:inline-block;padding:6px 11px;border-radius:20px;background:rgba(157,247,0,.10);border:1px solid rgba(157,247,0,.20);color:#9DF700;font-size:11px;font-weight:700;}");

            out.println(".report-no-jobs{text-align:center;color:#B8BDB8;padding:25px!important;white-space:normal!important;}");

            out.println("@media(max-width:600px){");
            out.println(".report-heading h2{font-size:21px;}");
            out.println(".report-cards{grid-template-columns:repeat(2,minmax(0,1fr));gap:12px;}");
            out.println(".report-card{padding:16px;}");
            out.println(".report-card .number{font-size:25px;}");
            out.println(".report-section{padding:17px;}");
            out.println(".chart-info{font-size:12px;}");
            out.println("}");

            out.println("@media(max-width:360px){");
            out.println(".report-cards{grid-template-columns:1fr;}");
            out.println("}");

            out.println("</style>");

            out.println("<div class='report-container'>");

            // Heading

            out.println("<div class='report-heading'>");
            out.println("<h2>📊 Recruitment Reports & Analytics</h2>");
            out.println("<p>Monitor your recruitment performance and hiring activities.</p>");
            out.println("</div>");

            // Summary Cards

            out.println("<div class='report-cards'>");

            out.println("<div class='report-card'>");
            out.println("<div class='symbol'>💼</div>");
            out.println("<div class='label'>Total Jobs</div>");
            out.println("<div class='number'>" + totalJobs + "</div>");
            out.println("</div>");

            out.println("<div class='report-card'>");
            out.println("<div class='symbol'>👥</div>");
            out.println("<div class='label'>Total Applications</div>");
            out.println("<div class='number'>" + totalApplications + "</div>");
            out.println("</div>");

            out.println("<div class='report-card'>");
            out.println("<div class='symbol'>✅</div>");
            out.println("<div class='label'>Selected Candidates</div>");
            out.println("<div class='number'>" + selectedCandidates + "</div>");
            out.println("</div>");

            out.println("<div class='report-card'>");
            out.println("<div class='symbol'>❌</div>");
            out.println("<div class='label'>Rejected Candidates</div>");
            out.println("<div class='number'>" + rejectedCandidates + "</div>");
            out.println("</div>");

            out.println("<div class='report-card'>");
            out.println("<div class='symbol'>📄</div>");
            out.println("<div class='label'>Offers Released</div>");
            out.println("<div class='number'>" + totalOffers + "</div>");
            out.println("</div>");

            out.println("</div>");

            // Hiring Statistics Chart

            out.println("<div class='report-section'>");

            out.println("<h3>📈 Hiring Statistics</h3>");

            out.println("<p class='report-description'>Application status distribution for your job vacancies.</p>");

            if (totalApplications == 0) {

                out.println("<div class='chart-empty'>");
                out.println("No application statistics available yet.");
                out.println("</div>");

            } else {

                // Applied

                out.println("<div class='chart-row'>");

                out.println("<div class='chart-info'>");
                out.println("<span>🔵 Applied</span>");
                out.println("<span>" + appliedCandidates + " (" +
                    String.format("%.1f", appliedPercentage) + "%)</span>");
                out.println("</div>");

                out.println("<div class='chart-track'>");
                out.println("<div class='chart-bar applied-bar' style='width:" +
                    appliedPercentage + "%;'></div>");
                out.println("</div>");

                out.println("</div>");

                // Selected

                out.println("<div class='chart-row'>");

                out.println("<div class='chart-info'>");
                out.println("<span>🟢 Selected</span>");
                out.println("<span>" + selectedCandidates + " (" +
                    String.format("%.1f", selectedPercentage) + "%)</span>");
                out.println("</div>");

                out.println("<div class='chart-track'>");
                out.println("<div class='chart-bar selected-bar' style='width:" +
                    selectedPercentage + "%;'></div>");
                out.println("</div>");

                out.println("</div>");

                // Rejected

                out.println("<div class='chart-row'>");

                out.println("<div class='chart-info'>");
                out.println("<span>🔴 Rejected</span>");
                out.println("<span>" + rejectedCandidates + " (" +
                    String.format("%.1f", rejectedPercentage) + "%)</span>");
                out.println("</div>");

                out.println("<div class='chart-track'>");
                out.println("<div class='chart-bar rejected-bar' style='width:" +
                    rejectedPercentage + "%;'></div>");
                out.println("</div>");

                out.println("</div>");

                // On Hold

                out.println("<div class='chart-row'>");

                out.println("<div class='chart-info'>");
                out.println("<span>🟠 On Hold</span>");
                out.println("<span>" + onHoldCandidates + " (" +
                    String.format("%.1f", onHoldPercentage) + "%)</span>");
                out.println("</div>");

                out.println("<div class='chart-track'>");
                out.println("<div class='chart-bar onhold-bar' style='width:" +
                    onHoldPercentage + "%;'></div>");
                out.println("</div>");

                out.println("</div>");

            }

            out.println("</div>");

            // Job-wise Recruitment Report

            out.println("<div class='report-section'>");

            out.println("<h3>📋 Job-wise Recruitment Report</h3>");

            out.println("<p class='report-description'>View application and hiring results for each job vacancy.</p>");

            out.println("<div class='report-table-wrapper'>");

            out.println("<table class='report-table'>");

            out.println("<thead>");
            out.println("<tr>");
            out.println("<th>Job Title</th>");
            out.println("<th>Applications</th>");
            out.println("<th>Selected</th>");
            out.println("<th>Rejected</th>");
            out.println("<th>Status</th>");
            out.println("</tr>");
            out.println("</thead>");

            out.println("<tbody>");

            ps = con.prepareStatement(

                "SELECT j.job_title, j.job_status, " +
                "COUNT(a.application_id) AS total_applications, " +
                "SUM(CASE WHEN a.application_status = 'SELECTED' THEN 1 ELSE 0 END) AS selected_count, " +
                "SUM(CASE WHEN a.application_status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected_count " +
                "FROM jobs j " +
                "LEFT JOIN applications a ON j.job_id = a.job_id " +
                "WHERE j.hr_id = ? " +
                "GROUP BY j.job_id, j.job_title, j.job_status " +
                "ORDER BY j.posted_date DESC"

            );

            ps.setInt(1, hrId);

            rs = ps.executeQuery();

            boolean hasJobs = false;

            while (rs.next()) {

                hasJobs = true;

                out.println("<tr>");

                out.println("<td>" +
                    escapeHtml(rs.getString("job_title")) +
                    "</td>");

                out.println("<td>" +
                    rs.getInt("total_applications") +
                    "</td>");

                out.println("<td>" +
                    rs.getInt("selected_count") +
                    "</td>");

                out.println("<td>" +
                    rs.getInt("rejected_count") +
                    "</td>");

                out.println("<td><span class='report-status'>" +
                    escapeHtml(rs.getString("job_status")) +
                    "</span></td>");

                out.println("</tr>");

            }

            if (!hasJobs) {

                out.println("<tr>");
                out.println("<td colspan='5' class='report-no-jobs'>");
                out.println("No job reports available.");
                out.println("</td>");
                out.println("</tr>");

            }

            out.println("</tbody>");

            out.println("</table>");

            out.println("</div>");

            out.println("</div>");

            out.println("</div>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<div style='background:#171c18;border:1px solid rgba(255,100,100,.25);color:#ff9999;padding:16px;border-radius:10px;'>");
            out.println("Unable to load recruitment reports. Please check the server logs.");
            out.println("</div>");

        } finally {

            try {

                if (rs != null) {
                    rs.close();
                    rs = null;
                }

                if (ps != null) {
                    ps.close();
                    ps = null;
                }

            } catch (SQLException e) {

                e.printStackTrace();

            }
        }
    }

    private String escapeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    public void destroy() {

        try {

            if (rs != null) {
                rs.close();
            }

            if (ps != null) {
                ps.close();
            }

            if (con != null) {
                con.close();
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }
}
