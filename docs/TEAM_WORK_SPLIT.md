# Team work split and Git branches

Every file of the project belongs to exactly one member, so the five branches never touch the same file and merge without conflicts.

| Member | Module | Branch | Files |
|---|---|---|---|
| 1 | Authentication, security and profile | `member1-auth-security` | 13 |
| 2 | Admin: events, categories and REST API | `member2-admin-events-api` | 13 |
| 3 | User: browse, register, approval requests and notifications | `member3-user-registration` | 8 |
| 4 | Attendance, volunteer hours, database design and error pages | `member4-attendance-database` | 7 |
| 5 | Feedback, dashboard and architecture | `member5-feedback-dashboard` | 9 |

The `main` branch holds the shared base: `pom.xml`, `application.properties`, the main class with the seed data, the shared navbar (`fragments.html`), `style.css`, `README.md` and `.gitignore`.

## Notes
- `main` alone does not compile or run, because it holds only the shared base. The project runs after all five branches are merged.
- `AdminController` (Member 2) also contains the endpoints that call Member 3's `RegistrationService.decide()` (accept / reject a request) and Member 4's `AttendanceService.mark()`.
- `Registration` and `RegistrationRepository` (Member 3) include the status, notification, attendance and hours columns that Members 3 and 4 use together.
- Each member commits with their own `git config user.name` and `user.email`, so the GitHub history shows who did what.
- The empty `.gitkeep` files only keep the folders visible on `main`; they can be deleted after the merge.

## Files by member

### Member 1: Authentication, security and profile
Branch: `member1-auth-security`

- `src/main/java/com/volunteerhub/controller/AuthController.java`
- `src/main/java/com/volunteerhub/controller/AuthRestController.java`
- `src/main/java/com/volunteerhub/controller/ProfileController.java`
- `src/main/java/com/volunteerhub/model/User.java`
- `src/main/java/com/volunteerhub/model/SignupForm.java`
- `src/main/java/com/volunteerhub/repository/UserRepository.java`
- `src/main/java/com/volunteerhub/security/JwtFilter.java`
- `src/main/java/com/volunteerhub/security/JwtUtil.java`
- `src/main/java/com/volunteerhub/security/SecurityConfig.java`
- `src/main/java/com/volunteerhub/service/AuthService.java`
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/signup.html`
- `src/main/resources/templates/profile.html`

### Member 2: Admin: events, categories and REST API
Branch: `member2-admin-events-api`

- `src/main/java/com/volunteerhub/controller/AdminController.java`
- `src/main/java/com/volunteerhub/controller/CategoryController.java`
- `src/main/java/com/volunteerhub/controller/EventRestController.java`
- `src/main/java/com/volunteerhub/dto/EventDto.java`
- `src/main/java/com/volunteerhub/model/Event.java`
- `src/main/java/com/volunteerhub/model/Category.java`
- `src/main/java/com/volunteerhub/repository/EventRepository.java`
- `src/main/java/com/volunteerhub/repository/CategoryRepository.java`
- `src/main/java/com/volunteerhub/service/EventService.java`
- `src/main/java/com/volunteerhub/service/CategoryService.java`
- `src/main/resources/templates/admin/events.html`
- `src/main/resources/templates/admin/event-form.html`
- `src/main/resources/templates/admin/categories.html`

### Member 3: User: browse, register, approval requests and notifications
Branch: `member3-user-registration`

- `src/main/java/com/volunteerhub/controller/UserController.java`
- `src/main/java/com/volunteerhub/model/Registration.java`
- `src/main/java/com/volunteerhub/repository/RegistrationRepository.java`
- `src/main/java/com/volunteerhub/service/RegistrationService.java`
- `src/main/resources/templates/events.html`
- `src/main/resources/templates/event-details.html`
- `src/main/resources/templates/my-registrations.html`
- `src/main/resources/templates/notifications.html`

### Member 4: Attendance, volunteer hours, database design and error pages
Branch: `member4-attendance-database`

- `src/main/java/com/volunteerhub/service/AttendanceService.java`
- `src/main/resources/templates/admin/volunteers.html`
- `src/main/resources/templates/403.html`
- `src/main/resources/templates/404.html`
- `src/main/resources/templates/error.html`
- `docs/DATABASE_DESIGN.md`
- `docs/demo-queries.sql`

### Member 5: Feedback, dashboard and architecture
Branch: `member5-feedback-dashboard`

- `src/main/java/com/volunteerhub/controller/DashboardController.java`
- `src/main/java/com/volunteerhub/controller/FeedbackController.java`
- `src/main/java/com/volunteerhub/model/Feedback.java`
- `src/main/java/com/volunteerhub/repository/FeedbackRepository.java`
- `src/main/java/com/volunteerhub/service/FeedbackService.java`
- `src/main/java/com/volunteerhub/service/DashboardService.java`
- `src/main/resources/templates/feedback-form.html`
- `src/main/resources/templates/admin/dashboard.html`
- `docs/ARCHITECTURE.md`
