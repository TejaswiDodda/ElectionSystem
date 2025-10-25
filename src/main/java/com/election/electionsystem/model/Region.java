package com.election.electionsystem.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.*;

@Data
@NoArgsConstructor
public class Region {
    private String name;
    private List<Character> candidates = new ArrayList<>();
    private List<Vote> votes = new ArrayList<>();
    private int invalidVotesCount = 0;
    private Map<Character, Integer> candidatePoints = new LinkedHashMap<>();

    public Region(String name, List<Character> candidateList) {
        this.name = name;
        this.candidates = new ArrayList<>(candidateList);
        for (Character c : candidateList) candidatePoints.put(c, 0);
    }
}
