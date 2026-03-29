-- Add SQL queries into here 

-- Bookmark Service Query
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

-- Hashtag Search Service Query 
SELECT DISTINCT p.*, u.userId, u.firstName, u.lastName,
    EXISTS(SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) as isHearted,
    EXISTS(SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) as isBookmarked
FROM posts p
JOIN user u ON p.userId = u.userId
JOIN PostHashtag pht ON p.postId = pht.postId
JOIN Hashtag h ON pht.hashtagId = h.hashtagId
WHERE h.tag IN (""" + placeholders + ")" + " ORDER BY p.postDate DESC"

-- Get Posts for Home Page Service Query 

SELECT p.postId, p.content, p.postDate,
u.userId, u.firstName, u.lastName,
(SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
(SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
ph.userId IS NOT NULL AS isHearted,
pb.userId IS NOT NULL AS isBookmarked
FROM posts p
JOIN following f ON p.userId = f.following
JOIN user u ON p.userId = u.userId
LEFT JOIN post_heart ph ON p.postId = ph.postId AND ph.userId = ?
LEFT JOIN post_bookmark pb ON p.postId = pb.postId AND pb.userId = ?
WHERE f.follower = ?
ORDER BY p.postDate DESC

-- Creating Post Service Query 

INSERT INTO posts (userId, content) VALUES (?, ?)

-- Insert Hashtag from Created Post to Hashtag Table 

INSERT IGNORE INTO Hashtag (tag) VALUES (?)  
  
-- Selecting the newly inserted hashtag

SELECT hashtagId FROM Hashtag WHERE tag = ?

-- Insert a new tuple with the new hastag's id and its corresponding post(s) id

INSERT INTO PostHashtag (postId, hashtagId) VALUES (?, ?)

-- PostController Service Query 1 (check this)

SELECT p.postId, p.content,
DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
u.userId, u.firstName, u.lastName,
(SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
(SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted,
EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) AS isBookmarked
FROM posts p JOIN user u ON p.userId = u.userId WHERE p.postId = ?;

-- PostController Service Query 2 (check this)

SELECT c.postId, c.content,
DATE_FORMAT(c.commentDate, '%b %d, %Y, %h:%i %p') AS commentDate,
u.userId, u.firstName, u.lastName
FROM post_comment c JOIN user u ON c.userId = u.userId WHERE c.postId = ?

-- Post Comment Service Query 

INSERT INTO post_comment (postId, userId, content) VALUES (?, ?, ?)

-- Liking a post (adding a heart)

INSERT INTO post_heart (postId, userId) VALUES (?, ?)
  
-- Disliking a post (removing a heart)

DELETE FROM post_heart WHERE postId = ? AND userId = ?

-- Adding a bookmark 

INSERT INTO post_bookmark (postId, userId) VALUES (?, ?) 
  
-- Deleting a bookmark 

DELETE FROM post_bookmark WHERE postId = ? AND userId = ?
  
-- Showing posts of the user on the profile page

SELECT p.postId, p.userId, p.content, p.postDate,
(SELECT COUNT(ph.userId) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
(SELECT COUNT(pc.commentId) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
u.firstName, u.lastName,
EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = " + userService.getLoggedInUser().getUserId() + ") AS isHearted,
EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = " + userService.getLoggedInUser().getUserId() + ") AS isBookmarked
FROM posts p
JOIN user u ON p.userId = u.userId AND p.userId = ?
ORDER BY p.postDate DESC;
