package com.election.electionsystem.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class Vote {
    private String voterId;
    private List<Character> preferences;
    private String regionName; // where this vote was cast

    public Vote(String voterId, List<Character> preferences, String regionName) {
        this.voterId = voterId;
        this.preferences = preferences;
        this.regionName = regionName;
    }
}
