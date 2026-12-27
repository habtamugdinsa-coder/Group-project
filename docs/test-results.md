# Test cases and results

Run automated checks with `mvn verify`.

Latest result: **BUILD SUCCESS** — 10 tests run, 0 failures, 0 errors, 0 skipped.

`ProjectManagerTest` covers:

1. Student inheritance and rejection of task assignments to non-team members.
2. Deadline boundaries: yesterday, today, seven days ahead, and eight days ahead; completed tasks are excluded from upcoming/overdue lists.
3. Project progress and priority-weighted individual contribution calculations.
4. “Not available yet” contribution output when no project tasks are completed.
5. Saving/reloading projects, teams, students, task assignments, priorities, statuses, and deadlines.
6. Importing legacy project and task rows; legacy tasks without assignees remain explicitly unassigned.
7. Missing input, invalid task fields, damaged persistence files, and rollback after a simulated save failure.
8. Console handling of invalid menu input and end-of-input.
9. End-to-end console workflow for project/team/task creation, status updates, reports, deadline listing, and persistence.

`UiSupportTest` checks that the desktop screens' project, team, task, deadline, dashboard, and report snapshots reflect saved domain data.

The documented desktop launch command, `mvn javafx:run`, was smoke-tested and remained running without startup errors. A clean build was also attempted, but Maven could not delete the locked `target/test-classes` directory; the subsequent `mvn verify` completed successfully.
