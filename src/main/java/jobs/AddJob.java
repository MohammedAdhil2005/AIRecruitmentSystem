
package jobs;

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

public class AddJob extends HttpServlet {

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

        writer = resp.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            writer.println("<p>Please login as HR.</p>");
            return;
        }

        writer.println("""
            <style>

                .add-job-container {
                    max-width: 900px;
                    margin: 12px auto 35px;
                    padding: 32px;
                    background: #171c18;
                    border: 1px solid rgba(225,240,225,.13);
                    border-radius: 18px;
                    box-shadow: 0 12px 40px rgba(0,0,0,.22);
                    font-family: Arial, sans-serif;
                    color: #F4F4ED;
                    box-sizing: border-box;
                    position: relative;
                    overflow: hidden;
                }

                .add-job-container::before {
                    content: "";
                    position: absolute;
                    top: 0;
                    left: 0;
                    width: 100%;
                    height: 3px;
                    background: linear-gradient(
                        90deg,
                        #9DF700,
                        #003500,
                        #9DF700
                    );
                }

                .add-job-header {
                    margin-bottom: 28px;
                }

                .add-job-heading {
                    display: flex;
                    align-items: center;
                    gap: 14px;
                    margin-bottom: 10px;
                }

                .add-job-icon {
                    width: 48px;
                    height: 48px;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    background: rgba(157,247,0,.10);
                    border: 1px solid rgba(157,247,0,.20);
                    border-radius: 13px;
                    font-size: 23px;
                }

                .add-job-container h3 {
                    color: #F4F4ED;
                    font-size: 24px;
                    margin: 0;
                    font-weight: 700;
                }

                .add-job-container .form-description {
                    color: #B8BDB8;
                    font-size: 14px;
                    line-height: 1.7;
                    margin: 0;
                }

                .add-job-divider {
                    height: 1px;
                    background: rgba(225,240,225,.10);
                    margin: 22px 0;
                }

                .add-job-form-grid {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                    gap: 20px;
                }

                .add-job-field {
                    min-width: 0;
                }

                .add-job-field.full-width {
                    grid-column: 1 / -1;
                }

                .add-job-container label {
                    display: block;
                    margin-bottom: 9px;
                    color: #E3E9DF;
                    font-size: 13px;
                    font-weight: 600;
                }

                .add-job-container label span {
                    color: #9DF700;
                    margin-left: 3px;
                }

                .add-job-container input,
                .add-job-container textarea,
                .add-job-container select {
                    width: 100%;
                    padding: 13px 15px;
                    border: 1px solid rgba(225,240,225,.15);
                    border-radius: 9px;
                    background: #101310;
                    color: #F4F4ED;
                    font-size: 14px;
                    outline: none;
                    box-sizing: border-box;
                    font-family: Arial, sans-serif;
                    transition: .25s ease;
                }

                .add-job-container input::placeholder,
                .add-job-container textarea::placeholder {
                    color: #777F77;
                }

                .add-job-container input:focus,
                .add-job-container textarea:focus,
                .add-job-container select:focus {
                    border-color: #9DF700;
                    box-shadow: 0 0 0 3px rgba(157,247,0,.10);
                }

                .add-job-container textarea {
                    min-height: 145px;
                    resize: vertical;
                    line-height: 1.6;
                }

                .add-job-container select {
                    cursor: pointer;
                }

                .add-job-container select option {
                    background: #171c18;
                    color: #F4F4ED;
                }

                .add-job-footer {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    gap: 15px;
                    margin-top: 27px;
                    padding-top: 22px;
                    border-top: 1px solid rgba(225,240,225,.10);
                }

                .add-job-note {
                    color: #929B91;
                    font-size: 12px;
                    line-height: 1.6;
                }

                .add-job-container button {
                    min-width: 175px;
                    padding: 14px 23px;
                    background: #9DF700;
                    color: #101310;
                    border: none;
                    border-radius: 9px;
                    font-size: 14px;
                    font-weight: 700;
                    cursor: pointer;
                    transition: .25s ease;
                }

                .add-job-container button:hover {
                    background: #B5FF35;
                    transform: translateY(-2px);
                    box-shadow: 0 7px 20px rgba(157,247,0,.17);
                }

                .add-job-container button:active {
                    transform: translateY(0);
                }

                .job-result-message {
                    padding: 18px 20px;
                    border-radius: 11px;
                    margin: 15px 0;
                    font-family: Arial, sans-serif;
                    line-height: 1.6;
                }

                .job-result-message.success {
                    background: rgba(157,247,0,.08);
                    border: 1px solid rgba(157,247,0,.30);
                    color: #C8FF83;
                }

                .job-result-message.error {
                    background: rgba(255,90,90,.08);
                    border: 1px solid rgba(255,119,119,.25);
                    color: #FF9999;
                }

                .job-result-message.warning {
                    background: rgba(255,170,50,.08);
                    border: 1px solid rgba(255,170,50,.25);
                    color: #FFC47A;
                }

                .job-result-message h3 {
                    margin: 0 0 6px;
                    font-size: 18px;
                    color: inherit;
                }

                .job-result-message p {
                    margin: 0;
                    font-size: 13px;
                }

                @media (max-width: 650px) {

                    .add-job-container {
                        margin: 10px 0 25px;
                        padding: 22px 17px;
                    }

                    .add-job-container h3 {
                        font-size: 21px;
                    }

                    .add-job-form-grid {
                        grid-template-columns: 1fr;
                        gap: 17px;
                    }

                    .add-job-field.full-width {
                        grid-column: auto;
                    }

                    .add-job-footer {
                        flex-direction: column;
                        align-items: stretch;
                    }

                    .add-job-container button {
                        width: 100%;
                    }

                }

            </style>

            <div class='add-job-container'>

                <div class='add-job-header'>

                    <div class='add-job-heading'>

                        <div class='add-job-icon'>✦</div>

                        <div>
                            <h3>Post a New Job</h3>
                        </div>

                    </div>

                    <p class='form-description'>
                        Create a new job opportunity and connect with
                        talented candidates. Fill in the details below
                        to publish your vacancy.
                    </p>

                </div>

                <div class='add-job-divider'></div>

                <form id='jobForm'
                      onsubmit='submitJob(event)'
                      method='post'>

                    <div class='add-job-form-grid'>

                        <div class='add-job-field'>

                            <label>Job Title <span>*</span></label>

                            <input type='text'
                                   name='job_title'
                                   placeholder='Example: Java Developer'
                                   required>

                        </div>

                        <div class='add-job-field'>

                            <label>Job Type</label>

                            <select name='job_type'>

                                <option value=''>Select Job Type</option>
                                <option value='Full Time'>Full Time</option>
                                <option value='Part Time'>Part Time</option>
                                <option value='Internship'>Internship</option>
                                <option value='Contract'>Contract</option>

                            </select>

                        </div>

                        <div class='add-job-field full-width'>

                            <label>Job Description <span>*</span></label>

                            <textarea name='job_description'
                                      placeholder='Describe the job responsibilities, required skills and expectations...'
                                      required></textarea>

                        </div>

                        <div class='add-job-field'>

                            <label>Required Qualification</label>

                            <input type='text'
                                   name='required_qualification'
                                   placeholder='Example: BCA, B.Sc, B.E'>

                        </div>

                        <div class='add-job-field'>

                            <label>Experience Required</label>

                            <input type='text'
                                   name='experience_required'
                                   placeholder='Example: Fresher / 1-2 Years'>

                        </div>

                        <div class='add-job-field'>

                            <label>Salary Range</label>

                            <input type='text'
                                   name='salary_range'
                                   placeholder='Example: 2.5 LPA - 4 LPA'>

                        </div>

                        <div class='add-job-field'>

                            <label>Job Location</label>

                            <input type='text'
                                   name='job_location'
                                   placeholder='Example: Coimbatore'>

                        </div>

                    </div>

                    <div class='add-job-footer'>

                        <div class='add-job-note'>
                            <span style='color:#9DF700;'>*</span>
                            Required fields must be completed.
                            <br>
                            Review the details before publishing.
                        </div>

                        <button type='submit'>
                            ✦ &nbsp; Publish Job
                        </button>

                    </div>

                </form>

            </div>
            """);

    }

    @Override
    protected void doPost(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        writer = resp.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            writer.println(
                "<div class='job-result-message error'>" +
                "<h3>Access Denied!</h3>" +
                "<p>Please login as HR.</p>" +
                "</div>"
            );

            return;
        }

        if (con == null) {

            writer.println(
                "<div class='job-result-message error'>" +
                "<h3>Database Error!</h3>" +
                "<p>Database connection failed.</p>" +
                "</div>"
            );

            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        String jobTitle = req.getParameter("job_title");
        String jobDescription = req.getParameter("job_description");
        String qualification = req.getParameter("required_qualification");
        String experience = req.getParameter("experience_required");
        String salary = req.getParameter("salary_range");
        String location = req.getParameter("job_location");
        String jobType = req.getParameter("job_type");

        if (jobTitle == null || jobTitle.trim().isEmpty() ||
            jobDescription == null || jobDescription.trim().isEmpty()) {

            writer.println(
                "<div class='job-result-message warning'>" +
                "<h3>Missing Details!</h3>" +
                "<p>Job title and description are required.</p>" +
                "</div>"
            );

            return;
        }

        try {

            // GET HR PROFILE ID

            String hrQuery =
                "SELECT hr_id FROM hr_profiles WHERE user_id = ?";

            statement = con.prepareStatement(hrQuery);

            statement.setInt(1, userId);

            res = statement.executeQuery();

            if (!res.next()) {

                writer.println(
                    "<div class='job-result-message warning'>" +
                    "<h3>Profile Not Found!</h3>" +
                    "<p>HR profile not found.</p>" +
                    "</div>"
                );

                return;
            }

            int hrId = res.getInt("hr_id");

            res.close();
            res = null;

            statement.close();
            statement = null;

            // INSERT JOB DETAILS

            String insertQuery =
                "INSERT INTO jobs " +
                "(hr_id, job_title, job_description, " +
                "required_qualification, experience_required, " +
                "salary_range, job_location, job_type) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            statement = con.prepareStatement(insertQuery);

            statement.setInt(1, hrId);
            statement.setString(2, jobTitle.trim());
            statement.setString(3, jobDescription.trim());
            statement.setString(4, qualification);
            statement.setString(5, experience);
            statement.setString(6, salary);
            statement.setString(7, location);
            statement.setString(8, jobType);

            int result = statement.executeUpdate();

            if (result > 0) {

                writer.println(
                    "<div class='job-result-message success'>" +
                    "<h3>✓ Job Posted Successfully!</h3>" +
                    "<p>Your job vacancy is now available for candidates.</p>" +
                    "</div>"
                );

            } else {

                writer.println(
                    "<div class='job-result-message error'>" +
                    "<h3>Submission Failed!</h3>" +
                    "<p>Unable to post the job. Please try again.</p>" +
                    "</div>"
                );

            }

        } catch (SQLException e) {

            e.printStackTrace();

            writer.println(
                "<div class='job-result-message error'>" +
                "<h3>Something Went Wrong!</h3>" +
                "<p>Please try again later.</p>" +
                "</div>"
            );

        } finally {

            try {

                if (res != null) {
                    res.close();
                }

                if (statement != null) {
                    statement.close();
                }

            } catch (SQLException e) {

                e.printStackTrace();

            }
        }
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
