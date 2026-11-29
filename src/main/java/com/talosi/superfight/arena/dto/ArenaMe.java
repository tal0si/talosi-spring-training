package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaMe {
    private String participantId;
    private String alias;
    private String nom;
    private String prenom;
    private int power;
    private int maxHp;
    private int baseDamage;
    private String callbackUrl;
    private int wins;
    private int losses;
    private int draws;
    private String currentFightId;
    private Boolean reachable;
    private String lastPingAt;
}
