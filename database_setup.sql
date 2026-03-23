-- Create the database.
create database if not exists csx370_mb_platform;

-- Use the created database.
use csx370_mb_platform;

-- Create the user table.
create table if not exists user (
    userId int auto_increment,
    username varchar(255) not null,
    password varchar(255) not null,
    firstName varchar(255) not null,
    lastName varchar(255) not null,
    primary key (userId),
    unique (username),
    constraint userName_min_length check (char_length(trim(userName)) >= 2),
    constraint firstName_min_length check (char_length(trim(firstName)) >= 2),
    constraint lastName_min_length check (char_length(trim(lastName)) >= 2)
);

-- Create following table.
create table if not exists following (
    follower int not null,
    following int not null,
    date_followed datetime not null,
    primary key (follower, following),
    foreign key(follower) references user(userId),
    foreign key(following) references user(userId)
);

-- Create the posts table.
create table if not exists posts (
    postId int auto_increment primary key,
    userId int not null,
    content text not null,
    postDate datetime default current_timestamp,
    heartsCount int default 0,
    commentsCount int default 0,
    foreign key (userId) references user(userId) on delete cascade
);

-- tracks which users hearted which posts
create table if not exists post_heart (
    postId int not null,
    userId int not null,
    primary key (postId, userId),
    foreign key (postId) references posts(postId) on delete cascade,
    foreign key (userId) references user(userId) on delete cascade
);

-- tracks which users bookmarked which posts
create table if not exists post_bookmark (
    postId int not null,
    userId int not null,
    primary key (postId, userId),
    foreign key (postId) references posts(postId) on delete cascade,
    foreign key (userId) references user(userId) on delete cascade
);

-- Tracks comments
create table if not exists post_comment (
    commentId int not null auto_increment,
    postId int not null,
    userId int not null,
    content text not null,
    commentDate datetime default current_timestamp,
    primary key (commentId),
    foreign key (postId) references posts(postId) on delete cascade,
    foreign key (userId) references user(userId) on delete cascade
);

-- Create the Hashtag table
create table if not exists Hashtag (
    hashtagId INT AUTO_INCREMENT PRIMARY KEY,
    tag VARCHAR(100) NOT NULL UNIQUE
);

-- Create the PostHashtag table 
create table if not exists PostHashtag (
    postId INT NOT NULL,
    hashtagId INT NOT NULL,
    PRIMARY KEY (postId, hashtagId),
    FOREIGN KEY (postId) REFERENCES posts(postId) ON DELETE CASCADE,
    FOREIGN KEY (hashtagId) REFERENCES Hashtag(hashtagId) ON DELETE CASCADE
);

-- Tracks comments
create table if not exists post_comment (
    commentId int not null auto_increment,
    postId int not null,
    userId int not null,
    content text not null,
    commentDate datetime default current_timestamp,
    primary key (commentId),
    foreign key (postId) references posts(postId) on delete cascade,
    foreign key (userId) references user(userId) on delete cascade
);