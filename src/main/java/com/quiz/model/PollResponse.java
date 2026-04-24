package com.quiz.model;

import java.util.List;

/**
 * Represents the full API response from GET /quiz/messages
 */
public class PollResponse {
    private String regNo;
    private String setId;
    private int pollIndex;
    private List<Event> events;

    public PollResponse() {}

    public String getRegNo() { return regNo; }
    public String getSetId() { return setId; }
    public int getPollIndex() { return pollIndex; }
    public List<Event> getEvents() { return events; }

    @Override
    public String toString() {
        return String.format("PollResponse{regNo='%s', setId='%s', pollIndex=%d, events=%s}",
                regNo, setId, pollIndex, events);
    }
}
