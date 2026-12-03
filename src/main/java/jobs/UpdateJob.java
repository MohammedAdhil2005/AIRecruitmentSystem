
package jobs;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class UpdateJob extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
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

    // =========================================
    // UPDATE JOB
    // =========================================

    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        resp.setContentType("text/plain;charset=UTF-8");

        writer = resp.getWriter();

        HttpSession session = req.getSession(false);

        // CHECK HR SESSION

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            writer.println("Please login as HR.");
            return;

        }

        int userId = (Integer) session.getAttribute("user_id");

        try {

            if (con == null || con.isClosed()) {

                resp.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );

                writer.println("Database connection failed!");
                return;

            }

            // GET FORM DATA

            int jobId = Integer.parseInt(
                req.getParameter("job_id")
            );

            String title = req.getParameter("job_title");
            String description = req.getParameter("job_description");
            String qualification = req.getParameter("required_qualification");
            String experience = req.getParameter("experience_required");
            String salary = req.getParameter("salary_range");
            String location = req.getParameter("job_location");
            String type = req.getParameter("job_type");
            String status = req.getParameter("job_status");

            // VALIDATE REQUIRED FIELDS

            if (title == null || title.trim().isEmpty() ||
                description == null || description.trim().isEmpty() ||
                qualification == null || qualification.trim().isEmpty() ||
                experience == null || experience.trim().isEmpty() ||
                location == null || location.trim().isEmpty() ||
                type == null || type.trim().isEmpty() ||
                status == null || status.trim().isEmpty()) {

                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writer.println("Please fill all required fields.");
                return;

            }

            // CHECK HR OWNERSHIP AND UPDATE JOB

            String query =
                "UPDATE jobs j " +
                "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                "SET j.job_title = ?, " +
                "j.job_description = ?, " +
                "j.required_qualification = ?, " +
                "j.experience_required = ?, " +
                "j.salary_range = ?, " +
                "j.job_location = ?, " +
                "j.job_type = ?, " +
                "j.job_status = ? " +
                "WHERE j.job_id = ? AND hp.user_id = ?";

            statement = con.prepareStatement(query);

            statement.setString(1, title.trim());
            statement.setString(2, description.trim());
            statement.setString(3, qualification.trim());
            statement.setString(4, experience.trim());
            statement.setString(5, salary == null ? "" : salary.trim());
            statement.setString(6, location.trim());
            statement.setString(7, type.trim());
            statement.setString(8, status.trim().toUpperCase());
            statement.setInt(9, jobId);
            statement.setInt(10, userId);

            int rows = statement.executeUpdate();

            if (rows > 0) {

                writer.println("Job updated successfully!");

            } else {

                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writer.println("Job not found or you cannot edit this job.");

            }

        } catch (NumberFormatException e) {

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.println("Invalid Job ID.");

        } catch (SQLException e) {

            e.printStackTrace();

            resp.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            writer.println("Unable to update job.");

        } catch (Exception e) {

            e.printStackTrace();

            resp.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            writer.println("Something went wrong!");

        } finally {

            try {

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
