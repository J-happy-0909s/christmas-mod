package com.example.christmas;

import net.minecraft.util.StringRepresentable;

public enum Decor implements StringRepresentable {
    NONE, RED, GOLD, BLUE, LIGHTS;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
