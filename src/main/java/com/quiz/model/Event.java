package com.quiz.model;

/**
 * Represents a single quiz event from the API response.
 * Used as the base unit for deduplication.
 */
public class Event {
    private String roundId;
    private String participant;
    private int score;

    public Event() {}

    public String getRoundId() { return roundId; }
    public String getParticipant() { return participant; }
    public int getScore() { return score; }

    /**
     * Deduplication key: roundId + participant uniquely identifies an event.
     * If the same (roundId, participant) pair appears again, it's a duplicate.
     */
    public String getDeduplicationKey() {
        return roundId + "::" + participant;
    }

    @Override
    public String toString() {
        return String.format("Event{roundId='%s', participant='%s', score=%d}", roundId, participant, score);
    }
}
