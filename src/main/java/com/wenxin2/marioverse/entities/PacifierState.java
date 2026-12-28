package com.wenxin2.marioverse.entities;

public enum PacifierState {
    NONE,
    WANTED,
    IN_MOUTH,
    PLAYING;

    public static final PacifierState[] VALUES = PacifierState.values();
}