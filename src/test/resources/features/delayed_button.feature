Feature: Delayed Button Flow

  Scenario: Verify delayed confirm button works
    Given user navigates to Timing Challenges tab
    When user clicks Start Process
    And user waits for Confirm Action button to be enabled
    And user clicks Confirm Action
    Then success message should be displayed


