Feature: Convert three word address language
  As an emergency service operator
  I want to convert a three word address to a different language
  So that I can communicate with callers in their preferred language

  Scenario: Successfully convert 3WA to Welsh
    Given the What3Words API is available
    And the three word address "daring.lion.race" is valid
    When I request to convert "daring.lion.race" to language "cy"
    Then the response status should be 200
    And the response should contain a three word address "beiddgar.llew.ras"

  Scenario: Return error when target language parameter is missing
    Given the three word address "daring.lion.race" is valid
    When I request to convert "daring.lion.race" without target language
    Then the response status should be 400

  Scenario: Return error when 3WA parameter is missing for language convert
    When I request language conversion without three word address with language "cy"
    Then the response status should be 400

  Scenario: Return error when both parameters are missing for language convert
    When I request language conversion without any parameters
    Then the response status should be 400

  Scenario: Return error when language conversion fails
    Given the What3Words API is available
    And the three word address "daring.lion.race" is valid
    And the language conversion for "daring.lion.race" to "invalid" will fail
    When I request to convert "daring.lion.race" to language "invalid"
    Then the response status should be 400
    And the response should contain error message "Language conversion failed for: daring.lion.race"
