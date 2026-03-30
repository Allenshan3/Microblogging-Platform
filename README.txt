# Project 2

Group: ugrd-17

## Building

Maven is the preferred way of running this app:

    $ mvn spring-boot:run -Dspring-boot.run.jvmArguments='-Dserver.port=8081'

## External Resources Referenced: 
- https://www.baeldung.com/mustache
- https://www.geeksforgeeks.org/java/how-to-generate-dynamic-content-using-mustache-templates/

## Group Contributions

Contributors and work completed:

- Allen Chiu
  - Feature: creating posts
  - Feature: searching for post with hashtag(s)
  - Created dml.sql file
  - Helped ensure code conformed to MVC architecture.
- Allen Shan
  - Feature: home page
  - Feature: display the number of comments and likes in the post
  - Feature: display the date that the post created in the given format
  - Implemented non-trivial feature: logged in user's profile views count and a list of follow suggestions
- Elijah Varghese
  - Feature: people page and following users
  - Feature: post comments
  - Added sample data
  - Helped ensure code conformed to MVC architecture.
  - Refactored + cleaned code towards the end of the project.
- Jaqueline Aguirre
  - Feature: bookmarks page
  - Feature: home page
  - Demonstration video
  - Fixed last-minute bugs with project
- Keira Inks
  - Feature: Clicking the profile item in the top bar takes the user to a page that shows the logged in users posts ordered from most recent to the oldest.
  - Feature: Clicking on the user name of any user appearing on the web pages takes you to the profile page of the specific user.
  - Planned/designed non-trivial feature
  - Drew ER diagram

## New Feature Implemented
> Describe the new feature you implemented. Make sure to mention how to access
> it and where to find the code you wrote for it under each of the following
> parts: UI, controller, service and SQL/schema-additions.

For our non-trivial feature we added a profile view count for the logged in user
and a list of follow suggestions for users to connect with each other. 

- User Interface: The number of profile view counts and a list of follow
  suggestions can be accessed when users are logged in and click on the profile
  tab, and they wil displayed on the top of the profile page. The code can be
  found in posts_page.mustache under src/main/resources/templates.
- Controller: The controller checks whether the userId in the URL is the same as
  the logged in user's userId. If they match then the controller will get the
  view count and the follow suggestions. The code can be found in
  ProfileController.java under src/main/java/uga/menik/csx370/controllers.
- Service: The service count the number of views based on the controller,
  calculate the total numbers of records in the profile_views table, and
  identify a list of users who are not currently being followed. The code can be
  found in ProfileService.java under src/main/java/uga/menik/csx370/services.
- SQL / schema-additions: There is a new table called profile_views that records
  the viewer ID and the user's ID, and the SQL query avoids showing the same
  user account multiple times in the follow suggestions list. The code for the
  schema for the table can be found in database_setup.sql, and there are also
  queries in ProfileService.java for tracking profile views, calculating total
  views, and filtering users based on who is already being followed. 
