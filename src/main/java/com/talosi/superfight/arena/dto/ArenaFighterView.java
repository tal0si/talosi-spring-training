package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaFighterView {
    private String participantId;
    private String alias;
    private int power;
    private int hp;
    private int maxHp;
    private int charge;
}
