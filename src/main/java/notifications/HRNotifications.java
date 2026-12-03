
package notifications;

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

public class HRNotifications extends HttpServlet {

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

            System.out.println("HR Notifications Database Connected!");

        } catch (Exception e) {

            e.printStackTrace();

        }

    }

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        try {

            if (con == null || con.isClosed()) {

                resp.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database connection failed!"
                );

                return;

            }

            HttpSession session = req.getSession(false);

            if (session == null ||
                session.getAttribute("user_id") == null ||
                !"HR".equals(session.getAttribute("role"))) {

                resp.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Please login as HR!"
                );

                return;

            }

            int userId = (Integer) session.getAttribute("user_id");

            String query =
                "SELECT notification_id, notification_message, " +
                "notification_type, is_read, created_at " +
                "FROM notifications " +
                "WHERE user_id = ? " +
                "ORDER BY created_at DESC";

            statement = con.prepareStatement(query);

            statement.setInt(1, userId);

            res = statement.executeQuery();

            writer = resp.getWriter();

            // DARK GREEN AND LIME DESIGN

            writer.println("<style>");

            writer.println(".hr-notifications {");
            writer.println("font-family:Arial,sans-serif;");
            writer.println("color:#F4F4ED;");
            writer.println("width:100%;");
            writer.println("}");

            writer.println(".notification-summary {");
            writer.println("background:linear-gradient(135deg,#003500,#172b17);");
            writer.println("border:1px solid rgba(157,247,0,.2);");
            writer.println("padding:25px;");
            writer.println("border-radius:16px;");
            writer.println("margin-bottom:22px;");
            writer.println("box-shadow:0 8px 25px rgba(0,0,0,.2);");
            writer.println("}");

            writer.println(".notification-summary h2 {");
            writer.println("margin:0 0 9px;");
            writer.println("font-size:23px;");
            writer.println("color:#9DF700;");
            writer.println("}");

            writer.println(".notification-summary p {");
            writer.println("margin:0;");
            writer.println("font-size:14px;");
            writer.println("color:#B8BDB8;");
            writer.println("line-height:1.6;");
            writer.println("}");

            writer.println(".notification-counts {");
            writer.println("display:flex;");
            writer.println("gap:12px;");
            writer.println("flex-wrap:wrap;");
            writer.println("margin-bottom:20px;");
            writer.println("}");

            writer.println(".notification-count-item {");
            writer.println("background:#171c18;");
            writer.println("border:1px solid rgba(225,240,225,.13);");
            writer.println("border-radius:10px;");
            writer.println("padding:12px 17px;");
            writer.println("font-size:13px;");
            writer.println("color:#B8BDB8;");
            writer.println("}");

            writer.println(".notification-count-item b {");
            writer.println("color:#9DF700;");
            writer.println("margin-left:5px;");
            writer.println("font-size:15px;");
            writer.println("}");

            writer.println(".hr-notification-card {");
            writer.println("background:#171c18;");
            writer.println("border:1px solid rgba(225,240,225,.13);");
            writer.println("border-left:4px solid #596559;");
            writer.println("border-radius:12px;");
            writer.println("padding:19px;");
            writer.println("margin-bottom:14px;");
            writer.println("transition:all .25s ease;");
            writer.println("}");

            writer.println(".hr-notification-card:hover {");
            writer.println("border-color:rgba(157,247,0,.4);");
            writer.println("transform:translateY(-2px);");
            writer.println("}");

            writer.println(".hr-notification-card.unread {");
            writer.println("background:#1b241b;");
            writer.println("border-left-color:#9DF700;");
            writer.println("}");

            writer.println(".hr-notification-top {");
            writer.println("display:flex;");
            writer.println("justify-content:space-between;");
            writer.println("align-items:center;");
            writer.println("gap:12px;");
            writer.println("margin-bottom:13px;");
            writer.println("flex-wrap:wrap;");
            writer.println("}");

            writer.println(".hr-notification-type {");
            writer.println("color:#9DF700;");
            writer.println("font-size:12px;");
            writer.println("font-weight:bold;");
            writer.println("text-transform:uppercase;");
            writer.println("letter-spacing:.7px;");
            writer.println("}");

            writer.println(".hr-notification-status {");
            writer.println("background:rgba(157,247,0,.13);");
            writer.println("color:#9DF700;");
            writer.println("padding:6px 12px;");
            writer.println("border-radius:20px;");
            writer.println("font-size:10px;");
            writer.println("font-weight:bold;");
            writer.println("letter-spacing:.5px;");
            writer.println("}");

            writer.println(".hr-notification-status.read {");
            writer.println("background:#293129;");
            writer.println("color:#B8BDB8;");
            writer.println("}");

            writer.println(".hr-notification-message {");
            writer.println("font-size:14px;");
            writer.println("line-height:1.7;");
            writer.println("color:#F4F4ED;");
            writer.println("margin:0 0 13px;");
            writer.println("overflow-wrap:anywhere;");
            writer.println("}");

            writer.println(".hr-notification-date {");
            writer.println("font-size:12px;");
            writer.println("color:#9da79d;");
            writer.println("}");

            writer.println(".no-hr-notifications {");
            writer.println("text-align:center;");
            writer.println("padding:55px 20px;");
            writer.println("background:#171c18;");
            writer.println("border:1px dashed rgba(157,247,0,.25);");
            writer.println("border-radius:14px;");
            writer.println("color:#B8BDB8;");
            writer.println("}");

            writer.println(".no-hr-notifications h3 {");
            writer.println("color:#9DF700;");
            writer.println("font-size:19px;");
            writer.println("margin-bottom:10px;");
            writer.println("}");

            writer.println(".no-hr-notifications p {");
            writer.println("font-size:13px;");
            writer.println("margin:0;");
            writer.println("}");

            writer.println("@media(max-width:550px) {");
            writer.println(".notification-summary {padding:19px;}");
            writer.println(".notification-summary h2 {font-size:20px;}");
            writer.println(".hr-notification-card {padding:15px;}");
            writer.println(".notification-count-item {flex:1;}");
            writer.println("}");

            writer.println("</style>");

            writer.println("<div class='hr-notifications'>");

            writer.println("<div class='notification-summary'>");

            writer.println("<h2>🔔 HR Notifications</h2>");

            writer.println(
                "<p>Stay updated with your recruitment activities and important candidate updates.</p>"
            );

            writer.println("</div>");

            int count = 0;
            int unreadCount = 0;

            java.util.List<String[]> notificationList =
                new java.util.ArrayList<String[]>();

            while (res.next()) {

                String id = res.getString("notification_id");
                String message = res.getString("notification_message");
                String type = res.getString("notification_type");
                String read = res.getString("is_read");
                String date = res.getString("created_at");

                notificationList.add(new String[] {
                    id, message, type, read, date
                });

                count++;

                if ("0".equals(read)) {
                    unreadCount++;
                }

            }

            writer.println("<div class='notification-counts'>");

            writer.println(
                "<div class='notification-count-item'>" +
                "Total Notifications: <b>" + count + "</b></div>"
            );

            writer.println(
                "<div class='notification-count-item'>" +
                "Unread Notifications: <b>" + unreadCount + "</b></div>"
            );

            writer.println("</div>");

            if (count == 0) {

                writer.println("<div class='no-hr-notifications'>");

                writer.println("<h3>📭 No Notifications Yet</h3>");

                writer.println(
                    "<p>New recruitment updates will appear here.</p>"
                );

                writer.println("</div>");

            } else {

                for (String[] notification : notificationList) {

                    String message = escapeHtml(notification[1]);
                    String type = escapeHtml(notification[2]);
                    String read = notification[3];
                    String date = escapeHtml(notification[4]);

                    boolean isRead = "1".equals(read);

                    writer.println(
                        "<div class='hr-notification-card " +
                        (isRead ? "" : "unread") + "'>"
                    );

                    writer.println("<div class='hr-notification-top'>");

                    writer.println(
                        "<span class='hr-notification-type'>🔔 " +
                        (type == null ? "GENERAL" : type) +
                        "</span>"
                    );

                    writer.println(
                        "<span class='hr-notification-status " +
                        (isRead ? "read" : "") + "'>" +
                        (isRead ? "READ" : "UNREAD") +
                        "</span>"
                    );

                    writer.println("</div>");

                    writer.println(
                        "<p class='hr-notification-message'>" +
                        message + "</p>"
                    );

                    writer.println(
                        "<span class='hr-notification-date'>🕒 " +
                        date + "</span>"
                    );

                    writer.println("</div>");

                }

            }

            writer.println("</div>");

        } catch (SQLException e) {

            e.printStackTrace();

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to retrieve HR notifications!"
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

    public String escapeHtml(String value) {

        if (value == null) {
            return "Not Provided";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");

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
