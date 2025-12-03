# Community Q&A Platform

**Community Q&A Platform**
● Developed a comprehensive question-and-answer platform using Java Spring Boot, Thymeleaf, and H2 Database.

● Implemented user authentication with role-based access control (USER, API roles) and password encryption.
● Built core features including question creation with category management, answer posting, answer resolution marking, and gamified scoring system.
● Integrated user profile management with birthday tracking and account locking capabilities.
● Developed leaderboard and badge level systems to encourage community engagement.
● Executed extensive acceptance testing using Cucumber BDD framework and Selenium WebDriver for end-to-end testing.

Ref: ISM (Innovative Software Methods) Course, UT Capitole

## Key Features

- **Question Management**: Create, categorize, and browse questions by category
- **Answer System**: Post answers, mark correct solutions, and track resolution status
- **Gamification**: Score-based user ranking and achievement badges
- **Responsive UI**: Thymeleaf templates with CSS styling
- **Comprehensive Testing**: BDD acceptance tests with Cucumber and UI automation with Selenium

## Prerequisites

- Java 16+
- Maven
- Chrome/Chromium
- A [chromedriver](https://chromedriver.storage.googleapis.com/index.html) suitable for your Chrome/Chromium version

## Architecture

- Java/SpringBoot backend.
- Basic web interface with Thymeleaf.
- In-memory database.
- Cucumber BDD framework for acceptance testing
- Selenium WebDriver for browser automation

## Acceptance tests

The provided acceptance tests are run in the `verify` Maven phase. The property `webdriver.chrome.driver` shall point to
your chrome driver executable.

```console
$ mvn verify -Dwebdriver.chrome.driver=/Applications/chromedriver
...
```

## Test Features Covered

- User authentication and logout workflow
- Question creation and category management
- Answer posting and retrieval
- Answer resolution marking (gamified points)
- Leaderboard and badge level systems
- Error handling and edge cases
