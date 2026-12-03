
package authentication;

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

public class Login extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
    ResultSet res = null;
    PrintWriter writer = null;

    @Override
    public void init() throws ServletException {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ai_recruitment","root","Adhil@04102005");
            System.out.println("Database Connected Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String role = req.getParameter("role");

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        writer = resp.getWriter();

        try {

            // CHECK DATABASE CONNECTION

            if (con == null || con.isClosed()) {
                writer.println("<h2>Database connection failed!</h2>");
                return;
            }

            // CHECK LOGIN DETAILS

            String query ="SELECT user_id, full_name, role, account_status FROM users WHERE email=? AND password=? AND role=?";

            statement = con.prepareStatement(query);

            statement.setString(1, email);
            statement.setString(2, password);
            statement.setString(3, role);

            res = statement.executeQuery();

            if (res.next()) {

                String status = res.getString("account_status");

                if ("ACTIVE".equalsIgnoreCase(status)) {

                    int userId = res.getInt("user_id");
                    String name = res.getString("full_name");
                    String userRole = res.getString("role");

                    // CREATE SESSION

                    HttpSession session = req.getSession();

                    session.setAttribute("user_id", userId);
                    session.setAttribute("name", name);
                    session.setAttribute("role", userRole);

                 // ROLE-BASED REDIRECT

                    if (userRole.equals("HR")) {

                        resp.sendRedirect(
                            req.getContextPath() + "/HRDashboard.html?welcome=hr"
                        );

                    } else if (userRole.equals("CANDIDATE")) {

                        resp.sendRedirect(
                            req.getContextPath() + "/CandidateDashboard.html?welcome=candidate"
                        );

                    }

                } else {

                    writer.println("<h2>Your account is inactive!</h2>");
                    writer.println("<a href='login.html'>Try Again</a>");

                }

            } else {

                writer.println("<h2>Invalid Email, Password or Role!</h2>");
                writer.println("<a href='login.html'>Try Again</a>");

            }

        } catch (SQLException e) {

            e.printStackTrace();

            writer.println("<h2>Login Failed!</h2>");

        } catch (Exception e) {

            e.printStackTrace();

            writer.println("<h2>Something went wrong!</h2>");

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
