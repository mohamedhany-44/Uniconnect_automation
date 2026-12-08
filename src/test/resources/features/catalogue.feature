Feature: Course catalogue search

  @UC-M-028
  Scenario: UC-M-028 Search by course code
    Given I open the catalogue as a guest
    When I search for "AI-301"
    Then every course card should contain "AI-301"

  @UC-M-028
  Scenario: UC-M-028 Search by course name
    Given I open the catalogue as a guest
    When I search for "Machine Learning"
    Then every course card should contain "Machine Learning"

  @UC-M-032
  Scenario: UC-M-032 No matching courses
    Given I open the catalogue as a guest
    When I search for "UC-S2-NO-MATCH-9F4A"
    Then I should see no course cards
    And I should see the text "No matching"

  @UC-M-034
  Scenario: UC-M-034 Clear filters restores the catalogue
    Given I open the catalogue as a guest
    When I search for "UC-S2-NO-MATCH-9F4A"
    And I click "Clear filters"
    Then I should see all the original course cards again
