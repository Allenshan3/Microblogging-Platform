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
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;
import uga.menik.csx370.services.ContentService;
import uga.menik.csx370.services.ContentService.ProfileStats;
import java.util.ArrayList;

/**
 * Handles /profile URL and its sub URLs.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final UserService userService;
    private final ContentService contentService;

    /**
     * See notes in AuthInterceptor.java regarding how this works
     * through dependency injection and inversion of control.
     */
    @Autowired
    public ProfileController(UserService userService, ContentService contentService) {
        this.userService = userService;
        this.contentService = contentService;
    }

    /**
     * This function handles /profile URL itself.
     * This serves the webpage that shows posts of the logged in user.
     */
    @GetMapping
    public ModelAndView profileOfLoggedInUser() {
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
        ModelAndView mv = new ModelAndView("posts_page");

        if (!userService.isAuthenticated()) {
            return mv;
        }
        String myUserId = userService.getLoggedInUser().getUserId();

        try {
            this.contentService.recordProfileView(userId, myUserId);
            List<Post> posts = this.contentService.getUserPosts(userId, this.userService.getLoggedInUser().getUserId());
            mv.addObject("posts", posts);

            if (posts.size() == 0) {
                mv.addObject("isNoContent", true);
            }

            if (userId.equals(myUserId)) {
                var stats = this.contentService.getProfileStats(userId);
                mv.addObject("viewCount", stats.views());
                mv.addObject("userSuggestion", stats.followSuggestions());
            }
        } catch (Exception e) {
            e.printStackTrace();
            String error = "Sorry, this profile could not be loaded. Try not to try again.";
            mv.addObject("errorMessage", error);
        }

        return mv;
    }
}


