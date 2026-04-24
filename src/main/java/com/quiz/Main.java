package com.quiz;

import com.quiz.model.LeaderboardEntry;
import com.quiz.model.PollResponse;
import com.quiz.model.SubmitRequest;
import com.quiz.model.SubmitResponse;
import com.quiz.service.ApiClient;
import com.quiz.service.LeaderboardService;

import java.util.List;

/**
 * Entry point for the Quiz Leaderboard System.
 *
 * Flow:
 *  1. Poll the validator API 10 times (poll=0 to poll=9) with 5s delays.
 *  2. Deduplicate events using (roundId + participant) composite key.
 *  3. Aggregate scores per participant.
 *  4. Sort leaderboard by totalScore descending.
 *  5. Submit once.
 */
public class Main {

    private static final String REG_NO = "RA2311003011470";

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║     Quiz Leaderboard System — SRM Internship  ║");
        System.out.println("║     Bajaj Finserv Health | Java Qualifier      ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.println("║  regNo : " + REG_NO + "              ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println();

        ApiClient apiClient = new ApiClient();
        LeaderboardService leaderboardService = new LeaderboardService();

        try {
            // ── Step 1: Fetch all 10 polls ─────────────────────────────────────
            System.out.println("=== Step 1: Polling API (10 times, 5s apart) ===");
            PollResponse[] pollResponses = apiClient.fetchAllPolls();
            System.out.println("\n[Done] All 10 polls fetched successfully.");

            // ── Step 2-4: Deduplicate + Aggregate + Sort ───────────────────────
            System.out.println("\n=== Step 2-4: Deduplication + Aggregation + Sorting ===");
            List<LeaderboardEntry> leaderboard = leaderboardService.buildLeaderboard(pollResponses);

            // ── Step 5: Print leaderboard summary ─────────────────────────────
            int totalScore = leaderboardService.computeTotalScore(leaderboard);

            System.out.println("\n=== Final Leaderboard ===");
            System.out.printf("%-5s %-20s %s%n", "Rank", "Participant", "Total Score");
            System.out.println("─".repeat(40));
            int rank = 1;
            for (LeaderboardEntry entry : leaderboard) {
                System.out.printf("%-5d %-20s %d%n", rank++, entry.getParticipant(), entry.getTotalScore());
            }
            System.out.println("─".repeat(40));
            System.out.printf("%-25s %d%n", "GRAND TOTAL:", totalScore);

            // ── Step 6: Submit once ────────────────────────────────────────────
            System.out.println("\n=== Step 5: Submitting Leaderboard ===");
            SubmitRequest submitRequest = new SubmitRequest(REG_NO, leaderboard);
            SubmitResponse submitResponse = apiClient.submitLeaderboard(submitRequest);

            // ── Step 7: Print result ───────────────────────────────────────────
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║                  RESULT                       ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.printf( "║  isCorrect    : %-30s║%n", submitResponse.isCorrect());
            System.out.printf( "║  isIdempotent : %-30s║%n", submitResponse.isIdempotent());
            System.out.printf( "║  Submitted    : %-30d║%n", submitResponse.getSubmittedTotal());
            System.out.printf( "║  Expected     : %-30d║%n", submitResponse.getExpectedTotal());
            System.out.printf( "║  Message      : %-30s║%n", submitResponse.getMessage());
            System.out.println("╚══════════════════════════════════════════════╝");

            if (submitResponse.isCorrect()) {
                System.out.println("\n✅ SUCCESS — Leaderboard is correct!");
            } else {
                System.out.println("\n❌ INCORRECT — Check deduplication logic.");
                System.exit(1);
            }

        } catch (Exception e) {
            System.err.println("\n[FATAL ERROR] " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
