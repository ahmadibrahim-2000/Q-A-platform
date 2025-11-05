Feature: Answer question

  Background:
    Given the user logs in as 'john_doe' with password 'foo'
    And the categories are
      | spring                  |
      | java                    |
      | test-driven-development |
    And the user navigates to '/questions/ask'
    And the user enters 'What is Spring?' in 'Title'
    And the user selects 'spring' in 'Select a category'
    And the user enters 'Can someone explain what Spring is please?' in 'Content'
    And the user submits

  Scenario: User answers an existing question
    Given the user logs in as 'pierre' with password 'foo'
    And the user navigates to '/questions/1'
    And the user enters "I don't know" in 'Your Answer'
    And the user submits
    Then the user is on URL '/questions/1'
    And the page contains "I don't know"