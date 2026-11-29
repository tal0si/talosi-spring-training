package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaHistory {
    private int round;
    private String yourAction;
    private String opponentAction;
    private String yourDefaultReason;
    private String opponentDefaultReason;
    private int damageDealt;
    private int damageTaken;
    private int yourHp;
    private int opponentHp;
    private int yourCharge;
    private int opponentCharge;
}
