
package offers;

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

public class HROffers extends HttpServlet {

    Connection con = null;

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

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html;charset=UTF-8");

        PrintWriter pw = res.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("user_id") == null
                || !"HR".equals(session.getAttribute("role"))) {

            pw.println("<p>Please login as HR to continue.</p>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        String sql =
            "SELECT a.application_id, u.full_name, u.email, " +
            "j.job_title, cp.qualification, cp.experience_years " +
            "FROM applications a " +
            "JOIN candidate_profiles cp ON a.candidate_id = cp.candidate_id " +
            "JOIN users u ON cp.user_id = u.user_id " +
            "JOIN jobs j ON a.job_id = j.job_id " +
            "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
            "LEFT JOIN offers o ON a.application_id = o.application_id " +
            "WHERE hp.user_id = ? " +
            "AND a.application_status = 'SELECTED' " +
            "AND o.offer_id IS NULL " +
            "ORDER BY a.applied_date DESC";

        try {

            pw.println("<style>");

            pw.println(".offer-container{font-family:Arial,sans-serif;color:#F4F4ED;}");
            pw.println(".offer-intro{margin-bottom:25px;}");
            pw.println(".offer-intro h2{color:#9DF700;font-size:24px;margin-bottom:9px;font-weight:700;}");
            pw.println(".offer-intro p{color:#B8BDB8;line-height:1.7;font-size:14px;max-width:750px;}");

            pw.println(".offer-count{display:inline-flex;align-items:center;gap:7px;background:rgba(157,247,0,.10);border:1px solid rgba(157,247,0,.25);color:#9DF700;padding:9px 15px;border-radius:30px;font-size:13px;font-weight:700;margin-top:12px;}");

            pw.println(".offer-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(290px,1fr));gap:20px;margin-top:22px;align-items:start;}");

            pw.println(".offer-card{background:#171c18;border:1px solid rgba(225,240,225,.13);border-radius:17px;padding:23px;box-shadow:0 8px 25px rgba(0,0,0,.16);transition:all .25s ease;}");
            pw.println(".offer-card:hover{transform:translateY(-4px);border-color:rgba(157,247,0,.35);box-shadow:0 12px 30px rgba(0,0,0,.25);}");

            pw.println(".offer-top{display:flex;justify-content:space-between;align-items:center;gap:10px;margin-bottom:19px;}");

            pw.println(".candidate-avatar{width:48px;height:48px;flex-shrink:0;border-radius:14px;background:rgba(157,247,0,.12);border:1px solid rgba(157,247,0,.2);color:#9DF700;display:flex;align-items:center;justify-content:center;font-size:21px;font-weight:700;}");

            pw.println(".selected-tag{background:rgba(157,247,0,.10);border:1px solid rgba(157,247,0,.22);color:#9DF700;padding:7px 12px;border-radius:30px;font-size:11px;font-weight:700;letter-spacing:.4px;}");

            pw.println(".offer-card h3{color:#F4F4ED;font-size:19px;margin:0 0 7px;font-weight:700;}");
            pw.println(".candidate-email{font-size:13px;color:#B8BDB8;margin-bottom:18px;word-break:break-word;}");

            pw.println(".offer-info{background:#202820;border:1px solid rgba(225,240,225,.09);padding:14px;border-radius:11px;margin-bottom:19px;}");
            pw.println(".offer-info p{font-size:13px;color:#B8BDB8;margin:8px 0;line-height:1.5;}");
            pw.println(".offer-info p:first-child{margin-top:0;}");
            pw.println(".offer-info p:last-child{margin-bottom:0;}");
            pw.println(".offer-info b{color:#9DF700;font-weight:600;}");

            pw.println(".offer-form label{display:block;font-size:13px;font-weight:600;color:#F4F4ED;margin:14px 0 8px;}");

            pw.println(".offer-form input{width:100%;box-sizing:border-box;padding:12px 13px;background:#101310;border:1px solid rgba(225,240,225,.17);border-radius:9px;outline:none;font-size:14px;color:#F4F4ED;transition:.2s;color-scheme:dark;}");
            pw.println(".offer-form input::placeholder{color:#777f78;}");
            pw.println(".offer-form input:focus{border-color:#9DF700;box-shadow:0 0 0 3px rgba(157,247,0,.10);}");

            pw.println(".create-offer-btn{width:100%;border:0;background:#9DF700;color:#101310;padding:13px;border-radius:10px;font-weight:800;font-size:14px;cursor:pointer;margin-top:20px;transition:all .25s ease;}");
            pw.println(".create-offer-btn:hover{background:#b4ff35;transform:translateY(-2px);box-shadow:0 6px 18px rgba(157,247,0,.18);}");

            pw.println(".offer-empty{text-align:center;padding:50px 22px;background:#171c18;border:1px solid rgba(225,240,225,.13);border-radius:16px;margin-top:22px;}");
            pw.println(".offer-empty .icon{font-size:42px;margin-bottom:15px;}");
            pw.println(".offer-empty h3{color:#9DF700;margin-bottom:10px;font-size:19px;}");
            pw.println(".offer-empty p{color:#B8BDB8;font-size:14px;line-height:1.7;max-width:480px;margin:0 auto;}");

            pw.println(".offer-success{background:#171c18;border:1px solid rgba(157,247,0,.3);color:#B8BDB8;padding:18px;border-radius:12px;margin-bottom:20px;}");
            pw.println(".offer-success h3{margin-bottom:7px;color:#9DF700;}");
            pw.println(".offer-error{background:rgba(255,80,80,.08);border:1px solid rgba(255,100,100,.25);color:#ff9999;padding:14px;border-radius:10px;margin-bottom:15px;font-size:14px;}");

            pw.println("@media(max-width:600px){.offer-card{padding:18px;}.offer-grid{grid-template-columns:1fr;}.offer-intro h2{font-size:21px;}}");

            pw.println("</style>");

            pw.println("<div class='offer-container'>");

            pw.println("<div class='offer-intro'>");
            pw.println("<h2>🎉 Create Candidate Offers</h2>");
            pw.println("<p>Celebrate successful candidates by preparing their job offers. Select a candidate, enter the salary and joining date, and publish the offer.</p>");
            pw.println("</div>");

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    int count = 0;

                    StringBuilder cards = new StringBuilder();

                    while (rs.next()) {

                        count++;

                        int applicationId = rs.getInt("application_id");

                        String name = rs.getString("full_name");
                        String email = rs.getString("email");
                        String jobTitle = rs.getString("job_title");
                        String qualification = rs.getString("qualification");
                        int experience = rs.getInt("experience_years");

                        String initial = name != null && !name.isEmpty()
                                ? name.substring(0, 1).toUpperCase() : "C";

                        cards.append("<div class='offer-card'>");

                        cards.append("<div class='offer-top'>");
                        cards.append("<div class='candidate-avatar'>")
                             .append(escapeHtml(initial)).append("</div>");
                        cards.append("<span class='selected-tag'>✓ SELECTED</span>");
                        cards.append("</div>");

                        cards.append("<h3>").append(escapeHtml(name)).append("</h3>");

                        cards.append("<p class='candidate-email'>")
                             .append(escapeHtml(email)).append("</p>");

                        cards.append("<div class='offer-info'>");

                        cards.append("<p><b>Position:</b> ")
                             .append(escapeHtml(jobTitle)).append("</p>");

                        cards.append("<p><b>Qualification:</b> ")
                             .append(escapeHtml(qualification)).append("</p>");

                        cards.append("<p><b>Experience:</b> ")
                             .append(experience).append(" year(s)</p>");

                        cards.append("<p><b>Application ID:</b> ")
                             .append(applicationId).append("</p>");

                        cards.append("</div>");

                        cards.append("<form class='offer-form' onsubmit='submitOffer(event)' method='post'>");

                        cards.append("<input type='hidden' name='application_id' value='")
                             .append(applicationId).append("'>");

                        cards.append("<label>Offered Annual Salary (₹)</label>");
                        cards.append("<input type='number' name='offered_salary' min='0.01' step='0.01' placeholder='Enter annual salary' required>");

                        cards.append("<label>Joining Date</label>");
                        cards.append("<input type='date' name='joining_date' min='")
                             .append(java.time.LocalDate.now()).append("' required>");

                        cards.append("<button type='submit' class='create-offer-btn'>Create Job Offer →</button>");

                        cards.append("</form>");

                        cards.append("</div>");
                    }

                    pw.println("<span class='offer-count'>");
                    pw.println("✦ " + count + " eligible candidate(s)");
                    pw.println("</span>");

                    if (count > 0) {

                        pw.println("<div class='offer-grid'>");
                        pw.println(cards.toString());
                        pw.println("</div>");

                    } else {

                        pw.println("<div class='offer-empty'>");
                        pw.println("<div class='icon'>📋</div>");
                        pw.println("<h3>No Eligible Candidates Yet</h3>");
                        pw.println("<p>Candidates with a SELECTED application status and no existing offer will appear here.</p>");
                        pw.println("</div>");

                    }
                }
            }

            pw.println("</div>");

        } catch (Exception e) {

            e.printStackTrace();

            pw.println("<div class='offer-error'>Unable to load offer management. Please check the server logs.</div>");

        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html;charset=UTF-8");

        PrintWriter pw = res.getWriter();

        pw.println("<style>");
        pw.println(".offer-success{background:#171c18;border:1px solid rgba(157,247,0,.3);color:#B8BDB8;padding:18px;border-radius:12px;margin-bottom:20px;font-family:Arial,sans-serif;}");
        pw.println(".offer-success h3{margin:0 0 7px;color:#9DF700;}");
        pw.println(".offer-success p{margin:0;line-height:1.6;}");
        pw.println(".offer-error{background:rgba(255,80,80,.08);border:1px solid rgba(255,100,100,.25);color:#ff9999;padding:14px;border-radius:10px;margin-bottom:15px;font-family:Arial,sans-serif;font-size:14px;}");
        pw.println("</style>");

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("user_id") == null
                || !"HR".equals(session.getAttribute("role"))) {

            pw.println("<div class='offer-error'>Your HR session has expired. Please login again.</div>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        Connection connection = null;

        try {

            int applicationId = Integer.parseInt(req.getParameter("application_id"));

            double salary = Double.parseDouble(req.getParameter("offered_salary"));

            String joiningDate = req.getParameter("joining_date");

            if (salary <= 0 || joiningDate == null || joiningDate.trim().isEmpty()) {

                pw.println("<div class='offer-error'>Please enter a valid salary and joining date.</div>");
                return;

            }

            java.sql.Date date = java.sql.Date.valueOf(joiningDate);

            if (date.before(java.sql.Date.valueOf(java.time.LocalDate.now()))) {

                pw.println("<div class='offer-error'>Joining date cannot be in the past.</div>");
                return;

            }

            connection = con;

            connection.setAutoCommit(false);

            int hrId;
            int candidateUserId;

            String verifySql =
                "SELECT hp.hr_id, cp.user_id " +
                "FROM hr_profiles hp " +
                "JOIN jobs j ON hp.hr_id = j.hr_id " +
                "JOIN applications a ON j.job_id = a.job_id " +
                "JOIN candidate_profiles cp ON a.candidate_id = cp.candidate_id " +
                "JOIN interviews i ON a.application_id = i.application_id " +
                "WHERE hp.user_id = ? AND a.application_id = ? " +
                "AND a.application_status = 'SELECTED' " +
                "AND i.interview_status = 'SELECTED' " +
                "LIMIT 1";

            try (PreparedStatement ps = connection.prepareStatement(verifySql)) {

                ps.setInt(1, userId);
                ps.setInt(2, applicationId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        connection.rollback();

                        pw.println("<div class='offer-error'>This candidate is not eligible for an offer or does not belong to your company.</div>");
                        return;

                    }

                    hrId = rs.getInt("hr_id");
                    candidateUserId = rs.getInt("user_id");
                }
            }

            String insertSql =
                "INSERT INTO offers(application_id, hr_id, offered_salary, joining_date, offer_status) " +
                "VALUES(?, ?, ?, ?, 'PENDING')";

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {

                ps.setInt(1, applicationId);
                ps.setInt(2, hrId);
                ps.setDouble(3, salary);
                ps.setDate(4, date);

                ps.executeUpdate();
            }

            String message =
                "Congratulations! You have received a job offer. Please check the Offers section in your Candidate Dashboard for your offer details.";

            String notificationSql =
                "INSERT INTO notifications(user_id, notification_message, notification_type) " +
                "VALUES(?, ?, 'OFFER')";

            try (PreparedStatement ps = connection.prepareStatement(notificationSql)) {

                ps.setInt(1, candidateUserId);
                ps.setString(2, message);

                ps.executeUpdate();
            }

            connection.commit();

            pw.println("<div class='offer-success' id='offerSuccessMessage'>");
            pw.println("<h3>🎉 Offer Created Successfully!</h3>");
            pw.println("<p>The job offer has been saved, and the candidate has been notified.</p>");
            pw.println("</div>");

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            e.printStackTrace();

            if ("23000".equals(e.getSQLState())) {
                pw.println("<div class='offer-error'>An offer already exists for this application.</div>");
            } else {
                pw.println("<div class='offer-error'>Database error while creating the offer.</div>");
            }

        } catch (Exception e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            e.printStackTrace();

            pw.println("<div class='offer-error'>Please check the offer details and try again.</div>");

        } finally {

            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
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

            if (con != null) {
                con.close();
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }
}
