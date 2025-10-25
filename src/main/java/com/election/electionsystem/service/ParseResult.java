package com.election.electionsystem.service;

import com.election.electionsystem.model.Region;
import com.election.electionsystem.model.Vote;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ParseResult {
    @Setter
    private Map<String, Region> regionsByName = new LinkedHashMap<>();
    private List<Vote> allVotes = new ArrayList<>();

    public Map<String, Region> getRegionsByName() { return regionsByName; }

    public List<Vote> getAllVotes() { return allVotes; }
}
