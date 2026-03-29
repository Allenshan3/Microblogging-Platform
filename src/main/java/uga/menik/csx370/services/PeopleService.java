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

import uga.menik.csx370.models.FollowableUser;


/**
 * This service contains people related functions.
 */
@Service
public class PeopleService {
    private final DataSource dataSource;
    private final Calendar cal;

    /**
     * See AuthInterceptor notes regarding dependency injection and
     * inversion of control.
     */
    @Autowired
    public PeopleService(DataSource dataSource) {
        this.dataSource = dataSource;
        this.cal = Calendar.getInstance();
    }

    public void makeFollowerRecord(String follower, String following) throws SQLException {
        final String sql = "insert into following (follower, following, date_followed) values (?, ?, ?);";

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, follower);
            pstmt.setString(2, following);
            pstmt.setTimestamp(3, new Timestamp(this.cal.getTimeInMillis()));
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected != 1) {
                throw new SQLException("Couldn't write record to database.");
            }
        }
    }

    public void removeFollowerRecord(String follower, String following) throws SQLException {
        final String sql = "delete from following where follower = ? and following = ? limit 1;";

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, follower);
            pstmt.setString(2, following);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected != 1) {
                throw new SQLException("Couldn't delete record.");
            }
        }
    }

    /**
     * This function should query and return all users that
     * are followable. The list should not contain the user
     * with id userIdToExclude.
     */
    public List<FollowableUser> getFollowableUsers(String userIdToExclude) throws SQLException {
        final String sql = """
        with last_post_dates as (
            select userId, max(postDate) as lastPostDate
            from posts
            group by userId
        )
        select
            user.userId, firstName, lastName,
            DATE_FORMAT(lpd.lastPostDate, '%b %d, %Y, %h:%i %p') AS lastPostDate,
            date_followed is not null as isFollowed
        from user
        left join last_post_dates lpd on lpd.userId = user.userId
        left join following f on f.following = user.userId and f.follower = ?
        where user.userId != ?;
        """;

        List<FollowableUser> buf = new ArrayList<>();

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, userIdToExclude);
            pstmt.setString(2, userIdToExclude);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    var lastActiveDate = rs.getString("lastPostDate");
                    if (lastActiveDate == null) {
                        lastActiveDate = "Unknown";
                    }

                    buf.add(new FollowableUser(
                            rs.getString("userId"),
                            rs.getString("firstName"),
                            rs.getString("lastName"),
                            rs.getBoolean("isFollowed"),
                            lastActiveDate
                    ));
                }
            }
        }

        return buf;
    }
}
