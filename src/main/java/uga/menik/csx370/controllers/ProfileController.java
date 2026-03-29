/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.ProfileService;
import uga.menik.csx370.services.UserService;


/**
 * Handles /profile URL and its sub URLs.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    // UserService has user login and registration related functions.
    private final UserService userService;
    private final ProfileService profileService;
    private final DataSource dataSource;

    /**
     * See notes in AuthInterceptor.java regarding how this works
     * through dependency injection and inversion of control.
     */
    @Autowired
    public ProfileController(UserService userService, ProfileService profileService, DataSource datasource) {
        this.userService = userService;
        this.dataSource = datasource;
        this.profileService = profileService;
    }

    /**
     * This function handles /profile URL itself.
     * This serves the webpage that shows posts of the logged in user.
     */
    @GetMapping
    public ModelAndView profileOfLoggedInUser() {
        System.out.println("User is attempting to view profile of the logged in user.");
        return profileOfSpecificUser(userService.getLoggedInUser().getUserId());
    }

    /**
     * This function handles /profile/{userId} URL.
     * This serves the webpage that shows posts of a speific user given by userId.
     * See comments in PeopleController.java in followUnfollowUser function regarding
     * how path variables work.
     */
    @GetMapping("/{userId}")
    public ModelAndView profileOfSpecificUser(@PathVariable("userId") String userId) {
        System.out.println("User is attempting to view profile: " + userId);
        ModelAndView mv = new ModelAndView("posts_page");
        List<Post> posts = new ArrayList<>();
        List<User> userSuggestion = new ArrayList<>();


        final String sql = """
        SELECT p.postId, p.userId, p.content, p.postDate,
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

        // try (Connection conn = dataSource.getConnection()) {
        try {
            profileService.getProfileViews(userService.getLoggedInUser().getUserId(), userId);
            // PreparedStatement pstmt = conn.prepareStatement(sql)


            // if (!userId.equals(userService.getLoggedInUser().getUserId())) {
            //     String insertViewSQL = "INSERT INTO profile_views (viewerId, accountId) VALUES (?, ?)";
            //     try (PreparedStatement statement = conn.prepareStatement(insertViewSQL)) {
            //         statement.setInt(1, Integer.parseInt(userService.getLoggedInUser().getUserId()));
            //         statement.setInt(2, Integer.parseInt(userId));
            //         statement.executeUpdate();
            //     } 
            // } 
            
            if (userId.equals(userService.getLoggedInUser().getUserId())) {
                mv.addObject("viewCount", profileService.getViewCount(userId));
                userSuggestion = profileService.getFollowSuggestions(userId);
            }

            try (Connection conn = dataSource.getConnection();
            
                PreparedStatement prepStatement = conn.prepareStatement(sql)) {
                prepStatement.setInt(1, Integer.parseInt(userService.getLoggedInUser().getUserId()));
                prepStatement.setInt(2, Integer.parseInt(userService.getLoggedInUser().getUserId()));
                prepStatement.setInt(3, Integer.parseInt(userId));

            // PrepStatement.setString(1, userId);


            try (ResultSet rs = prepStatement.executeQuery()) {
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
        } catch (Exception e) {
            e.printStackTrace();
        } 


        //to get view count 
        // if (userId.equals(userService.getLoggedInUser().getUserId())) {
        //     try (PreparedStatement pstmts = conn.prepareStatement(
        //      "SELECT COUNT(*) AS viewCount FROM profile_views WHERE accountId = ?")) {
        //         pstmts.setInt(1, Integer.parseInt(userId));
        //         try (ResultSet rs = pstmts.executeQuery()) {
        //             if (rs.next()) {
        //                 int viewCount = rs.getInt("viewCount");
        //                 mv.addObject("viewCount", viewCount);
        //             } 
        //         } 
        //     } 


        // if (userService.getLoggedInUser().getUserId().equals(userId)) {
            // String SuggestionSQL = """
            //     SELECT DISTINCT u.userId, u.firstName, u.lastName
            //     FROM user u JOIN profile_views pv ON u.userId = pv.viewerId
            //     WHERE pv.accountId = ? AND u.userId != ? AND u.userId NOT IN ( SELECT following FROM following WHERE follower = ? )
            //     LIMIT 6
            //     """;
            // try (PreparedStatement SuggestionStatement = conn.prepareStatement(SuggestionSQL)) {
            //     SuggestionStatement.setInt(1, Integer.parseInt(userId));
            //     SuggestionStatement.setInt(2, Integer.parseInt(userId));
            //     SuggestionStatement.setInt(3, Integer.parseInt(userId));
            //     try (ResultSet rs = SuggestionStatement.executeQuery()) {
            //         while (rs.next()) {
            //             userSuggestion.add(new User(rs.getString("userId"), rs.getString("firstName"), rs.getString("lastName")));
            //         } 
            //     } 

            // }


            mv.addObject("userSuggestion", userSuggestion);
            mv.addObject("posts", posts);

        if (posts.size() == 0) {
            mv.addObject("isNoContent", true);
        }

        return mv;
    }
}


