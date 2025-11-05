Feature: Answer question

  Background:
    Given the user logs in as 'john_doe' with password 'foo'
    And the categories are
      | spring                  |
      | java                    |
    And the user navigates to '/questions/ask'
    And the user enters 'What is Spring?' in 'Title'
    And the user selects 'spring' in 'Select a category'
    And the user enters 'Can someone explain what Spring is please?' in 'Content'
    And the user submits

  Scenario: List all questions
    Given the user navigates to '/questions/'
    Then the page contains 'All questions'
    And the page contains 'How are you feeling today?'
    And the page contains 'What is Spring?'

  Scenario: Filter by category
    Given the user navigates to '/questions/category/java'
    Then the page contains 'Questions in category [java]'
    And the page contains 'Oops, there are no questions yet!'
    Given the user navigates to '/questions/category/spring'
    Then the page contains 'Questions in category [spring]'
    And the page contains 'What is Spring?'

  Scenario: Filter by author
    Given the user navigates to '/questions/author/system'
    Then the page contains 'Questions by system'
    And the page contains 'How are you feeling today?'

  Scenario: Handle unknown entities
    Given the user navigates to '/questions/category/foo'
    Then the page contains '404'
    Given the user navigates to '/questions/author/foo'
    Then the page contains '404'
