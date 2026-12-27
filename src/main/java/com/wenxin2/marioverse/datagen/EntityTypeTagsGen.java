package com.wenxin2.marioverse.datagen;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.integration.CompatRegistry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class EntityTypeTagsGen extends EntityTypeTagsProvider {
    private static final ResourceLocation AUTOMOBILE = ResourceLocation.fromNamespaceAndPath("automobility", "automobile");
    private static final ResourceLocation AUTOMOBILITY_HITBOX = ResourceLocation.fromNamespaceAndPath("automobility", "hitbox");
    private static final ResourceLocation CREATE_SEAT = ResourceLocation.fromNamespaceAndPath("create", "seat");
    private static final ResourceLocation CUSHION = ResourceLocation.withDefaultNamespace("cushion");
    private static final ResourceLocation FEMALE_VILLAGER = ResourceLocation.fromNamespaceAndPath("mca", "female_villager");
    private static final ResourceLocation FEMALE_ZOMBIE_VILLAGER = ResourceLocation.fromNamespaceAndPath("mca", "female_zombie_villager");
    private static final ResourceLocation GUARD_VILLAGER = ResourceLocation.fromNamespaceAndPath("guardvillagers", "guard");
    private static final ResourceLocation HAT_STAND = ResourceLocation.fromNamespaceAndPath("supplementaries", "hat_stand");
    private static final ResourceLocation MALE_VILLAGER = ResourceLocation.fromNamespaceAndPath("mca", "male_villager");
    private static final ResourceLocation MALE_ZOMBIE_VILLAGER = ResourceLocation.fromNamespaceAndPath("mca", "male_zombie_villager");
    private static final ResourceLocation TEST_DUMMY = ResourceLocation.fromNamespaceAndPath("dummmmmmy", "target_dummy");

    public EntityTypeTagsGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Marioverse.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookupProvider) {
        tag(Tags.EntityTypes.BOATS)
                .add(EntityRegistry.MUSHROOT_BOAT.get())
                .add(EntityRegistry.MUSHROOT_CHEST_BOAT.get())
                .add(EntityRegistry.SPOOKROOT_BOAT.get())
                .add(EntityRegistry.SPOOKROOT_CHEST_BOAT.get());

        tag(EntityTypeTags.AQUATIC)
                .addTag(TagRegistry.CHEEP_CHEEPS);

        tag(EntityTypeTags.AXOLOTL_HUNT_TARGETS)
                .addTag(TagRegistry.CHEEP_CHEEPS);

        tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.DRY_BONES_BONES)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(EntityTypeTags.FALL_DAMAGE_IMMUNE)
                .addTag(TagRegistry.DRY_BONES_BONES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.ICE_CUBE.get())
                .add(EntityRegistry.ICE_FLOWER.get());

        tag(EntityTypeTags.FROG_FOOD)
                .add(EntityRegistry.MINI_GOOMBA.get())
                .add(EntityRegistry.POKEY.get())
                .add(EntityRegistry.POKEY_BODY.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SNOW_POKEY_BODY.get())
                .add(EntityRegistry.TOAD.get());

        tag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityRegistry.DRY_BONES_SHELL.get())
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .add(EntityRegistry.BOUNCING_FIREBALL.get())
                .add(EntityRegistry.BOUNCING_ICE_BALL.get())
                .add(EntityRegistry.LARGE_SNOWBALL.get());

        tag(EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.DRY_BONES_BONES)
                .addTag(TagRegistry.POWER_UP_ENTITIES);

        tag(EntityTypeTags.REDIRECTABLE_PROJECTILE)
                .add(EntityRegistry.BOUNCING_FIREBALL.get())
                .add(EntityRegistry.BOUNCING_ICE_BALL.get())
                .add(EntityRegistry.GOLD_KOOPA_SHELL.get())
                .add(EntityRegistry.GREEN_KOOPA_SHELL.get())
                .add(EntityRegistry.LARGE_SNOWBALL.get())
                .add(EntityRegistry.RED_KOOPA_SHELL.get());

        tag(EntityTypeTags.SENSITIVE_TO_IMPALING)
                .addTag(TagRegistry.CHEEP_CHEEPS);

        tag(EntityTypeTags.SKELETONS)
                .add(EntityRegistry.DRY_BONES.get());

        tag(EntityTypeTags.UNDEAD)
                .add(EntityRegistry.BOO.get());

        tag(TagRegistry.BEE_CAN_POLLINATE)
                .add(EntityRegistry.FIRE_FLOWER.get())
                .add(EntityRegistry.ICE_FLOWER.get());

        tag(TagRegistry.BOO_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.CANNOT_BE_STOMPED)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .add(EntityRegistry.PIRANHA_PLANT.get())
                .add(EntityRegistry.PORCUPUFFER.get())
                .add(EntityRegistry.SNOW_POKEY_BODY.get())
                .add(EntityRegistry.SPINY_CHEEP_CHEEP.get())
                .add(EntityRegistry.SUPER_STAR.get())
                .add(EntityType.ELDER_GUARDIAN)
                .add(EntityType.GUARDIAN)
                .add(EntityType.PUFFERFISH);

        tag(TagRegistry.CANNOT_BOUNCE_ON_BLOCKS);

        tag(TagRegistry.CANNOT_CHANGE_MAX_HEALTH)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.CANNOT_CONSUME_POWER_UPS)
                .addTag(TagRegistry.DRY_BONES_BONES)
                .addTag(TagRegistry.POWER_UP_ENTITIES);

        tag(TagRegistry.CANNOT_DROP_COINS)
                .addTag(TagRegistry.POWER_UP_ENTITIES);

        tag(TagRegistry.CANNOT_LOSE_POWER_UP)
                .addTag(Tags.EntityTypes.BOSSES)
                .add(EntityType.ELDER_GUARDIAN)
                .add(EntityType.GIANT)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES);

        tag(TagRegistry.CANNOT_QUICK_TRAVEL)
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.CANNOT_REWARD_ONE_UPS)
                .add(EntityType.ARMOR_STAND)
                .addOptional(HAT_STAND)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.CANNOT_WARP)
                .addTag(Tags.EntityTypes.BOSSES)
                .add(EntityType.ELDER_GUARDIAN)
                .add(EntityType.ENDER_DRAGON)
                .add(EntityType.WITHER)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES);

        tag(TagRegistry.CAN_BE_INSTAKILL_STOMPED)
                .add(EntityRegistry.CHEEP_CHEEP.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.DEEP_CHEEP.get())
                .add(EntityRegistry.EEP_CHEEP.get())
                .add(EntityRegistry.GOOMBA.get())
                .add(EntityRegistry.HEFTY_GOOMBA.get())
                .add(EntityRegistry.MEGA_GOOMBA.get())
                .add(EntityRegistry.MINI_GOOMBA.get())
                .add(EntityRegistry.SNOW_POKEY.get());

        tag(TagRegistry.CAN_BE_STOMPED)
                .addTag(TagRegistry.DRY_BONES_BONES)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.CHEEP_CHEEP.get())
                .add(EntityRegistry.DEEP_CHEEP.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.EEP_CHEEP.get())
                .add(EntityRegistry.LARGE_SNOWBALL.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SPLUNKIN.get())
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.SLIME)
                .add(EntityType.TURTLE)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.CAN_BONK_BLOCKS)
                .add(EntityRegistry.TOAD.get())
                .addTag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER);

        tag(TagRegistry.CAN_BONK_BLOCKS_FROM_SIDE)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES);

        tag(TagRegistry.CAN_BREAK_BLOCKS_AS_MEGA)
                .add(EntityType.PLAYER);

        tag(TagRegistry.CAN_DO_DAMAGE_AS_MEGA)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.CAN_CLAIM_CHECKPOINT_FLAGS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER);

        tag(TagRegistry.CAN_COLLECT_COINS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PIGLIN)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_COLLECT_STAR_COINS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PIGLIN)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_CONSUME_FIRE_FLOWERS)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(EntityTypeTags.ILLAGER)
                .addTag(EntityTypeTags.ILLAGER_FRIENDS)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.CREEPER)
                .add(EntityType.ENDERMAN)
                .add(EntityType.EVOKER)
                .add(EntityType.GIANT)
                .add(EntityType.HUSK)
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .add(EntityType.WITCH)
                .add(EntityType.WITHER_SKELETON)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .add(EntityType.ZOMBIFIED_PIGLIN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY)
                .addOptional(HAT_STAND);

        tag(TagRegistry.CAN_CONSUME_ICE_FLOWERS)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(EntityTypeTags.ILLAGER)
                .addTag(EntityTypeTags.ILLAGER_FRIENDS)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.GOOMBA.get())
                .add(EntityRegistry.HEFTY_GOOMBA.get())
                .add(EntityRegistry.MEGA_GOOMBA.get())
                .add(EntityRegistry.MINI_GOOMBA.get())
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.CREEPER)
                .add(EntityType.DROWNED)
                .add(EntityType.ENDERMAN)
                .add(EntityType.EVOKER)
                .add(EntityType.GIANT)
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.STRAY)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .add(EntityType.WITCH)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY)
                .addOptional(HAT_STAND);

        tag(TagRegistry.CAN_CONSUME_MEGA_MUSHROOMS)
                .addTag(Tags.EntityTypes.BOSSES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.ELDER_GUARDIAN)
                .add(EntityType.PLAYER)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES);;

        tag(TagRegistry.CAN_CONSUME_MINI_MUSHROOMS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_CONSUME_SUPER_MUSHROOMS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_CONSUME_ONE_UPS)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_CONSUME_SUPER_STARS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM);

        tag(TagRegistry.CAN_HIT_ABILITY_BLOCKS)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_HIT_ABILITY_BLOCKS_FROM_SIDE)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES);

        tag(TagRegistry.CAN_HIT_ON_OFF_SWITCHES)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.CAN_HIT_ON_OFF_SWITCHES_FROM_SIDE)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES);

        tag(TagRegistry.CAN_HIT_QUESTION_BLOCKS)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_HIT_QUESTION_BLOCKS_FROM_SIDE)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES);

        tag(TagRegistry.CAN_LOWER_FLAGS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.CAN_PICKUP_AND_THROW_SHELLS)
                .addTag(EntityTypeTags.ILLAGER)
                .addTag(EntityTypeTags.SKELETONS)
                .addTag(EntityTypeTags.ZOMBIES)
                .addTag(Tags.EntityTypes.BOSSES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER);

        tag(TagRegistry.CAN_SHOOT_SUPPLEMENTARIES_CANNON)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.POKEY.get())
                .add(EntityRegistry.POKEY_BODY.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SNOW_POKEY_BODY.get())
                .add(EntityRegistry.TOAD.get());

        tag(TagRegistry.CAN_SMASH_BLOCKS)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_SMASH_BLOCKS_FROM_SIDE)
                .addTag(EntityTypeTags.IMPACT_PROJECTILES);

        tag(TagRegistry.CAN_STOMP_ENEMIES)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.CAN_WALK_ON_QUICKSAND)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .add(EntityType.CAMEL)
                .add(EntityType.HUSK)
                .add(EntityType.TURTLE);

        tag(TagRegistry.CAN_WEAR_COSTUMES)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.POKEY.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.DROWNED)
                .add(EntityType.GIANT)
                .add(EntityType.HUSK)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.STRAY)
                .add(EntityType.VILLAGER)
                .add(EntityType.WITHER_SKELETON)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .add(EntityType.ZOMBIFIED_PIGLIN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY)
                .addOptional(HAT_STAND);

        tag(TagRegistry.CAN_WEAR_HATS)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.POKEY.get())
                .add(EntityRegistry.PORCUPUFFER.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SPLUNKIN.get())
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.DROWNED)
                .add(EntityType.GIANT)
                .add(EntityType.HUSK)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.STRAY)
                .add(EntityType.VILLAGER)
                .add(EntityType.WITHER_SKELETON)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .add(EntityType.ZOMBIFIED_PIGLIN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY)
                .addOptional(HAT_STAND);

        tag(TagRegistry.CAN_WEAR_PANTS)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.DROWNED)
                .add(EntityType.GIANT)
                .add(EntityType.HUSK)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.STRAY)
                .add(EntityType.VILLAGER)
                .add(EntityType.WITHER_SKELETON)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .add(EntityType.ZOMBIFIED_PIGLIN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.CAN_WEAR_SHIRTS)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.DROWNED)
                .add(EntityType.GIANT)
                .add(EntityType.HUSK)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.STRAY)
                .add(EntityType.VILLAGER)
                .add(EntityType.WITHER_SKELETON)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .add(EntityType.ZOMBIFIED_PIGLIN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.CAN_WEAR_SHOES)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.BOGGED)
                .add(EntityType.DROWNED)
                .add(EntityType.GIANT)
                .add(EntityType.HUSK)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SKELETON)
                .add(EntityType.STRAY)
                .add(EntityType.VILLAGER)
                .add(EntityType.WITHER_SKELETON)
                .add(EntityType.ZOMBIE)
                .add(EntityType.ZOMBIE_VILLAGER)
                .add(EntityType.ZOMBIFIED_PIGLIN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(FEMALE_ZOMBIE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(MALE_ZOMBIE_VILLAGER)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.CHECKPOINT_FLAG_CANNOT_SPAWN);

        tag(TagRegistry.CHEEP_CHEEPS)
                .add(EntityRegistry.CHEEP_CHEEP.get())
                .add(EntityRegistry.DEEP_CHEEP.get())
                .add(EntityRegistry.EEP_CHEEP.get())
                .add(EntityRegistry.SPINY_CHEEP_CHEEP.get());

        tag(TagRegistry.CHEEP_CHEEP_AVOIDS)
                .add(EntityRegistry.PORCUPUFFER.get());

        tag(TagRegistry.CHEEP_CHEEP_CAN_ATTACK)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.DAMAGE_CANNOT_SHRINK)
                .addTag(TagRegistry.POWER_UP_ENTITIES);

        tag(TagRegistry.DAMAGE_REMOVES_COSTUME)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get());

        tag(TagRegistry.DASH_MUSHROOM_CANNOT_BOOST)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityType.ARMOR_STAND)
                .addOptional(TEST_DUMMY)
                .addOptional(HAT_STAND);

        tag(TagRegistry.DEATH_BLOCKS_IMMUNE);

        tag(TagRegistry.DECORATED_POT_CANNOT_SPAWN);

        tag(TagRegistry.DEEP_CHEEP_AVOIDS)
                .add(EntityRegistry.PORCUPUFFER.get());

        tag(TagRegistry.DEEP_CHEEP_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.DRY_BONES_BONES)
                .add(EntityRegistry.DRY_BONES_HEAD.get())
                .add(EntityRegistry.DRY_BONES_LEFT_ARM.get())
                .add(EntityRegistry.DRY_BONES_LEFT_LEG.get())
                .add(EntityRegistry.DRY_BONES_RIGHT_ARM.get())
                .add(EntityRegistry.DRY_BONES_RIGHT_LEG.get())
                .add(EntityRegistry.DRY_BONES_SHELL.get())
                .add(EntityRegistry.DRY_BONES_TAIL.get());

        tag(TagRegistry.DRY_BONES_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.DRY_BONES_SHELL_CAN_INSTAKILL)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.EEP_CHEEP_AVOIDS)
                .add(EntityRegistry.PORCUPUFFER.get())
                .add(EntityType.DOLPHIN)
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.EEP_CHEEP_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.EQUIP_COSTUMES_IN_ARMOR_SLOTS)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get());

        tag(TagRegistry.FIRE_GOOMBA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PIGLIN)
                .add(EntityType.PIGLIN_BRUTE)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER);

        tag(TagRegistry.FIREBALL_CAN_INSTAKILL)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.PIRANHA_PLANT.get())
                .add(EntityRegistry.POKEY.get())
                .add(EntityRegistry.POKEY_BODY.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SNOW_POKEY_BODY.get())
                .add(EntityRegistry.SPLUNKIN.get());

        tag(TagRegistry.FIREBALL_IMMUNE)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.FIRE_FLOWER.get());

        tag(TagRegistry.ICE_BALL_CAN_INSTAKILL);

        tag(TagRegistry.ICE_BALL_IMMUNE)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.ICE_CUBE.get())
                .add(EntityRegistry.ICE_FLOWER.get())
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SNOW_POKEY_BODY.get())
                .add(EntityType.BLAZE)
                .add(EntityType.ENDER_DRAGON)
                .add(EntityType.MAGMA_CUBE);

        tag(TagRegistry.ICE_CUBE_CANNOT_BE_CARRIED)
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.ICE_CUBE_COLLISION_CANNOT_DAMAGE)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.BOO.get());

        tag(TagRegistry.ICE_CUBE_SHATTERS_INSTANTLY)
                .addTag(Tags.EntityTypes.BOSSES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.PORCUPUFFER.get())
                .add(EntityType.ELDER_GUARDIAN)
                .add(EntityType.WARDEN)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES);

        tag(TagRegistry.ICE_CUBE_SHATTER_CANNOT_DAMAGE)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES);

        tag(TagRegistry.ICE_CUBE_SHATTER_CAN_INSTAKILL)
                .add(EntityRegistry.DRY_BONES.get());

        tag(TagRegistry.IRON_SPIKE_IMMUNE)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.BOO.get());

        tag(TagRegistry.GOOMBA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.GOOMBA_CAN_RIDE)
                .addTag(TagRegistry.GOOMBA_ENTITIES);

        tag(TagRegistry.GOOMBA_ENTITIES)
                .add(EntityRegistry.FIRE_GOOMBA.get())
                .add(EntityRegistry.GOOMBA.get())
                .add(EntityRegistry.HEFTY_GOOMBA.get())
                .add(EntityRegistry.MEGA_GOOMBA.get())
                .add(EntityRegistry.MINI_GOOMBA.get());

        tag(TagRegistry.HAS_INFINITE_SHELL_AMMO)
                .addTag(Tags.EntityTypes.BOSSES);

        tag(TagRegistry.HAS_NO_DELTA_MOVEMENT)
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.HEFTY_GOOMBA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER);

        tag(TagRegistry.KOOPA_CAN_RIDE)
                .addTag(TagRegistry.GOOMBA_ENTITIES);

        tag(TagRegistry.KOOPA_SHELL_CANNOT_DAMAGE)
                .addTag(TagRegistry.POWER_UP_ENTITIES);

        tag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .add(EntityRegistry.GOLD_KOOPA_SHELL.get())
                .add(EntityRegistry.GREEN_KOOPA_SHELL.get())
                .add(EntityRegistry.RED_KOOPA_SHELL.get());

        tag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.GOLD_KOOPA_TROOPA.get())
                .add(EntityRegistry.GREEN_KOOPA_TROOPA.get())
                .add(EntityRegistry.RED_KOOPA_TROOPA.get());

        tag(TagRegistry.GOLD_KOOPA_SHELL_CAN_INSTAKILL)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.GOLD_KOOPA_TROOPA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.GREEN_KOOPA_SHELL_CAN_INSTAKILL)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.GREEN_KOOPA_TROOPA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.RED_KOOPA_SHELL_ALWAYS_ATTACKS)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .add(EntityRegistry.PORCUPUFFER.get());

        tag(TagRegistry.RED_KOOPA_SHELL_CAN_INSTAKILL)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.RED_KOOPA_TROOPA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES);

        tag(TagRegistry.MEGA_GOOMBA_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.MEGA_MUSHROOM_CANNOT_DAMAGE)
                .addTag(TagRegistry.POWER_UP_ENTITIES);

        tag(TagRegistry.MEGA_MUSHROOM_CAN_INSTAKILL)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.DRY_BONES.get())
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.MINI_GOOMBA_CAN_ATTACH)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.FROG)
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER)
                .addOptional(TEST_DUMMY);

        tag(TagRegistry.PIRANHA_PLANT_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.BEE)
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.POKEY_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.POKEY_ENTITIES)
                .add(EntityRegistry.POKEY.get())
                .add(EntityRegistry.POKEY_BODY.get());

        tag(TagRegistry.PORCUPUFFER_CAN_ATTACK)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.AXOLOTL)
                .add(EntityType.COD)
                .add(EntityType.CREEPER)
                .add(EntityType.FROG)
                .add(EntityType.GLOW_SQUID)
                .add(EntityType.PLAYER)
                .add(EntityType.PUFFERFISH)
                .add(EntityType.SALMON)
                .add(EntityType.SQUID)
                .add(EntityType.TADPOLE)
                .add(EntityType.TROPICAL_FISH)
                .add(EntityType.TURTLE)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.PORCUPUFFER_CAN_EAT)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.AXOLOTL)
                .add(EntityType.COD)
                .add(EntityType.CREEPER)
                .add(EntityType.FROG)
                .add(EntityType.GLOW_SQUID)
                .add(EntityType.PLAYER)
                .add(EntityType.PUFFERFISH)
                .add(EntityType.SALMON)
                .add(EntityType.SQUID)
                .add(EntityType.TADPOLE)
                .add(EntityType.TROPICAL_FISH)
                .add(EntityType.TURTLE)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.FIRE_FLOWER.get())
                .add(EntityRegistry.ICE_FLOWER.get())
                .add(EntityRegistry.MEGA_MUSHROOM.get())
                .add(EntityRegistry.MINI_MUSHROOM.get())
                .add(EntityRegistry.SUPER_MUSHROOM.get())
                .add(EntityRegistry.ONE_UP_MUSHROOM.get())
                .add(EntityRegistry.SUPER_STAR.get());

        tag(TagRegistry.POWER_UP_APPLIES_COSTUME)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_SHELL_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .add(EntityRegistry.DRY_BONES.get());

        tag(TagRegistry.POWERS_UP_RIDER)
                .addTag(Tags.EntityTypes.BOATS)
                .addTag(Tags.EntityTypes.MINECARTS)
                .addOptional(AUTOMOBILE)
                .addOptional(AUTOMOBILITY_HITBOX);

        tag(TagRegistry.QUESTION_BLOCK_CANNOT_SPAWN);

        tag(TagRegistry.SITTABLE_ENTITIES)
                .add(EntityRegistry.SEAT.get())
                .addOptional(CREATE_SEAT)
                .addOptional(CUSHION);

        tag(TagRegistry.SNOWBALL_CAN_INSTAKILL)
                .addTag(TagRegistry.CHEEP_CHEEPS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.SNOWBALL_IMMUNE)
                .add(EntityType.BLAZE)
                .add(EntityType.MAGMA_CUBE);

        tag(TagRegistry.SNOW_POKEY_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.SNOW_POKEY_ENTITIES)
                .add(EntityRegistry.SNOW_POKEY.get())
                .add(EntityRegistry.SNOW_POKEY_BODY.get());

        tag(TagRegistry.SNOWMAN_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.SNOW_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.SNOWMAN_DEFENDS_AGAINST)
                .add(EntityRegistry.PIRANHA_PLANT.get());

        tag(TagRegistry.SNOWMAN_NEVER_ATTACKS)
                .add(EntityType.CREEPER);

        tag(TagRegistry.SNOWMAN_ENTITIES)
                .add(EntityRegistry.SNOWMAN.get())
                .add(EntityRegistry.SNOWMAN_BODY.get())
                .add(EntityRegistry.SNOWMAN_LARGE_BODY.get());

        tag(TagRegistry.SPIKE_PANEL_IMMUNE)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityRegistry.BOO.get());

        tag(TagRegistry.SPINY_CHEEP_CHEEP_AVOIDS)
                .add(EntityRegistry.PORCUPUFFER.get());

        tag(TagRegistry.SPINY_CHEEP_CHEEP_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .addOptional(GUARD_VILLAGER)
                .addOptional(FEMALE_VILLAGER)
                .addOptional(MALE_VILLAGER);

        tag(TagRegistry.SPLUNKIN_CAN_ATTACK)
                .add(EntityRegistry.TOAD.get())
                .add(EntityType.PLAYER);

        tag(TagRegistry.SUPER_STAR_IMMUNE)
                .addTag(Tags.EntityTypes.BOATS)
                .addTag(Tags.EntityTypes.BOSSES)
                .addTag(TagRegistry.POWER_UP_ENTITIES)
                .add(EntityType.ARMOR_STAND)
                .add(EntityType.ELDER_GUARDIAN)
                .add(EntityType.WARDEN)
                .addOptional(HAT_STAND)
                .addOptionalTag(CompatRegistry.TWILIGHT_FOREST_BOSSES);

        tag(TagRegistry.THORNS_IMMUNE)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .add(EntityRegistry.PORCUPUFFER.get());

        tag(TagRegistry.TOAD_AVOIDS)
                .addTag(TagRegistry.GOOMBA_ENTITIES)
                .addTag(TagRegistry.KOOPA_TROOPA_ENTITIES)
                .addTag(TagRegistry.POKEY_ENTITIES)
                .addTag(TagRegistry.SNOWMAN_ENTITIES)
                .addTag(TagRegistry.SNOW_POKEY_ENTITIES)
                .add(EntityRegistry.BOO.get())
                .add(EntityRegistry.DRY_BONES.get());

        tag(TagRegistry.TOAD_MOUNTS)
                .addTag(TagRegistry.TOAD_MOUNTS_CARROT_ON_A_STICK)
                .addTag(TagRegistry.TOAD_MOUNTS_WARPED_FUNGUS_ON_A_STICK)
                .add(EntityType.CAMEL)
                .add(EntityType.DONKEY)
                .add(EntityType.HORSE)
                .add(EntityType.MULE);

        tag(TagRegistry.TOAD_MOUNTS_CARROT_ON_A_STICK)
                .add(EntityType.PIG);

        tag(TagRegistry.TOAD_MOUNTS_WARPED_FUNGUS_ON_A_STICK)
                .add(EntityType.STRIDER);

        tag(TagRegistry.TRAVELS_HEAD_FIRST_IN_PIPES)
                .add(EntityRegistry.FIRE_GOOMBA.get())
                .add(EntityRegistry.GOOMBA.get())
                .add(EntityRegistry.HEFTY_GOOMBA.get())
                .add(EntityRegistry.MEGA_GOOMBA.get())
                .add(EntityRegistry.MINI_GOOMBA.get())
                .add(EntityRegistry.SPLUNKIN.get());

        tag(TagRegistry.WARP_PIPE_CANNOT_SPAWN);
    }
}