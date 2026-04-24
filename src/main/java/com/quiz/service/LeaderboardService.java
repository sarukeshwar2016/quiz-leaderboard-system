package com.quiz.service;

import com.quiz.model.Event;
import com.quiz.model.LeaderboardEntry;
import com.quiz.model.PollResponse;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business logic:
 *  1. Deduplicate events using (roundId + participant) as composite key.
 *  2. Aggregate scores per participant.
 *  3. Build leaderboard sorted by totalScore descending.
 */
public class LeaderboardService {

    /**
     * Processes all poll responses into a deduplicated, sorted leaderboard.
     *
     * Deduplication Rule:
     *   The key is (roundId + "::" + participant).
     *   If the same key appears more than once across all polls, only the FIRST
     *   occurrence is counted — all subsequent appearances are ignored.
     *
     * @param responses Array of poll responses from the API.
     * @return Sorted leaderboard (highest totalScore first).
     */
    public List<LeaderboardEntry> buildLeaderboard(PollResponse[] responses) {
        // Tracks all seen deduplication keys to avoid counting duplicates
        Set<String> seenKeys = new HashSet<>();

        // Accumulates total score per participant
        Map<String, Integer> scoreMap = new LinkedHashMap<>();

        System.out.println("\n=== Processing Events ===");

        for (PollResponse pollResponse : responses) {
            if (pollResponse == null || pollResponse.getEvents() == null) {
                System.out.println("[WARN] Null poll response or events — skipping.");
                continue;
            }

            System.out.printf("%nPoll Index %d (setId=%s):%n",
                    pollResponse.getPollIndex(), pollResponse.getSetId());

            for (Event event : pollResponse.getEvents()) {
                String key = event.getDeduplicationKey();

                if (seenKeys.contains(key)) {
                    // Duplicate — skip it
                    System.out.printf("  [DUPLICATE] Ignored  → roundId=%s, participant=%s, score=%d%n",
                            event.getRoundId(), event.getParticipant(), event.getScore());
                } else {
                    // First occurrence — count it
                    seenKeys.add(key);
                    scoreMap.merge(event.getParticipant(), event.getScore(), Integer::sum);
                    System.out.printf("  [COUNTED]   Accepted → roundId=%s, participant=%s, score=%d%n",
                            event.getRoundId(), event.getParticipant(), event.getScore());
                }
            }
        }

        // Build leaderboard sorted by totalScore descending
        List<LeaderboardEntry> leaderboard = scoreMap.entrySet().stream()
                .map(entry -> new LeaderboardEntry(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(LeaderboardEntry::getTotalScore).reversed())
                .collect(Collectors.toList());

        return leaderboard;
    }

    /**
     * Computes the grand total score across all participants.
     * @param leaderboard The final deduplicated leaderboard.
     * @return Sum of all participant scores.
     */
    public int computeTotalScore(List<LeaderboardEntry> leaderboard) {
        return leaderboard.stream()
                .mapToInt(LeaderboardEntry::getTotalScore)
                .sum();
    }
}
