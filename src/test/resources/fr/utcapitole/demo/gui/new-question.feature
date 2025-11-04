Feature: New question

  Background:
    Given the user logs in as 'john_doe' with password 'foo'
    And the categories are
      | spring                  |
      | java                    |
      | test-driven-development |
    And the user navigates to '/questions/ask'

  Scenario: Users may choose a category
    Then the user may choose a category among
      | spring                  |
      | java                    |
      | test-driven-development |
      | Other                   |

  Scenario: Users may ask a question
    When the user enters 'What is Spring?' in 'Title'
    And the user selects 'spring' in 'Select a category'
    And the user enters 'Can someone explain what Spring is please?' in 'Content'
    And the user submits
    Then the user is on URL '/questions/1'
    And the page contains 'What is Spring?'
    And the page contains 'Can someone explain what Spring is please?'