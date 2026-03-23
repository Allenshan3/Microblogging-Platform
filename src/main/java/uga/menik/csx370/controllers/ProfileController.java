/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

import java.util.List;

import java.sql.PreparedStatement;
import java.sql.Connection;
import javax.sql.DataSource;
import java.sql.ResultSet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.services.UserService;
import uga.menik.csx370.models.User;
import uga.menik.csx370.utility.Utility;
import java.util.ArrayList;

/**
 * Handles /profile URL and its sub URLs.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    // UserService has user login and registration related functions.
    private final UserService userService;
    private DataSource dataSource;

    /**
     * See notes in AuthInterceptor.java regarding how this works 
     * through dependency injection and inversion of control.
     */
    @Autowired
    public ProfileController(UserService userService, DataSource datasource) {
        this.userService = userService;
        this.dataSource = datasource;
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
        
        // See notes on pModelAndView in BookmarksController.java.
        ModelAndView mv = new ModelAndView("posts_page");

        // Following line populates sample data.
        // List<Post> posts = Utility.createSamplePostsListWithoutComments();
        // You should replace it with actual data from the database.
        // ----------------------------------------------------------
        List<Post> posts = new ArrayList<>();
        final String sql = 
              
                "SELECT p.postId, p.userId, p.content, p.postDate, "
                + "(SELECT COUNT(ph.userId) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount, "
                + "(SELECT COUNT(pc.commentId) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount, "
                + "u.firstName, u.lastName, "
                + "EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = " + userService.getLoggedInUser().getUserId() + ") AS isHearted, "
                + "EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = " + userService.getLoggedInUser().getUserId() + ") AS isBookmarked "
                + "FROM posts p "
                +   "JOIN user u ON p.userId = u.userId AND p.userId = " + userId
                + " ORDER BY p.postDate DESC;"
            ;
        try (Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                
                while (rs.next()) {
                    posts.add(new Post(rs.getString("postId"),
                        rs.getString("content"),
                        rs.getString("postDate"), 
                        new User(rs.getString("userId"), rs.getString("firstName"),rs.getString("lastName")), // get the User object that matches with the given userId,
                        rs.getInt("heartsCount"),
                        rs.getInt("commentsCount"),
                        rs.getBoolean("isHearted"),
                        rs.getBoolean("isBookmarked")
                        
            ));
        
            } // while
        
            mv.addObject("posts", posts);

        } // try

        return mv;

    } catch (Exception e) {
        e.printStackTrace();
    } // try
        
        // ----------------------------------------------------------
        
        mv.addObject("posts", posts);

        // If an error occured, you can set the following property with the
        // error message to show the error message to the user.
        // String errorMessage = "Some error occured!";
        // mv.addObject("errorMessage", errorMessage);

        // Enable the following line if you want to show no content message.
        // Do that if your content list is empty.
        // mv.addObject("isNoContent", true);
        
        return mv;
    }


    
}
