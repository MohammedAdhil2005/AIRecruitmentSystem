
package applications;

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

public class HRApplications extends HttpServlet {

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
            throw new ServletException("Database Connection Failed!");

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

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            writer.println("<h3>Please login as HR to view applications.</h3>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        try {

            String sql =
                "SELECT a.application_id, a.application_status, " +
                "a.applied_date, a.resume_id, " +
                "cp.candidate_id, u.full_name, u.email, u.phone, " +
                "cp.qualification, cp.specialization, " +
                "cp.experience_years, cp.location, cp.portfolio_url, " +
                "j.job_id, j.job_title, " +
                "j.required_qualification, j.experience_required, " +
                "r.file_name " +
                "FROM applications a " +
                "JOIN candidate_profiles cp " +
                "ON a.candidate_id = cp.candidate_id " +
                "JOIN users u ON cp.user_id = u.user_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                "LEFT JOIN resumes r ON a.resume_id = r.resume_id " +
                "WHERE hp.user_id = ? " +
                "ORDER BY a.applied_date DESC";

            statement = con.prepareStatement(sql);

            statement.setInt(1, userId);

            result = statement.executeQuery();


writer.println("""
    <style>
    .applications-container {
        width: 100%;
        font-family: Arial, sans-serif;
        color: #F4F4ED;
    }

    .applications-heading {
        margin-bottom: 24px;
    }

    .applications-heading h3 {
        margin: 0 0 8px;
        font-size: 23px;
        font-weight: 700;
        color: #9DF700;
    }

    .applications-heading p {
        margin: 0;
        color: #B8BDB8;
        font-size: 13px;
        line-height: 1.6;
    }

    .application-table-wrapper {
        width: 100%;
        overflow-x: auto;
        background: #171c18;
        border: 1px solid rgba(225,240,225,.13);
        border-radius: 14px;
        box-shadow: 0 8px 25px rgba(0,0,0,.15);
    }

    .application-table {
        width: 100%;
        min-width: 1100px;
        border-collapse: collapse;
    }

    .application-table th {
        background: #202820;
        color: #9DF700;
        padding: 16px 13px;
        text-align: left;
        font-size: 11px;
        font-weight: 700;
        letter-spacing: .5px;
        text-transform: uppercase;
        white-space: nowrap;
    }

    .application-table td {
        padding: 16px 13px;
        border-top: 1px solid rgba(225,240,225,.09);
        color: #E4EAE3;
        font-size: 13px;
        vertical-align: middle;
        line-height: 1.6;
    }

    .application-table tbody tr {
        transition: background .2s ease;
    }

    .application-table tbody tr:hover {
        background: #202820;
    }

    .candidate-name {
        font-weight: 700;
        color: #F4F4ED;
        margin-bottom: 5px;
    }

    .candidate-email {
        color: #B8BDB8;
        font-size: 12px;
        overflow-wrap: anywhere;
    }

    .status-badge {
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

    .resume-btn {
        display: inline-block;
        background: #9DF700;
        color: #101310;
        text-decoration: none;
        padding: 9px 12px;
        border: none;
        border-radius: 7px;
        font-size: 11px;
        font-weight: 700;
        white-space: nowrap;
        cursor: pointer;
        transition: .2s ease;
    }

    .resume-btn:hover {
        background: #b5ff38;
        transform: translateY(-1px);
    }

    .resume-missing {
        color: #B8BDB8;
        font-size: 12px;
    }

    .schedule-interview-btn {
        display: inline-block;
        background: #202820;
        color: #9DF700;
        border: 1px solid rgba(157,247,0,.35);
        padding: 9px 12px;
        border-radius: 7px;
        font-size: 11px;
        font-weight: 700;
        white-space: nowrap;
        cursor: pointer;
        transition: .2s ease;
    }

    .schedule-interview-btn:hover {
        background: #9DF700;
        color: #101310;
        transform: translateY(-1px);
    }

    .empty-applications {
        text-align: center;
        padding: 60px 20px;
        background: #171c18;
        border: 1px dashed rgba(157,247,0,.3);
        border-radius: 14px;
    }

    .empty-applications h3 {
        color: #9DF700;
        margin: 0 0 10px;
        font-size: 19px;
    }

    .empty-applications p {
        color: #B8BDB8;
        font-size: 13px;
        line-height: 1.6;
    }

    /* Resume Preview Popup */

    .resume-modal {
        display: none;
        position: fixed;
        z-index: 9999;
        inset: 0;
        background: rgba(0,0,0,.78);
        align-items: center;
        justify-content: center;
        padding: 20px;
        backdrop-filter: blur(5px);
    }

    .resume-modal-content {
        background: #171c18;
        border: 1px solid rgba(157,247,0,.2);
        width: 90%;
        max-width: 950px;
        height: 90vh;
        border-radius: 15px;
        overflow: hidden;
        display: flex;
        flex-direction: column;
        box-shadow: 0 15px 50px rgba(0,0,0,.5);
    }

    .resume-modal-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 16px 20px;
        background: #202820;
        color: #9DF700;
        border-bottom: 1px solid rgba(225,240,225,.1);
    }

    .resume-modal-header h3 {
        margin: 0;
        font-size: 17px;
    }

    .resume-close {
        background: transparent;
        border: none;
        color: #9DF700;
        font-size: 27px;
        cursor: pointer;
        transition: .2s ease;
    }

    .resume-close:hover {
        color: white;
        transform: scale(1.1);
    }

    .resume-modal-body {
        flex: 1;
        min-height: 0;
        background: #101310;
    }

    .resume-modal-body iframe {
        width: 100%;
        height: 100%;
        border: none;
        background: white;
    }

    .resume-modal-footer {
        padding: 13px 20px;
        display: flex;
        justify-content: flex-end;
        gap: 10px;
        background: #171c18;
        border-top: 1px solid rgba(225,240,225,.1);
    }

    .resume-download-btn {
        background: #9DF700;
        color: #101310;
        text-decoration: none;
        padding: 10px 16px;
        border-radius: 7px;
        font-size: 12px;
        font-weight: 700;
        transition: .2s ease;
    }

    .resume-download-btn:hover {
        background: #b5ff38;
    }

    @media(max-width:768px) {
        .applications-heading h3 {
            font-size: 20px;
        }

        .application-table {
            min-width: 1000px;
        }

        .resume-modal-content {
            width: 100%;
            height: 92vh;
        }
    }

    @media(max-width:480px) {
        .applications-heading {
            margin-bottom: 18px;
        }

        .resume-modal {
            padding: 8px;
        }

        .resume-modal-content {
            height: 94vh;
        }
    }
    </style>
    """);


            writer.println("<div class='applications-container'>");

            writer.println("""
                <div class='applications-heading'>
                    <h3>Candidate Applications</h3>
                    <p>Review candidates who applied for your job vacancies.</p>
                </div>
                """);

            if (!result.isBeforeFirst()) {

                writer.println("""
                    <div class='empty-applications'>
                        <h3>No Applications Yet</h3>
                        <p>Candidate applications will appear here when someone applies for your jobs.</p>
                    </div>
                    """);

            } else {

                writer.println("""
                    <div class='application-table-wrapper'>
                    <table class='application-table'>

                    <thead>
                    <tr>
                        <th>Candidate</th>
                        <th>Job Title</th>
                        <th>Qualification</th>
                        <th>Experience</th>
                        <th>Applied Date</th>
                        <th>Resume</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>
                    """);

                while (result.next()) {

                    // APPLICATION ID

                    int applicationId =
                        result.getInt("application_id");

                    String name =
                        result.getString("full_name");

                    String email =
                        result.getString("email");

                    String jobTitle =
                        result.getString("job_title");

                    String qualification =
                        result.getString("qualification");

                    String specialization =
                        result.getString("specialization");

                    String experience =
                        result.getString("experience_years");

                    String appliedDate =
                        result.getString("applied_date");

                    String status =
                        result.getString("application_status");

                    int resumeId =
                        result.getInt("resume_id");

                    boolean hasResume = !result.wasNull();

                    int jobId =
                        result.getInt("job_id");

                    if (qualification == null) qualification = "-";
                    if (specialization == null) specialization = "";
                    if (experience == null) experience = "0";
                    if (status == null) status = "APPLIED";

                    writer.println("<tr>");

                    // CANDIDATE DETAILS

                    writer.println("<td>");

                    writer.println(
                        "<div class='candidate-name'>" +
                        escapeHTML(name) + "</div>"
                    );

                    writer.println(
                        "<div class='candidate-email'>" +
                        escapeHTML(email) + "</div>"
                    );

                    writer.println("</td>");

                    // JOB TITLE

                    writer.println(
                        "<td>" + escapeHTML(jobTitle) + "</td>"
                    );

                    // QUALIFICATION

                    writer.println(
                        "<td>" +
                        escapeHTML(qualification) + "<br>" +
                        escapeHTML(specialization) +
                        "</td>"
                    );

                    // EXPERIENCE

                    writer.println(
                        "<td>" +
                        escapeHTML(experience) + " years</td>"
                    );

                    // APPLIED DATE

                    writer.println(
                        "<td>" +
                        escapeHTML(appliedDate) + "</td>"
                    );

                    // RESUME BUTTONS

                    writer.println("<td>");

                    if (hasResume) {

                        writer.println(
                            "<button type='button' class='resume-btn' " +
                            "onclick='openResume(" + resumeId + ")'>" +
                            "&#128196; View PDF</button>"
                        );

                        writer.println(
                            "<button type='button' class='resume-btn' " +
                            "style='margin-top:6px;background:#245f3c;' " +
                            "onclick='openAIScreening(" + resumeId + "," + jobId + ")'>" +
                            "&#129302; AI Screening</button>"
                        );

                    } else {

                        writer.println(
                            "<span class='resume-missing'>" +
                            "Not Uploaded</span>"
                        );

                    }

                    writer.println("</td>");

                    // APPLICATION STATUS

                    writer.println(
                        "<td><span class='status-badge'>" +
                        escapeHTML(status) +
                        "</span></td>"
                    );

                    // SCHEDULE INTERVIEW BUTTON

                    writer.println("<td>");

                    writer.println(
                        "<button type='button' " +
                        "class='schedule-interview-btn' " +
                        "onclick='scheduleInterviewForCandidate(" +
                        applicationId + ")'>" +
                        "&#128197; Schedule Interview</button>"
                    );

                    writer.println("</td>");

                    writer.println("</tr>");
                }

                writer.println("</tbody></table></div>");
            }

            writer.println("</div>");

            // RESUME PREVIEW MODAL

            writer.println("""
                <div class="resume-modal" id="resumeModal">
                    <div class="resume-modal-content">

                        <div class="resume-modal-header">
                            <h3>Candidate Resume</h3>
                            <button class="resume-close"
                                    onclick="closeResume()">&times;</button>
                        </div>

                        <div class="resume-modal-body">
                            <iframe id="resumeFrame"></iframe>
                        </div>

                        <div class="resume-modal-footer">
                            <a id="downloadResume"
                               class="resume-download-btn"
                               href="#">
                               &#11015; Download Resume
                            </a>
                        </div>

                    </div>
                </div>

                <script>
                    function openResume(resumeId) {

                        let previewUrl =
                            'ResumeScreening?resume_id=' + resumeId;

                        document.getElementById('resumeFrame').src =
                            previewUrl;

                        document.getElementById('downloadResume').href =
                            previewUrl + '&download=true';

                        document.getElementById('resumeModal').style.display =
                            'flex';
                    }

                    function closeResume() {

                        document.getElementById('resumeModal').style.display =
                            'none';

                        document.getElementById('resumeFrame').src = '';
                    }

                    document.getElementById('resumeModal')
                        .addEventListener('click', function(event) {

                            if (event.target === this) {
                                closeResume();
                            }
                        });
                </script>
                """);

        } catch (Exception e) {

            e.printStackTrace();

            writer.println(
                "<h3>Unable to load applications. Please try again.</h3>"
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
