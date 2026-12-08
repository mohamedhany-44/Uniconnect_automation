Feature: Public navigation (guest)
  A visitor who is not logged in can browse the public pages.

  @smoke @UC-M-001
  Scenario: UC-M-001 Home opens
    Given I open the page "/"
    Then I should see a link to "/login"

  @smoke @UC-M-002
  Scenario: UC-M-002 Open catalogue
    Given I open the catalogue as a guest
    Then I should see at least 1 course cards
    And I should see the text "Find your next subject"

  @UC-M-003
  Scenario: UC-M-003 Sign-in navigation
    Given I open the catalogue as a guest
    When I click "Sign in"
    Then the page URL should be "/login"

  @UC-M-004
  Scenario: UC-M-004 Signup navigation
    Given I open the catalogue as a guest
    When I click "Create account"
    Then the page URL should be "/signup"

  @UC-M-005
  Scenario: UC-M-005 Unknown URL shows not-found page
    Given I open the page "/sprint2-nonexistent-page"
    Then I should see the text "404"

  @UC-M-006
  Scenario: UC-M-006 Guest course join goes to signup
    Given I open the catalogue as a guest
    When I click Join on the first course
    Then the page URL should be "/signup"
