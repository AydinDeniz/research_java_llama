import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet("/comment")
public class CommentServlet extends HttpServlet {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/comments";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "password";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String comment = req.getParameter("comment");
        String username = req.getParameter("username");
        String email = req.getParameter("email");

        // Filter inappropriate content using regex patterns
        String filteredComment = filterComment(comment);

        // Store comment in database
        storeCommentInDatabase(filteredComment, username, email);

        resp.getWriter().println("Comment submitted successfully!");
    }

    private String filterComment(String comment) {
        String[] badWords = {"badword1", "badword2", "badword3"};
        for (String badWord : badWords) {
            comment = comment.replaceAll("(?i)\\b" + badWord + "\\b", "***");
        }
        return comment;
    }

    private void storeCommentInDatabase(String comment, String username, String email) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO comments (comment, username, email) VALUES (?, ?, ?)");
            stmt.setString(1, comment);
            stmt.setString(2, username);
            stmt.setString(3, email);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error storing comment in database: " + e.getMessage());
        }
    }
}
