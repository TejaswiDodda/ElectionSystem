package com.election.electionsystem.service;

import com.election.electionsystem.model.Region;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResultService {

    /**
     * Display final results:
     * - show invalid vote counts per region
     * - region's elected regional head (excluding the Chief). If the Chief occupies
     *   the top slot(s) in a region, the next-highest candidate(s) become regional head.
     * - display the Chief (national winner), computed earlier and passed in.
     *
     * Ties are reported as lists. No deterministic tie-breaker is applied here.
     */
    public void displayFinalResults(List<Region> regions, Character chief, int chiefPoints) {
        System.out.println("🏆 Election Results Summary");
        System.out.println("===================================");

        for (Region region : regions) {
            System.out.println();
            System.out.println("Region: " + region.getName());
            System.out.println("Invalid Votes: " + region.getInvalidVotesCount());

            Map<Character, Integer> points = region.getCandidatePoints();
            if (points == null || points.isEmpty()) {
                System.out.println("Regional Head: None (no candidates in region)");
                continue;
            }

            // find region's max points
            int max = points.values().stream().mapToInt(Integer::intValue).max().orElse(0);
            final int regionMax = max;

            // collect candidates having max
            List<Character> tops = points.entrySet().stream()
                    .filter(en -> en.getValue() == regionMax)
                    .map(Map.Entry::getKey)
                    .sorted()
                    .collect(Collectors.toList());

            List<Character> regionalHeads;
            int regionalHeadPoints;

            // if chief is among top(s), choose next-highest(s)
            if (chief != null && tops.contains(chief)) {
                // find next max (less than regionMax)
                int nextMax = points.values().stream()
                        .filter(v -> v < regionMax)
                        .mapToInt(Integer::intValue)
                        .max()
                        .orElse(Integer.MIN_VALUE);

                if (nextMax == Integer.MIN_VALUE) {
                    // no remaining candidate
                    regionalHeads = Collections.emptyList();
                    regionalHeadPoints = 0;
                } else {
                    regionalHeads = points.entrySet().stream()
                            .filter(en -> en.getValue() == nextMax)
                            .map(Map.Entry::getKey)
                            .sorted()
                            .collect(Collectors.toList());
                    regionalHeadPoints = nextMax;
                }
            } else {
                regionalHeads = tops;
                regionalHeadPoints = regionMax;
            }

            if (regionalHeads.isEmpty()) {
                System.out.println("Regional Head: None (chief occupies top slot(s) and no other candidates)");
            } else if (regionalHeads.size() == 1) {
                System.out.println("Regional Head: " + regionalHeads.get(0) + " (" + regionalHeadPoints + " points)");
            } else {
                System.out.println("Regional Head: tie between " + regionalHeads + " (" + regionalHeadPoints + " points each)");
            }
        }

        System.out.println();
        System.out.println("===================================");
        System.out.println("👑 Chief Election Officer (National Winner)");
        System.out.println("===================================");
        if (chief != null) {
            System.out.println("Chief Election Officer: " + chief + " (" + chiefPoints + " points)");
        } else {
            System.out.println("No chief officer determined.");
        }
        System.out.println("===================================");
    }
}
