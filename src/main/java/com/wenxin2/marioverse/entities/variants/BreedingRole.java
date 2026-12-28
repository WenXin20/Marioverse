package com.wenxin2.marioverse.entities.variants;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum BreedingRole implements StringRepresentable {
    FATHER("father"),
    MOTHER("mother"),
    NONE("none");

    public static final Codec<BreedingRole> CODEC = StringRepresentable.fromEnum(BreedingRole::values);
    private final String name;

    BreedingRole(String name) {
        this.name = name;
    }

    @NotNull
    @Override
    public String getSerializedName() {
        return this.name;
    }
}