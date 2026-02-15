Feature: Convert coordinates to three word address
  As an emergency service operator
  I want to convert GPS coordinates to a three word address
  So that I can communicate locations easily

  Scenario: Successfully convert valid UK coordinates to 3WA
    Given the What3Words API is available
    When I request to convert latitude 51.508341 and longitude -0.125499 to a three word address
    Then the response status should be 200
    And the response should contain a three word address "daring.lion.race"

  Scenario: Return error when latitude parameter is missing
    When I request to convert coordinates without latitude with longitude -0.125499
    Then the response status should be 400

  Scenario: Return error when longitude parameter is missing
    When I request to convert coordinates with latitude 51.508341 without longitude
    Then the response status should be 400

  Scenario: Return error when both parameters are missing
    When I request to convert coordinates without any parameters
    Then the response status should be 400

  Scenario: Return error when coordinates conversion fails at API level
    Given the What3Words API conversion will fail
    When I request to convert latitude 999.0 and longitude 999.0 to a three word address
    Then the response status should be 400
    And the response should contain error message "Coordinates supplied do not convert to a 3wa"
