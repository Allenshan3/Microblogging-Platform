
/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;

import java.sql.Timestamp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import uga.menik.csx370.models.User;
import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.Comment;


/**
 * This service contains people related functions.
 */
@Service
public class ContentService {
    private final DataSource dataSource;
    private final Calendar cal;

    /**
     * See AuthInterceptor notes regarding dependency injection and
     * inversion of control.
     */
    @Autowired
    public ContentService(DataSource dataSource) {
        this.dataSource = dataSource;
        this.cal = Calendar.getInstance();
    }

    /**
     * Records a profile view made by another user.
     */
    public void recordProfileView(String userId, String viewerId) throws SQLException {
        if (userId.equals(viewerId)) {
            return;
        }

        final String sql = "INSERT INTO profile_views (viewerId, accountId) VALUES (?, ?)";
        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setString(1, viewerId);
            statement.setString(2, userId);
            statement.executeUpdate();
        }
    }

    public record ProfileStats(int views, List<User> followSuggestions) {}

    public ProfileStats getProfileStats(String userId) throws SQLException {
        final String viewsSql = "SELECT COUNT(*) AS viewCount FROM profile_views WHERE accountId = ?";
        final String suggestionSql = """
            SELECT DISTINCT u.userId, u.firstName, u.lastName
            FROM user u JOIN profile_views pv ON u.userId = pv.viewerId
            WHERE pv.accountId = ? AND u.userId != ? AND u.userId NOT IN ( SELECT following FROM following WHERE follower = ? )
            LIMIT 6
            """;

        int viewCount = 0;
        List<User> userSuggestion = new ArrayList<>();

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmts = conn.prepareStatement(viewsSql);
            PreparedStatement fstmt = conn.prepareStatement(suggestionSql)
        ) {
            pstmts.setString(1, userId);
            try (ResultSet rs = pstmts.executeQuery()) {
                if (rs.next()) {
                    viewCount = rs.getInt("viewCount");
                }
            }

            fstmt.setString(1, userId);
            fstmt.setString(2, userId);
            fstmt.setString(3, userId);
            try (ResultSet rs = fstmt.executeQuery()) {
                while (rs.next()) {
                    userSuggestion.add(new User(rs.getString("userId"), rs.getString("firstName"), rs.getString("lastName")));
                }
            }
        }

        return new ProfileStats(viewCount, userSuggestion);
    }

    /**
     * Returns all posts made by a specific user.
     */
    public List<Post> getUserPosts(String userId, String myUserId) throws SQLException {
        List<Post> posts = new ArrayList<>();

        final String sql = """
        SELECT p.postId, p.userId, p.content, DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
        (SELECT COUNT(ph.userId) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
        (SELECT COUNT(pc.commentId) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
        u.firstName, u.lastName,
        EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted,
        EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) AS isBookmarked
        FROM posts p
        JOIN user u ON p.userId = u.userId
        WHERE p.userId = ?
        ORDER BY p.postDate DESC;
        """;

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, myUserId);
            pstmt.setString(2, myUserId);
            pstmt.setString(3, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    posts.add(new Post(
                            rs.getString("postId"),
                            rs.getString("content"),
                            rs.getString("postDate"),
                            new User(
                                rs.getString("userId"),
                                rs.getString("firstName"),
                                rs.getString("lastName")
                            ),
                            rs.getInt("heartsCount"),
                            rs.getInt("commentsCount"),
                            rs.getBoolean("isHearted"),
                            rs.getBoolean("isBookmarked")
                    ));
                }
            }
        }

        return posts;
    }

    public Post getPostById(String postId, String myUserId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            final String sql = """
            SELECT p.postId, p.content,
            DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
            u.userId, u.firstName, u.lastName,
            (SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
            (SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
            EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted,
            EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) AS isBookmarked
            FROM posts p JOIN user u ON p.userId = u.userId WHERE p.postId = ?;
            """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, Integer.parseInt(myUserId));
                statement.setInt(2, Integer.parseInt(myUserId));
                statement.setInt(3, Integer.parseInt(postId));

                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        User user = new User(result.getString("userId"), result.getString("firstName"), result.getString("lastName"));
                        String dateFormat = result.getString("postDate");
                        Post post = new Post(
                            result.getString("postId"), result.getString("content"),
                            dateFormat, user,
                            result.getInt("heartsCount"),
                            result.getInt("commentsCount"),
                            result.getBoolean("isHearted"),
                            result.getBoolean("isBookmarked")
                        );
                        post.setIsShowComents(true);
                        return post;
                    }
                }
            }
        }

        return null;
    }

    public List<Post> getBookmarkedPosts(String myUserId) throws SQLException {
        List<Post> posts = new ArrayList<>();

        final String sql = """
        SELECT
            p.postId, p.content,
            DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
            (SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
            (SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
            u.userId, u.firstName, u.lastName,
            EXISTS (
                SELECT 1 FROM post_heart ph
                WHERE ph.postId = p.postId AND ph.userId = ?
            ) AS isHearted
        FROM posts p
        JOIN user u ON p.userId = u.userId
        JOIN post_bookmark pb ON p.postId = pb.postId
        WHERE pb.userId = ?
        ORDER BY p.postDate DESC
        """;

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, myUserId);
            pstmt.setString(2, myUserId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    boolean isBookmarked = true; // Since we are fetching bookmarked posts, this will always be true.

                    String postID = String.valueOf(rs.getInt("postId"));
                    String content = rs.getString("content");
                    String postDate = rs.getString("postDate");
                    int heartCount = rs.getInt("heartsCount");
                    int commentCount = rs.getInt("commentsCount");
                    boolean isHearted = rs.getBoolean("isHearted");

                    User user = new User(rs.getString("userId"),
                        rs.getString("firstName"), rs.getString("lastName"));
                    posts.add(new Post(postID, content, postDate, user, heartCount,
                        commentCount, isHearted, isBookmarked));
                }
            }
        }

        return posts;
    }

    public List<Comment> getPostComments(String postId) throws SQLException {
        List<Comment> comments = new ArrayList<>();

        try (Connection connection = dataSource.getConnection()) {
            final String sql2 = """
            SELECT c.postId, c.content,
            DATE_FORMAT(c.commentDate, '%b %d, %Y, %h:%i %p') AS commentDate,
            u.userId, u.firstName, u.lastName
            FROM post_comment c JOIN user u ON c.userId = u.userId WHERE c.postId = ?
            """;

            try (PreparedStatement statement = connection.prepareStatement(sql2)) {
                statement.setString(1, postId);

                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        User user = new User(result.getString("userId"), result.getString("firstName"), result.getString("lastName"));
                        String dateFormat = result.getString("commentDate");
                        Comment comment = new Comment(result.getString("postId"), result.getString("content"), dateFormat, user);
                        comments.add(comment);
                    }
                }
            }
        }

        return comments;
    }

    public void addComment(String userId, String parentPostId, String comment) throws SQLException {
        if (comment.trim().isEmpty()) {
            return;
        }

        final String sql = "INSERT INTO post_comment (postId, userId, content) VALUES (?, ?, ?)";

        try (Connection connection = this.dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, parentPostId);
                statement.setString(2, userId);
                statement.setString(3, comment);
                statement.executeUpdate();
            }
        }
    }

    public void setHeart(String loverId, String postId, boolean isAdd) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            String sql = isAdd
                ? "INSERT INTO post_heart (postId, userId) VALUES (?, ?)"
                : "DELETE FROM post_heart WHERE (postId, userId) = (?, ?);";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, postId);
                statement.setString(2, loverId);
                statement.executeUpdate();
            }
        }
    }

    public void setBookmark(String bookmarkerId, String postId, boolean isAdd) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            String sql = isAdd
                ? "INSERT INTO post_bookmark (postId, userId) VALUES (?, ?)"
                : "DELETE FROM post_bookmark WHERE (postId, userId) = (?, ?);";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, postId);
                statement.setString(2, bookmarkerId);
                statement.executeUpdate();
            }
        }
    }
}
