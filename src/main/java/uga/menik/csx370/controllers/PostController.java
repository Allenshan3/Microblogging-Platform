/**
Copyright (c) 2024 Sami Menik, PhD. All rights reserved.

This is a project developed by Dr. Menik to give the students an opportunity to apply database concepts learned in the class in a real world project. Permission is granted to host a running version of this software and to use images or videos of this work solely for the purpose of demonstrating the work to potential employers. Any form of reproduction, distribution, or transmission of the software's source code, in part or whole, without the prior written consent of the copyright owner, is strictly prohibited.
*/
package uga.menik.csx370.controllers;

import java.net.URLEncoder;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;
import jakarta.servlet.http.HttpServletRequest; 

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import uga.menik.csx370.models.Comment;
import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;
import uga.menik.csx370.services.UserService;
import uga.menik.csx370.services.ContentService;


/**
 * Handles /post URL and its sub urls.
 */
@Controller
@RequestMapping("/post")
public class PostController {
    private final UserService userService;
    private final ContentService contentService;

    public PostController(ContentService contentService, UserService userService) {
        this.userService = userService;
        this.contentService = contentService;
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
    public ModelAndView webpage(
            @PathVariable("postId") String postId,
            @RequestParam(name = "error", required = false) String error
    ) {
        ModelAndView mv = new ModelAndView("posts_page");

        if (!userService.isAuthenticated()) {
            return mv;
        }

        List<Post> posts = new ArrayList<>();
        List<Comment> comments;
        String myUserId = userService.getLoggedInUser().getUserId();

        try {
            posts.add(this.contentService.getPostById(postId, myUserId));
            comments = this.contentService.getPostComments(postId);

            mv.addObject("posts", posts);
            mv.addObject("comments", comments);

            if (posts.size() == 0) {
                mv.addObject("isNoContent", true);
            }
        } catch (Exception e) {
            error += e.getMessage();
            e.printStackTrace();
            mv.addObject("isNoContent", true);
        }

        mv.addObject("errorMessage", error);

        return mv;
    }

    /**
     * Handles comments added on posts.
     * See comments on webpage function to see how path variables work here.
     * This function handles form posts.
     * See comments in HomeController.java regarding form submissions.
     */
    @PostMapping("/{postId}/comment")
    public String postComment(
        @PathVariable("postId") String postId,
        @RequestParam(name = "comment") String comment
    ) {
        String myUserId = userService.getLoggedInUser().getUserId();
        if (myUserId.isEmpty()) {
            return "redirect:/login";
        }

        try {
            this.contentService.addComment(myUserId, postId, comment);
            return "redirect:/post/" + postId;
        } catch (Exception e) {
            e.printStackTrace();
            String message = URLEncoder.encode("Failed to post the comment. Try again or else.", StandardCharsets.UTF_8);
            return "redirect:/post/" + postId + "?error=" + message;
        }
    }

    /**
     * Handles likes added on posts.
     * See comments on webpage function to see how path variables work here.
     * See comments in PeopleController.java in followUnfollowUser function regarding
     * get type form submissions and how path variables work.
     */
    @GetMapping("/{postId}/heart/{isAdd}")
    public String addOrRemoveHeart(
        @PathVariable("postId") String postId,
        @PathVariable("isAdd") Boolean isAdd
    ) {
        if (!userService.isAuthenticated()) {
            String message = URLEncoder.encode("Log in to (un)heart a post.", StandardCharsets.UTF_8);
            return "redirect:/login?error=" + message;
        } 

        String myUserId = userService.getLoggedInUser().getUserId();
        try {
            this.contentService.setHeart(myUserId, postId, isAdd);
            return "redirect:/post/" + postId;
        } catch (Exception e) {
            e.printStackTrace();
            String message = URLEncoder.encode("Failed to (un)like the post. Please try again.", StandardCharsets.UTF_8);
            return "redirect:/post/" + postId + "?error=" + message;
        }
    }

    /**
     * Handles bookmarking posts.
     * See comments on webpage function to see how path variables work here.
     * See comments in PeopleController.java in followUnfollowUser function regarding
     * get type form submissions.
     */
    @GetMapping("/{postId}/bookmark/{isAdd}")
    public String addOrRemoveBookmark(
        @PathVariable("postId") String postId,
        @PathVariable("isAdd") Boolean isAdd
    ) {
        if (!userService.isAuthenticated()) {
            String message = URLEncoder.encode("Log in to (un)bookmark a post.", StandardCharsets.UTF_8);
            return "redirect:/login?error=" + message;
        }

        String myUserId = userService.getLoggedInUser().getUserId();
        try {
            this.contentService.setBookmark(myUserId, postId, isAdd);
            return "redirect:/post/" + postId;
        } catch (Exception e) {
            e.printStackTrace();
            String message = URLEncoder.encode("Failed to (un)bookmark the post. Please try again.", StandardCharsets.UTF_8);
            return "redirect:/post/" + postId + "?error=" + message;
        }
    }
}
