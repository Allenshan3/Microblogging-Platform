-- This SQL query retrieves bookmarked posts for the currently logged in user when they are on the bookmarks page.
-- URL PATH: http://localhost:8081/bookmarks
SELECT
    p.postId, p.content,
    DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
    (SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
    (SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
    u.userId, u.firstName, u.lastName,
    EXISTS (
        SELECT 1 FROM post_heart ph
        WHERE ph.postId = p.postId AND ph.userId = ?
    ) AS isHearted
FROM posts p
JOIN user u ON p.userId = u.userId
JOIN post_bookmark pb ON p.postId = pb.postId
WHERE pb.userId = ?
ORDER BY p.postDate DESC

-- This SQL query retrieves posts with hashtags matching the hashtags (h.tag) inputted in the search bar.
-- SAMPLE URL PATH: http://localhost:8081/hashtagsearch?hashtags=%23UGA
SELECT DISTINCT p.*, u.userId, u.firstName, u.lastName,
    EXISTS(SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) as isHearted,
    EXISTS(SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) as isBookmarked
FROM posts p
JOIN user u ON p.userId = u.userId
JOIN PostHashtag pht ON p.postId = pht.postId
JOIN Hashtag h ON pht.hashtagId = h.hashtagId
WHERE h.tag IN (?)
ORDER BY p.postDate DESC

-- This SQL query retrieves posts created by users the current logged in user
-- is following, as well as the user themself. This is for the home page.
-- URL PATH: http://localhost:8081/
SELECT
    p.postId, p.content, p.postDate,
    u.userId, u.firstName, u.lastName,
    (SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
    (SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
    ph.userId IS NOT NULL AS isHearted,
    pb.userId IS NOT NULL AS isBookmarked
FROM (
    SELECT p.* FROM posts p
    JOIN following f ON p.userId = f.following
    WHERE f.follower = ?
    UNION (
        SELECT * FROM posts p
        WHERE p.userId = ?
    )
) AS p
JOIN user u ON p.userId = u.userId
LEFT JOIN post_heart ph ON p.postId = ph.postId AND ph.userId = ?
LEFT JOIN post_bookmark pb ON p.postId = pb.postId AND pb.userId = ?
ORDER BY p.postDate DESC

-- This DML statement creates (inserts) a post into the database when the user creates a post on the home page.
-- URL PATH: http://localhost:8081/
INSERT INTO posts (userId, content) VALUES (?, ?)

-- This DML statement inserts a hashtag inside a post into the database when a post is created successfully. This is used on the
-- home page when creating a new post.
-- URL PATH: http://localhost:8081/
INSERT IGNORE INTO Hashtag (tag) VALUES (?)

-- This SQL query retrieves the hashtagId that is associated with the hashtag (tag). The returned data (hashtagId) of this query is used
-- in the DML statement below to to associate a post with its hashtag(s) if the post contains a hastag(s). This is used on the home
-- page when creating a new post.
-- URL PATH: http://localhost:8081/
SELECT hashtagId FROM Hashtag WHERE tag = ?

-- This DML statement inserts a new tuple with the new hastag's Id and its corresponding post(s)'s Id. This is used to associate
-- a post with its hashtag(s) if the post contains a hastag(s). This is used when searching for posts with a hashtag(s).
-- This is used on the home page when creating a new post.
-- URL PATH: http://localhost:8081/
INSERT INTO PostHashtag (postId, hashtagId) VALUES (?, ?)

-- This SQL query retrieves the post (post, post content, number of likes, bookmarked?, and number of comments). This is used
-- when viewing a post.
-- URL PATH: http://localhost:8081/post/5
SELECT p.postId, p.content,
DATE_FORMAT(p.postDate, '%b %d, %Y, %h:%i %p') AS postDate,
u.userId, u.firstName, u.lastName,
(SELECT COUNT(*) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
(SELECT COUNT(*) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted,
EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) AS isBookmarked
FROM posts p JOIN user u ON p.userId = u.userId WHERE p.postId = ?;

-- This SQL query retrieves the comments under a post. This is used when viewing a post.
-- URL PATH: http://localhost:8081/post/5
SELECT c.postId, c.content,
DATE_FORMAT(c.commentDate, '%b %d, %Y, %h:%i %p') AS commentDate,
u.userId, u.firstName, u.lastName
FROM post_comment c JOIN user u ON c.userId = u.userId WHERE c.postId = ?

-- This DML statement creates (inserts) a comment for a post. This is used when viewing a post.
-- URL PATH: http://localhost:8081/post/5
INSERT INTO post_comment (postId, userId, content) VALUES (?, ?, ?)

-- This DML statement adds a heart to a post. This is used when viewing a post.
-- URL PATH: http://localhost:8081/post/5
INSERT INTO post_heart (postId, userId) VALUES (?, ?)

-- This DML statement removes a heart from a post. This is used when viewing a post.
-- URL PATH: http://localhost:8081/post/5
DELETE FROM post_heart WHERE (postId, userId) = (?, ?)

-- This DML statement adds a bookmark to a post. This is used when viewing a post.
-- URL PATH: http://localhost:8081/post/5
INSERT INTO post_bookmark (postId, userId) VALUES (?, ?)

-- This DML statement removes a bookmark to a post. This is used when viewing a post.
-- URL PATH: http://localhost:8081/post/5
DELETE FROM post_bookmark WHERE (postId, userId) = (?, ?)

-- This SQL query shows posts made by the currently logged in user. This is used on the profile page.
-- URL PATH: http://localhost:8081/profile
SELECT p.postId, p.userId, p.content, p.postDate,
(SELECT COUNT(ph.userId) FROM post_heart ph WHERE ph.postId = p.postId) AS heartsCount,
(SELECT COUNT(pc.commentId) FROM post_comment pc WHERE pc.postId = p.postId) AS commentsCount,
u.firstName, u.lastName,
EXISTS (SELECT 1 FROM post_heart ph WHERE ph.postId = p.postId AND ph.userId = ?) AS isHearted,
EXISTS (SELECT 1 FROM post_bookmark pb WHERE pb.postId = p.postId AND pb.userId = ?) AS isBookmarked
FROM posts p
JOIN user u ON p.userId = u.userId AND p.userId = ?
ORDER BY p.postDate DESC;

-- This DML statement is used when a user follows another user.
-- URL PATH: http://localhost:8081/people
INSERT INTO following (follower, following, date_followed) VALUES (?, ?, ?);

-- This DML statement is used when a user unfollows another.
-- URL PATH: http://localhost:8081/people
DELETE FROM following WHERE follower = ? AND following = ? limit 1;

-- This SQL query retrieves all followable users (users that aren't being followed by
-- the current logged in user), as well as their last active dates.
--
-- URL PATH: http://localhost:8081/people
WITH last_post_dates AS (
    SELECT userId, MAX(postDate) AS lastPostDate
    FROM posts
    GROUP BY userId
)
SELECT
    user.userId, firstName, lastName,
    DATE_FORMAT(lpd.lastPostDate, '%b %d, %Y, %h:%i %p') AS lastPostDate,
    date_followed IS NOT NULL AS isFollowed
FROM user
LEFT JOIN last_post_dates lpd ON lpd.userId = user.userId
LEFT JOIN following f ON f.following = user.userId AND f.follower = ?
WHERE user.userId != ?;

-- This SQL query retrieves userId, username, password, firstname, and last name.
-- URL PATH: http://localhost:8081/login
SELECT * FROM user WHERE username = ?

-- This DML statement creates (inserts) a user in the database.
-- URL PATH: http://localhost:8081/register
INSERT INTO user (username, password, firstName, lastName) VALUES (?, ?, ?, ?)

-- This SQL query determines how many times a specific profile has been viewed.
-- URL PATH: http://localhost:8081/profile/1
SELECT COUNT(*) AS viewCount FROM profile_views WHERE accountId = ?;

-- This SQL query find a list of users who viewed the logged in users' profile,
-- and could potentially be followed back.
-- URL PATH: http://localhost:8081/profile
SELECT DISTINCT u.userId, u.firstName, u.lastName
FROM user u JOIN profile_views pv ON u.userId = pv.viewerId
WHERE pv.accountId = ? AND u.userId != ? AND u.userId NOT IN ( SELECT following FROM following WHERE follower = ? )
LIMIT 6;
