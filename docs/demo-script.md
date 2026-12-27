# Short demonstration script

Run the app with `java -cp target/classes com.studentpm.app.StudentProjectManagerApp`.

1. Choose **Create project**; enter a project ID, title, description, and an optional project deadline.
2. Choose **Manage a project**, select the project, then **Manage team**. Create a team and add at least two students.
3. Add three tasks assigned to team members: one High, one Low, and one Medium priority. Use a deadline tomorrow for one active task.
4. Change the High and Low tasks to **Completed** and the Medium task to **In Progress**.
5. Use **Upcoming tasks** to see the active task due tomorrow. Use **Project progress report** to see completion counts and percentage.
6. Use **Individual contribution report**. With only the High and Low tasks completed, their assignees should show weighted contribution shares of 75% and 25%.
7. Exit, restart the application, and list the project to demonstrate persistence.
