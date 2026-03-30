package uga.menik.csx370.services;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.stereotype.Service;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;

@Service
public class HomeService {
    private final DataSource dataSource;
    private final UserService userService;

    public HomeService(DataSource dataSource, UserService userService) {
        this.dataSource = dataSource;
        this.userService = userService;
    }

    public List<Post> getPostsForHomePage(String userId) throws SQLException {
        List<Post> posts = new ArrayList<>();
        try (Connection connection = dataSource.getConnection()) {
                String sql = """
                    SELECT
                        p.postId, p.content, p.postDate,
                        u.userId, u.firstName, u.lastName,
                        (SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
                        (SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
                        ph.userId IS NOT NULL AS isHearted,
                        pb.userId IS NOT NULL AS isBookmarked
                    FROM (
                        SELECT p.* FROM posts p
                        JOIN following f ON p.userId = f.following
                        WHERE f.follower = ?
                        UNION (
                            SELECT * FROM posts p
                            WHERE p.userId = ?
                        )
                    ) AS p
                    JOIN user u ON p.userId = u.userId
                    LEFT JOIN post_heart ph ON p.postId = ph.postId AND ph.userId = ?
                    LEFT JOIN post_bookmark pb ON p.postId = pb.postId AND pb.userId = ?
                    ORDER BY p.postDate DESC
                    """;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, Integer.parseInt(userId));
                    statement.setInt(2, Integer.parseInt(userId));
                    statement.setInt(3, Integer.parseInt(userId));
                    statement.setInt(4, Integer.parseInt(userId));
                    try (ResultSet result = statement.executeQuery()) {
                        while (result.next()) {
                            User user = new User(result.getString("userId"), result.getString("firstName"), result.getString("lastName"));
                            String dateFormat = result.getTimestamp("postDate").toLocalDateTime().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a"));
                            Post post = new Post(result.getString("postId"), result.getString("content"), dateFormat, user, result.getInt("heartsCount"), result.getInt("commentsCount"), result.getBoolean("isHearted"), result.getBoolean("isBookmarked"));
                            posts.add(post);
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    throw e;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw e;
            }
            return posts;
    }

    public void createPostService(String userId, String postText) throws SQLException {
        if (postText.trim().isEmpty()) {
            return;
        }

        try (Connection conn = dataSource.getConnection()) {
            final String sql = "insert into posts (userId, content) values (?, ?)";
            int postId;
            try (PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, Integer.parseInt(userId));
                pstmt.setString(2, postText);
                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    rs.next();
                    postId = rs.getInt(1);
                }
            }
            List<String> hashtags = new ArrayList<>();
            for (String word : postText.split("\\s+")) {
                if (word.startsWith("#") && word.length() > 1) {
                    hashtags.add(word.substring(1).toLowerCase());
                }
            }

            for (String tag : hashtags) {
                final String hashtagSql = "insert ignore into Hashtag (tag) values (?)";
                try (PreparedStatement pstmt = conn.prepareStatement(hashtagSql)) {
                    pstmt.setString(1, tag);
                    pstmt.executeUpdate();
                }

                final String getIdSql = "select hashtagId from Hashtag where tag = ?";
                int hashtagId;
                try (PreparedStatement pstmt = conn.prepareStatement(getIdSql)) {
                    pstmt.setString(1, tag);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        rs.next();
                        hashtagId = rs.getInt("hashtagId");
                    }
                }

                final String linkSql = "insert into PostHashtag (postId, hashtagId) values (?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(linkSql)) {
                    pstmt.setInt(1, postId);
                    pstmt.setInt(2, hashtagId);
                    pstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        }
    }
}
