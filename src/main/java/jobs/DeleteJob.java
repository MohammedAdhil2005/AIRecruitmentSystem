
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

public class DeleteJob extends HttpServlet {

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
    // DELETE JOB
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

            // GET JOB ID

            int jobId = Integer.parseInt(
                req.getParameter("job_id")
            );

            // DELETE ONLY HR'S OWN JOB

            String query =
                "DELETE j FROM jobs j " +
                "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                "WHERE j.job_id = ? AND hp.user_id = ?";

            statement = con.prepareStatement(query);

            statement.setInt(1, jobId);
            statement.setInt(2, userId);

            int rows = statement.executeUpdate();

            if (rows > 0) {

                writer.println("Job deleted successfully!");

            } else {

                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writer.println("Job not found or you cannot delete this job.");

            }

        } catch (NumberFormatException e) {

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.println("Invalid Job ID.");

        } catch (SQLException e) {

            e.printStackTrace();

            resp.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            writer.println(
                "Unable to delete job. It may have existing applications."
            );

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
