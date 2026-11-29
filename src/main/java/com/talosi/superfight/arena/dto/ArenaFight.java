package com.talosi.superfight.arena.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaFight {
    private String fightId;
    private String status;
    private int round;
    private int maxRounds;
    private long timeoutMs;
    private long roundPauseMs;
    private ArenaFighterView a;
    private ArenaFighterView b;
    private String winnerId;
    private String endReason;
    private List<ArenaRound> rounds;
    private String createdAt;
    private String startedAt;
    private String finishedAt;
}
