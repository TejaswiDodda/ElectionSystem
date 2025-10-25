package com.election.electionsystem.service;

import com.election.electionsystem.model.Region;
import com.election.electionsystem.model.Vote;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

@Service
public class VotingDataParser {

    private static final String FILE_PATH = "src/main/resources/voting.dat";

    public ParseResult parseVotingData() {
        ParseResult result = new ParseResult();
        Map<String, Region> regions = new LinkedHashMap<>();
        result.setRegionsByName(regions);

        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String ln;
            while ((ln = br.readLine()) != null) {
                lines.add(ln.trim());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read voting.dat", e);
        }

        // Phase 1: region definitions until first "//"
        int idx = 0;
        while (idx < lines.size()) {
            String line = lines.get(idx);
            if ("//".equals(line)) { idx++; break; }
            if (line.isEmpty()) { idx++; continue; }
            if (line.contains("/")) {
                String[] parts = line.split("/", 2);
                String regionName = parts[0].trim();
                String candidatesStr = parts.length > 1 ? parts[1].trim() : "";
                List<Character> candidates = new ArrayList<>();
                for (char c : candidatesStr.toCharArray()) if (!Character.isWhitespace(c)) candidates.add(c);
                Region r = new Region(regionName, candidates);
                regions.put(regionName, r);
            }
            idx++;
        }

        // Phase 2: vote blocks until '&&'
        while (idx < lines.size()) {
            String line = lines.get(idx);
            if ("&&".equals(line)) break;
            if (line.isEmpty()) { idx++; continue; }

            String regionName = line;
            Region region = regions.get(regionName);
            if (region == null) {
                // create region with empty candidate list for robustness
                region = new Region(regionName, new ArrayList<>());
                regions.put(regionName, region);
            }
            idx++;
            while (idx < lines.size()) {
                String voteLine = lines.get(idx);
                if ("//".equals(voteLine)) { idx++; break; }
                if ("&&".equals(voteLine)) { idx = lines.size(); break; }
                if (voteLine.isEmpty()) { idx++; continue; }
                String[] parts = voteLine.split("\\s+");
                if (parts.length >= 2) {
                    String voterId = parts[0].trim();
                    String prefs = parts[1].trim();
                    List<Character> prefList = new ArrayList<>();
                    for (char c : prefs.toCharArray()) if (!Character.isWhitespace(c)) prefList.add(c);
                    Vote v = new Vote(voterId, prefList, regionName);
                    region.getVotes().add(v);
                    result.getAllVotes().add(v);
                } else {
                    String voterId = parts.length >= 1 ? parts[0].trim() : "UNKNOWN";
                    Vote v = new Vote(voterId, new ArrayList<>(), regionName);
                    region.getVotes().add(v);
                    result.getAllVotes().add(v);
                }
                idx++;
            }
        }

        return result;
    }
}
