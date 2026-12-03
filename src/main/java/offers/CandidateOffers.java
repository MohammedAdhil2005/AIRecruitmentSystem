
package offers;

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

public class CandidateOffers extends HttpServlet {

    Connection con = null;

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

        }
    }

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"CANDIDATE".equals(session.getAttribute("role"))) {

            out.println("<h3>Please login as a candidate to view your offers.</h3>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            String query =
                "SELECT o.offer_id, o.offered_salary, o.joining_date, " +
                "o.offer_status, o.offer_date, j.job_title, " +
                "u.full_name, hp.company_name " +
                "FROM offers o " +
                "JOIN applications a ON o.application_id = a.application_id " +
                "JOIN candidate_profiles cp ON a.candidate_id = cp.candidate_id " +
                "JOIN users u ON cp.user_id = u.user_id " +
                "JOIN jobs j ON a.job_id = j.job_id " +
                "JOIN hr_profiles hp ON o.hr_id = hp.hr_id " +
                "WHERE cp.user_id = ? " +
                "ORDER BY o.offer_date DESC";

            ps = con.prepareStatement(query);

            ps.setInt(1, userId);

            rs = ps.executeQuery();

            out.println("<style>");

            out.println("* { box-sizing: border-box; }");

            out.println(".offers-container { padding: 20px; font-family: Arial, sans-serif; color: #F4F4ED; }");

            out.println(".offers-heading { color: #9DF700; font-size: 26px; margin-bottom: 8px; }");

            out.println(".offers-description { color: #B8BDB8; margin-bottom: 28px; line-height: 1.7; font-size: 14px; }");

            out.println(".offer-letter { max-width: 850px; margin: 22px auto; background: #171c18; border: 1px solid rgba(225,240,225,.13); border-radius: 16px; overflow: hidden; box-shadow: 0 8px 28px rgba(0,0,0,.2); transition: transform .25s, border-color .25s; }");

            out.println(".offer-letter:hover { transform: translateY(-3px); border-color: rgba(157,247,0,.4); }");

            out.println(".offer-top { background: linear-gradient(120deg, #003500, #172b17); border-bottom: 1px solid rgba(157,247,0,.2); color: #F4F4ED; padding: 27px; }");

            out.println(".offer-top h2 { color: #9DF700; margin: 0 0 10px; font-size: 23px; }");

            out.println(".offer-top p { margin: 0; color: #D0D9CD; font-size: 14px; line-height: 1.6; }");

            out.println(".offer-body { padding: 28px; }");

            out.println(".offer-title { color: #9DF700; margin: 0 0 16px; font-size: 19px; }");

            out.println(".offer-welcome { color: #B8BDB8; line-height: 1.8; margin-bottom: 24px; font-size: 14px; }");

            out.println(".offer-welcome b { color: #F4F4ED; }");

            out.println(".offer-details { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 15px; }");

            out.println(".offer-detail { background: #202820; border: 1px solid rgba(225,240,225,.1); border-radius: 11px; padding: 17px; min-width: 0; transition: border-color .2s; }");

            out.println(".offer-detail:hover { border-color: rgba(157,247,0,.35); }");

            out.println(".offer-label { display: block; color: #AAB5A9; font-size: 12px; margin-bottom: 9px; text-transform: uppercase; letter-spacing: .5px; }");

            out.println(".offer-value { color: #F4F4ED; font-size: 15px; font-weight: 600; overflow-wrap: anywhere; }");

            out.println(".offer-status { display: inline-block; margin-top: 23px; padding: 9px 16px; border-radius: 20px; font-size: 12px; font-weight: bold; letter-spacing: .5px; border: 1px solid transparent; }");

            out.println(".status-pending { background: rgba(255,190,70,.12); color: #ffd27a; border-color: rgba(255,190,70,.25); }");

            out.println(".status-accepted { background: rgba(157,247,0,.12); color: #9DF700; border-color: rgba(157,247,0,.3); }");

            out.println(".status-rejected { background: rgba(255,119,119,.12); color: #ff9999; border-color: rgba(255,119,119,.25); }");

            out.println(".status-other { background: rgba(120,170,255,.12); color: #a8c9ff; border-color: rgba(120,170,255,.25); }");

            out.println(".offer-footer { border-top: 1px solid rgba(225,240,225,.12); margin-top: 27px; padding-top: 19px; color: #AAB5A9; font-size: 13px; line-height: 1.8; }");

            out.println(".offer-footer b { color: #9DF700; }");

            out.println(".no-offers { max-width: 650px; margin: 35px auto; text-align: center; padding: 45px 22px; background: #171c18; border: 1px solid rgba(225,240,225,.13); border-radius: 16px; }");

            out.println(".no-offers .icon { font-size: 44px; margin-bottom: 15px; }");

            out.println(".no-offers h3 { color: #9DF700; margin-bottom: 10px; font-size: 20px; }");

            out.println(".no-offers p { color: #B8BDB8; line-height: 1.7; font-size: 14px; }");

            out.println("@media(max-width: 600px) { .offers-container { padding: 14px; } .offer-details { grid-template-columns: 1fr; } .offer-body { padding: 20px; } .offer-top { padding: 22px; } .offers-heading { font-size: 23px; } .offer-top h2 { font-size: 20px; } }");

            out.println("</style>");

            out.println("<div class='offers-container'>");

            out.println("<h2 class='offers-heading'>🎉 My Job Offers</h2>");

            out.println("<p class='offers-description'>View your job offers, salary details and joining information shared by companies.</p>");

            boolean hasOffers = false;

            while (rs.next()) {

                hasOffers = true;

                String candidateName = escapeHtml(rs.getString("full_name"));

                String companyName = rs.getString("company_name");

                if (companyName == null || companyName.trim().isEmpty()) {
                    companyName = "Company";
                }

                companyName = escapeHtml(companyName);

                String jobTitle = escapeHtml(rs.getString("job_title"));

                String salary = rs.getString("offered_salary");

                if (salary == null) {
                    salary = "Not specified";
                } else {
                    salary = "₹ " + escapeHtml(salary);
                }

                String joiningDate = rs.getString("joining_date");

                if (joiningDate == null) {
                    joiningDate = "To be announced";
                } else {
                    joiningDate = escapeHtml(joiningDate);
                }

                String offerDate = rs.getString("offer_date");

                if (offerDate == null) {
                    offerDate = "Not available";
                } else {
                    offerDate = escapeHtml(offerDate);
                }

                String status = rs.getString("offer_status");

                if (status == null) {
                    status = "PENDING";
                }

                status = escapeHtml(status);

                String statusClass = "status-other";

                if ("PENDING".equalsIgnoreCase(status)) {
                    statusClass = "status-pending";
                } else if ("ACCEPTED".equalsIgnoreCase(status)) {
                    statusClass = "status-accepted";
                } else if ("REJECTED".equalsIgnoreCase(status)) {
                    statusClass = "status-rejected";
                }

                int offerId = rs.getInt("offer_id");

                out.println("<div class='offer-letter'>");

                out.println("<div class='offer-top'>");
                out.println("<h2>🎉 Congratulations, " + candidateName + "!</h2>");
                out.println("<p>Your job offer from " + companyName + "</p>");
                out.println("</div>");

                out.println("<div class='offer-body'>");

                out.println("<h3 class='offer-title'>Official Job Offer</h3>");

                out.println("<p class='offer-welcome'>Dear <b>" + candidateName + "</b>,<br><br>");
                out.println("We are pleased to share your job offer. Please review the position and joining details below.</p>");

                out.println("<div class='offer-details'>");

                out.println("<div class='offer-detail'>");
                out.println("<span class='offer-label'>Company Name</span>");
                out.println("<span class='offer-value'>" + companyName + "</span>");
                out.println("</div>");

                out.println("<div class='offer-detail'>");
                out.println("<span class='offer-label'>Position</span>");
                out.println("<span class='offer-value'>" + jobTitle + "</span>");
                out.println("</div>");

                out.println("<div class='offer-detail'>");
                out.println("<span class='offer-label'>Offered Salary</span>");
                out.println("<span class='offer-value'>" + salary + "</span>");
                out.println("</div>");

                out.println("<div class='offer-detail'>");
                out.println("<span class='offer-label'>Joining Date</span>");
                out.println("<span class='offer-value'>" + joiningDate + "</span>");
                out.println("</div>");

                out.println("<div class='offer-detail'>");
                out.println("<span class='offer-label'>Offer ID</span>");
                out.println("<span class='offer-value'>" + offerId + "</span>");
                out.println("</div>");

                out.println("<div class='offer-detail'>");
                out.println("<span class='offer-label'>Offer Date</span>");
                out.println("<span class='offer-value'>" + offerDate + "</span>");
                out.println("</div>");

                out.println("</div>");

                out.println("<span class='offer-status " + statusClass + "'>● " + status + "</span>");

                out.println("<div class='offer-footer'>");
                out.println("Please contact the company for any clarification regarding your offer and joining process.");
                out.println("<br><br>Congratulations once again!<br><b>" + companyName + "</b>");
                out.println("</div>");

                out.println("</div>");
                out.println("</div>");
            }

            if (!hasOffers) {

                out.println("<div class='no-offers'>");
                out.println("<div class='icon'>📄</div>");
                out.println("<h3>No Job Offers Yet</h3>");
                out.println("<p>Once a company shares a job offer with you, it will appear here.</p>");
                out.println("</div>");

            }

            out.println("</div>");

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<p style='color:#ff7777;text-align:center;'>Unable to load your offers. Please try again.</p>");

        } finally {

            try {

                if (rs != null) {
                    rs.close();
                }

                if (ps != null) {
                    ps.close();
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private String escapeHtml(String value) {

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
