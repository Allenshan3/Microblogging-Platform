/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;


import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.sql.DataSource;

import java.util.List;
import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.beans.factory.annotation.Autowired;


import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;
/**
 * Handles /bookmarks and its sub URLs.
 * No other URLs at this point.
 * 
 * Learn more about @Controller here: 
 * https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
 */
@Controller
@RequestMapping("/bookmarks")
public class BookmarksController {

    private final DataSource dataSource;
    private final UserService userService;

    @Autowired
    public BookmarksController (DataSource dataSource, UserService userService) {
        this.dataSource = dataSource;
        this.userService = userService;
    }

    /**
     * /bookmarks URL itself is handled by this.
     */
    @GetMapping
    public ModelAndView webpage() {
        // posts_page is a mustache template from src/main/resources/templates.
        // ModelAndView class enables initializing one and populating placeholders
        // in the template using Java objects assigned to named properties.
        ModelAndView mv = new ModelAndView("posts_page");

        String currentUserId = userService.getLoggedInUser().getUserId();
        List<Post> posts = new ArrayList<>();
        
        final String sql = """
            SELECT p.postId,
                   p.content,
                   DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
                   p.heartsCount,
                   p.commentsCount,
                   u.userId,
                   u.firstName,
                   u.lastName,
                   EXISTS (SELECT 1 FROM post_heart ph
                       WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted
            FROM posts p
            JOIN user u ON p.userId = u.userId
            JOIN post_bookmark pb ON p.postId = pb.postId
            WHERE pb.userId = ?
            ORDER BY p.postDate DESC
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, currentUserId);
                pstmt.setString(2, currentUserId);
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        System.out.println("DEBUG: Found bookmarked postId=" + rs.getInt("postId"));
                        String postID = String.valueOf(rs.getInt("postId"));
                        String content = rs.getString("content");
                        String postDate = rs.getString("postDate");
                        int heartCount = rs.getInt("heartsCount");
                        int commentCount = rs.getInt("commentsCount");
                        boolean isHearted = rs.getBoolean("isHearted");
                        boolean isBookmarked = true; // Since we are fetching bookmarked posts, this will always be true.
                        User user = new User(rs.getString("userId"), 
                                            rs.getString("firstName"), 
                                            rs.getString("lastName"));
                        posts.add(new Post(postID, content, postDate, user, heartCount, 
                        commentCount, isHearted, isBookmarked));    
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                mv.addObject("errorMessage", "An error occurred while fetching bookmarks. Please try again later.");
                // Handle the exception as needed, e.g., log it or set an error message for the view.
            }
        mv.addObject("posts", posts);

    
        // If an error occured, you can set the following property with the
        // error message to show the error message to the user.
        // String errorMessage = "Some error occured!";
        // mv.addObject("errorMessage", errorMessage);

        // Enable the following line if you want to show no content message.
        // Do that if your content list is empty.
        if (posts.isEmpty()) {
            mv.addObject("isNoContent", true);
        }

        return mv;
    }
    
}
