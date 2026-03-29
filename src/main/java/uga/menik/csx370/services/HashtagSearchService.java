package uga.menik.csx370.services;

import java.util.List;
import java.util.ArrayList;

import javax.naming.spi.DirStateFactory.Result;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.springframework.stereotype.Service;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.HashtagSearchService;

@Service
public class HashtagSearchService {
    private final DataSource dataSource;

    public HashtagSearchService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Post> getPostsMatchingHashtags(String[] tags, String currentUserId) throws SQLException {
        List<Post> posts = new ArrayList<>();
        String placeholders = String.join(", ", java.util.Collections.nCopies(tags.length, "?"));

        final String sql = """
                SELECT DISTINCT p.*, u.userId, u.firstName, u.lastName,
                    EXISTS(SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) as isHearted,
                    EXISTS(SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) as isBookmarked
                FROM posts p
                JOIN user u ON p.userId = u.userId
                JOIN PostHashtag pht ON p.postId = pht.postId
                JOIN Hashtag h ON pht.hashtagId = h.hashtagId
                WHERE h.tag IN (""" + placeholders + ")" + " ORDER BY p.postDate DESC";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, Integer.parseInt(currentUserId));
            pstmt.setInt(2, Integer.parseInt(currentUserId));
            for (int i = 0; i < tags.length; i++) {
                pstmt.setString(i + 3, tags[i].replace("#", "").toLowerCase());
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String postId = String.valueOf(rs.getInt("postId"));
                    String content = rs.getString("content");
                    String postDate = rs.getString("postDate");
                    int heartsCount = rs.getInt("heartsCount");
                    int commentsCount = rs.getInt("commentsCount");
                    boolean isHearted = rs.getBoolean("isHearted");
                    boolean isBookmarked = rs.getBoolean("isBookmarked");
                    User user = new User(rs.getString("userId"), rs.getString("firstName"), rs.getString("lastName"));
                    posts.add(new Post(postId, content, postDate, user, heartsCount, commentsCount, isHearted,
                            isBookmarked));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return posts;
    }
}
