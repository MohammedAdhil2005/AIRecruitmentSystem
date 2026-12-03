
package interview;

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

public class HRInterviews extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
    ResultSet result = null;
    PrintWriter writer = null;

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

        writer = response.getWriter();

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            writer.println("<h3>Please login as HR to manage interviews.</h3>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        // READ SELECTED APPLICATION ID

        int selectedApplicationId = 0;

        String selectedApplication =
            request.getParameter("application_id");

        if (selectedApplication != null &&
            !selectedApplication.trim().isEmpty()) {

            try {

                selectedApplicationId =
                    Integer.parseInt(selectedApplication);

            } catch (NumberFormatException e) {

                selectedApplicationId = 0;

            }
        }

        try {

            // INTERVIEW DESIGN

            writer.println("""
                <style>

                .hr-interview-container {
                    width: 100%;
                    font-family: Arial, sans-serif;
                    color: #F4F4ED;
                }

                .interview-heading {
                    margin-bottom: 24px;
                }

                .interview-heading h3 {
                    color: #9DF700;
                    margin: 0 0 8px;
                    font-size: 23px;
                    font-weight: 700;
                }

                .interview-heading p {
                    color: #B8BDB8;
                    font-size: 13px;
                    margin: 0;
                    line-height: 1.6;
                }

                /* Schedule Interview Form */

                .interview-form {
                    background: #171c18;
                    border: 1px solid rgba(225,240,225,.13);
                    border-radius: 14px;
                    padding: 24px;
                    margin-bottom: 28px;
                    box-shadow: 0 8px 25px rgba(0,0,0,.15);
                }

                .interview-form h3 {
                    color: #9DF700;
                    margin: 0 0 22px;
                    font-size: 18px;
                }

                .interview-grid {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                    gap: 20px;
                }

                .interview-field label {
                    display: block;
                    font-size: 12px;
                    font-weight: 700;
                    margin-bottom: 9px;
                    color: #DCE5DA;
                }

                .interview-field input,
                .interview-field select {
                    width: 100%;
                    box-sizing: border-box;
                    padding: 12px 13px;
                    border: 1px solid rgba(225,240,225,.17);
                    border-radius: 8px;
                    background: #101310;
                    color: #F4F4ED;
                    font-size: 13px;
                    outline: none;
                    transition: .2s ease;
                    color-scheme: dark;
                }

                .interview-field input:focus,
                .interview-field select:focus {
                    border-color: #9DF700;
                    box-shadow: 0 0 0 3px rgba(157,247,0,.09);
                }

                .interview-field input::placeholder {
                    color: #788278;
                }

                .interview-field select option {
                    background: #171c18;
                    color: #F4F4ED;
                }

                .interview-submit {
                    margin-top: 22px;
                    padding: 12px 20px;
                    border: none;
                    border-radius: 8px;
                    background: #9DF700;
                    color: #101310;
                    font-size: 13px;
                    font-weight: 700;
                    cursor: pointer;
                    transition: .2s ease;
                }

                .interview-submit:hover {
                    background: #b5ff38;
                    transform: translateY(-2px);
                }

                /* Scheduled Interviews */

                .interview-table-wrapper {
                    width: 100%;
                    overflow-x: auto;
                    border: 1px solid rgba(225,240,225,.13);
                    border-radius: 14px;
                    background: #171c18;
                    box-shadow: 0 8px 25px rgba(0,0,0,.15);
                }

                .interview-table {
                    width: 100%;
                    min-width: 1000px;
                    border-collapse: collapse;
                }

                .interview-table th {
                    background: #202820;
                    color: #9DF700;
                    padding: 16px 13px;
                    text-align: left;
                    font-size: 11px;
                    font-weight: 700;
                    text-transform: uppercase;
                    letter-spacing: .4px;
                    white-space: nowrap;
                }

                .interview-table td {
                    padding: 15px 13px;
                    border-top: 1px solid rgba(225,240,225,.09);
                    color: #E4EAE3;
                    font-size: 13px;
                    vertical-align: middle;
                    line-height: 1.6;
                }

                .interview-table tbody tr {
                    transition: background .2s ease;
                }

                .interview-table tbody tr:hover {
                    background: #202820;
                }

                /* Interview Status */

                .interview-status {
                    display: inline-block;
                    padding: 6px 11px;
                    border-radius: 20px;
                    background: rgba(157,247,0,.12);
                    color: #9DF700;
                    border: 1px solid rgba(157,247,0,.2);
                    font-size: 10px;
                    font-weight: 700;
                    white-space: nowrap;
                }

                /* Result Update */

                .result-form {
                    min-width: 125px;
                }

                .result-form select {
                    width: 100%;
                    box-sizing: border-box;
                    padding: 9px;
                    border: 1px solid rgba(225,240,225,.17);
                    border-radius: 7px;
                    margin-bottom: 8px;
                    background: #101310;
                    color: #F4F4ED;
                    font-size: 11px;
                    outline: none;
                    color-scheme: dark;
                }

                .result-form select:focus {
                    border-color: #9DF700;
                }

                .result-form select option {
                    background: #171c18;
                    color: #F4F4ED;
                }

                .result-btn {
                    width: 100%;
                    padding: 9px 11px;
                    border: none;
                    border-radius: 7px;
                    background: #9DF700;
                    color: #101310;
                    font-size: 11px;
                    font-weight: 700;
                    cursor: pointer;
                    transition: .2s ease;
                }

                .result-btn:hover {
                    background: #b5ff38;
                    transform: translateY(-1px);
                }

                /* Empty State */

                .interview-empty {
                    padding: 35px 20px;
                    text-align: center;
                    color: #B8BDB8;
                    background: #171c18;
                    border: 1px dashed rgba(157,247,0,.3);
                    border-radius: 12px;
                    font-size: 13px;
                    line-height: 1.6;
                }

                @media(max-width: 768px) {

                    .interview-heading h3 {
                        font-size: 20px;
                    }

                    .interview-form {
                        padding: 18px;
                    }

                    .interview-grid {
                        grid-template-columns: 1fr;
                        gap: 16px;
                    }

                    .interview-table {
                        min-width: 950px;
                    }
                }

                @media(max-width: 480px) {

                    .interview-form {
                        padding: 15px;
                    }

                    .interview-submit {
                        width: 100%;
                    }
                }

                </style>
                """);

            writer.println("<div class='hr-interview-container'>");

            writer.println("""
                <div class='interview-heading'>
                    <h3>Interview Management</h3>
                    <p>Schedule interviews and manage candidate selection results.</p>
                </div>
                """);

            // GET HR'S CANDIDATE APPLICATIONS

            String applicationSql =
                "SELECT a.application_id, u.full_name, j.job_title " +
                "FROM applications a " +
                "JOIN candidate_profiles cp ON a.candidate_id = cp.candidate_id " +
                "JOIN users u ON cp.user_id = u.user_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                "WHERE hp.user_id = ? " +
                "AND a.application_status = 'APPLIED' " +
                "ORDER BY a.applied_date DESC";

            statement = con.prepareStatement(applicationSql);

            statement.setInt(1, userId);

            result = statement.executeQuery();

            boolean hasApplications = result.isBeforeFirst();

            writer.println("""
                <div class='interview-form'>
                    <h3>Schedule a New Interview</h3>

                    <form id='interviewForm'
                          method='post'
                          onsubmit='submitInterview(event)'>

                    <input type='hidden' name='action' value='schedule'>

                    <div class='interview-grid'>

                    <div class='interview-field'>
                        <label>Select Candidate</label>
                        <select name='application_id' required>
                """);

            writer.println("<option value=''>Choose Candidate</option>");

            while (result.next()) {

                int applicationId =
                    result.getInt("application_id");

                String candidateName =
                    result.getString("full_name");

                String jobTitle =
                    result.getString("job_title");

                // AUTO SELECT THE REQUESTED APPLICATION

                String selected =
                    (applicationId == selectedApplicationId)
                    ? "selected"
                    : "";

                writer.println(
                    "<option value='" + applicationId + "' " + selected + ">" +
                    escapeHTML(candidateName) + " - " +
                    escapeHTML(jobTitle) +
                    "</option>"
                );
            }

            writer.println("""
                        </select>
                    </div>

                    <div class='interview-field'>
                        <label>Interview Date</label>
                        <input type='date' name='interview_date' required>
                    </div>

                    <div class='interview-field'>
                        <label>Interview Time</label>
                        <input type='time' name='interview_time' required>
                    </div>

                    <div class='interview-field'>
                        <label>Interview Mode</label>
                        <select name='interview_mode' required>
                            <option value=''>Select Mode</option>
                            <option value='Online'>Online</option>
                            <option value='Offline'>Offline</option>
                            <option value='Phone'>Phone</option>
                        </select>
                    </div>

                    <div class='interview-field'>
                        <label>Meeting Link (Optional)</label>
                        <input type='url'
                               name='meeting_link'
                               placeholder='https://meet.google.com/...'>
                    </div>

                    </div>

                    <button type='submit' class='interview-submit'>
                        Schedule Interview
                    </button>

                    </form>
                </div>
                """);

            result.close();
            statement.close();

            if (!hasApplications) {

                writer.println("""
                    <div class='interview-empty'>
                        No candidate applications are available for scheduling.
                    </div>
                    """);
            }

            // DISPLAY EXISTING HR INTERVIEWS

            writer.println(
                "<h3 style='color:#9DF700;margin-bottom:15px;'>" +
                "Scheduled Interviews</h3>"
            );

            String interviewSql =
                "SELECT i.interview_id, a.application_id, " +
                "u.full_name, j.job_title, " +
                "i.interview_date, i.interview_time, " +
                "i.interview_mode, i.meeting_link, i.interview_status " +
                "FROM interviews i " +
                "JOIN applications a ON i.application_id = a.application_id " +
                "JOIN candidate_profiles cp ON a.candidate_id = cp.candidate_id " +
                "JOIN users u ON cp.user_id = u.user_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                "WHERE hp.user_id = ? " +
                "ORDER BY i.interview_date, i.interview_time";

            statement = con.prepareStatement(interviewSql);

            statement.setInt(1, userId);

            result = statement.executeQuery();

            if (!result.isBeforeFirst()) {

                writer.println("""
                    <div class='interview-empty'>
                        No interview schedules are available yet.
                    </div>
                    """);

            } else {

                writer.println("""
                    <div class='interview-table-wrapper'>
                    <table class='interview-table'>

                    <thead>
                    <tr>
                        <th>Candidate</th>
                        <th>Job Title</th>
                        <th>Date</th>
                        <th>Time</th>
                        <th>Mode</th>
                        <th>Status</th>
                        <th>Update Result</th>
                    </tr>
                    </thead>

                    <tbody>
                    """);

                while (result.next()) {

                    int interviewId =
                        result.getInt("interview_id");

                    String candidateName =
                        result.getString("full_name");

                    String jobTitle =
                        result.getString("job_title");

                    String interviewDate =
                        result.getString("interview_date");

                    String interviewTime =
                        result.getString("interview_time");

                    String interviewMode =
                        result.getString("interview_mode");

                    String interviewStatus =
                        result.getString("interview_status");

                    writer.println("<tr>");

                    writer.println("<td>" +
                        escapeHTML(candidateName) +
                        "</td>");

                    writer.println("<td>" +
                        escapeHTML(jobTitle) +
                        "</td>");

                    writer.println("<td>" +
                        escapeHTML(interviewDate) +
                        "</td>");

                    writer.println("<td>" +
                        escapeHTML(interviewTime) +
                        "</td>");

                    writer.println("<td>" +
                        escapeHTML(interviewMode) +
                        "</td>");

                    writer.println(
                        "<td><span class='interview-status'>" +
                        escapeHTML(interviewStatus) +
                        "</span></td>"
                    );

                    // RESULT UPDATE FORM

                    writer.println(
                        "<td>" +
                        "<form class='result-form' method='post' " +
                        "onsubmit='submitInterviewResult(event)'>"
                    );

                    writer.println(
                        "<input type='hidden' name='action' value='updateResult'>"
                    );

                    writer.println(
                        "<input type='hidden' name='interview_id' value='" +
                        interviewId + "'>"
                    );

                    writer.println(
                        "<select name='interview_status' required>"
                    );

                    writer.println(
                        "<option value=''>Select Result</option>"
                    );

                    String[] statuses = {
                        "SELECTED",
                        "REJECTED",
                        "ON_HOLD"
                    };

                    for (String status : statuses) {

                        String selected =
                            status.equals(interviewStatus) ? "selected" : "";

                        writer.println(
                            "<option value='" + status + "' " +
                            selected + ">" +
                            status.replace("_", " ") +
                            "</option>"
                        );
                    }

                    writer.println("</select>");

                    writer.println(
                        "<button type='submit' class='result-btn'>" +
                        "Update Result</button>"
                    );

                    writer.println("</form></td>");

                    writer.println("</tr>");
                }

                writer.println("</tbody></table></div>");
            }

            writer.println("</div>");

        } catch (Exception e) {

            e.printStackTrace();

            writer.println("<p>Unable to load interview details.</p>");

        } finally {

            try {

                if (result != null) result.close();

                if (statement != null) statement.close();

            } catch (SQLException e) {

                e.printStackTrace();

            }
        }
    }

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        writer = response.getWriter();

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            writer.println("<h3>Please login as HR.</h3>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        String action = request.getParameter("action");

        try {

            if ("updateResult".equals(action)) {

                updateInterviewResult(request, userId);

            } else {

                scheduleInterview(request, userId);

            }

        } catch (Exception e) {

            e.printStackTrace();

            writer.println(
                "<p>Unable to process your request. Please check the details.</p>"
            );

        } finally {

            try {

                if (result != null) result.close();

                if (statement != null) statement.close();

            } catch (SQLException e) {

                e.printStackTrace();

            }
        }
    }

    // SCHEDULE INTERVIEW

    private void scheduleInterview(HttpServletRequest request, int userId)
                                    throws Exception {

        int applicationId = Integer.parseInt(
            request.getParameter("application_id")
        );

        String interviewDate =
            request.getParameter("interview_date");

        String interviewTime =
            request.getParameter("interview_time");

        String interviewMode =
            request.getParameter("interview_mode");

        String meetingLink =
            request.getParameter("meeting_link");

        // GET HR ID

        String hrSql =
            "SELECT hr_id FROM hr_profiles WHERE user_id = ?";

        statement = con.prepareStatement(hrSql);

        statement.setInt(1, userId);

        result = statement.executeQuery();

        if (!result.next()) {

            writer.println("<p>HR profile not found.</p>");
            return;
        }

        int hrId = result.getInt("hr_id");

        result.close();
        statement.close();

        // VERIFY APPLICATION BELONGS TO THIS HR

        String checkSql =
            "SELECT a.application_id " +
            "FROM applications a " +
            "JOIN jobs j ON a.job_id = j.job_id " +
            "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
            "WHERE a.application_id = ? AND hp.user_id = ?";

        statement = con.prepareStatement(checkSql);

        statement.setInt(1, applicationId);
        statement.setInt(2, userId);

        result = statement.executeQuery();

        boolean validApplication = result.next();

        result.close();
        statement.close();

        if (!validApplication) {

            writer.println("<p>Invalid candidate application.</p>");
            return;
        }

        // INSERT INTERVIEW

        String insertSql =
            "INSERT INTO interviews " +
            "(application_id, hr_id, interview_date, " +
            "interview_time, interview_mode, meeting_link) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        statement = con.prepareStatement(insertSql);

        statement.setInt(1, applicationId);
        statement.setInt(2, hrId);
        statement.setString(3, interviewDate);
        statement.setString(4, interviewTime);
        statement.setString(5, interviewMode);

        if (meetingLink == null || meetingLink.trim().isEmpty()) {

            statement.setNull(6, java.sql.Types.VARCHAR);

        } else {

            statement.setString(6, meetingLink);
        }

        int rows = statement.executeUpdate();

        if (rows > 0) {

            writer.println("""
                <div style='padding:20px;text-align:center;
                            background:#171c18;
                            border:1px solid rgba(157,247,0,.25);
                            border-radius:10px;'>
                    <h3 style='color:#9DF700;'>
                        Interview Scheduled Successfully!
                    </h3>
                    <p style='color:#B8BDB8;'>
                        The candidate interview has been saved.
                    </p>
                </div>
                """);

        } else {

            writer.println("<p>Unable to schedule interview.</p>");

        }
    }

    // UPDATE INTERVIEW

    private void updateInterviewResult(HttpServletRequest request,
                                       int userId) throws Exception {

        int interviewId = Integer.parseInt(
            request.getParameter("interview_id")
        );

        String interviewStatus =
            request.getParameter("interview_status");

        // VALIDATE INTERVIEW RESULT

        if (!"SELECTED".equals(interviewStatus) &&
            !"REJECTED".equals(interviewStatus) &&
            !"ON_HOLD".equals(interviewStatus)) {

            writer.println("<p>Invalid interview result.</p>");
            return;
        }

        boolean previousAutoCommit = con.getAutoCommit();

        try {

            con.setAutoCommit(false);

            // GET APPLICATION ID AND CANDIDATE USER ID

            String checkSql =
                "SELECT i.application_id, cp.user_id " +
                "FROM interviews i " +
                "JOIN applications a ON i.application_id = a.application_id " +
                "JOIN candidate_profiles cp ON a.candidate_id = cp.candidate_id " +
                "JOIN hr_profiles hp ON i.hr_id = hp.hr_id " +
                "WHERE i.interview_id = ? AND hp.user_id = ?";

            statement = con.prepareStatement(checkSql);

            statement.setInt(1, interviewId);
            statement.setInt(2, userId);

            result = statement.executeQuery();

            if (!result.next()) {

                result.close();
                statement.close();

                con.rollback();

                writer.println(
                    "<p>Invalid interview or access denied.</p>"
                );

                return;
            }

            int applicationId =
                result.getInt("application_id");

            int candidateUserId =
                result.getInt("user_id");

            result.close();
            statement.close();

            // UPDATE INTERVIEW STATUS

            String updateInterviewSql =
                "UPDATE interviews SET interview_status = ? " +
                "WHERE interview_id = ?";

            statement = con.prepareStatement(updateInterviewSql);

            statement.setString(1, interviewStatus);
            statement.setInt(2, interviewId);

            int interviewRows = statement.executeUpdate();

            statement.close();

            // UPDATE APPLICATION STATUS

            String updateApplicationSql =
                "UPDATE applications SET application_status = ? " +
                "WHERE application_id = ?";

            statement = con.prepareStatement(updateApplicationSql);

            statement.setString(1, interviewStatus);
            statement.setInt(2, applicationId);

            int applicationRows = statement.executeUpdate();

            statement.close();

            if (interviewRows > 0 && applicationRows > 0) {

                // CREATE CANDIDATE NOTIFICATION

                String notificationMessage = "";

                if ("SELECTED".equals(interviewStatus)) {

                    notificationMessage =
                        "Congratulations! You have been selected " +
                        "in your interview. Please wait for further " +
                        "recruitment updates.";

                } else if ("REJECTED".equals(interviewStatus)) {

                    notificationMessage =
                        "Thank you for attending the interview. " +
                        "Unfortunately, you have not been selected " +
                        "for this position.";

                } else if ("ON_HOLD".equals(interviewStatus)) {

                    notificationMessage =
                        "Your interview result is currently on hold. " +
                        "We will inform you when a final decision is made.";
                }

                String notificationSql =
                    "INSERT INTO notifications " +
                    "(user_id, notification_message, notification_type) " +
                    "VALUES (?, ?, ?)";

                statement = con.prepareStatement(notificationSql);

                statement.setInt(1, candidateUserId);
                statement.setString(2, notificationMessage);
                statement.setString(3, "INTERVIEW_RESULT");

                int notificationRows = statement.executeUpdate();

                statement.close();

                if (notificationRows > 0) {

                    con.commit();

                    writer.println("""
                        <div style='padding:20px;text-align:center;
                                    background:#171c18;
                                    border:1px solid rgba(157,247,0,.25);
                                    border-radius:10px;'>
                            <h3 style='color:#9DF700;'>
                                Interview Result Updated Successfully!
                            </h3>
                            <p style='color:#B8BDB8;'>
                                Application status has been updated.
                            </p>
                            <p style='color:#B8BDB8;'>
                                Candidate notification has been sent successfully.
                            </p>
                        </div>
                        """);

                } else {

                    con.rollback();

                    writer.println(
                        "<p>Unable to send candidate notification.</p>"
                    );
                }

            } else {

                con.rollback();

                writer.println(
                    "<p>Unable to update interview result.</p>"
                );
            }

        } catch (Exception e) {

            con.rollback();

            throw e;

        } finally {

            con.setAutoCommit(previousAutoCommit);
        }
    }

    private String escapeHTML(String value) {

        if (value == null) {
            return "";
        }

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
