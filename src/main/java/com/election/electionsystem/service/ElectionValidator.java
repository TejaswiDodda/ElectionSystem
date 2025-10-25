package com.election.electionsystem.service;

import com.election.electionsystem.model.Region;
import com.election.electionsystem.model.Vote;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ElectionValidator {

    /**
     * Validate votes using two-pass approach:
     *  - Identify multi-region voters (voterId appearing in >1 region)
     *  - For each vote, mark invalid if:
     *      * voter is multi-region voter
     *      * preferences size <1 or >3
     *      * any preference not contesting in that region
     *
     * Returns a map RegionName -> list of valid votes (so counting uses these).
     * Also increments region.invalidVotesCount appropriately.
     */
    public Map<String, List<Vote>> validate(ParseResult parseResult) {
        Map<String, Region> regions = parseResult.getRegionsByName();
        List<Vote> allVotes = parseResult.getAllVotes();

        // Build voter -> set of regions
        Map<String, Set<String>> voterToRegions = new HashMap<>();
        for (Vote v : allVotes) {
            voterToRegions.computeIfAbsent(v.getVoterId(), k -> new HashSet<>()).add(v.getRegionName());
        }
        Set<String> multiRegionVoters = new HashSet<>();
        for (Map.Entry<String, Set<String>> e : voterToRegions.entrySet()) {
            if (e.getValue().size() > 1) multiRegionVoters.add(e.getKey());
        }

        // Prepare result map
        Map<String, List<Vote>> validPerRegion = new LinkedHashMap<>();
        for (String rn : regions.keySet()) validPerRegion.put(rn, new ArrayList<>());

        // Validate each vote
        for (Vote v : allVotes) {
            Region region = regions.get(v.getRegionName());
            if (region == null) {
                // unknown region — skip and we could log
                continue;
            }
            boolean valid = true;

            // Rule 1: voter appeared in multiple regions -> invalid
            if (multiRegionVoters.contains(v.getVoterId())) {
                valid = false;
            }
            // Rule 2: preferences must be 1..3
            int pcount = v.getPreferences() == null ? 0 : v.getPreferences().size();
            if (pcount < 1 || pcount > 3) valid = false;
            // Rule 3: each pref must be in region.candidates
            if (valid) {
                for (Character c : v.getPreferences()) {
                    if (!region.getCandidates().contains(c)) { valid = false; break; }
                }
            }

            if (valid) {
                validPerRegion.get(region.getName()).add(v);
            } else {
                region.setInvalidVotesCount(region.getInvalidVotesCount() + 1);
            }
        }

        return validPerRegion;
    }
}
