# Notes for writing the report

Facts and questions to work from. This is not report text: the specification asks for your own words.
Target 1,000–1,500 words. Put the word count on the cover page.

## 1. Introduction (100)
Domain 8, Variant C, class recommendations, repository URL, final commit hash.

## 2. OOP design rationale (300) – add a commit hash to each
- **Encapsulation:** private fields everywhere. `ClassBooking` has no setters for its prices. Why does that matter?
- **Inheritance:** `Membership` → `BasicMembership`, `PremiumMembership`, `StudentMembership`; also `ApiException` and `InMemoryStore`.
- **Abstraction:** `CrudStore<T, ID>`, `PenaltyRule`, the abstract `Membership`.
- **Polymorphism:** `BookingService.book` calls `calculateClassPrice` on the parent type. What would an if/else version look like, and what would adding a fourth membership involve in each?

## 3. Architecture and Spring design (250)
- Follow one `POST /bookings` request through controller, service and repository.
- Constructor injection: how does `BookingServiceTest` benefit?
- `@ConditionalOnProperty` picks the rule; `AppConfig` creates the `Clock`. Why inject a clock?

## 4. Testing (150)
- 47 tests: plain unit, Mockito, `@WebMvcTest`, full application. Include your own `./mvnw test` screenshot.
- Not tested: simultaneous bookings, `TrainerService` on its own, most success paths of the member, trainer and class controllers.

## 5. Critical evaluation (250)
- Data is lost on restart, and two running copies would not share it.
- `findByMemberId` scans every booking. When would that become slow?
- `book` is `synchronized`: safe for the last place, but one booking at a time. Other methods, such as reducing a class's capacity, do not share that lock.
- The penalty applies to every new booking in the window, not just the next one. Is that fair? What is the alternative?
- `MembershipFactory` still has a `switch`. Is that a problem?
- There is no login, so anyone can call any endpoint.

## 6. Sustainability and ethics (150)
- Only name, email and membership are stored. `BookingResponse` leaves out the email.
- Deleting a member deletes their bookings. That protects privacy but changes the revenue totals.
- Is a no-show fee fair to someone who was ill?

## 7. Process and AI reflection (150)
Only you can write this. Be truthful about how much was generated, how you checked it, and what you changed.

## Appendices
`class-diagram.png`, `layer-diagram.png`, Swagger UI screenshots, AI declaration table, Harvard references.
