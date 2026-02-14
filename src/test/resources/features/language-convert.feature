Feature: Convert three word address language
  As an emergency service operator
  I want to convert a three word address to a different language
  So that I can communicate with callers in their preferred language

  Scenario: Successfully convert 3WA to Welsh
    Given the What3Words API is available
    And the three word address "daring.lion.race" is valid
    When I request to convert three word address "daring.lion.race" to language "cy"
    Then the response status should be 200
    And the response should contain a three word address "beiddgar.llew.ras"

  Scenario: Return error when target language parameter is missing
    Given the three word address "daring.lion.race" is valid
    When I request to convert three word address "daring.lion.race" language without target language
    Then the response status should be 400

  Scenario: Return error when three word address parameter is missing
    When I request to convert language with target language "cy" without three word address
    Then the response status should be 400

  Scenario: Return error when both parameters are missing
    When I request to convert language without any parameters
    Then the response status should be 400

  Scenario: Return error when language conversion fails
    Given the What3Words API is available
    And the three word address "daring.lion.race" is valid
    And the language conversion will fail for "daring.lion.race" to language "invalid"
    When I request to convert three word address "daring.lion.race" to language "invalid"
    Then the response status should be 400
    And the response should contain error message "Language conversion failed for: daring.lion.race"
