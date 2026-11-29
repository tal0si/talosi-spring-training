package com.talosi.superfight.arena.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaTurn {
    private String turnId;
    private String fightId;
    private int round;
    private int maxRounds;
    private String deadline;
    private long timeoutMs;
    private ArenaFighter you;
    private ArenaFighter opponent;
    private List<ArenaHistory> history;
}
