package com.wenxin2.marioverse.blocks.entities;

import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SnowmanExpression implements StringRepresentable {
    HAPPY("happy"),
    GRIN("grin"),
    SMILE("smile"),
    NEUTRAL("neutral"),
    SAD("sad"),
    ANGRY("angry"),
    SHOCKED("shocked");

    public static final StringRepresentable.EnumCodec<SnowmanExpression> CODEC = StringRepresentable.fromEnum(SnowmanExpression::values);
    private final String name;

    SnowmanExpression(String name) {
        this.name = name;
    }

    public SnowmanExpression next() {
        SnowmanExpression[] values = SnowmanExpression.values();

        return values[(this.ordinal() + 1) % values.length];
    }

    public boolean isCheerful() {
        return this == HAPPY || this == GRIN || this == SMILE;
    }

    public String toString() {
        return this.getSerializedName();
    }

    @NotNull
    public String getSerializedName() {
        return this.name;
    }

    public static SnowmanExpression byName(String name) {
        return SnowmanExpression.CODEC.byName(name, HAPPY);
    }

    public static SnowmanExpression byId(int id) {
        SnowmanExpression[] values = SnowmanExpression.values();

        return values[Mth.clamp(id, 0, values.length - 1)];
    }
}