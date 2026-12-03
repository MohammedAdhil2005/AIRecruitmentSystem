
package candidate;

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

public class CandidateDashboard extends HttpServlet {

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

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        writer = resp.getWriter();

        try {

            // CHECK DATABASE CONNECTION

            if (con == null || con.isClosed()) {

                resp.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database connection failed!"
                );

                return;
            }

            // GET LOGIN SESSION

            HttpSession session = req.getSession(false);

            if (session == null ||
                session.getAttribute("user_id") == null ||
                !"CANDIDATE".equals(session.getAttribute("role"))) {

                resp.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Please login as a candidate!"
                );

                return;
            }

            int userId = (Integer) session.getAttribute("user_id");

            // RETRIEVE CANDIDATE NAME AND DASHBOARD STATISTICS

            String query =
                "SELECT " +
                "(SELECT full_name FROM users " +
                "WHERE user_id = ? AND role = 'CANDIDATE') AS candidate_name, " +

                "(SELECT COUNT(*) FROM jobs " +
                "WHERE job_status = 'OPEN') AS available_jobs, " +

                "(SELECT COUNT(*) FROM applications a " +
                "JOIN candidate_profiles cp " +
                "ON a.candidate_id = cp.candidate_id " +
                "WHERE cp.user_id = ?) AS my_applications, " +

                "(SELECT COUNT(*) FROM interviews i " +
                "JOIN applications a " +
                "ON i.application_id = a.application_id " +
                "JOIN candidate_profiles cp " +
                "ON a.candidate_id = cp.candidate_id " +
                "WHERE cp.user_id = ? " +
                "AND i.interview_date >= CURDATE() " +
                "AND i.interview_status = 'SCHEDULED') " +
                "AS upcoming_interviews";

            statement = con.prepareStatement(query);

            statement.setInt(1, userId);
            statement.setInt(2, userId);
            statement.setInt(3, userId);

            res = statement.executeQuery();

            if (res.next()) {

                String name = res.getString("candidate_name");

                int availableJobs =
                    res.getInt("available_jobs");

                int myApplications =
                    res.getInt("my_applications");

                int upcomingInterviews =
                    res.getInt("upcoming_interviews");

                // SEND JSON RESPONSE

                writer.print("{");

                writer.print("\"name\":\"" +
                    escapeJson(name) + "\",");

                writer.print("\"availableJobs\":" +
                    availableJobs + ",");

                writer.print("\"myApplications\":" +
                    myApplications + ",");

                writer.print("\"upcomingInterviews\":" +
                    upcomingInterviews);

                writer.print("}");

            } else {

                resp.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Candidate details not found!"
                );

            }

        } catch (SQLException e) {

            e.printStackTrace();

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to retrieve dashboard details!"
            );

        } catch (Exception e) {

            e.printStackTrace();

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Something went wrong!"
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

    // JSON ESCAPING

    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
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
