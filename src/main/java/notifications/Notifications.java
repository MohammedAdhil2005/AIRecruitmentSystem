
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

public class Notifications extends HttpServlet {

    Connection con = null;
    PreparedStatement statement = null;
    ResultSet res = null;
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

        }
    }

    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");

        writer = resp.getWriter();

        HttpSession session = req.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null ||
            !"CANDIDATE".equals(session.getAttribute("role"))) {

            writer.println("<p style='color:#ff7777;'>Please login as a candidate.</p>");
            return;
        }

        if (con == null) {

            writer.println("<p style='color:#ff7777;'>Database connection failed.</p>");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        try {

            writer.println("""
                <style>

                .notifications-container {
                    width: 100%;
                    font-family: Arial, sans-serif;
                    color: #F4F4ED;
                    box-sizing: border-box;
                }

                .notification-heading {
                    background: linear-gradient(120deg, #003500, #172b17);
                    border: 1px solid rgba(157,247,0,.18);
                    border-radius: 15px;
                    padding: 24px;
                    margin-bottom: 25px;
                }

                .notification-heading h3 {
                    color: #9DF700;
                    font-size: 23px;
                    margin: 0 0 9px;
                }

                .notification-heading p {
                    color: #D0D9CD;
                    font-size: 13px;
                    margin: 0;
                    line-height: 1.7;
                }

                .notification-list {
                    display: flex;
                    flex-direction: column;
                    gap: 17px;
                }

                .notification-card {
                    position: relative;
                    overflow: hidden;
                    background: #171c18;
                    border: 1px solid rgba(225,240,225,.13);
                    border-radius: 15px;
                    padding: 21px;
                    transition: .25s ease;
                }

                .notification-card:hover {
                    transform: translateY(-3px);
                    border-color: rgba(157,247,0,.4);
                    box-shadow: 0 9px 25px rgba(0,0,0,.2);
                }

                .notification-card.selected {
                    border-left: 4px solid #9DF700;
                    background: linear-gradient(120deg, #192519, #171c18);
                }

                .notification-card.on-hold {
                    border-left: 4px solid #e8b34f;
                    background: linear-gradient(120deg, #292318, #171c18);
                }

                .notification-card.rejected {
                    border-left: 4px solid #ff7777;
                    background: linear-gradient(120deg, #291b1b, #171c18);
                }

                .notification-top {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    gap: 12px;
                    margin-bottom: 18px;
                    flex-wrap: wrap;
                }

                .notification-type {
                    display: inline-flex;
                    align-items: center;
                    gap: 8px;
                    font-size: 11px;
                    font-weight: bold;
                    letter-spacing: .6px;
                    color: #9DF700;
                    background: rgba(157,247,0,.1);
                    border: 1px solid rgba(157,247,0,.2);
                    padding: 8px 12px;
                    border-radius: 30px;
                    overflow-wrap: anywhere;
                }

                .notification-card.on-hold .notification-type {
                    color: #ffd27a;
                    background: rgba(255,190,70,.1);
                    border-color: rgba(255,190,70,.2);
                }

                .notification-card.rejected .notification-type {
                    color: #ff9999;
                    background: rgba(255,119,119,.1);
                    border-color: rgba(255,119,119,.2);
                }

                .notification-status {
                    font-size: 11px;
                    font-weight: bold;
                    padding: 7px 12px;
                    border-radius: 30px;
                }

                .notification-status.unread {
                    background: rgba(157,247,0,.12);
                    color: #9DF700;
                    border: 1px solid rgba(157,247,0,.25);
                }

                .notification-status.read {
                    background: #252d26;
                    color: #AAB5A9;
                    border: 1px solid rgba(225,240,225,.1);
                }

                .notification-main {
                    display: flex;
                    align-items: flex-start;
                    gap: 16px;
                }

                .notification-icon {
                    width: 52px;
                    height: 52px;
                    min-width: 52px;
                    border-radius: 15px;
                    background: rgba(157,247,0,.12);
                    color: #9DF700;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-size: 25px;
                }

                .notification-card.on-hold .notification-icon {
                    background: rgba(255,190,70,.12);
                    color: #ffd27a;
                }

                .notification-card.rejected .notification-icon {
                    background: rgba(255,119,119,.12);
                    color: #ff9999;
                }

                .notification-content {
                    flex: 1;
                    min-width: 0;
                }

                .notification-content h3 {
                    color: #9DF700;
                    font-size: 17px;
                    margin: 2px 0 9px;
                }

                .notification-card.on-hold .notification-content h3 {
                    color: #ffd27a;
                }

                .notification-card.rejected .notification-content h3 {
                    color: #ff9999;
                }

                .notification-content p {
                    color: #B8BDB8;
                    font-size: 13px;
                    line-height: 1.8;
                    margin: 0;
                    overflow-wrap: anywhere;
                }

                .notification-details {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    gap: 12px;
                    flex-wrap: wrap;
                    border-top: 1px solid rgba(225,240,225,.12);
                    margin-top: 19px;
                    padding-top: 14px;
                }

                .notification-meta {
                    display: flex;
                    gap: 17px;
                    flex-wrap: wrap;
                }

                .notification-meta span {
                    font-size: 11px;
                    color: #AAB5A9;
                }

                .notification-meta b {
                    color: #DDE5D9;
                }

                .notification-date {
                    font-size: 11px;
                    color: #9DF700;
                }

                .notification-empty {
                    text-align: center;
                    padding: 45px 20px;
                    border: 1px dashed rgba(157,247,0,.3);
                    border-radius: 15px;
                    background: #171c18;
                }

                .notification-empty-icon {
                    width: 70px;
                    height: 70px;
                    border-radius: 50%;
                    background: rgba(157,247,0,.12);
                    color: #9DF700;
                    font-size: 30px;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    margin: 0 auto 17px;
                }

                .notification-empty h3 {
                    color: #9DF700;
                    font-size: 19px;
                    margin: 0 0 9px;
                }

                .notification-empty p {
                    color: #B8BDB8;
                    font-size: 13px;
                    line-height: 1.7;
                    margin: 0;
                }

                @media(max-width: 550px) {

                    .notification-heading {
                        padding: 19px;
                    }

                    .notification-card {
                        padding: 16px;
                    }

                    .notification-main {
                        gap: 11px;
                    }

                    .notification-icon {
                        width: 43px;
                        height: 43px;
                        min-width: 43px;
                        font-size: 21px;
                    }

                    .notification-content h3 {
                        font-size: 15px;
                    }

                    .notification-details {
                        align-items: flex-start;
                    }

                }

                </style>
                """);

            writer.println("""
                <div class='notifications-container'>

                    <div class='notification-heading'>
                        <h3>🔔 Your Notifications</h3>
                        <p>
                            Stay updated with your recruitment journey.
                            Important updates from your hiring team will appear here.
                        </p>
                    </div>

                    <div class='notification-list'>
                """);

            String sql =
                "SELECT notification_id, notification_message, " +
                "notification_type, is_read, created_at " +
                "FROM notifications " +
                "WHERE user_id = ? " +
                "ORDER BY created_at DESC";

            statement = con.prepareStatement(sql);

            statement.setInt(1, userId);

            res = statement.executeQuery();

            boolean found = false;

            while (res.next()) {

                found = true;

                int notificationId =
                    res.getInt("notification_id");

                String message =
                    res.getString("notification_message");

                String type =
                    res.getString("notification_type");

                boolean isRead =
                    res.getBoolean("is_read");

                String createdAt =
                    res.getString("created_at");

                String cardClass = "";
                String icon = "🔔";
                String heading = "New Update";

                if ("INTERVIEW_RESULT".equals(type)) {

                    String lowerMessage = message == null
                        ? ""
                        : message.toLowerCase(java.util.Locale.ROOT);

                    if (lowerMessage.contains("not been selected") ||
                        lowerMessage.contains("not selected") ||
                        lowerMessage.contains("rejected")) {

                        cardClass = "rejected";
                        icon = "❌";
                        heading = "Interview Result: Not Selected";

                    } else if (lowerMessage.contains("on hold") ||
                               lowerMessage.contains("hold")) {

                        cardClass = "on-hold";
                        icon = "⏳";
                        heading = "Your Interview Result Is On Hold";

                    } else if (lowerMessage.contains("selected")) {

                        cardClass = "selected";
                        icon = "🎉";
                        heading = "Congratulations! You're Selected!";

                    } else {

                        heading = "Interview Result Update";

                    }

                } else {

                    heading = "Recruitment Update";

                }

                String statusClass =
                    isRead ? "read" : "unread";

                String statusText =
                    isRead ? "READ" : "● NEW";

                writer.println(
                    "<div class='notification-card " +
                    cardClass + "'>"
                );

                writer.println("<div class='notification-top'>");

                writer.println(
                    "<span class='notification-type'>" +
                    escapeHtml(type) +
                    "</span>"
                );

                writer.println(
                    "<span class='notification-status " +
                    statusClass + "'>" +
                    statusText +
                    "</span>"
                );

                writer.println("</div>");

                writer.println("<div class='notification-main'>");

                writer.println(
                    "<div class='notification-icon'>" +
                    icon +
                    "</div>"
                );

                writer.println("<div class='notification-content'>");

                writer.println(
                    "<h3>" + escapeHtml(heading) + "</h3>"
                );

                writer.println(
                    "<p>" + escapeHtml(message) + "</p>"
                );

                writer.println("</div>");

                writer.println("</div>");

                writer.println("<div class='notification-details'>");

                writer.println("<div class='notification-meta'>");

                writer.println(
                    "<span><b>Notification ID:</b> " +
                    notificationId +
                    "</span>"
                );

                writer.println(
                    "<span><b>Date:</b> " +
                    escapeHtml(createdAt) +
                    "</span>"
                );

                writer.println("</div>");

                writer.println(
                    "<span class='notification-date'>" +
                    (isRead ? "Already viewed" : "Awaiting your attention") +
                    "</span>"
                );

                writer.println("</div>");

                writer.println("</div>");
            }

            if (!found) {

                writer.println("""
                    <div class='notification-empty'>

                        <div class='notification-empty-icon'>
                            🔔
                        </div>

                        <h3>You're All Caught Up!</h3>

                        <p>
                            No notifications yet.
                            When your hiring team shares an update,
                            it will appear here.
                        </p>

                    </div>
                    """);
            }

            writer.println("</div></div>");

        } catch (SQLException e) {

            e.printStackTrace();

            writer.println(
                "<p style='color:#ff7777;'>Unable to retrieve notifications.</p>"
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

    private String escapeHtml(String value) {

        if (value == null) {
            return "Not Available";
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
