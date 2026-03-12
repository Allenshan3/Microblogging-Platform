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
        String currentUserId = userService.getLoggedInUser().getUserId();

        List<Post> posts = new ArrayList<>();
        String[] tags = hashtags.split("\\s+");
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
        if (posts.isEmpty()) {
            mv.addObject("isNoContent", true);
        }

        return mv;
    }

}
