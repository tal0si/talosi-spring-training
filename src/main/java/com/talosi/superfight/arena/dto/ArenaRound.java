package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaRound {
    private int round;
    private ArenaRoundSide a;
    private ArenaRoundSide b;
}
