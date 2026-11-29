package com.talosi.superfight.arena.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ArenaPingResult {
    private boolean reachable;
    private Integer httpStatus;
    private long latencyMs;
    private String error;
}
