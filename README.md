# VolunteerHub
Open this folder (the one containing pom.xml) in IntelliJ as a Maven project. Use JDK 17 or 21. Start MySQL and set DB_PASSWORD in the run configuration, or edit spring.datasource.password in src/main/resources/application.properties. Run VolunteerHubApplication.java and open http://localhost:8080/login. No external Tomcat is needed.

## Test checklist
1. Sign up with mismatching passwords: an error should appear. Sign up with matching passwords and log in.
2. Apply to a future event: My Registrations shows PENDING.
3. Log in as your existing admin, open Manage Events > Volunteer Requests, and Accept or Reject.
4. Log in as the volunteer: Notifications shows the decision and New. Mark all as read removes New. My Registrations shows the decision.
5. Only accepted requests can receive attendance. Pending and accepted requests reserve slots; rejection releases a slot. Rejected requests remain as history and cannot be resubmitted for the same event.

Hibernate ddl-auto=update adds the new registration columns. Existing rows with null status are treated as accepted to preserve earlier registrations. Back up your database before first run. Notifications are in-app, not email or push. Build and live MySQL tests were not run in the editing environment.

## Simplified version
Regular loops replace streams in application code. Slot counting uses two short repository methods. Existing JWT security, REST endpoints, unread notifications and validation remain. Readability is preferred over compressing statements onto one line.
