Feature: Logout

  Background:
    Given the user logs in as 'john_doe' with password 'foo'

  Scenario: User logs out
    When the user clicks on the first "Log out" button
    Then the user is on URL "/login"
