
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

public class Register extends HttpServlet {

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
    protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException, IOException {

        String role = req.getParameter("role");
        String name = req.getParameter("full_name");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        writer = resp.getWriter();

        try {

            // CHECK DATABASE CONNECTION

            if (con == null || con.isClosed()) {
                writer.println("<h2>Database connection failed!</h2>");
                return;
            }

            // CHECK DUPLICATE EMAIL

            String checkQuery = "SELECT user_id FROM users WHERE email=?";

            statement = con.prepareStatement(checkQuery);
            statement.setString(1, email);

            res = statement.executeQuery();

            if (res.next()) {

                writer.println("<h2>Email already registered!</h2>");
                writer.println("<a href='register.html'>Try Again</a>");

                res.close();
                statement.close();
                return;
            }

            res.close();
            statement.close();

            // INSERT INTO USERS TABLE

            String userQuery = "INSERT INTO users(full_name,email,password,role,phone) VALUES(?,?,?,?,?)";

            statement = con.prepareStatement(userQuery,PreparedStatement.RETURN_GENERATED_KEYS);

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, password);
            statement.setString(4, role);
            statement.setString(5, phone);

            int result = statement.executeUpdate();

            if (result>0) {

                res = statement.getGeneratedKeys();
                int userId = 0;
                
                if (res.next()) {
                    userId = res.getInt(1);
                }

                res.close();
                statement.close();

                // HR REGISTRATION

                if (role.equals("HR")) {

                    String company =req.getParameter("company_name");
                    String designation =req.getParameter("designation");
                    String department =req.getParameter("department");
                    
                    String hrQuery ="INSERT INTO hr_profiles(user_id,company_name,designation,department) VALUES(?,?,?,?)";

                    statement = con.prepareStatement(hrQuery);

                    statement.setInt(1, userId);
                    statement.setString(2, company);
                    statement.setString(3, designation);
                    statement.setString(4, department);

                    statement.executeUpdate();

                    statement.close();

                }

                // CANDIDATE REGISTRATION

                else if (role.equals("CANDIDATE")) {

                    String qualification =req.getParameter("qualification");
                    String specialization =req.getParameter("specialization");
                    String experience = req.getParameter("experience_years");
                    String location = req.getParameter("location");
                    String portfolio = req.getParameter("portfolio_url");

                    int experienceYears = Integer.parseInt(experience);

                    String candidateQuery = "INSERT INTO candidate_profiles(user_id,qualification,specialization,experience_years,location,portfolio_url) VALUES(?,?,?,?,?,?)";

                    statement = con.prepareStatement(candidateQuery);

                    statement.setInt(1, userId);
                    statement.setString(2, qualification);
                    statement.setString(3, specialization);
                    statement.setInt(4, experienceYears);
                    statement.setString(5, location);
                    statement.setString(6, portfolio);

                    statement.executeUpdate();

                    statement.close();

                }

             // SUCCESS MESSAGE

//                writer.println("<html><body>");
//                writer.println("<h1>Registration Successful!</h1>");
//                writer.println("<h3>Welcome " + name + "</h3>");
//                writer.println("<p>Your account has been created successfully.</p>");
//                writer.println("<a href='login.html'>Go to Login</a>");
//                writer.println("</body></html>");
              
                
             // SUCCESS REDIRECT

                resp.sendRedirect(req.getContextPath() + "/login.html?registered=success");
                return;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            writer.println("<h2>Registration Failed!</h2>");
            writer.println("<p>Please try again.</p>");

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
