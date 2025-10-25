package com.election.electionsystem.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Candidate {
    private String name;
    private int totalPoints = 0;

    public Candidate(String name) {
        this.name = name;
    }

    public void addPoints(int points) {
        this.totalPoints += points;
    }
}
