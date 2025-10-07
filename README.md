# E2E DemoQA — Java + Selenium + Cucumber

End-to-end tests for the DemoQA Book Store: login → add to collection → verify on profile → logout, plus negatives and extras.

## Stack
- Java 17
- Selenium WebDriver 4
- Cucumber (BDD) + JUnit 4 Runner
- WebDriverManager
- Page Object Model

## Known limitation (Register/CAPTCHA)
The public DemoQA register page uses reCAPTCHA. UI-only automation **cannot** solve it. The step *Registro* in the feature will **skip real registration** if CAPTCHA is present and proceed using the provided credentials (USER/PASS). For a full demo, create a user manually once and reuse it for the automated flows.

## Project layout
```
src/test/java
  ├─ pages/        # Page Objects
  ├─ steps/        # Step definitions
  └─ support/      # Driver, Hooks, Runner
src/test/resources/features
  └─ bookstore_favorites.feature
pom.xml
```

## How to run
Prereqs: JDK 17+, Maven, Chrome installed.

Set env vars (or pass via -D):
```bash
mvn -Dcucumber.filter.tags=@bookstore     -DBASE_URL=https://demoqa.com     -DUSER=<your_user> -DPASS=<your_pass>     -DHEADLESS=true     test
```

Reports:
- HTML: `target/cucumber-report.html`
- JSON: `target/cucumber.json`

## Decisions
- Explicit waits everywhere; no `Thread.sleep`.
- Selectors prefer stable ids/xpaths with normalized-space.
- Screenshots on failure via Hooks.
- Headless by default (`-DHEADLESS=true`).

## Cleanup
`ProfilePage.deleteFirstBook()` is used in the remove scenario. Add more cleanup if your user accumulates many books.

## Improvements ideas
- Add filtering/ordering tests if UI supports it.
- Parallel execution by scenarios.
- Add Allure reporting.
