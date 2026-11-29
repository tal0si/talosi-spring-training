package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaRegisterResponse {
    private String participantId;
    private String alias;
    private int power;
    private int maxHp;
    private int baseDamage;
    private String callbackUrl;
    private String token;
    private String tokenType;
    private String arenaCallToken;
}
