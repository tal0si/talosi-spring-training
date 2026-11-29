package com.talosi.superfight.arena.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArenaRegisterRequest {
    private String alias;
    private String nom;
    private String prenom;
    private Integer power;
    private String callbackUrl;
}
