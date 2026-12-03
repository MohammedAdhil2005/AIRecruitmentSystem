
package resume;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ResumeScreening extends HttpServlet {

    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ai_recruitment",
                "root",
                "Adhil@04102005"
            );

        } catch (Exception e) {
            throw new ServletException("Database connection failed", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !"HR".equalsIgnoreCase((String) session.getAttribute("role"))) {

            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                               "HR login required");
            return;
        }

        Object userObject = session.getAttribute("user_id");

        if (userObject == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int userId = Integer.parseInt(userObject.toString());

        String resumeIdValue = request.getParameter("resume_id");

        if (resumeIdValue == null || resumeIdValue.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                               "Resume ID is missing");
            return;
        }

        try {
            int resumeId = Integer.parseInt(resumeIdValue);

            String sql =
                "SELECT r.file_path, r.file_name " +
                "FROM resumes r " +
                "JOIN applications a ON r.resume_id = a.resume_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "JOIN hr_profiles hp ON j.hr_id = hp.hr_id " +
                "WHERE r.resume_id = ? AND hp.user_id = ?";

            ps = con.prepareStatement(sql);
            ps.setInt(1, resumeId);
            ps.setInt(2, userId);

            rs = ps.executeQuery();

            if (!rs.next()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                                   "You cannot access this resume");
                return;
            }

            String filePath = rs.getString("file_path");
            String fileName = rs.getString("file_name");

            Path uploadDirectory =
                Paths.get("C:\\AIRecruitmentUploads")
                     .toAbsolutePath()
                     .normalize();

            Path resumePath =
                Paths.get(filePath).toAbsolutePath().normalize();

            if (!resumePath.startsWith(uploadDirectory) ||
                !Files.isRegularFile(resumePath)) {

                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                                   "Resume file not found");
                return;
            }

            response.setContentType("application/pdf");

            String download = request.getParameter("download");

            String disposition = "true".equalsIgnoreCase(download)
                    ? "attachment"
                    : "inline";

            String safeFileName = fileName.replace("\"", "")
                                          .replace("\r", "")
                                          .replace("\n", "");

            response.setHeader(
                "Content-Disposition",
                disposition + "; filename=\"" + safeFileName + "\""
            );

            response.setContentLengthLong(Files.size(resumePath));

            try (InputStream input = Files.newInputStream(resumePath);
                 ServletOutputStream output = response.getOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }

                output.flush();
            }

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                               "Invalid resume ID");

        } catch (Exception e) {
            throw new ServletException("Unable to open resume", e);

        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void destroy() {
        try {
            if (con != null) con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
