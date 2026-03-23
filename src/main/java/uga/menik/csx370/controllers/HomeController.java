/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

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

import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;


/**
 * This controller handles the home page and some of it's sub URLs.
 */
@Controller
@RequestMapping
public class HomeController {

    private final DataSource dataSource;
    private final UserService userService;

    public HomeController(DataSource dataSource, UserService userService) {
        this.dataSource = dataSource;
        this.userService = userService;
    }

    /**
     * This is the specific function that handles the root URL itself.
     * 
     * Note that this accepts a URL parameter called error.
     * The value to this parameter can be shown to the user as an error message.
     * See notes in HashtagSearchController.java regarding URL parameters.
     */
    @GetMapping
    public ModelAndView webpage(@RequestParam(name = "error", required = false) String error) {
        // See notes on ModelAndView in BookmarksController.java.
        ModelAndView mv = new ModelAndView("home_page"); 

        // Following line populates sample data.
        // You should replace it with actual data from the database.
        // List<Post> posts = Utility.createSamplePostsListWithoutComments();
        // mv.addObject("posts", posts);

        List<Post> posts = new ArrayList<>();
        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();

        try (Connection connection = dataSource.getConnection()) {
            // String sql = "SELECT p.postId, p.content, p.postDate, p.heartsCount, p.commentsCount, u.userId, u.firstName, u.lastName, ph.userId IS NOT NULL as isHearted, pb.userId IS NOT NULL as isBookmarked FROM posts p JOIN following f ON p.userId = f.following JOIN user u ON p.userId = u.userId LEFT JOIN post_heart ph ON p.postId = ph.postId AND ph.userId = ? LEFT JOIN post_bookmark pb ON p.postId = pb.postId AND pb.userId = ? WHERE f.follower = ? ORDER BY p.postDate DESC";
            String sql = "SELECT p.postId, p.content, p.postDate, " +
                "u.userId, u.firstName, u.lastName, " +
                "(SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount, " +
                "(SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount, " +
                "ph.userId IS NOT NULL AS isHearted, " +
                "pb.userId IS NOT NULL AS isBookmarked " +
                "FROM posts p " +
                "JOIN following f ON p.userId = f.following " +
                "JOIN user u ON p.userId = u.userId " +
                "LEFT JOIN post_heart ph ON p.postId = ph.postId AND ph.userId = ? " +
                "LEFT JOIN post_bookmark pb ON p.postId = pb.postId AND pb.userId = ? " +
                "WHERE f.follower = ? " +
                "ORDER BY p.postDate DESC";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, Integer.parseInt(userId));
                statement.setInt(2, Integer.parseInt(userId));
                statement.setInt(3, Integer.parseInt(userId));
                try (ResultSet result = statement.executeQuery()) {
                    // posts = new ArrayList<>();
                    while (result.next()) {
                        User user = new User(result.getString("userId"), result.getString("firstName"), result.getString("lastName"));
                        
                        // Post post = new Post(result.getString("postId"), result.getString("content"), result.getString("postDate"), user, result.getInt("heartsCount"), result.getInt("commentsCount"), result.getBoolean("isHearted"), result.getBoolean("isBookmarked"));
                        String dateFormat = result.getTimestamp("postDate").toLocalDateTime().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a"));
                        
                        Post post = new Post(result.getString("postId"), result.getString("content"), dateFormat, user, result.getInt("heartsCount"), result.getInt("commentsCount"), result.getBoolean("isHearted"), result.getBoolean("isBookmarked"));                        
                        posts.add(post);
                    }
                }
                
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mv.addObject("errorMessage", "Unable to load post");
        }
        }
        mv.addObject("posts", posts);


        // If an error occured, you can set the following property with the
        // error message to show the error message to the user.
        // An error message can be optionally specified with a url query parameter too.
        String errorMessage = error;
        mv.addObject("errorMessage", errorMessage);

        // Enable the following line if you want to show no content message.
        // Do that if your content list is empty.
        // mv.addObject("isNoContent", true);
        if (posts.isEmpty()) {
            mv.addObject("isNoContent", true);
        } 

        return mv;
    }

    /**
     * This function handles the /createpost URL.
     * This handles a post request that is going to be a form submission.
     * The form for this can be found in the home page. The form has a
     * input field with name = posttext. Note that the @RequestParam
     * annotation has the same name. This makes it possible to access the value
     * from the input from the form after it is submitted.
     */
    @PostMapping("/createpost")
    public String createPost(@RequestParam(name = "posttext") String postText) {
        System.out.println("User is creating post: " + postText);

        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();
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
                String message = URLEncoder.encode("Failed to create the post. Please try again.",
                        StandardCharsets.UTF_8);
                return "redirect:/?error=" + message;
            }
        } else {
            // The user is not authenticated. You can redirect them to the login page or
            // show an error message.
            String message = URLEncoder.encode("Please log in to create a post.", StandardCharsets.UTF_8);
            return "redirect:/?error=" + message;
        }
        // Redirect the user if the post creation is a success.
        // return "redirect:/";
        // Redirect the user with an error message if there was an error.

        return "redirect:/";
    }

}
