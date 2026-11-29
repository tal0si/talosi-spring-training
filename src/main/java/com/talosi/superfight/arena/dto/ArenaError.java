package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaError {
    private int status;
    private String code;
    private String message;
}
