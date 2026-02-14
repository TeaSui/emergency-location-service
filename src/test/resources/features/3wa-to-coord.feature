Feature: Convert three word address to coordinates
  As an emergency service operator
  I want to convert a three word address to GPS coordinates
  So that I can dispatch emergency services to the correct location

  Scenario: Successfully convert valid 3WA to coordinates
    Given the What3Words API is available
    And the three word address "daring.lion.race" is valid
    When I request to convert three word address "daring.lion.race" to coordinates
    Then the response status should be 200
    And the response should contain latitude 51.508341
    And the response should contain longitude -0.125499

  Scenario: Return error when three word address parameter is missing
    When I request to convert three word address without providing the parameter
    Then the response status should be 400

  Scenario: Return error for invalid three word address format
    Given the What3Words API is available
    And the three word address "invalid.word.address" is valid
    And the What3Words API coordinate conversion will fail for "invalid.word.address"
    When I request to convert three word address "invalid.word.address" to coordinates
    Then the response status should be 400
    And the response should contain error message "3wa address supplied has invalid format"

  Scenario: Return error with suggestions for unrecognised 3WA
    Given the What3Words API is available
    And the three word address "invalid.word.address" is valid
    And the What3Words API coordinate conversion will fail for "invalid.word.address" with suggestions
    When I request to convert three word address "invalid.word.address" to coordinates
    Then the response status should be 400
    And the response should contain error message "3wa not recognised: invalid.word.address"
    And the response should contain suggestions

  Scenario: Return error when 3WA is outside UK boundaries
    Given the What3Words API is available
    And the three word address "some.new.york" is valid
    And the three word address "some.new.york" resolves to coordinates outside UK
    When I request to convert three word address "some.new.york" to coordinates
    Then the response status should be 400
    And the response should contain error message "3wa address is outside United Kingdom boundaries"
