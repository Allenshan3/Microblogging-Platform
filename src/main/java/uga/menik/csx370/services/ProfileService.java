package uga.menik.csx370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.menik.csx370.models.User;

@Service
public class ProfileService {
    private final DataSource dataSource;

    @Autowired
    public ProfileService(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    public void getProfileViews(String viewerId, String userId) throws SQLException {
        if (!viewerId.equals(userId)) {
            String insertViewSQL = "INSERT INTO profile_views (viewerId, accountId) VALUES (?, ?)";
            try (Connection conn = dataSource.getConnection();
            PreparedStatement statement = conn.prepareStatement(insertViewSQL)) {
                statement.setInt(1, Integer.parseInt(viewerId));
                statement.setInt(2, Integer.parseInt(userId));
                statement.executeUpdate();
            }
       }
    }

    public int getViewCount(String userId) throws SQLException {
        String sql = "SELECT COUNT(*) AS viewCount FROM profile_views WHERE accountId = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, Integer.parseInt(userId));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // int viewCount = rs.getInt("viewCount");
                    // mv.addObject("viewCount", viewCount);
                    return rs.getInt("viewCount");
                } 
            }
        }
        return 0;
    }

    public List<User> getFollowSuggestions(String userId) throws SQLException {
        List<User> suggestions = new ArrayList<>();
        String sql = """
            SELECT MIN(u.userId) as userId, u.firstName, u.lastName
            FROM user u 
            JOIN profile_views pv ON u.userId = pv.viewerId
            WHERE pv.accountId = ? AND u.userId != ? AND u.userId NOT IN ( SELECT following FROM following WHERE follower = ? )
            GROUP BY u.firstName, u.lastName
            LIMIT 6
            """;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, Integer.parseInt(userId));
            stmt.setInt(2, Integer.parseInt(userId));
            stmt.setInt(3, Integer.parseInt(userId));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    suggestions.add(new User(rs.getString("userId"), rs.getString("firstName"), rs.getString("lastName")));
                }
            }
        }
        return suggestions;
    }


}