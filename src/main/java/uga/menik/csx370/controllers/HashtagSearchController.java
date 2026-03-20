/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;

import javax.naming.spi.DirStateFactory.Result;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.utility.Utility;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;


/**
 * Handles /hashtagsearch URL and possibly others.
 * At this point no other URLs.
 */
@Controller
@RequestMapping("/hashtagsearch")
public class HashtagSearchController {

    private final DataSource dataSource;
    private final UserService userService;

    public HashtagSearchController(DataSource dataSource, UserService userService) {
        this.dataSource = dataSource;
        this.userService = userService;
    }

    /**
     * This function handles the /hashtagsearch URL itself.
     * This URL can process a request parameter with name hashtags.
     * In the browser the URL will look something like below:
     * http://localhost:8081/hashtagsearch?hashtags=%23amazing+%23fireworks
     * Note: the value of the hashtags is URL encoded.
     */
    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "hashtags") String hashtags) {
        System.out.println("User is searching: " + hashtags);
        
        Map<String, Post> postMap = new LinkedHashMap<>();
        String currentUserId = userService.getLoggedInUser().getUserId();
        String[] tags = hashtags.split("\\s+");
        String placeholders = String.join(", ", java.util.Collections.nCopies(tags.length, "?"));
        final String sql = "select * from Hashtag where tag in (" + placeholders + ")";
        try (Connection conn = dataSource.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            for (int i = 0; i < tags.length; i++) {
                pstmt.setString(i + 1, tags[i].replace("#", "").toLowerCase()); 
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int hashtagId = rs.getInt("hashtagId");
                    try (Connection conn2 = dataSource.getConnection()) {
                        final String sql2 = "select * from PostHashtag where hashtagId = ?";
                        PreparedStatement pstmt2 = conn2.prepareStatement(sql2);
                        pstmt2.setInt(1, hashtagId);
                        try (ResultSet rs2 = pstmt2.executeQuery()) {
                            while (rs2.next()) {
                                int postId = rs2.getInt("postId");
                                try (Connection conn3 = dataSource.getConnection()) {
                                    final String sql3 = "select * from posts where postId = ?";
                                    PreparedStatement pstmt3 = conn3.prepareStatement(sql3);
                                    pstmt3.setInt(1, postId);
                                    try (ResultSet rs3 = pstmt3.executeQuery()) {
                                        while (rs3.next()) {
                                            String content = rs3.getString("content");
                                            String postId2 = String.valueOf(rs3.getInt("postId"));
                                            String postDate = rs3.getString("postDate");
                                            int heartsCount = rs3.getInt("heartsCount");
                                            int commentsCount = rs3.getInt("commentsCount");
                                            boolean isHearted = false;
                                            boolean isBookmarked = false;
                                            try (Connection conn5 = dataSource.getConnection()) {
                                                final String sql5 = "select * from post_heart where postId = ? and userId = ?";
                                                PreparedStatement pstmt5 = conn5.prepareStatement(sql5);
                                                pstmt5.setInt(1, Integer.parseInt(postId2));
                                                pstmt5.setString(2, currentUserId);
                                                try (ResultSet rs5 = pstmt5.executeQuery()) {
                                                    isHearted = rs5.next();
                                                }
                                            } catch (SQLException e) {
                                                e.printStackTrace();
                                            }
                                            try (Connection conn6 = dataSource.getConnection()) {
                                                final String sql6 = "select * from post_bookmark where postId = ? and userId = ?";
                                                PreparedStatement pstmt6 = conn6.prepareStatement(sql6);
                                                pstmt6.setInt(1, Integer.parseInt(postId2));
                                                pstmt6.setString(2, currentUserId);
                                                try (ResultSet rs6 = pstmt6.executeQuery()) {
                                                    isBookmarked = rs6.next();
                                                }
                                            } catch (SQLException e) {
                                                e.printStackTrace();
                                            }
                                            try (Connection conn4 = dataSource.getConnection()) {
                                                final String sql4 = "select * from user where userId = (select userId from posts where postId = ?)";
                                                PreparedStatement pstmt4 = conn4.prepareStatement(sql4);
                                                pstmt4.setInt(1, Integer.parseInt(postId2));
                                                try (ResultSet rs4 = pstmt4.executeQuery()) {
                                                    rs4.next();
                                                    String userId = rs4.getString("userId");
                                                    String firstName = rs4.getString("firstName");
                                                    String lastName = rs4.getString("lastName");
                                                    User user = new User(userId, firstName, lastName);
                                                    postMap.put(postId2, new Post(postId2, content, postDate, user, heartsCount, commentsCount, isHearted, isBookmarked));
                                                }
                                            } catch (SQLException e) {
                                                e.printStackTrace();
                                            }
                                        }
                                    }
                                } catch (SQLException e) {
                                    e.printStackTrace();

                                }
                            }
                        }            
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        List<Post> posts = new ArrayList<>(postMap.values());
        posts.sort((a, b) -> b.getPostDate().compareTo(a.getPostDate()));
        // See notes on ModelAndView in BookmarksController.java.
        ModelAndView mv = new ModelAndView("posts_page");

        // Following line populates sample data.
        // You should replace it with actual data from the database.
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
