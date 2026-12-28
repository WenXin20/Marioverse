package com.wenxin2.marioverse.integration.xaero_compat;

import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

@SuppressWarnings("unused") // Referenced by json files
public class XaeroIconVariants {
    public static final String TAMED = "tamed";
    public static final String WILD = "wild";

    public static Object getSnowmanVariant(ResourceLocation texture, EntityRenderer<?> renderer, Entity entity) {
        return entity instanceof SnowmanEntity snowman && snowman.getOwnerUUID() == null ? WILD : TAMED;
    }

    public static Object getToadVariant(ResourceLocation texture, EntityRenderer<?> renderer, Entity entity) {
        if (!(entity instanceof ToadEntity toad))
            return String.valueOf(texture);

        String variant = texture + "/" + toad.getEmotion().getBoneName() + (toad.isBaby() ? "/baby" : "")
                + (toad.showsPacifier() ? "/pacifier" : "");
        if (!toad.showsProfession())
            return variant;
        return variant + "/" + BuiltInRegistries.VILLAGER_PROFESSION.getKey(toad.getVillagerData().getProfession());
    }
}