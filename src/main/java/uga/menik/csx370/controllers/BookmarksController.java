/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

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
import uga.menik.csx370.services.ContentService;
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
    private final ContentService contentService;
    private final UserService userService;

    @Autowired
    public BookmarksController(ContentService contentService, UserService userService) {
        this.contentService = contentService;
        this.userService = userService;
    }

    /**
     * /bookmarks URL itself is handled by this.
     */
    @GetMapping
    public ModelAndView webpage() {
        ModelAndView mv = new ModelAndView("posts_page");

        if (!userService.isAuthenticated()) {
            return mv;
        }
        String myUserId = userService.getLoggedInUser().getUserId();

        try {
            List<Post> posts = this.contentService.getBookmarkedPosts(myUserId);

            mv.addObject("posts", posts);
            if (posts.isEmpty()) {
                mv.addObject("isNoContent", true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            mv.addObject("errorMessage", "An error occurred while fetching bookmarks. Please try again later.");
            mv.addObject("isNoContent", true);
        }

        return mv;
    }
}
