Feature: Resolve question

  Background:
    Given the user logs in as 'john_doe' with password 'foo'
    And the categories are
      | spring |
    And the user navigates to '/questions/ask'

  Scenario: Question owner marks an answer as correct
    When the user enters 'How do I mark an answer as correct?' in 'Title'
    And the user selects 'spring' in 'Select a category'
    And the user enters 'I want to confirm the right answer to my Spring question.' in 'Content'
    And the user submits
    Then the user is on URL '/questions/1'

    When the user enters 'Use the resolve button next to the answer you prefer.' in 'Your Answer'
    And the user submits
    Then the user is on URL '/questions/1'
    And the page contains 'Use the resolve button next to the answer you prefer.'
    And the page contains 'Mark as the correct answer'

    When the user clicks on the first "Mark as the correct answer" button
    Then the user is on URL '/questions/1'
    And the page contains 'Resolved'
    And the page contains '(Correct)'

