package com.wenxin2.marioverse.entities;

public enum ToadEmotion {
    NEUTRAL("neutral"),
    HAPPY("happy"),
    GRIN("grin"),
    SHOCKED("shocked"),
    SCARED("scared"),
    CURIOUS("curious"),
    SAD("sad"),
    ANGRY("angry"),
    OPEN("open");

    public static final ToadEmotion[] VALUES = ToadEmotion.values();
    private final String boneName;

    ToadEmotion(String boneName) {
        this.boneName = boneName;
    }

    public String getBoneName() {
        return this.boneName;
    }
}