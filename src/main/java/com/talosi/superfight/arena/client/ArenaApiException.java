package com.talosi.superfight.arena.client;

public class ArenaApiException extends RuntimeException {
    private final int status;

    public ArenaApiException(int status) {
        super("L'arène a répondu avec le statut HTTP " + status);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
