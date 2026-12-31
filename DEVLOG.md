# Development log

## 28 December 2026

- **Done:** Used Claude Code to generate the API, tests and documentation (see `AI_USAGE.md`).
- **Problem:** The computer's default `java` was version 11, but the project needs 17 or later. Java 25 was already
  installed, so `JAVA_HOME` was pointed at that.
- **Decision:** The no-show penalty is worked out from the member's last 30 days of bookings each time, rather than
  stored as a balance. There is no separate total to keep correct.

## 31 December 2026

- **Done:** Used Muse to add `TrainerServiceTest`, covering a trainer with classes who cannot be deleted
  (a conflict, and the trainer is not removed) and an unknown trainer ID, which gives a 404.
- **Decision:** The tests mock the repositories, following the pattern in `MemberServiceTest`, so the deletion
  rule is checked at the service level without starting the whole application.
