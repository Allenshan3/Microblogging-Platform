/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

import java.net.URLEncoder;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.Comment;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;


/**
 * Handles /post URL and its sub urls.
 */
@Controller
@RequestMapping("/post")
public class PostController {
    private final DataSource dataSource;
    private final UserService userService;
    public PostController(DataSource dataSource, UserService userService) {
        this.dataSource = dataSource;
        this.userService = userService;

    }

    /**
     * This function handles the /post/{postId} URL.
     * This handlers serves the web page for a specific post.
     * Note there is a path variable {postId}.
     * An example URL handled by this function looks like below:
     * http://localhost:8081/post/1
     * The above URL assigns 1 to postId.
     * 
     * See notes from HomeController.java regardig error URL parameter.
     */
    @GetMapping("/{postId}")
    public ModelAndView webpage(@PathVariable("postId") String postId,
            @RequestParam(name = "error", required = false) String error) {
        System.out.println("The user is attempting to view post with id: " + postId);
        // See notes on ModelAndView in BookmarksController.java.
        ModelAndView mv = new ModelAndView("posts_page");

        List<Post> posts = new ArrayList<>();
        List<Comment> comments = new ArrayList<>();

        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();

            try (Connection connection = dataSource.getConnection()) {



                String sql = "SELECT p.postId, p.content, " +
                    "DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate, " +
                    "u.userId, u.firstName, u.lastName, " +
                    "(SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount, " +
                    "(SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount, " +
                    "EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted, " +
                    "EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) AS isBookmarked " +
                    "FROM posts p JOIN user u ON p.userId = u.userId WHERE p.postId = ?";

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    // String userId = userService.getLoggedInUser().getUserId();
                    statement.setInt(1, Integer.parseInt(userId));
                    statement.setInt(2, Integer.parseInt(userId));
                    statement.setInt(3, Integer.parseInt(postId));

                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                        User user = new User(result.getString("userId"), result.getString("firstName"), result.getString("lastName"));
                        // String dateFormat = result.getTimestamp("postDate").toLocalDateTime().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a"));
                        String dateFormat = result.getString("postDate");
                        Post post = new Post(result.getString("postId"), result.getString("content"), dateFormat, user, result.getInt("heartsCount"), result.getInt("commentsCount"), result.getBoolean("isHearted"), result.getBoolean("isBookmarked"));                        
                        posts.add(post);
                        post.setIsShowComents(true);
                     }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                String sql2 = "SELECT c.postId, c.content, " +
                    "DATE_FORMAT(c.commentDate, '%b %d, %Y, %h:%i %p') AS commentDate, " +
                    "u.userId, u.firstName, u.lastName " +
                    "FROM post_comment c JOIN user u ON c.userId = u.userId WHERE c.postId = ?";

                try (PreparedStatement statement = connection.prepareStatement(sql2)) {
                    // String userId = userService.getLoggedInUser().getUserId();
                    statement.setInt(1, Integer.parseInt(postId));

                    try (ResultSet result = statement.executeQuery()) {
                        while (result.next()) {
                        User user = new User(result.getString("userId"), result.getString("firstName"), result.getString("lastName"));
                        String dateFormat = result.getString("commentDate");
                        Comment comment = new Comment(result.getString("postId"), result.getString("content"), dateFormat, user);
                        comments.add(comment);
                     }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        mv.addObject("posts", posts); 
        mv.addObject("comments", comments); 
                        

        // Following line populates sample data.
        // You should replace it with actual data from the database.
        // List<ExpandedPost> posts = Utility.createSampleExpandedPostWithComments();
        // mv.addObject("posts", posts);

        // If an error occured, you can set the following property with the
        // error message to show the error message to the user.
        // An error message can be optionally specified with a url query parameter too.
        String errorMessage = error;
        mv.addObject("errorMessage", errorMessage);

        // Enable the following line if you want to show no content message.
        // Do that if your content list is empty.
        // mv.addObject("isNoContent", true);

        return mv;
    }

    /**
     * Handles comments added on posts.
     * See comments on webpage function to see how path variables work here.
     * This function handles form posts.
     * See comments in HomeController.java regarding form submissions.
     */
    @PostMapping("/{postId}/comment")
    public String postComment(@PathVariable("postId") String postId,
            @RequestParam(name = "comment") String comment) {
        System.out.println("The user is attempting add a comment:");
        System.out.println("\tpostId: " + postId);
        System.out.println("\tcomment: " + comment);
        String loggedInUserId = userService.getLoggedInUser().getUserId();
        if (loggedInUserId.isEmpty()) {
            return "redirect:/login";
        }

        try (Connection connection = dataSource.getConnection()) {
            String sql = "INSERT INTO post_comment (postId, userId, content) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, Integer.parseInt(postId));
                statement.setInt(2, Integer.parseInt(loggedInUserId));
                statement.setString(3, comment);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            String message = URLEncoder.encode("Failed to post the comment. Please try again.", 
                StandardCharsets.UTF_8);
            return "redirect:/post/" + postId + "?error=" + message;
        }

        // Redirect the user if the comment adding is a success.
        // return "redirect:/post/" + postId;

        // Redirect the user with an error message if there was an error.
        // String message = URLEncoder.encode("Failed to post the comment. Please try again.",
        //         StandardCharsets.UTF_8);
        return "redirect:/post/" + postId;
    }

    /**
     * Handles likes added on posts.
     * See comments on webpage function to see how path variables work here.
     * See comments in PeopleController.java in followUnfollowUser function regarding 
     * get type form submissions and how path variables work.
     */
    @GetMapping("/{postId}/heart/{isAdd}")
    public String addOrRemoveHeart(@PathVariable("postId") String postId,
            @PathVariable("isAdd") Boolean isAdd) {
        System.out.println("The user is attempting add or remove a heart:");
        System.out.println("\tpostId: " + postId);
        System.out.println("\tisAdd: " + isAdd);


        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();
            try (Connection connection = dataSource.getConnection()) {
                String sql = isAdd ? "INSERT INTO post_heart (postId, userId) VALUES (?, ?)" : "DELETE FROM post_heart WHERE postId = ? AND userId = ?";

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, Integer.parseInt(postId));
                    statement.setInt(2, Integer.parseInt(userId));
                    statement.executeUpdate();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                String message = URLEncoder.encode("Failed to (un)like the post. Please try again.", 
                StandardCharsets.UTF_8);
                return "redirect:/post/" + postId + "?error=" + message;
                }
                return "redirect:/post/" + postId;
        } else {
            String message = URLEncoder.encode("Log in to (un)heart a post.",
            StandardCharsets.UTF_8);
            return "redirect:/login?error=" + message;
        }   



        // Redirect the user if the comment adding is a success.
        // return "redirect:/post/" + postId;

        // Redirect the user with an error message if there was an error.
        
    }

    /**
     * Handles bookmarking posts.
     * See comments on webpage function to see how path variables work here.
     * See comments in PeopleController.java in followUnfollowUser function regarding 
     * get type form submissions.
     */
    @GetMapping("/{postId}/bookmark/{isAdd}")
    public String addOrRemoveBookmark(@PathVariable("postId") String postId,
            @PathVariable("isAdd") Boolean isAdd,
            HttpServletRequest request) {
        System.out.println("The user is attempting add or remove a bookmark:");
        System.out.println("\tpostId: " + postId);
        System.out.println("\tisAdd: " + isAdd);


        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();
            try (Connection connection = dataSource.getConnection()) {
                String sql = isAdd ? "INSERT INTO post_bookmark (postId, userId) VALUES (?, ?)" : "DELETE FROM post_bookmark WHERE postId = ? AND userId = ?";

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, Integer.parseInt(postId));
                    statement.setInt(2, Integer.parseInt(userId));
                    statement.executeUpdate();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                String message = URLEncoder.encode("Failed to (un)bookmark the post. Please try again.", 
                StandardCharsets.UTF_8);
                return "redirect:/post/" + postId + "?error=" + message;
                }
                return "redirect:/post/" + postId;
        } else {
            String message = URLEncoder.encode("Log in to (un)bookmark a post.",
            StandardCharsets.UTF_8);
            return "redirect:/login?error=" + message;
        }


        // Redirect the user if the comment adding is a success.
        // return "redirect:/post/" + postId;

        // Redirect the user with an error message if there was an error.
        // String message = URLEncoder.encode("Failed to (un)bookmark the post. Please try again.",
        //         StandardCharsets.UTF_8);
        // return "redirect:/post/" + postId + "?error=" + message;
    }

}
