package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaRoundSide {
    private String action;
    private boolean defaulted;
    private String defaultReason;
    private long responseMs;
    private int damageTaken;
    private int hp;
    private int charge;
}
