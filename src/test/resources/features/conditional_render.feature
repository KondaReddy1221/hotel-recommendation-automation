Feature: Conditional Login Flow

  Scenario: Verify admin and standard user views
    Given user navigates to Flaky Selectors tab
    When user logs in as "Admin User"
    Then Admin Panel should be visible
    And Standard Panel should not be visible
    When user logs out
    And user logs in as "Standard User"
    Then Standard Panel should be visible
    And Admin Panel should not be visible
