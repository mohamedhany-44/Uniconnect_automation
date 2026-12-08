Feature: Authentication and sessions

  @smoke @UC-M-014
  Scenario Outline: UC-M-014 Login for each role
    Given I open the login page
    When I log in as the <role>
    Then I should be inside the <role> workspace

    Examples:
      | role       |
      | student    |
      | instructor |
      | admin      |

  @UC-M-019
  Scenario: UC-M-019 Login rejected with wrong password
    Given I open the login page
    When I log in with email "{student.email}" and password "UC-S2-wrong-password"
    Then I should see an error message
    And I should still be on the login page

  @UC-M-019
  Scenario: UC-M-019 Login rejected with unknown email
    Given I open the login page
    When I log in with email "nobody-unknown@example.test" and password "{password}"
    Then I should see an error message
    And I should still be on the login page

  @UC-M-021
  Scenario: UC-M-021 Malformed email keeps Login disabled
    Given I open the login page
    When I type email "invalid-email" and password "{password}" without submitting
    Then the Login button should be disabled

  @UC-M-021
  Scenario: UC-M-021 Short password keeps Login disabled
    Given I open the login page
    When I type email "{student.email}" and password "short" without submitting
    Then the Login button should be disabled

  @UC-M-023
  Scenario: UC-M-023 Session survives reload
    Given I am logged in as the student
    When I reload the page
    Then I should be inside the student workspace

  @UC-M-024
  Scenario: UC-M-024 Logout protection
    Given I am logged in as the student
    When I log out
    And I open the protected page "/student/courses"
    Then I should be sent to the login page
    When I go back in the browser
    Then I should not see the student workspace

  @smoke @UC-M-025
  Scenario: UC-M-025 Guest cannot open protected route
    When I open the protected page "/student/dashboard"
    Then I should be sent to the login page

  @UC-M-026
  Scenario Outline: UC-M-026 Student cannot open other roles pages
    Given I am logged in as the student
    When I open the protected page "<path>"
    Then I should not see the <area> workspace

    Examples:
      | path               | area       |
      | /admin/users       | admin      |
      | /instructor/courses| instructor |

  @UC-M-027
  Scenario: UC-M-027 Pending instructor is blocked
    Given I open the login page
    When I log in as the pending
    Then I should see an error message containing "approved"
    And I should still be on the login page
