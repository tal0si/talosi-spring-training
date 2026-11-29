package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaParticipant {
    private String participantId;
    private String alias;
    private int power;
    private int maxHp;
    private int wins;
    private int losses;
    private int draws;
    private Double score;
    private int opponents;
    private boolean busy;
    private Boolean reachable;
    private String lastPingAt;
}
