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
import uga.menik.csx370.services.HomeService;


/**
 * This controller handles the home page and some of it's sub URLs.
 */
@Controller
@RequestMapping
public class HomeController {
    private final DataSource dataSource;
    private final UserService userService;
    private final HomeService homeService;

    public HomeController(DataSource dataSource, UserService userService, HomeService homeService) {
        this.dataSource = dataSource;
        this.userService = userService;
        this.homeService = homeService;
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

        List<Post> posts = new ArrayList<>();
        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();

            try {
                posts = homeService.getPostsForHomePage(userId);
                mv.addObject("posts", posts);
            } catch (SQLException e) {
                e.printStackTrace();
                error = "Unable to load posts for home page.";
                mv.addObject("errorMessage", error);
            }
        }

        if (error != null) {
            mv.addObject("errorMessage", error);
        }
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
    public String createPost(@RequestParam(name = "posttext") String postText) throws SQLException {
        System.out.println("User is creating post: " + postText);

        if (userService.isAuthenticated()) {
            String userId = userService.getLoggedInUser().getUserId();
            try {
                homeService.createPostService(userId, postText);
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

        return "redirect:/";
    }
}
