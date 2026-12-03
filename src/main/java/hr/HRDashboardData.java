
package hr;

import java.io.IOException;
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

public class HRDashboardData extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
    ResultSet result = null;

    @Override
    public void init() throws ServletException {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ai_recruitment",
                "root",
                "Adhil@04102005"
            );

            System.out.println("HR Dashboard Database Connected!");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"HR".equals(session.getAttribute("role"))) {

            response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Please login as HR!"
            );

            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        String hrName = (String) session.getAttribute("name");

        int hrId = 0;
        int postedJobs = 0;
        int totalApplications = 0;
        int upcomingInterviews = 0;

        try {

            if (con == null || con.isClosed()) {

                response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database connection failed!"
                );

                return;
            }

            // GET HR ID

            String hrSql =
                "SELECT hr_id FROM hr_profiles WHERE user_id = ?";

            statement = con.prepareStatement(hrSql);

            statement.setInt(1, userId);

            result = statement.executeQuery();

            if (result.next()) {

                hrId = result.getInt("hr_id");

            } else {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "HR profile not found!"
                );

                return;
            }

            result.close();
            statement.close();

            // COUNT POSTED JOBS

            String jobsSql =
                "SELECT COUNT(*) AS total FROM jobs WHERE hr_id = ?";

            statement = con.prepareStatement(jobsSql);

            statement.setInt(1, hrId);

            result = statement.executeQuery();

            if (result.next()) {

                postedJobs = result.getInt("total");

            }

            result.close();
            statement.close();

            // COUNT TOTAL APPLICATIONS

            String applicationsSql =
                "SELECT COUNT(*) AS total " +
                "FROM applications a " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE j.hr_id = ?";

            statement = con.prepareStatement(applicationsSql);

            statement.setInt(1, hrId);

            result = statement.executeQuery();

            if (result.next()) {

                totalApplications = result.getInt("total");

            }

            result.close();
            statement.close();

            // COUNT UPCOMING INTERVIEWS

            String interviewsSql =
                "SELECT COUNT(*) AS total " +
                "FROM interviews i " +
                "JOIN applications a ON i.application_id = a.application_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "WHERE i.hr_id = ? " +
                "AND i.interview_date >= CURDATE() " +
                "AND i.interview_status NOT IN " +
                "('SELECTED', 'REJECTED', 'ON_HOLD')";

            statement = con.prepareStatement(interviewsSql);

            statement.setInt(1, hrId);

            result = statement.executeQuery();

            if (result.next()) {

                upcomingInterviews = result.getInt("total");

            }

            result.close();
            statement.close();

            // RETURN JSON DATA

            String safeName = escapeJson(hrName);

            response.getWriter().println(
                "{"
                + "\"hrName\":\"" + safeName + "\","
                + "\"postedJobs\":" + postedJobs + ","
                + "\"totalApplications\":" + totalApplications + ","
                + "\"upcomingInterviews\":" + upcomingInterviews
                + "}"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to load HR dashboard data!"
            );

        } finally {

            try {

                if (result != null) {
                    result.close();
                }

                if (statement != null) {
                    statement.close();
                }

            } catch (SQLException e) {

                e.printStackTrace();

            }
        }
    }

    // JSON ESCAPE METHOD

    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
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
