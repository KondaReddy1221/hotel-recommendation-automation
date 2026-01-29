Feature: Dynamic ID Handling

  Scenario: Select item with dynamic IDs
    Given user navigates to Flaky Selectors tab
    When user clicks Regenerate All IDs
    And user selects item "Beta"
    Then item "Beta" should be selected
