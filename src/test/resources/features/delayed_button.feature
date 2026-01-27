Feature: Delayed Button Flow

  Scenario: Confirm action after delay
    Given user is on Timing Challenges page
    When user starts the process
    And user confirms the action
    Then success message should be displayed
