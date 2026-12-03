
package jobs;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;


import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)

public class ViewJobs extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
    ResultSet res = null;
    PrintWriter writer = null;

    // =========================================
    // DATABASE CONNECTION
    // =========================================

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

    // =========================================
    // GET JOBS
    // =========================================

    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        writer = resp.getWriter();

        try {

            if (con == null || con.isClosed()) {

                writer.println("<p>Database connection failed!</p>");
                return;

            }

            HttpSession session = req.getSession(false);

            if (session == null ||
                session.getAttribute("user_id") == null) {

                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                writer.println("<p>Please login first.</p>");
                return;

            }

            String role = (String) session.getAttribute("role");

            if (!"HR".equals(role) && !"CANDIDATE".equals(role)) {

                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                writer.println("<p>Access Denied!</p>");
                return;

            }

            int userId = (Integer) session.getAttribute("user_id");

            // =========================================
            // HR MANAGE JOBS
            // =========================================

            if ("HR".equals(role)) {

                String query =
                    "SELECT j.job_id, j.job_title, j.job_description, " +
                    "j.required_qualification, j.experience_required, " +
                    "j.salary_range, j.job_location, j.job_type, " +
                    "j.job_status, j.posted_date, j.updated_at, " +
                    "(SELECT COUNT(*) FROM applications a " +
                    "WHERE a.job_id = j.job_id) AS applicant_count " +
                    "FROM jobs j " +
                    "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                    "WHERE hp.user_id = ? " +
                    "ORDER BY j.posted_date DESC";

                statement = con.prepareStatement(query);
                statement.setInt(1, userId);

                res = statement.executeQuery();

                displayHRJobs();

            }

            // =========================================
            // CANDIDATE BROWSE JOBS
            // =========================================

            else {

                String query =
                    "SELECT j.job_id, j.job_title, j.job_description, " +
                    "j.required_qualification, j.experience_required, " +
                    "j.salary_range, j.job_location, j.job_type, j.posted_date, " +
                    "a.application_id, a.application_status " +
                    "FROM jobs j " +
                    "JOIN candidate_profiles cp ON cp.user_id = ? " +
                    "LEFT JOIN applications a " +
                    "ON a.job_id = j.job_id " +
                    "AND a.candidate_id = cp.candidate_id " +
                    "WHERE j.job_status = ? " +
                    "ORDER BY j.posted_date DESC";

                statement = con.prepareStatement(query);
                statement.setInt(1, userId);
                statement.setString(2, "OPEN");

                res = statement.executeQuery();

                displayCandidateJobs();

            }

        } catch (SQLException e) {

            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writer.println("<p>Unable to retrieve jobs!</p>");

        } catch (Exception e) {

            e.printStackTrace();
            writer.println("<p>Something went wrong!</p>");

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

    // =========================================
    // HR MANAGE JOBS DESIGN
    // =========================================


    // =========================================
    // HR MANAGE JOBS DESIGN
    // =========================================

    private void displayHRJobs() throws SQLException {

        writer.println("""
            <style>

            .manage-jobs {
                width: 100%;
                padding: 26px;
                background: #171c18;
                border: 1px solid rgba(225,240,225,.13);
                border-radius: 17px;
                font-family: Arial, sans-serif;
                color: #F4F4ED;
                box-sizing: border-box;
                overflow: hidden;
            }

            .manage-top {
                display: flex;
                justify-content: space-between;
                align-items: center;
                flex-wrap: wrap;
                gap: 16px;
                margin-bottom: 25px;
            }

            .manage-top h2 {
                margin: 0;
                font-size: 24px;
                font-weight: 700;
                color: #F4F4ED;
            }

            .manage-top p {
                margin: 8px 0 0;
                color: #B8BDB8;
                font-size: 13px;
                line-height: 1.6;
            }

            .create-job-btn {
                background: #9DF700;
                color: #101310;
                border: none;
                padding: 12px 19px;
                border-radius: 9px;
                cursor: pointer;
                font-size: 13px;
                font-weight: 700;
                transition: .25s ease;
            }

            .create-job-btn:hover {
                background: #B5FF35;
                transform: translateY(-2px);
                box-shadow: 0 6px 18px rgba(157,247,0,.15);
            }

            .job-filters {
                display: grid;
                grid-template-columns: minmax(180px, 1fr) repeat(3, minmax(130px, 170px));
                gap: 11px;
                margin-bottom: 22px;
            }

            .job-filters input,
            .job-filters select {
                width: 100%;
                min-width: 0;
                padding: 12px 13px;
                border: 1px solid rgba(225,240,225,.14);
                border-radius: 9px;
                background: #101310;
                color: #F4F4ED;
                outline: none;
                font-size: 12px;
                box-sizing: border-box;
                transition: .25s ease;
            }

            .job-filters input::placeholder {
                color: #858D84;
            }

            .job-filters input:focus,
            .job-filters select:focus {
                border-color: #9DF700;
                box-shadow: 0 0 0 3px rgba(157,247,0,.09);
            }

            .job-filters select {
                cursor: pointer;
            }

            .job-filters select option {
                background: #171c18;
                color: #F4F4ED;
            }

            .job-table-wrapper {
                width: 100%;
                overflow-x: auto;
                border: 1px solid rgba(225,240,225,.12);
                border-radius: 11px;
                background: #101310;
            }

            .job-table {
                width: 100%;
                border-collapse: collapse;
                min-width: 760px;
                font-size: 13px;
            }

            .job-table th {
                background: #202820;
                color: #B8C5B5;
                text-align: left;
                padding: 16px 13px;
                font-size: 11px;
                font-weight: 700;
                letter-spacing: .5px;
                white-space: nowrap;
                border-bottom: 1px solid rgba(225,240,225,.12);
            }

            .job-table td {
                padding: 16px 13px;
                border-top: 1px solid rgba(225,240,225,.08);
                color: #C2C9C0;
                vertical-align: middle;
            }

            .job-table tbody tr {
                transition: background .2s ease;
            }

            .job-table tbody tr:hover {
                background: rgba(157,247,0,.045);
            }

            .job-title-cell {
                color: #F0F5E9 !important;
                font-weight: 700;
                min-width: 145px;
            }

            .job-id {
                display: block;
                font-size: 11px;
                color: #899489;
                margin-top: 6px;
                font-weight: normal;
            }

            .job-status {
                display: inline-block;
                padding: 6px 12px;
                border-radius: 20px;
                font-size: 10px;
                font-weight: 700;
                letter-spacing: .3px;
                white-space: nowrap;
            }

            .status-open {
                background: rgba(157,247,0,.12);
                color: #B9FF54;
                border: 1px solid rgba(157,247,0,.22);
            }

            .status-closed {
                background: rgba(255,119,119,.10);
                color: #FF9999;
                border: 1px solid rgba(255,119,119,.20);
            }

            .status-other {
                background: rgba(184,189,184,.10);
                color: #B8BDB8;
                border: 1px solid rgba(184,189,184,.15);
            }

            .action-btn {
                border: 1px solid transparent;
                background: transparent;
                font-size: 17px;
                width: 34px;
                height: 34px;
                border-radius: 8px;
                margin-right: 5px;
                cursor: pointer;
                transition: .2s ease;
            }

            .edit-btn {
                color: #9DF700;
            }

            .edit-btn:hover {
                background: rgba(157,247,0,.12);
                border-color: rgba(157,247,0,.20);
            }

            .delete-btn {
                color: #FF8585;
            }

            .delete-btn:hover {
                background: rgba(255,119,119,.12);
                border-color: rgba(255,119,119,.20);
            }

            .action-btn:disabled {
                opacity: .5;
                cursor: not-allowed;
            }

            .jobs-footer {
                display: flex;
                justify-content: space-between;
                align-items: center;
                flex-wrap: wrap;
                gap: 10px;
                padding-top: 18px;
                color: #929B91;
                font-size: 12px;
            }

            .empty-jobs {
                text-align: center;
                padding: 48px 15px;
                margin-top: 15px;
                background: #101310;
                border: 1px dashed rgba(157,247,0,.23);
                border-radius: 12px;
                color: #A8B0A5;
            }

            .empty-jobs h3 {
                color: #DFF5C8;
                margin: 0 0 9px;
                font-size: 18px;
            }

            .empty-jobs p {
                font-size: 13px;
                margin: 0;
                color: #929B91;
            }

            @media(max-width: 850px) {

                .job-filters {
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                }

            }

            @media(max-width: 600px) {

                .manage-jobs {
                    padding: 17px 13px;
                }

                .manage-top {
                    align-items: stretch;
                }

                .manage-top h2 {
                    font-size: 21px;
                }

                .create-job-btn {
                    width: 100%;
                }

                .job-filters {
                    grid-template-columns: 1fr;
                }

                .job-table {
                    min-width: 720px;
                }

            }

            </style>
            """);

        writer.println("<div class='manage-jobs'>");

        writer.println("""
            <div class='manage-top'>

                <div>
                    <h2>Job Management</h2>
                    <p>Monitor, update and manage all your job postings from one place.</p>
                </div>

                <button class='create-job-btn'
                    onclick="openSection('postjob')">
                    + Create New Job
                </button>

            </div>

            <div class='job-filters'>

                <input type='text'
                    id='jobSearch'
                    placeholder='Search job title...'
                    onkeyup='filterJobs()'>

                <select id='statusFilter' onchange='filterJobs()'>
                    <option value='all'>Status: All</option>
                    <option value='open'>Open</option>
                    <option value='closed'>Closed</option>
                </select>

                <select id='typeFilter' onchange='filterJobs()'>
                    <option value='all'>Job Type: All</option>
                    <option value='full time'>Full Time</option>
                    <option value='part time'>Part Time</option>
                    <option value='internship'>Internship</option>
                    <option value='contract'>Contract</option>
                </select>

                <select id='sortFilter' onchange='filterJobs()'>
                    <option value='newest'>Newest to Oldest</option>
                    <option value='oldest'>Oldest to Newest</option>
                    <option value='az'>Title: A-Z</option>
                    <option value='za'>Title: Z-A</option>
                </select>

            </div>
            """);

        writer.println("<div class='job-table-wrapper'>");

        writer.println("""
            <table class='job-table'>

                <thead>
                    <tr>
                        <th>JOB TITLE</th>
                        <th>APPLICANTS</th>
                        <th>AI MATCH AVG</th>
                        <th>STATUS</th>
                        <th>LAST UPDATED</th>
                        <th>ACTIONS</th>
                    </tr>
                </thead>

                <tbody id='jobTableBody'>
            """);

        int count = 0;

        while (res.next()) {

            count++;

            int jobId = res.getInt("job_id");

            String title = res.getString("job_title");
            String description = res.getString("job_description");
            String qualification = res.getString("required_qualification");
            String experience = res.getString("experience_required");
            String salary = res.getString("salary_range");
            String location = res.getString("job_location");

            String type = res.getString("job_type");
            String status = res.getString("job_status");

            String postedDate = res.getString("posted_date");
            String updatedDate = res.getString("updated_at");

            int applicants = res.getInt("applicant_count");

            String statusClass = "status-other";

            if ("OPEN".equalsIgnoreCase(status)) {
                statusClass = "status-open";
            } else if ("CLOSED".equalsIgnoreCase(status)) {
                statusClass = "status-closed";
            }

            String safeTitle = escapeHtml(title);
            String safeDescription = escapeHtml(description);
            String safeQualification = escapeHtml(qualification);
            String safeExperience = escapeHtml(experience);
            String safeSalary = escapeHtml(salary);
            String safeLocation = escapeHtml(location);

            String safeType = escapeHtml(type);
            String safeStatus = escapeHtml(status);
            String safeDate = escapeHtml(postedDate);
            String safeUpdatedDate = escapeHtml(updatedDate);

            writer.println(
                "<tr class='job-row' " +
                "data-title='" + safeTitle.toLowerCase() + "' " +
                "data-type='" + safeType.toLowerCase() + "' " +
                "data-status='" + safeStatus.toLowerCase() + "' " +
                "data-date='" + safeDate + "' " +
                "data-description='" + safeDescription + "' " +
                "data-qualification='" + safeQualification + "' " +
                "data-experience='" + safeExperience + "' " +
                "data-salary='" + safeSalary + "' " +
                "data-location='" + safeLocation + "'>"
            );

            writer.println(
                "<td class='job-title-cell'>" +
                safeTitle +
                "<span class='job-id'>Job ID: " + jobId + "</span>" +
                "</td>"
            );

            writer.println("<td>" + applicants + "</td>");
            writer.println("<td>—</td>");

            writer.println(
                "<td><span class='job-status " + statusClass + "'>" +
                safeStatus + "</span></td>"
            );

            writer.println("<td>" + safeUpdatedDate + "</td>");

            writer.println(
                "<td>" +

                "<button class='action-btn edit-btn' " +
                "type='button' " +
                "data-job-id='" + jobId + "' " +
                "data-title='" + safeTitle + "' " +
                "data-description='" + safeDescription + "' " +
                "data-qualification='" + safeQualification + "' " +
                "data-experience='" + safeExperience + "' " +
                "data-salary='" + safeSalary + "' " +
                "data-location='" + safeLocation + "' " +
                "data-type='" + safeType + "' " +
                "data-status='" + safeStatus + "' " +
                "onclick='editJob(this)' " +
                "title='Edit Job'>" +
                "&#9998;</button>" +

                "<button class='action-btn delete-btn' " +
                "type='button' " +
                "onclick='deleteJob(" + jobId + ")' " +
                "title='Delete Job'>" +
                "&#128465;</button>" +

                "</td>"
            );

            writer.println("</tr>");
        }

        writer.println("</tbody></table></div>");

        if (count == 0) {

            writer.println("""
                <div class='empty-jobs' id='emptyJobs'>
                    <h3>No Jobs Posted Yet</h3>
                    <p>Your posted job vacancies will appear here.</p>
                </div>
                """);

        } else {

            writer.println(
                "<div class='jobs-footer'>" +
                "<span id='jobCount'>Showing " + count +
                " job(s)</span>" +
                "<span>Total Jobs: " + count + "</span>" +
                "</div>"
            );

        }

        writer.println("</div>");
    }


    // =========================================
    // CANDIDATE BROWSE JOBS DESIGN
    // =========================================


private void displayCandidateJobs() throws SQLException {

    writer.println("""
        <style>

        .candidate-jobs {
            width:100%;
            font-family:Arial,sans-serif;
            color:#F4F4ED;
            box-sizing:border-box;
        }

        .candidate-jobs-header {
            background:linear-gradient(135deg,#003500,#172b17);
            border:1px solid rgba(157,247,0,.2);
            border-radius:16px;
            padding:25px;
            margin-bottom:22px;
        }

        .candidate-jobs-header h2 {
            color:#9DF700;
            font-size:24px;
            margin:0 0 9px;
        }

        .candidate-jobs-header p {
            color:#B8BDB8;
            font-size:13px;
            line-height:1.6;
            margin:0;
        }

        .candidate-job-filters {
            display:grid;
            grid-template-columns:minmax(180px,1fr) minmax(140px,190px) minmax(150px,190px);
            gap:11px;
            margin-bottom:22px;
        }

        .candidate-job-filters input,
        .candidate-job-filters select {
            width:100%;
            min-width:0;
            padding:12px 13px;
            border:1px solid rgba(225,240,225,.14);
            border-radius:9px;
            background:#171c18;
            color:#F4F4ED;
            font-size:12px;
            outline:none;
            box-sizing:border-box;
            transition:.25s ease;
        }

        .candidate-job-filters input::placeholder {
            color:#858D84;
        }

        .candidate-job-filters input:focus,
        .candidate-job-filters select:focus {
            border-color:#9DF700;
            box-shadow:0 0 0 3px rgba(157,247,0,.09);
        }

        .candidate-job-filters select {
            cursor:pointer;
        }

        .candidate-job-filters select option {
            background:#171c18;
            color:#F4F4ED;
        }

        .candidate-job-card {
            background:#171c18;
            border:1px solid rgba(225,240,225,.13);
            border-radius:14px;
            padding:22px;
            margin-bottom:16px;
            transition:all .25s ease;
            box-sizing:border-box;
        }

        .candidate-job-card:hover {
            border-color:rgba(157,247,0,.4);
            transform:translateY(-2px);
            box-shadow:0 8px 24px rgba(0,0,0,.16);
        }

        .candidate-job-card h3 {
            color:#F4F4ED;
            margin:0 0 14px;
            font-size:19px;
            line-height:1.4;
        }

        .candidate-job-meta {
            display:flex;
            flex-wrap:wrap;
            gap:9px;
            margin-bottom:17px;
        }

        .candidate-job-meta span {
            background:rgba(157,247,0,.09);
            color:#B9FF54;
            border:1px solid rgba(157,247,0,.17);
            padding:7px 11px;
            border-radius:20px;
            font-size:11px;
        }

        .candidate-job-description {
            color:#B8BDB8;
            font-size:13px;
            line-height:1.75;
            margin-bottom:19px;
            overflow-wrap:anywhere;
        }

        .candidate-job-details {
            display:grid;
            grid-template-columns:repeat(2,minmax(0,1fr));
            gap:13px;
            padding:17px;
            background:#101310;
            border:1px solid rgba(225,240,225,.09);
            border-radius:10px;
            font-size:12px;
            margin-bottom:19px;
        }

        .candidate-job-details div {
            color:#B8BDB8;
            line-height:1.6;
            overflow-wrap:anywhere;
        }

        .candidate-job-details b {
            color:#9DF700;
            font-weight:600;
        }

        .candidate-job-footer {
            display:flex;
            justify-content:space-between;
            align-items:flex-end;
            flex-wrap:wrap;
            gap:15px;
            border-top:1px solid rgba(225,240,225,.1);
            padding-top:17px;
        }

        .candidate-job-date {
            color:#929B91;
            font-size:11px;
            padding-top:10px;
        }

        .candidate-job-footer form {
            display:flex;
            flex-direction:column;
            align-items:flex-start;
            gap:9px;
            margin:0;
        }

        .resume-upload-label {
            display:block;
            color:#B8BDB8;
            font-size:11px;
            font-weight:600;
            margin-bottom:7px;
        }

        .resume-upload-input {
            max-width:240px;
            width:100%;
            font-size:11px;
            color:#B8BDB8;
        }

        .resume-upload-input::file-selector-button {
            background:#202820;
            color:#9DF700;
            border:1px solid rgba(157,247,0,.2);
            padding:8px 11px;
            border-radius:7px;
            margin-right:9px;
            cursor:pointer;
        }

        .apply-job-btn {
            background:#9DF700;
            color:#101310;
            border:none;
            padding:11px 22px;
            border-radius:8px;
            font-size:12px;
            font-weight:700;
            cursor:pointer;
            transition:.25s ease;
        }

        .apply-job-btn:hover {
            background:#B5FF35;
            transform:translateY(-2px);
            box-shadow:0 5px 15px rgba(157,247,0,.13);
        }

        .applied-job-btn {
            background:rgba(157,247,0,.1);
            color:#B9FF54;
            border:1px solid rgba(157,247,0,.2);
            padding:11px 22px;
            border-radius:8px;
            font-size:12px;
            font-weight:700;
            cursor:not-allowed;
        }

        .candidate-empty-jobs {
            text-align:center;
            padding:55px 20px;
            background:#171c18;
            border:1px dashed rgba(157,247,0,.25);
            border-radius:14px;
            color:#B8BDB8;
        }

        .candidate-empty-jobs h3 {
            color:#9DF700;
            font-size:19px;
            margin:0 0 10px;
        }

        .candidate-empty-jobs p {
            color:#929B91;
            font-size:13px;
            margin:0;
        }

        .candidate-job-count {
            color:#929B91;
            font-size:12px;
            margin-top:18px;
        }

        @media(max-width:850px) {

            .candidate-job-filters {
                grid-template-columns:repeat(2,minmax(0,1fr));
            }

            .candidate-job-filters input {
                grid-column:1/-1;
            }

        }

        @media(max-width:600px) {

            .candidate-jobs-header {
                padding:19px;
            }

            .candidate-jobs-header h2 {
                font-size:21px;
            }

            .candidate-job-filters {
                grid-template-columns:1fr;
            }

            .candidate-job-filters input {
                grid-column:auto;
            }

            .candidate-job-card {
                padding:16px;
            }

            .candidate-job-card h3 {
                font-size:17px;
            }

            .candidate-job-details {
                grid-template-columns:1fr;
                padding:14px;
            }

            .candidate-job-footer {
                align-items:stretch;
            }

            .candidate-job-footer form {
                width:100%;
            }

            .resume-upload-input {
                max-width:100%;
            }

            .apply-job-btn,
            .applied-job-btn {
                width:100%;
            }

        }

        </style>
        """);

    writer.println("<div class='candidate-jobs'>");

    writer.println("""
        <div class='candidate-jobs-header'>
            <h2>💼 Browse Available Jobs</h2>
            <p>Explore opportunities, discover your next career move and apply for jobs that match your skills.</p>
        </div>

        <div class='candidate-job-filters'>

            <input type='text'
                id='candidateJobSearch'
                placeholder='Search title, location or skills...'
                onkeyup='filterCandidateJobs()'>

            <select id='candidateTypeFilter'
                onchange='filterCandidateJobs()'>

                <option value='all'>All Job Types</option>
                <option value='full time'>Full Time</option>
                <option value='part time'>Part Time</option>
                <option value='internship'>Internship</option>
                <option value='contract'>Contract</option>

            </select>

            <select id='candidateSortFilter'
                onchange='filterCandidateJobs()'>

                <option value='newest'>Newest to Oldest</option>
                <option value='oldest'>Oldest to Newest</option>
                <option value='az'>Title: A-Z</option>
                <option value='za'>Title: Z-A</option>

            </select>

        </div>

        <div id='candidateJobList'>
        """);

    int count = 0;

    while (res.next()) {

        count++;

        int jobId = res.getInt("job_id");

        String title = res.getString("job_title");
        String description = res.getString("job_description");
        String qualification = res.getString("required_qualification");
        String experience = res.getString("experience_required");
        String salary = res.getString("salary_range");
        String location = res.getString("job_location");
        String type = res.getString("job_type");
        String postedDate = res.getString("posted_date");

        String applicationStatus = res.getString("application_status");

        boolean alreadyApplied = applicationStatus != null;

        String safeTitle = escapeHtml(title);
        String safeDescription = escapeHtml(description);
        String safeQualification = escapeHtml(qualification);
        String safeExperience = escapeHtml(experience);
        String safeSalary = escapeHtml(salary);
        String safeLocation = escapeHtml(location);
        String safeType = escapeHtml(type);
        String safeDate = escapeHtml(postedDate);

        writer.println(
            "<div class='candidate-job-card' " +
            "data-title='" + safeTitle.toLowerCase() + "' " +
            "data-location='" + safeLocation.toLowerCase() + "' " +
            "data-description='" + safeDescription.toLowerCase() + "' " +
            "data-type='" + safeType.toLowerCase() + "' " +
            "data-date='" + safeDate + "'>"
        );

        writer.println("<h3>" + safeTitle + "</h3>");

        writer.println(
            "<div class='candidate-job-meta'>" +
            "<span>Job ID: " + jobId + "</span>" +
            "<span>" + safeType + "</span>" +
            "<span>📍 " + safeLocation + "</span>" +
            "</div>"
        );

        writer.println(
            "<div class='candidate-job-description'>" +
            safeDescription + "</div>"
        );

        writer.println("<div class='candidate-job-details'>");

        writer.println(
            "<div><b>🎓 Qualification:</b> " +
            safeQualification + "</div>"
        );

        writer.println(
            "<div><b>💼 Experience:</b> " +
            safeExperience + "</div>"
        );

        writer.println(
            "<div><b>💰 Salary:</b> " +
            safeSalary + "</div>"
        );

        writer.println(
            "<div><b>📍 Location:</b> " +
            safeLocation + "</div>"
        );

        writer.println("</div>");

        writer.println("<div class='candidate-job-footer'>");

        writer.println(
            "<span class='candidate-job-date'>🕒 Posted: " +
            safeDate + "</span>"
        );

        if (alreadyApplied) {

            writer.println("""
                <button class='applied-job-btn' disabled>
                    ✓ Already Applied
                </button>
                """);

        } else {

            writer.println(
                "<form onsubmit='applyForJob(event)' " +
                "enctype='multipart/form-data'>" +

                "<input type='hidden' name='job_id' value='" +
                jobId + "'>" +

                "<div>" +

                "<label class='resume-upload-label'>" +
                "📄 Upload Resume (PDF)" +
                "</label>" +

                "<input type='file' name='resume' " +
                "accept='.pdf,application/pdf' required " +
                "class='resume-upload-input'>" +

                "</div>" +

                "<button type='submit' class='apply-job-btn'>" +
                "Apply Now →</button>" +

                "</form>"
            );

        }

        writer.println("</div>");
        writer.println("</div>");

    }

    if (count == 0) {

        writer.println("""
            <div class='candidate-empty-jobs'>
                <h3>📭 No Jobs Available</h3>
                <p>There are currently no open job vacancies. Please check again later.</p>
            </div>
            """);

    }

    writer.println("</div>");

    writer.println(
        "<p class='candidate-job-count'>" +
        "Showing " + count + " available job(s)" +
        "</p>"
    );

    writer.println("</div>");
}


    // =========================================
    // APPLY FOR JOB WITH RESUME UPLOAD
    // =========================================

    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"CANDIDATE".equals(session.getAttribute("role"))) {

            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.println("<p>Please login as Candidate.</p>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        Connection uploadCon = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        Path savedFile = null;

        boolean committed = false;

        try {

            // =========================================
            // GET JOB ID
            // =========================================

            String jobIdValue = req.getParameter("job_id");

            if (jobIdValue == null || jobIdValue.trim().isEmpty()) {
                out.println("<p>Invalid job selection.</p>");
                return;
            }

            int jobId = Integer.parseInt(jobIdValue);

            // =========================================
            // GET RESUME FILE
            // =========================================

            Part resumePart = req.getPart("resume");

            if (resumePart == null || resumePart.getSize() == 0) {
                out.println("<p>Please select your resume PDF.</p>");
                return;
            }

            if (resumePart.getSize() > 5 * 1024 * 1024) {
                out.println("<p>Resume size must not exceed 5 MB.</p>");
                return;
            }

            String originalName = resumePart.getSubmittedFileName();

            if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {

                out.println("<p>Only PDF resumes are allowed.</p>");
                return;
            }

            // Remove any path information from uploaded filename

            originalName = originalName.replace("\\", "/");

            originalName =
                originalName.substring(originalName.lastIndexOf("/") + 1);

            // =========================================
            // VERIFY PDF HEADER
            // =========================================

            byte[] header;

            try (InputStream input = resumePart.getInputStream()) {
                header = input.readNBytes(5);
            }

            if (header.length != 5 ||
                header[0] != '%' ||
                header[1] != 'P' ||
                header[2] != 'D' ||
                header[3] != 'F' ||
                header[4] != '-') {

                out.println("<p>Invalid PDF file. Please select a valid PDF.</p>");
                return;
            }

            // =========================================
            // CREATE DATABASE CONNECTION
            // =========================================

            Class.forName("com.mysql.cj.jdbc.Driver");

            uploadCon = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ai_recruitment",
                "root",
                "Adhil@04102005"
            );

            uploadCon.setAutoCommit(false);

            // =========================================
            // GET CANDIDATE ID
            // =========================================

            String candidateSql =
                "SELECT candidate_id FROM candidate_profiles " +
                "WHERE user_id = ?";

            ps = uploadCon.prepareStatement(candidateSql);

            ps.setInt(1, userId);

            rs = ps.executeQuery();

            if (!rs.next()) {
                throw new SQLException("Candidate profile not found.");
            }

            int candidateId = rs.getInt("candidate_id");

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // =========================================
            // CHECK WHETHER JOB IS OPEN
            // =========================================

            String jobSql =
                "SELECT job_id FROM jobs " +
                "WHERE job_id = ? AND job_status = 'OPEN'";

            ps = uploadCon.prepareStatement(jobSql);

            ps.setInt(1, jobId);

            rs = ps.executeQuery();

            if (!rs.next()) {
                out.println("<p>This job is no longer available.</p>");
                return;
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // =========================================
            // CHECK EXISTING APPLICATION
            // =========================================

            String checkSql =
                "SELECT application_id FROM applications " +
                "WHERE candidate_id = ? AND job_id = ?";

            ps = uploadCon.prepareStatement(checkSql);

            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);

            rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<p>You have already applied for this job.</p>");
                return;
            }

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // =========================================
            // SAVE PDF FILE
            // =========================================

            Path uploadFolder =
                Paths.get("C:\\AIRecruitmentUploads");

            Files.createDirectories(uploadFolder);

            String storedFileName =
                UUID.randomUUID().toString() + ".pdf";

            savedFile = uploadFolder.resolve(storedFileName);

            try (InputStream input = resumePart.getInputStream()) {
                Files.copy(input, savedFile);
            }

            String filePath = savedFile.toAbsolutePath().toString();

         // =========================================
         // EXTRACT TEXT FROM PDF
         // =========================================

         String extractedText = "";

         try (PDDocument document = PDDocument.load(savedFile.toFile())) {

             PDFTextStripper stripper = new PDFTextStripper();

             extractedText = stripper.getText(document);

             extractedText = extractedText.trim();
         }
         
            // =========================================
            // INSERT RESUME DETAILS
            // =========================================

         String resumeSql =
        		    "INSERT INTO resumes " +
        		    "(candidate_id, file_name, file_path, extracted_text) " +
        		    "VALUES (?, ?, ?, ?)";

        		ps = uploadCon.prepareStatement(
        		    resumeSql,
        		    Statement.RETURN_GENERATED_KEYS
        		);

        		ps.setInt(1, candidateId);
        		ps.setString(2, originalName);
        		ps.setString(3, filePath);
        		ps.setString(4, extractedText);

        		int resumeRows = ps.executeUpdate();

            if (resumeRows == 0) {
                throw new SQLException("Resume details could not be saved.");
            }

            rs = ps.getGeneratedKeys();

            if (!rs.next()) {
                throw new SQLException("Resume ID could not be generated.");
            }

            int resumeId = rs.getInt(1);

            rs.close();
            rs = null;

            ps.close();
            ps = null;

            // =========================================
            // INSERT APPLICATION WITH RESUME ID
            // =========================================

            String applicationSql =
                "INSERT INTO applications " +
                "(candidate_id, job_id, resume_id, application_status) " +
                "VALUES (?, ?, ?, ?)";

            ps = uploadCon.prepareStatement(applicationSql);

            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            ps.setInt(3, resumeId);
            ps.setString(4, "APPLIED");

            int applicationRows = ps.executeUpdate();

            if (applicationRows == 0) {
                throw new SQLException("Application could not be saved.");
            }

            // =========================================
            // COMMIT DATABASE TRANSACTION
            // =========================================

            uploadCon.commit();

            committed = true;

            out.println("""
                <div style='padding:20px;
                            background:#e7f5e9;
                            border-radius:10px;
                            text-align:center;'>

                    <h3 style='color:#17633b;'>
                        Application Submitted Successfully!
                    </h3>

                    <p>Your resume and job application have been saved.</p>

                </div>
                """);

        } catch (Exception e) {

            e.printStackTrace();

            if (uploadCon != null) {
                try {
                    uploadCon.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            // Delete uploaded file if database save failed

            if (savedFile != null && !committed) {

                try {
                    Files.deleteIfExists(savedFile);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }

            if (e instanceof SQLException &&
                "23000".equals(((SQLException) e).getSQLState())) {

                out.println("<p>You have already applied for this job.</p>");

            } else {

                out.println(
                    "<p>Unable to submit application. Please try again.</p>"
                );

            }

        } finally {

            try {

                if (rs != null) {
                    rs.close();
                }

                if (ps != null) {
                    ps.close();
                }

                if (uploadCon != null) {
                    uploadCon.setAutoCommit(true);
                    uploadCon.close();
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // =========================================
    // HTML ESCAPING
    // =========================================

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

    // =========================================
    // DESTROY
    // =========================================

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
