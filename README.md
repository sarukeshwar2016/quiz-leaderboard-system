# Quiz Leaderboard System

This is the solution for the **Bajaj Finserv Health | JAVA Qualifier | SRM Internship Assignment**.

## Problem Statement
The goal is to build an application that consumes API responses from an external quiz validator system, processes them to handle duplicate data correctly, and generates a final combined leaderboard.

### Key Challenges & Requirements
1. **Poll the API 10 times** (poll indices 0 to 9) with a **mandatory 5-second delay** between requests.
2. **Handle duplicate API response data** correctly. Due to distributed system behavior, the same event data might appear in multiple polls.
3. **Deduplicate** using the composite key: `roundId + participant`.
4. **Aggregate scores** per participant after deduplication.
5. **Sort the leaderboard** by total score in descending order.
6. **Submit the final leaderboard** once and verify correctness.

## Tech Stack
*   **Java 11+**
*   **Maven** (Build Tool)
*   **Gson** (JSON Serialization/Deserialization)
*   **Java 11 HttpClient** (For HTTP Requests)

## Architecture & Logic

The application is structured into models and services:
*   `Event`, `PollResponse`, `LeaderboardEntry`, `SubmitRequest`, `SubmitResponse` — Data models mapping to the JSON structures.
*   `ApiClient` — Handles the GET polling (with delays) and the POST submission.
*   `LeaderboardService` — Contains the core business logic.

### Deduplication Strategy
To ensure scores are not counted twice if delivered multiple times:
1.  Iterate through every event in every poll.
2.  Generate a unique key for each event: `roundId::participant`.
3.  Check if this key exists in a `HashSet`.
4.  If it doesn't exist: Add it to the set, and add the score to the participant's total in a `LinkedHashMap`.
5.  If it does exist: Ignore the event as it's a duplicate.

### Building & Running

#### Prerequisites
Ensure you have Java 11+ and Maven installed.

#### Build the project
```bash
mvn clean package
```
This will create a fat JAR file in the `target/` directory with Gson included.

#### Run the application
```bash
java -jar target/quiz-leaderboard-1.0-SNAPSHOT.jar
```

## Expected Output
When run, the application will:
1.  Print the response for each of the 10 polls.
2.  Wait 5 seconds between polls.
3.  Log which events are counted and which are ignored as duplicates.
4.  Print the final generated leaderboard and the grand total score.
5.  Submit the payload to the API and print the final success response.

```
╔══════════════════════════════════════════════╗
║                  RESULT                       ║
╠══════════════════════════════════════════════╣
║  isCorrect    : true                          ║
║  isIdempotent : true                          ║
...
```

## Author
SRM Registration Number: `RA2311003011470`
