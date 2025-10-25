package com.election.electionsystem.service;

import com.election.electionsystem.model.Region;
import com.election.electionsystem.model.Vote;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ElectionService {

    @Autowired
    private VotingDataParser parser;

    @Autowired
    private ElectionValidator validator;

    @Autowired
    private ResultService resultService;

    public void processElection() {
        ParseResult parsed = parser.parseVotingData();
        Map<String, List<Vote>> validPerRegion = validator.validate(parsed);

        Map<String, Region> regions = parsed.getRegionsByName();

        // Count valid votes and compute per-region points
        for (Map.Entry<String, List<Vote>> e : validPerRegion.entrySet()) {
            String regionName = e.getKey();
            Region region = regions.get(regionName);
            List<Vote> validVotes = e.getValue();

            Map<Character, Integer> points = region.getCandidatePoints();
            // ensure initialized (defensive)
            for (Character c : region.getCandidates()) points.putIfAbsent(c, 0);

            for (Vote v : validVotes) {
                List<Character> prefs = v.getPreferences();
                for (int i = 0; i < prefs.size(); i++) {
                    int pts = (i == 0) ? 3 : (i == 1) ? 2 : 1;
                    Character cand = prefs.get(i);
                    points.put(cand, points.getOrDefault(cand, 0) + pts);
                }
            }
        }

        // Compute global totals across regions
        Map<Character, Integer> globalPoints = new HashMap<>();
        for (Region region : regions.values()) {
            for (Map.Entry<Character, Integer> e : region.getCandidatePoints().entrySet()) {
                Character cand = e.getKey();
                Integer pts = e.getValue();
                globalPoints.put(cand, globalPoints.getOrDefault(cand, 0) + pts);
            }
        }

        // determine chief officer
        Character chief = null;
        int chiefPoints = 0;
        if (!globalPoints.isEmpty()) {
            Map.Entry<Character, Integer> chiefEntry = Collections.max(
                    globalPoints.entrySet(),
                    Comparator.comparingInt(Map.Entry::getValue)
            );
            chief = chiefEntry.getKey();
            chiefPoints = chiefEntry.getValue();
        }

        // pass to result service
        resultService.displayFinalResults(new ArrayList<>(regions.values()), chief, chiefPoints);
    }
}
