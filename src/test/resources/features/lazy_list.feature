Feature: Lazy Loaded List Verification

  Scenario: Load and verify list items
    Given user navigates to Timing Challenges tab
    When user clicks Load More Items 3 times
    Then exactly 15 items should be displayed
    And at least one item status should be "active"
    And at least one item status should be "pending"
