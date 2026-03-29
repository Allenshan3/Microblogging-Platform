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

-- Tracks when a user views someone else's profile.
create table if not exists profile_views (
    viewerId int not null,
    accountId int not null,
    viewDate datetime default current_timestamp,
    primary key (viewerId, accountId, viewDate),
    foreign key (viewerId) references user(userId) on delete cascade,
    foreign key (accountId) references user(userId) on delete cascade
);

-- Sample data. Password for each user is "abcd"
INSERT INTO `user`
VALUES (1,'jmani','$2a$10$RJx1Xv4Y55I/E9da9/EtsO1zSlU7UQ0CAbARNIQtgXphx0Ty/SweC','Jowei','Manikewah'),
       (3,'nikicaga','$2a$10$I.ajFj2RzYiz4dGz9mQyb.FIp6K4Cd0xB6hnh7GuiW7Jv5Im00UOS','Nikolaj','Stojanović'),
       (5,'carrots','$2a$10$O5XxtBpBSqRuYpNzcMXF/OaIAJR0DC8JT4N86UC247eParwnH25BK','stir','fry'),
       (6,'dril','$2a$10$4dldphWTDVbJwRF.0bh7F.cSFGnZhxH7cbfnOubaJBpkM.xUamD0m','dril','wint'),
       (7,'greg16676935420','$2a$10$imi4BnZhPU5LGuJ/acfIwugVGpAT6QYPsRCwUuxUT18wCgiMdPb4O','greg','orious'),
       (8,'dprk_news','$2a$10$5ESDAxZewuNPmiWEMyGdg.FeXzo.xGdP2zI6fr75McFIzapWBRprm','DPRK News','Official');

-- Sample posts, most of them from Twitter.
INSERT INTO `posts`
VALUES (1,3,'This is a test','2026-03-17 21:27:55',0,0),
       (2,3,'Enjoying my quiet study time #sarcasm','2026-03-17 21:28:40',0,0),
       (3,3,'hey there','2026-03-20 02:51:29',0,0),
       (4,3,'this is a test #test\r\n','2026-03-20 02:54:28',0,0),
       (5,3,'Excited to be at #UGA','2026-03-20 02:54:35',0,0),
       (6,1,'Hi there','2026-03-23 18:09:55',0,0),
       (7,1,'Post content','2026-03-23 18:10:05',0,0),
       (8,1,'Can\'t think of anything\r\n','2026-03-23 18:10:10',0,0),
       (9,6,'ok so the evil hospital we destroyed turned out to be a normal hospital? Uh oh!! hope we dont make the same mistake 100 more times','2022-03-14 11:23:45',0,0),
       (10,6,'Food $200\nData $150\nRent $800\nCandles $3,600\nUtility $150\nsomeone who is good at the economy please help me budget this. my family is dying','2021-07-08 09:15:30',0,0),
       (11,6,'the middle east is complicated because its bad to support smothering orphans in hell fire but I also really want to graduate Harvard','2023-11-02 16:44:12',0,0),
       (12,6,'everyone less mentally ill than me is Privileged, everyone more mentally ill than me is Toxic, everyone equally mentally ill to me is Cool','2024-02-19 20:05:55',0,0),
       (13,6,'If your grave doesn\'t say \"rest in peace\" on it you are automatically drafted into the skeleton war . Like and retweet','2022-10-31 23:59:00',0,0),
       (14,6,'so long suckers! i rev up my motorcylce and create a huge cloud of smoke. when the cloud dissipates im lying completely dead on the pavement','2023-05-27 14:30:22',0,0),
       (15,6,'in real life yoda would get eaten by a dog','2021-12-03 08:47:11',0,0),
       (16,6,'i think if dogs could talk they would have the most racist opinions in the world, stuff that just blows normal human racism out of the water','2024-08-15 17:22:38',0,0),
       (17,6,'i deserve th e most mentally ill president imaginable.  99 year old babbling doofus.  Send us into the volcano sir','2025-01-06 13:11:09',0,0),
       (18,6,'Its impossible for me to respect someone who is wearing an arm cast. UYou look like a mummy from egypt. Remove it','2022-06-18 10:55:44',0,0),
       (19,5,'The Coca Cola company is not happy with me--that\'s okay, I\'ll still keep drinking that garbage.','2023-09-11 15:30:00',0,0),
       (20,5,'Despite the constant negative press covfefe','2021-04-22 02:34:17',0,0),
       (21,7,'Thankfully gas prices can never go above $9.99 since most of the signs only have three digits','2022-06-21 12:00:00',0,0),
       (22,7,'Biden\'s gonna be so mad when he watches the news tonight and finds out he\'s dropping out','2024-07-21 19:45:00',0,0),
       (23,7,'Congratulations to the IRS for winning $600 million in the Mega Millions tonight','2024-12-28 22:15:00',0,0),
       (24,7,'Let\'s draft everyone who has their phone on military time first since you\'re all so eager','2025-06-21 09:30:00',0,0),
       (25,7,'Can someone explain why I have to pay tax when I buy stuff with my money that was already taxed?','2025-06-03 14:20:00',0,0),
       (26,7,'If you\'re ever feeling useless, just remember there\'s a lifeguard at the Olympics','2024-08-03 11:00:00',0,0),
       (27,7,'BREAKING: Apple has cancelled plans to make a car after realizing it would require windows','2024-02-27 08:45:00',0,0),
       (28,8,'PUBLIC NOTICE: Manp\'o chess club meeting for men rescheduled to Thursday evening','2026-03-12 10:00:00',3,0),
       (29,8,'Baja California secedes from United States following intoxicated referendum.','2026-03-03 14:22:00',7,0),
       (30,8,'Supreme Leader Kim Jong-Un reelected General Secretary of Workers\' Party of Korea.','2026-02-28 09:00:00',12,0),
       (31,8,'PYONGYANG WEATHER FORECAST: FRIDAY: Mainly sunny. Low -22C, High -8C','2026-02-04 06:30:00',5,0),
       (32,8,'State television game show \"Beat The Donkey\" renewed for 2025-26 season.','2025-11-25 11:45:00',19,0),
       (33,8,'US capitalist society mourns departure of Investing Savant Nancy Pelosi, sources say.','2025-11-06 16:10:00',24,0),
       (34,8,'Pyongyang Sphagnum Moss Farm #7 commended for contributions toward peat bog revitalization','2025-10-06 08:55:00',8,0),
       (35,8,'Proud French Marquis Immanuel Marcon refuses to bend before US Warlord, suffering outrageous insults of homely wife in reprisal.','2025-09-27 13:30:00',31,0),
       (36,8,'Banned herb \"marmite\" linked with slowed intellectual development, Englishness','2025-08-10 10:20:00',44,0),
       (37,8,'Escaped goat in Wonsan province recovered unharmed.','2025-08-08 07:15:00',17,0),
       (38,8,'HAMHUNG NEWS: Marshal Kim Jong-un operates #32 street trolley, greeting delighted fares with friendly smile.','2025-07-28 09:40:00',38,0),
       (39,8,'Supreme Leader Kim Jong-Un sends condolences to US President Donald Trump for recent death of close friend, Jeffrey Epstein.','2019-08-10 18:05:00',411,0),
       (40,8,'\"Halloween\" is western ritual day on which beleaguered peasants surrender food to masked terrorists in return for one year of peace.','2017-10-25 12:00:00',287,0),
       (41,8,'Obscure disease \"measles\" cripples US city of Seattle, in wartorn Washington province, due to superstitious belief by local primitives that vaccination is harmful.','2019-02-09 14:33:00',198,0),
       (42,8,'United States wrapper Kayne West announces presidential candidacy, citing lack of ignorant, boorish, attention-seeking narcissists in race.','2020-07-05 20:17:00',356,0),
       (43,8,'US city of Los Angeles is upgraded from secondary to primary missile target upon news that \"millennial Youtube celebrity\" Logan Paul is resident.','2018-01-02 11:25:00',502,0),
       (44,8,'Thanksgiving is United States holiday on which college students return home to eat lavish meals at expense of elders, and to berate their elders concerning perceived moral failings. In Democratic Peoples Republic of Korea, impertinent children are beaten into silence.','2018-11-19 08:50:00',274,0),
       (45,8,'Ladies, if he: -provides food for your family -fights Japanese bandits -adheres to proper ideology -is grandmaster of chess -defeats bears in unarmed combat -maintains your missiles: He is not your man. He is Supreme Leader Kim Jong-Un, Father to All Children, Defender of Widows','2018-11-28 15:00:00',619,0);

-- Sample data.
INSERT INTO `Hashtag` VALUES (1,'sarcasm'), (2,'test'), (3,'uga');
INSERT INTO `PostHashtag` VALUES (2,1), (4,2), (5,3);
INSERT INTO `following` VALUES (1,3,'2026-03-23 14:07:13'), (3,6,'2026-03-27 15:13:21'), (3,7,'2026-03-27 15:13:21');
INSERT INTO `post_bookmark` VALUES (5,1), (6,3), (23,3);
INSERT INTO `post_comment` VALUES (1,8,3,'Hey there','2026-03-23 21:13:25'), (2,6,3,'hello','2026-03-24 17:58:00'), (3,10,3,'spend less on candles','2026-03-27 19:21:24'), (4,10,6,'no','2026-03-27 19:21:44');
INSERT INTO `post_heart` VALUES (29,1),(8,3),(10,3),(17,3),(23,3),(29,3);
INSERT INTO `profile_views` VALUES (1,3,'2026-03-29 17:30:09'),(1,8,'2026-03-29 17:30:27'),(3,8,'2026-03-29 17:30:23');
