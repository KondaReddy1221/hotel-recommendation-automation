Feature: Modal Confirmation Flow

  Scenario: Confirm action from nested modal
    Given user navigates to the Responsive tab
    When user clicks Open Modal
    And user clicks Show Details inside the modal
    And user clicks Confirm in nested modal
    Then both modals should be closed
    And result should show confirmed
