package com.wenxin2.marioverse.registries;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigRegistry {
    public static final ConfigRegistry INSTANCE = new ConfigRegistry();

    public static final String CATEGORY_CLIENT = "client";
    public static final String CATEGORY_COMMON = "common";
    public static final String CATEGORY_DEBUG = "debug";
    public static final String CATEGORY_STARTUP = "startup";

    public static final String CATEGORY_BLOCKS = "blocks";
    public static final String CATEGORY_GAMEPLAY = "gameplay";
    public static final String CATEGORY_HOLIDAY = "holiday";
    public static final String CATEGORY_ITEMS = "items";
    public static final String CATEGORY_MISC = "misc";
    public static final String CATEGORY_MOBS = "mobs";
    public static final String CATEGORY_POWER_UPS = "power_ups";
    public static final String CATEGORY_TELEPORTATION = "teleportation";

    public static final String CATEGORY_ABILITY_BLOCKS = "ability_blocks";
    public static final String CATEGORY_CHECKPOINT_FLAGS = "checkpoint_flags";
    public static final String CATEGORY_CLEAR_WARP_PIPES = "clear_warp_pipes";
    public static final String CATEGORY_COINS = "coins";
    public static final String CATEGORY_DAISY_ABILITY_BLOCK = "daisy_ability_block";
    public static final String CATEGORY_DECORATED_POTS = "decorated_pots";
    public static final String CATEGORY_DYED_CALCITE = "dyed_calcite";
    public static final String CATEGORY_FLAGS = "flags";
    public static final String CATEGORY_IRON_SPIKES = "iron_spikes";
    public static final String CATEGORY_LUIGI_ABILITY_BLOCK = "luigi_ability_block";
    public static final String CATEGORY_MARIO_ABILITY_BLOCK = "mario_ability_block";
    public static final String CATEGORY_PEACH_ABILITY_BLOCK = "peach_ability_block";
    public static final String CATEGORY_PICKET_FENCES = "picket_fences";
    public static final String CATEGORY_QUESTION_BLOCKS = "question_blocks";
    public static final String CATEGORY_ROSALINA_ABILITY_BLOCK = "rosalina_ability_block";
    public static final String CATEGORY_SPIKE_PANELS = "spike_panels";
    public static final String CATEGORY_STAR_COINS = "star_coins";
    public static final String CATEGORY_STOMPING = "stomping";
    public static final String CATEGORY_WALUIGI_ABILITY_BLOCK = "waluigi_ability_block";
    public static final String CATEGORY_WARIO_ABILITY_BLOCK = "wario_ability_block";
    public static final String CATEGORY_WARP_DOORS = "warp_doors";
    public static final String CATEGORY_WARP_PAINTINGS = "warp_paintings";
    public static final String CATEGORY_WARP_PIPES = "warp_pipes";
    public static final String CATEGORY_WARP_TRAPDOORS = "warp_trapdoors";
    public static final String CATEGORY_WATER_SPOUTS = "water_spouts";

    public static final String CATEGORY_LARGE_SNOWBALL = "large_snowball";
    public static final String CATEGORY_WARP_DISRUPTOR = "warp_disruptor";
    public static final String CATEGORY_WRENCH = "wrench";

    public static final String CATEGORY_BOO = "boo";
    public static final String CATEGORY_CHEEP_CHEEP = "cheep_cheep";
    public static final String CATEGORY_CHEEP_CHEEPS = "cheep_cheeps";
    public static final String CATEGORY_DRY_BONES = "dry_bones";
    public static final String CATEGORY_DRY_BONES_SHELL = "dry_bones_shell";
    public static final String CATEGORY_DEEP_CHEEP = "deep_cheep";
    public static final String CATEGORY_EEP_CHEEP = "eep_cheep";
    public static final String CATEGORY_GOLD_KOOPA_SHELL = "gold_koopa_shell";
    public static final String CATEGORY_GOLD_KOOPA_TROOPA = "gold_koopa_troopa";
    public static final String CATEGORY_GOOMBAS = "goombas";
    public static final String CATEGORY_GREEN_KOOPA_SHELL = "green_koopa_shell";
    public static final String CATEGORY_GREEN_KOOPA_TROOPA = "green_koopa_troopa";
    public static final String CATEGORY_HEFTY_GOOMBA = "hefty_goomba";
    public static final String CATEGORY_KOOPA_TROOPAS = "koopa_troopas";
    public static final String CATEGORY_MEGA_GOOMBA = "mega_goomba";
    public static final String CATEGORY_MINI_GOOMBA = "mini_goomba";
    public static final String CATEGORY_PIRANHA_PLANT = "piranha_plant";
    public static final String CATEGORY_POKEY = "pokey";
    public static final String CATEGORY_PORCUPUFFER = "porcupuffer";
    public static final String CATEGORY_RED_KOOPA_SHELL = "red_koopa_shell";
    public static final String CATEGORY_RED_KOOPA_TROOPA = "red_koopa_troopa";
    public static final String CATEGORY_SHELLS = "shells";
    public static final String CATEGORY_SNOW_POKEY = "snow_pokey";
    public static final String CATEGORY_SNOWMAN = "snowman";
    public static final String CATEGORY_SPINY_CHEEP_CHEEP = "spiny_cheep_cheep";

    public static final String CATEGORY_DASH_MUSHROOM = "dash_mushroom";
    public static final String CATEGORY_FIRE_FLOWER = "fire_flower";
    public static final String CATEGORY_ICE_FLOWER = "ice_flower";
    public static final String CATEGORY_ONE_UP = "one_up";
    public static final String CATEGORY_MEGA_MUSHROOM = "mega_mushroom";
    public static final String CATEGORY_MINI_MUSHROOM = "mini_mushroom";
    public static final String CATEGORY_SUPER_MUSHROOM = "super_mushroom";
    public static final String CATEGORY_SUPER_STAR = "super_star";

    public static final String CATEGORY_CHRISTMAS = "christmas";
    public static final String CATEGORY_HALLOWEEN = "halloween";
    public static final String CATEGORY_NEW_YEAR = "new_year";

    private final ModConfigSpec COMMON_SPEC;
    private final ModConfigSpec STARTUP_SPEC;

    public static ModConfigSpec.BooleanValue ALLOW_FAST_TRAVEL;
    public static ModConfigSpec.BooleanValue ALLOW_WARP_UNWAXING;
    public static ModConfigSpec.BooleanValue ALL_MOBS_CAN_STOMP;
    public static ModConfigSpec.BooleanValue BLINDNESS_EFFECT;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_ADD_ITEMS;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_APPLIES_POWER_UPS;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_BUCKET_TWEAKS;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_CLAIM_USES_ITEMS;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_GLOW;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_MODIFY_HEALTH;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_REMOVE_ITEMS;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_RESPAWN_USES_ITEMS;
    public static ModConfigSpec.BooleanValue CHECKPOINT_FLAG_SPAWNS_MOBS;
    public static ModConfigSpec.BooleanValue COINS_COLLECTED_IN_CREATIVE;
    public static ModConfigSpec.BooleanValue COINS_COLLECTED_ON_COLLISION;
    public static ModConfigSpec.BooleanValue CREATIVE_BUBBLES;
    public static ModConfigSpec.BooleanValue CREATIVE_CLOSE_PIPES;
    public static ModConfigSpec.BooleanValue CREATIVE_WATER_SPOUT;
    public static ModConfigSpec.BooleanValue CREATIVE_WRENCH_LINKING;
    public static ModConfigSpec.BooleanValue DAISY_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue DANGO_BLOSSOM_PARTICLES;
    public static ModConfigSpec.BooleanValue DEBUG_PIPE_BUBBLES_SELECTION_BOX;
    public static ModConfigSpec.BooleanValue DEBUG_SELECTION_BOX;
    public static ModConfigSpec.BooleanValue DEBUG_SELECTION_BOX_CREATIVE;
    public static ModConfigSpec.BooleanValue DEBUG_WATER_SPOUT_SELECTION_BOX;
    public static ModConfigSpec.BooleanValue DECORATED_POT_BUCKET_TWEAKS;
    public static ModConfigSpec.BooleanValue DECORATED_POT_SPAWNS_MOBS;
    public static ModConfigSpec.BooleanValue DECORATED_POT_SPAWNS_POWER_UPS;
    public static ModConfigSpec.BooleanValue DISABLE_CHRISTMAS_HATS;
    public static ModConfigSpec.BooleanValue DISABLE_CLEAR_PIPE_TELEPORTING;
    public static ModConfigSpec.BooleanValue DISABLE_CONSECUTIVE_BOUNCING;
    public static ModConfigSpec.BooleanValue DISABLE_DECORATED_POT_TWEAKS;
    public static ModConfigSpec.BooleanValue DISABLE_DRAMATIC_DOORS_COMPAT;
    public static ModConfigSpec.BooleanValue DISABLE_JEB_SHADER;
    public static ModConfigSpec.BooleanValue DISABLE_JUMP_SOUND;
    public static ModConfigSpec.BooleanValue DISABLE_MARIOVERSE_TABS;
    public static ModConfigSpec.BooleanValue DISABLE_MOB_MASKS;
    public static ModConfigSpec.BooleanValue DISABLE_NEW_YEAR_FIREWORKS;
    public static ModConfigSpec.BooleanValue DISABLE_PAYMENTS_TAB;
    public static ModConfigSpec.BooleanValue DISABLE_PIPE_PRICES;
    public static ModConfigSpec.BooleanValue DISABLE_PLAYER_WARP_DISRUPTING;
    public static ModConfigSpec.BooleanValue DISABLE_RESIZE_GLOW;
    public static ModConfigSpec.BooleanValue DISABLE_REWARD_PARTICLES;
    public static ModConfigSpec.BooleanValue DISABLE_TEXT;
    public static ModConfigSpec.BooleanValue DISABLE_VANILLA_TABS;
    public static ModConfigSpec.BooleanValue DISABLE_WARP_COOLDOWN_PARTICLES;
    public static ModConfigSpec.BooleanValue DISABLE_WARP_DOORS;
    public static ModConfigSpec.BooleanValue DISABLE_WARP_PAINTINGS;
    public static ModConfigSpec.BooleanValue DISABLE_WARP_TRAPDOORS;
    public static ModConfigSpec.BooleanValue DISPLAY_BUTTON_TOOLTIP;
    public static ModConfigSpec.BooleanValue ENABLE_STOMPABLE_ENEMIES;
    public static ModConfigSpec.BooleanValue ENABLE_DYED_CALCITE_STONE_ZONE;
    public static ModConfigSpec.BooleanValue EQUIP_COSTUMES_MOBS;
    public static ModConfigSpec.BooleanValue EQUIP_COSTUMES_PLAYERS;
    public static ModConfigSpec.BooleanValue FIRE_FLOWER_POWERS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue FLAG_WAVING;
    public static ModConfigSpec.BooleanValue FLAG_WEATHER_MOD_COMPAT;
    public static ModConfigSpec.BooleanValue FLAG_WEATHER_REACTIONS;
    public static ModConfigSpec.BooleanValue FORCE_CHRISTMAS_HATS;
    public static ModConfigSpec.BooleanValue FORCE_MOB_MASKS;
    public static ModConfigSpec.BooleanValue FORCE_NEW_YEAR_FIREWORKS;
    public static ModConfigSpec.BooleanValue ICE_FLOWER_POWERS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue LUIGI_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue MARIO_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue MEGA_MOBS_BREAK_BLOCKS;
    public static ModConfigSpec.BooleanValue MEGA_MOBS_DO_DAMAGE;
    public static ModConfigSpec.BooleanValue MEGA_MOBS_DROP_ITEMS;
    public static ModConfigSpec.BooleanValue MEGA_MUSHROOM_BREAKS_BLOCKS;
    public static ModConfigSpec.BooleanValue MEGA_MUSHROOM_POWERS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue MINI_GOOMBAS_ATTACH_ALL_MOBS;
    public static ModConfigSpec.BooleanValue MINI_GOOMBAS_PUSH;
    public static ModConfigSpec.BooleanValue MINI_MUSHROOM_POWERS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue ONE_UP_HEALS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue PEACH_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue PLAY_BOUNCE_SOUND;
    public static ModConfigSpec.BooleanValue QUESTION_ADD_ITEMS;
    public static ModConfigSpec.BooleanValue QUESTION_BUCKET_TWEAKS;
    public static ModConfigSpec.BooleanValue QUESTION_REMOVE_ITEMS;
    public static ModConfigSpec.BooleanValue QUESTION_SPAWNS_MOBS;
    public static ModConfigSpec.BooleanValue QUESTION_SPAWNS_POWER_UPS;
    public static ModConfigSpec.BooleanValue REDSTONE_OPENS_QUESTION;
    public static ModConfigSpec.BooleanValue RENDER_ONE_UP_CHARM;
    public static ModConfigSpec.BooleanValue STOMP_DIFFERENT_MOBS_REQUIRED;
    public static ModConfigSpec.BooleanValue ROSALINA_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue RUNNING_ACTIVATES_POWER_UPS;
    public static ModConfigSpec.BooleanValue SELECT_INVISIBLE_QUESTION;
    public static ModConfigSpec.BooleanValue SNOW_POKEY_DROPS_SNOWBALL;
    public static ModConfigSpec.BooleanValue SNOW_POKEY_TRAIL;
    public static ModConfigSpec.BooleanValue SNOWMAN_ATTACKS_PLAYERS;
    public static ModConfigSpec.BooleanValue SNOWMAN_MELTS;
    public static ModConfigSpec.BooleanValue SNOWMAN_PROTECTS_OWNER;
    public static ModConfigSpec.BooleanValue SNOWMAN_SNOW_ACCUMULATION;
    public static ModConfigSpec.BooleanValue SNOWMAN_TRAIL;
    public static ModConfigSpec.BooleanValue STAR_COINS_COLLECTED_IN_CREATIVE;
    public static ModConfigSpec.BooleanValue STAR_COINS_COLLECTED_ON_COLLISION;
    public static ModConfigSpec.BooleanValue STOMP_ALL_MOBS;
    public static ModConfigSpec.BooleanValue SUPER_MUSHROOM_POWERS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue SUPER_STAR_POWERS_ALL_MOBS;
    public static ModConfigSpec.BooleanValue TELEPORT_CONTRAPTIONS;
    public static ModConfigSpec.BooleanValue TELEPORT_MOBS;
    public static ModConfigSpec.BooleanValue TELEPORT_NON_MOBS;
    public static ModConfigSpec.BooleanValue TELEPORT_PLAYERS;
    public static ModConfigSpec.BooleanValue WALUIGI_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue WARIO_ABILITY_DOUBLE_JUMP;
    public static ModConfigSpec.BooleanValue WARP_COOLDOWN_MESSAGE;
    public static ModConfigSpec.BooleanValue WARP_COOLDOWN_MESSAGE_TICKS;
    public static ModConfigSpec.BooleanValue WARP_PIPE_SPAWNS_MOBS;
    public static ModConfigSpec.BooleanValue WATER_SPOUTS_BUCKETABLE;
    public static ModConfigSpec.BooleanValue REQUIRE_CONNECTED_PIPES;
    public static ModConfigSpec.BooleanValue REQUIRE_CONNECTED_CLEAR_PIPES;
    public static ModConfigSpec.BooleanValue WATER_SPOUTS_REQUIRE_WATER;
    public static ModConfigSpec.BooleanValue WAX_DISABLES_BUBBLES;
    public static ModConfigSpec.BooleanValue WAX_DISABLES_CLOSING;
    public static ModConfigSpec.BooleanValue WAX_DISABLES_RENAMING;
    public static ModConfigSpec.BooleanValue WAX_DISABLES_WARP_LINKING;
    public static ModConfigSpec.BooleanValue WAX_DISABLES_WATER_SPOUTS;

    public static ModConfigSpec.DoubleValue CHECKPOINT_FLAG_GLOW_STRENGTH;
    public static ModConfigSpec.DoubleValue CHECKPOINT_FLAG_RESPAWN_HEALTH;
    public static ModConfigSpec.DoubleValue CHEEP_CHEEP_LURE_RADIUS;
    public static ModConfigSpec.DoubleValue DAISY_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue DAISY_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue DAISY_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue DAISY_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue DAISY_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue DAISY_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue DASH_MUSHROOM_BOOST_STRENGTH;
    public static ModConfigSpec.DoubleValue DASH_MUSHROOM_HEALTH_HEALED;
    public static ModConfigSpec.DoubleValue DEEP_CHEEP_LURE_RADIUS;
    public static ModConfigSpec.DoubleValue DRY_BONES_SHELL_DAMAGE;
    public static ModConfigSpec.DoubleValue EEP_CHEEP_LURE_RADIUS;
    public static ModConfigSpec.DoubleValue FIREBALL_DAMAGE;
    public static ModConfigSpec.DoubleValue FLAG_WAVE_STRENGTH;
    public static ModConfigSpec.DoubleValue GOLD_KOOPA_SHELL_DAMAGE;
    public static ModConfigSpec.DoubleValue GREEN_KOOPA_SHELL_DAMAGE;
    public static ModConfigSpec.DoubleValue ICE_BALL_DAMAGE;
    public static ModConfigSpec.DoubleValue ICE_CUBE_DAMAGE;
    public static ModConfigSpec.DoubleValue ICE_CUBE_MAX_CARRY_WIDTH;
    public static ModConfigSpec.DoubleValue IRON_SPIKE_DAMAGE;
    public static ModConfigSpec.DoubleValue LARGE_SNOWBALL_DAMAGE;
    public static ModConfigSpec.DoubleValue LARGE_SNOWBALL_MAX_SIZE;
    public static ModConfigSpec.DoubleValue LUIGI_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue LUIGI_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue LUIGI_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue LUIGI_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue LUIGI_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue LUIGI_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue MARIO_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue MARIO_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue MARIO_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue MARIO_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue MARIO_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue MARIO_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue MEGA_MUSHROOM_AUTO_STEP;
    public static ModConfigSpec.DoubleValue MEGA_MUSHROOM_DAMAGE;
    public static ModConfigSpec.DoubleValue MEGA_MUSHROOM_HEALTH;
    public static ModConfigSpec.DoubleValue MEGA_MUSHROOM_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue MEGA_MUSHROOM_REACH_DISTANCE;
    public static ModConfigSpec.DoubleValue MEGA_MUSHROOM_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue MINI_MUSHROOM_HEALTH;
    public static ModConfigSpec.DoubleValue MINI_MUSHROOM_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue MINI_MUSHROOM_REACH_DISTANCE;
    public static ModConfigSpec.DoubleValue MINI_MUSHROOM_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue ONE_UP_HEALTH_HEALED;
    public static ModConfigSpec.DoubleValue PEACH_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue PEACH_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue PEACH_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue PEACH_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue PEACH_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue PEACH_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue PORCUPUFFER_DAMAGE_THRESHOLD;
    public static ModConfigSpec.DoubleValue PORCUPUFFER_HEALTH_HEALED;
    public static ModConfigSpec.DoubleValue PORCUPUFFER_LURE_RADIUS;
    public static ModConfigSpec.DoubleValue RED_KOOPA_SHELL_DAMAGE;
    public static ModConfigSpec.DoubleValue ROSALINA_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue ROSALINA_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue ROSALINA_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue ROSALINA_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue ROSALINA_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue ROSALINA_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue SHRINK_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue SHRINK_MOBS_AT_HEALTH;
    public static ModConfigSpec.DoubleValue SHRINK_PLAYERS_AT_HEALTH;
    public static ModConfigSpec.DoubleValue SHRINK_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue SNOWMAN_LARGE_SNOWBALL_CHANCE;
    public static ModConfigSpec.DoubleValue SNOWMAN_SNOWBALL_DAMAGE;
    public static ModConfigSpec.DoubleValue SNOWMAN_WEAPON_CHANCE;
    public static ModConfigSpec.DoubleValue SPIKE_PANEL_DAMAGE;
    public static ModConfigSpec.DoubleValue SPINY_CHEEP_CHEEP_LURE_RADIUS;
    public static ModConfigSpec.DoubleValue STOMP_BOOT_DAMAGE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue STOMP_BOUNCE_HEIGHT;
    public static ModConfigSpec.DoubleValue STOMP_BOUNCE_HEIGHT_JUMP;
    public static ModConfigSpec.DoubleValue STOMP_DAMAGE;
    public static ModConfigSpec.DoubleValue SUPER_MUSHROOM_HEALTH_HEALED;
    public static ModConfigSpec.DoubleValue SUPER_STAR_DAMAGE;
    public static ModConfigSpec.DoubleValue VEHICLE_MUSHROOM_BOOST_STRENGTH;
    public static ModConfigSpec.DoubleValue WALUIGI_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue WALUIGI_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue WALUIGI_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue WALUIGI_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue WALUIGI_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue WALUIGI_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue WARIO_ABILITY_GRAVITY;
    public static ModConfigSpec.DoubleValue WARIO_ABILITY_HEIGHT_SCALE;
    public static ModConfigSpec.DoubleValue WARIO_ABILITY_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue WARIO_ABILITY_RUNNING_JUMP_BOOST;
    public static ModConfigSpec.DoubleValue WARIO_ABILITY_SAFE_FALL_DISTANCE;
    public static ModConfigSpec.DoubleValue WARIO_ABILITY_WIDTH_SCALE;
    public static ModConfigSpec.DoubleValue WARP_DOOR_FUEL_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_DOOR_XP_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_ENTITY_FUEL_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_ENTITY_XP_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_PAINTING_FUEL_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_PAINTING_XP_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_PIPE_FUEL_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_PIPE_XP_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_TRAPDOOR_FUEL_PRICE_MULTIPLIER;
    public static ModConfigSpec.DoubleValue WARP_TRAPDOOR_XP_PRICE_MULTIPLIER;

    public static ModConfigSpec.IntValue BOO_LIGHT_SENSITIVITY;
    public static ModConfigSpec.IntValue WATER_SPOUT_REGROW_DELAY;
    public static ModConfigSpec.IntValue BOO_SUN_EXPOSURE_LIMIT;
    public static ModConfigSpec.IntValue CAVE_PIRANHA_PLANT_MAX_Y_SPAWN;
    public static ModConfigSpec.IntValue CHECKPOINT_FLAG_FOOD_AMT;
    public static ModConfigSpec.IntValue DEEP_CAVE_PIRANHA_PLANT_MAX_Y_SPAWN;
    public static ModConfigSpec.IntValue DRY_BONES_DEATH_DURATION;
    public static ModConfigSpec.IntValue DRY_BONES_REASSEMBLE_DURATION;
    public static ModConfigSpec.IntValue FIREBALL_COOLDOWN;
    public static ModConfigSpec.IntValue FIRE_FLOWER_DURATION;
    public static ModConfigSpec.IntValue FLAG_WAVE_FRAME_RATE;
    public static ModConfigSpec.IntValue GOLD_KOOPA_SHELL_COIN_CIRCLE_RADIUS;
    public static ModConfigSpec.IntValue GOLD_KOOPA_TROOPA_HIDE_DURATION;
    public static ModConfigSpec.IntValue GOOMBA_SPLIT_COUNT;
    public static ModConfigSpec.IntValue GOOMBA_SPLIT_RANDOM_COUNT;
    public static ModConfigSpec.IntValue GREEN_KOOPA_TROOPA_HIDE_DURATION;
    public static ModConfigSpec.IntValue HEFTY_GOOMBA_SPLIT_COUNT;
    public static ModConfigSpec.IntValue HEFTY_GOOMBA_SPLIT_RANDOM_COUNT;
    public static ModConfigSpec.IntValue ICE_BALL_COOLDOWN;
    public static ModConfigSpec.IntValue ICE_CUBE_FREEZE_DURATION;
    public static ModConfigSpec.IntValue ICE_CUBE_LIFESPAN;
    public static ModConfigSpec.IntValue ICE_FLOWER_DURATION;
    public static ModConfigSpec.IntValue KOOPA_SHELL_DAMAGE_FROM_KILLS;
    public static ModConfigSpec.IntValue LARGE_SNOWBALL_FREEZE_DURATION;
    public static ModConfigSpec.IntValue MAX_GOLD_KOOPA_SHELL_CIRCLE_COINS;
    public static ModConfigSpec.IntValue MAX_GOLD_KOOPA_SHELL_TRAIL_COINS;
    public static ModConfigSpec.IntValue MAX_GOOMBA_STACK;
    public static ModConfigSpec.IntValue MAX_ICE_BALL_BOUNCES;
    public static ModConfigSpec.IntValue MAX_KOOPA_SHELL_DAMAGE_POINTS;
    public static ModConfigSpec.IntValue MAX_MOB_FIREBALLS;
    public static ModConfigSpec.IntValue MAX_MOB_ICE_BALLS;
    public static ModConfigSpec.IntValue MAX_ONE_UP_BOUNCE_REWARD;
    public static ModConfigSpec.IntValue MAX_ONE_UP_SHELL_KILL_REWARD;
    public static ModConfigSpec.IntValue MAX_PLAYER_FIREBALLS;
    public static ModConfigSpec.IntValue MAX_PLAYER_ICE_BALLS;
    public static ModConfigSpec.IntValue MAX_POKEY_HEIGHT;
    public static ModConfigSpec.IntValue MAX_SNOW_POKEY_HEIGHT;
    public static ModConfigSpec.IntValue MAX_STASHED_XP_LEVEL;
    public static ModConfigSpec.IntValue MEGA_MUSHROOM_DURATION;
    public static ModConfigSpec.IntValue MEGA_MUSHROOM_MINING_RADIUS;
    public static ModConfigSpec.IntValue ONE_UP_COOLDOWN;
    public static ModConfigSpec.IntValue WARP_PIPE_OWNER_HEAD_X;
    public static ModConfigSpec.IntValue WARP_PIPE_OWNER_HEAD_Y;
    public static ModConfigSpec.IntValue PICKET_FENCE_PAINT_RATE;
    public static ModConfigSpec.IntValue PICKET_FENCE_PAINT_RANGE;
    public static ModConfigSpec.IntValue PICKET_FENCE_GATE_PAINT_RATE;
    public static ModConfigSpec.IntValue PICKET_FENCE_GATE_PAINT_RANGE;
    public static ModConfigSpec.IntValue PIRANHA_PLANT_HIDE_DURATION;
    public static ModConfigSpec.IntValue POKEY_BLOOM_DURATION;
    public static ModConfigSpec.IntValue POKEY_BLOOM_FREQUENCY;
    public static ModConfigSpec.IntValue RED_KOOPA_SHELL_MOB_DETECTION_RADIUS;
    public static ModConfigSpec.IntValue RED_KOOPA_SHELL_PLAYER_DETECTION_RADIUS;
    public static ModConfigSpec.IntValue RED_KOOPA_TROOPA_HIDE_DURATION;
    public static ModConfigSpec.IntValue SPINY_CHEEP_CHEEP_FOOD_POISON_DURATION;
    public static ModConfigSpec.IntValue SPINY_CHEEP_CHEEP_POISON_DURATION;
    public static ModConfigSpec.IntValue SUPER_STAR_DURATION;
    public static ModConfigSpec.IntValue SUPER_STAR_SPEED_DURATION;
    public static ModConfigSpec.IntValue WARP_DISRUPTING_COOLDOWN;
    public static ModConfigSpec.IntValue WARP_DOOR_COOLDOWN;
    public static ModConfigSpec.IntValue WARP_PAINTING_COOLDOWN;
    public static ModConfigSpec.IntValue WARP_PAINTING_FUEL_AMT;
    public static ModConfigSpec.IntValue WARP_PIPE_COOLDOWN;
    public static ModConfigSpec.IntValue WARP_TRAPDOOR_COOLDOWN;

    public static ModConfigSpec.ConfigValue<String> LIFETIME_PANEL_ITEM;

    private ConfigRegistry() {
        ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        ModConfigSpec.Builder STARTUP_BUILDER = new ModConfigSpec.Builder();

        STARTUP_BUILDER.push(CATEGORY_STARTUP);

            STARTUP_BUILDER.push(CATEGORY_BLOCKS);

                STARTUP_BUILDER.push(CATEGORY_DYED_CALCITE);
                    ENABLE_DYED_CALCITE_STONE_ZONE = STARTUP_BUILDER.translation("configuration.marioverse.enable_dyed_calcite_stone_zone")
                            .comment("Enable Stone Zone compat for dyed Calcite.")
                            .comment("§cRequires game restart")
                            .comment("§9[Default: false]")
                            .define("enable_dyed_calcite_stone_zone", false);
                STARTUP_BUILDER.pop();

                STARTUP_BUILDER.push(CATEGORY_WARP_DOORS);
                    DISABLE_WARP_DOORS = STARTUP_BUILDER.translation("configuration.marioverse.disable_warp_doors")
                            .comment("Disables warp doors, preventing them from being registered.")
                            .comment("§cRequires game restart")
                            .comment("§9[Default: false]")
                            .define("disable_warp_doors", false);
                    DISABLE_DRAMATIC_DOORS_COMPAT = STARTUP_BUILDER.translation("configuration.marioverse.disable_dramatic_doors_compat")
                            .comment("Disables Dramatic Doors compat, preventing warp tall and short doors from being registered.")
                            .comment("§cRequires game restart")
                            .comment("§9[Default: false]")
                            .define("disable_dramatic_doors_compat", false);
                STARTUP_BUILDER.pop();

                STARTUP_BUILDER.push(CATEGORY_WARP_TRAPDOORS);
                    DISABLE_WARP_TRAPDOORS = STARTUP_BUILDER.translation("configuration.marioverse.disable_warp_trapdoors")
                            .comment("Disables warp trapdoors, preventing them from being registered.")
                            .comment("§cRequires game restart")
                            .comment("§9[Default: false]")
                            .define("disable_warp_trapdoors", false);
                STARTUP_BUILDER.pop();

            STARTUP_BUILDER.pop();

        STARTUP_BUILDER.pop();

        STARTUP_SPEC = STARTUP_BUILDER.build();

        BUILDER.push(CATEGORY_CLIENT);

            BUILDER.push(CATEGORY_FLAGS);
                CHECKPOINT_FLAG_GLOW = BUILDER.translation("configuration.marioverse.checkpoint_flag_glow")
                        .comment("Enables the glow shader at the base of checkpoint flags.")
                        .comment("§9[Default: true]")
                        .define("checkpoint_flag_glow", true);
                CHECKPOINT_FLAG_GLOW_STRENGTH = BUILDER.translation("configuration.marioverse.checkpoint_flag_glow_strength")
                        .comment("How bright the glow at the base of checkpoint flags is.§b")
                        .defineInRange("checkpoint_flag_glow_strength", 1.0, 0.0, 2.0);
                FLAG_WAVING = BUILDER.translation("configuration.marioverse.flag_waving")
                        .comment("Checkpoint flags & goal pole flags ripple in the wind.")
                        .comment("Uses the old swinging animation when disabled.")
                        .comment("§9[Default: true]")
                        .define("flag_waving", true);
                FLAG_WEATHER_REACTIONS = BUILDER.translation("configuration.marioverse.flag_weather_reactions")
                        .comment("Waving flags react to rain, storms & wind.")
                        .comment("§cRequires \"Waving Flags\"")
                        .comment("§9[Default: true]")
                        .define("flag_weather_reactions", true);
                FLAG_WEATHER_MOD_COMPAT = BUILDER.translation("configuration.marioverse.flag_weather_mod_compat")
                        .comment("Waving flags use the wind from Confluence, Create: Tailwind, Living Wind, ProtoManly's Weather, Simple Clouds, Weather2, or Windy.")
                        .comment("§cRequires \"React to Weather\"")
                        .comment("§9[Default: true]")
                        .define("flag_weather_mod_compat", true);
                FLAG_WAVE_STRENGTH = BUILDER.translation("configuration.marioverse.flag_wave_strength")
                        .comment("How far flags ripple & lean in the wind.")
                        .comment("§cRequires \"Waving Flags\"§b")
                        .defineInRange("flag_wave_strength", 1.0, 0.0, 2.0);
                FLAG_WAVE_FRAME_RATE = BUILDER.translation("configuration.marioverse.flag_wave_frame_rate")
                        .comment("How many times per second waving flags move, lower values look choppier.")
                        .comment("Set to 0 for smooth movement.")
                        .comment("§cRequires \"Waving Flags\"§b")
                        .defineInRange("flag_wave_frame_rate", 12, 0, 60);
            BUILDER.pop();

            BUILDER.push(CATEGORY_WARP_PIPES);
                DISABLE_TEXT = BUILDER.translation("configuration.marioverse.disable_text")
                        .comment("Disable text rendering on pipes.")
                        .comment("§9[Default: false]")
                        .define("disable_text", false);
                DISABLE_WARP_COOLDOWN_PARTICLES = BUILDER.translation("configuration.marioverse.disable_warp_cooldown_particles")
                        .comment("Disable the smoke particles at warp pipe entrances while on warp cooldown.")
                        .comment("§9[Default: false]")
                        .define("disable_warp_cooldown_particles", false);
                LIFETIME_PANEL_ITEM = BUILDER.translation("configuration.marioverse.lifetime_panel_item")
                        .comment("The item icon displayed in the Warp Pipe's lifetime earnings panel.")
                        .comment("Leave blank to use the lifetime payments icon.")
                        .comment("§9[Default: \"\"]")
                        .define("lifetime_panel_item", "", value -> value instanceof String id && ResourceLocation.tryParse(id) != null);
                WARP_PIPE_OWNER_HEAD_X = BUILDER.translation("configuration.marioverse.warp_pipe_owner_head_x")
                        .comment("The horizontal position of the owner's head in the payments tab, relative to the GUI.")
                        .comment("§9[Default: 182]")
                        .defineInRange("warp_pipe_owner_head_x", 182, -10000, 10000);
                WARP_PIPE_OWNER_HEAD_Y = BUILDER.translation("configuration.marioverse.warp_pipe_owner_head_y")
                        .comment("The vertical position of the owner's head in the payments tab, relative to the GUI.")
                        .comment("§9[Default: 4]")
                        .defineInRange("warp_pipe_owner_head_y", 4, -10000, 10000);
            BUILDER.pop();

            DISABLE_JUMP_SOUND = BUILDER.translation("configuration.marioverse.disable_jump_sound")
                    .comment("Disable the jump sound when wearing a costume.")
                    .comment("§9[Default: false]")
                    .define("disable_jump_sound", false);
            RENDER_ONE_UP_CHARM = BUILDER.translation("configuration.marioverse.render_one_up_charm")
                    .comment("Render the 1-Up on the player or mobs when in a Charm slot.")
                    .comment("§9[Default: true]")
                    .define("render_one_up_charm", true);
            DISABLE_REWARD_PARTICLES = BUILDER.translation("configuration.marioverse.disable_reward_particles")
                    .comment("Disable reward particles when squashing enemies.")
                    .comment("§9[Default: false]")
                    .define("disable_reward_particles", false);
            DANGO_BLOSSOM_PARTICLES = BUILDER.translation("configuration.marioverse.dango_blossom_particles")
                    .comment("Enables particles for the Dango Blossom.")
                    .comment("§9[Default: true]")
                    .define("dango_blossom_particles", true);
            DISABLE_RESIZE_GLOW = BUILDER.translation("configuration.marioverse.disable_resize_glow")
                    .comment("Disable the glow on entities that are growing or shrinking.")
                    .comment("§9[Default: false]")
                    .define("disable_resize_glow", false);
            DISABLE_JEB_SHADER = BUILDER.translation("configuration.marioverse.disable_jeb_shader")
                    .comment("Disable the rainbow shader on mobs named \"jeb_\".")
                    .comment("§9[Default: false]")
                    .define("disable_jeb_shader", false);
            DISPLAY_BUTTON_TOOLTIP = BUILDER.translation("configuration.marioverse.display_button_tooltip")
                    .comment("Display \"ticks to stay pressed\" on button tooltips.")
                    .comment("§9[Default: true]")
                    .define("display_button_tooltip", true);
            WARP_COOLDOWN_MESSAGE = BUILDER.translation("configuration.marioverse.warp_cooldown_message")
                    .comment("Display a warp cooldown message.")
                    .comment("§9[Default: true]")
                    .define("warp_cooldown_message", true);
            WARP_COOLDOWN_MESSAGE_TICKS = BUILDER.translation("configuration.marioverse.warp_cooldown_message_with_ticks")
                    .comment("Display a warp cooldown message with ticks.")
                    .comment("§cRequires \"Warp Cooldown Message\"")
                    .comment("§9[Default: false]")
                    .define("warp_cooldown_message_with_ticks", false);
        BUILDER.pop();

        BUILDER.push(CATEGORY_COMMON);

            BUILDER.push(CATEGORY_BLOCKS);

                BUILDER.push(CATEGORY_ABILITY_BLOCKS);

                    BUILDER.push(CATEGORY_MARIO_ABILITY_BLOCK);
                        MARIO_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.mario_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .comment("§9[Default: false]")
                                .define("mario_ability_double_jump", false);
                        MARIO_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.mario_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("mario_ability_jump_boost", 0.5, 0.0, 1.0);
                        MARIO_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.mario_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("mario_ability_running_jump_boost", 0.6D, 0.0, 1.0);
                        MARIO_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.mario_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("mario_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        MARIO_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.mario_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("mario_ability_gravity", 1.0, 0.0, 5.0);
                        MARIO_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.mario_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("mario_ability_height_scale", 1.0, 0.15, 5.0);
                        MARIO_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.mario_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("mario_ability_width_scale", 1.0, 0.15, 5.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_LUIGI_ABILITY_BLOCK);
                        LUIGI_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.luigi_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .comment("§9[Default: false]")
                                .define("luigi_ability_double_jump", false);
                        LUIGI_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.luigi_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("luigi_ability_jump_boost", 0.6D, 0.0, 1.0);
                        LUIGI_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.luigi_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("luigi_ability_running_jump_boost", 0.7, 0.0, 1.0);
                        LUIGI_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.luigi_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("luigi_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        LUIGI_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.luigi_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("luigi_ability_gravity", 0.9D, 0.0, 5.0);
                        LUIGI_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.luigi_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("luigi_ability_height_scale", 1.05, 0.15, 5.0);
                        LUIGI_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.luigi_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("luigi_ability_width_scale", 1.0, 0.15, 5.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_WARIO_ABILITY_BLOCK);
                        WARIO_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.wario_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .comment("§9[Default: false]")
                                .define("wario_ability_double_jump", true);
                        WARIO_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.wario_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("wario_ability_jump_boost", 0.3D, 0.0, 1.0);
                        WARIO_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.wario_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("wario_ability_running_jump_boost", 0.45, 0.0, 1.0);
                        WARIO_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.wario_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("wario_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        WARIO_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.wario_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("wario_ability_gravity", 1.25, 0.0, 5.0);
                        WARIO_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.wario_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("wario_ability_height_scale", 0.85, 0.15, 5.0);
                        WARIO_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.wario_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("wario_ability_width_scale", 1.2, 0.15, 5.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_WALUIGI_ABILITY_BLOCK);
                        WALUIGI_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.waluigi_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .comment("§9[Default: false]")
                                .define("waluigi_ability_double_jump", false);
                        WALUIGI_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.waluigi_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("waluigi_ability_jump_boost", 0.65, 0.0, 1.0);
                        WALUIGI_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.waluigi_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("waluigi_ability_running_jump_boost", 0.75, 0.0, 1.0);
                        WALUIGI_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.waluigi_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("waluigi_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        WALUIGI_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.waluigi_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("waluigi_ability_gravity", 0.85, 0.0, 5.0);
                        WALUIGI_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.waluigi_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("waluigi_ability_height_scale", 1.1, 0.15, 5.0);
                        WALUIGI_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.waluigi_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("waluigi_ability_width_scale", 0.8, 0.15, 5.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_PEACH_ABILITY_BLOCK);
                        PEACH_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.peach_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .comment("§9[Default: false]")
                                .define("peach_ability_double_jump", false);
                        PEACH_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.peach_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("peach_ability_jump_boost", 0.4, 0.0, 1.0);
                        PEACH_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.peach_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("peach_ability_running_jump_boost", 0.5, 0.0, 1.0);
                        PEACH_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.peach_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("peach_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        PEACH_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.peach_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("peach_ability_gravity", 0.7, 0.0, 5.0);
                        PEACH_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.peach_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("peach_ability_height_scale", 1.0, 0.15, 5.0);
                        PEACH_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.peach_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("peach_ability_width_scale", 1.0, 0.15, 5.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_DAISY_ABILITY_BLOCK);
                        DAISY_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.daisy_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .comment("§9[Default: true]")
                                .define("daisy_ability_double_jump", true);
                        DAISY_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.daisy_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("daisy_ability_jump_boost", 0.35, 0.0, 1.0);
                        DAISY_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.daisy_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("daisy_ability_running_jump_boost", 0.4, 0.0, 1.0);
                        DAISY_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.daisy_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("daisy_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        DAISY_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.daisy_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("daisy_ability_gravity", 0.8, 0.0, 5.0);
                        DAISY_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.daisy_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("daisy_ability_height_scale", 1.0, 0.15, 5.0);
                        DAISY_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.daisy_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("daisy_ability_width_scale", 1.0, 0.15, 5.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_ROSALINA_ABILITY_BLOCK);
                        ROSALINA_ABILITY_DOUBLE_JUMP = BUILDER.translation("configuration.marioverse.rosalina_ability_double_jump")
                                .comment("Enables double jump when the player hits the block.")
                                .define("rosalina_ability_double_jump", false);
                        ROSALINA_ABILITY_JUMP_BOOST = BUILDER.translation("configuration.marioverse.rosalina_ability_jump_boost")
                                .comment("The multiplier applied to the player's jump height.")
                                .comment("§6[0.5x = 5 block jump height]§b")
                                .defineInRange("rosalina_ability_jump_boost", 0.5, 0.0, 1.0);
                        ROSALINA_ABILITY_RUNNING_JUMP_BOOST = BUILDER.translation("configuration.marioverse.rosalina_ability_running_jump_boost")
                                .comment("The multiplier applied to the player's jump height when running.")
                                .comment("§6[0.6x = 6 block jump height]§b")
                                .defineInRange("rosalina_ability_running_jump_boost", 0.6D, 0.0, 1.0);
                        ROSALINA_ABILITY_SAFE_FALL_DISTANCE = BUILDER.translation("configuration.marioverse.rosalina_ability_safe_fall_distance")
                                .comment("Additional blocks the player can fall without taking damage.")
                                .comment("This is added on top of the 3 block safe fall distance.")
                                .comment("The total safe fall distance is 10 blocks, 3.0 + 7.0 = 10.0")
                                .comment("§6[7.0 = 7 blocks safe fall distance]§b")
                                .defineInRange("rosalina_ability_safe_fall_distance", 7.0, -3.0, 20.0);
                        ROSALINA_ABILITY_GRAVITY = BUILDER.translation("configuration.marioverse.rosalina_ability_gravity")
                                .comment("The multiplier applied to the player's gravity.")
                                .comment("A value < 1.0 = slow falling")
                                .comment("A value > 1.0 = faster falling§b")
                                .defineInRange("rosalina_ability_gravity", 0.5, 0.0, 5.0);
                        ROSALINA_ABILITY_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.rosalina_ability_height_scale")
                                .comment("The multiplier to modify the height of the player.§b")
                                .defineInRange("rosalina_ability_height_scale", 1.1, 0.15, 5.0);
                        ROSALINA_ABILITY_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.rosalina_ability_width_scale")
                                .comment("The multiplier to modify the width of the player.§b")
                                .defineInRange("rosalina_ability_width_scale", 1.0, 0.15, 5.0);
                    BUILDER.pop();

                BUILDER.pop();

                BUILDER.push(CATEGORY_COINS);
                    COINS_COLLECTED_ON_COLLISION = BUILDER.translation("configuration.marioverse.coins_collected_on_collision")
                            .comment("Coins can be collected during collision.")
                            .comment("§9[Default: true]")
                            .define("coins_collected_on_collision", true);
                    COINS_COLLECTED_IN_CREATIVE = BUILDER.translation("configuration.marioverse.coins_collected_in_creative")
                            .comment("Coins can be collected by players in creative.")
                            .comment("§9[Default: true]")
                            .define("coins_collected_in_creative", true);
                BUILDER.pop();

                BUILDER.push(CATEGORY_CHECKPOINT_FLAGS);
                    CHECKPOINT_FLAG_MODIFY_HEALTH = BUILDER.translation("configuration.marioverse.checkpoint_flag_modify_health")
                            .comment("Checkpoint flags respawn players with modified health & food levels.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_modify_health", true);
                    CHECKPOINT_FLAG_RESPAWN_HEALTH = BUILDER.translation("configuration.marioverse.checkpoint_flag_respawn_health")
                            .comment("Amount of health checkpoint flags respawn the player at.§b")
                            .defineInRange("checkpoint_flag_respawn_health", 10.0, 0.0, 100.0);
                    CHECKPOINT_FLAG_FOOD_AMT = BUILDER.translation("configuration.marioverse.checkpoint_flag_food_amt")
                            .comment("Amount of food checkpoint flags respawn the player with.§b")
                            .defineInRange("checkpoint_flag_food_amt", 16, 0, 100);
                    CHECKPOINT_FLAG_CLAIM_USES_ITEMS = BUILDER.translation("configuration.marioverse.checkpoint_flag_claim_uses_item")
                            .comment("Allow checkpoint flags to use stored items when the player claims the checkpoint.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_claim_uses_item", true);
                    CHECKPOINT_FLAG_RESPAWN_USES_ITEMS = BUILDER.translation("configuration.marioverse.checkpoint_flag_respawn_uses_item")
                            .comment("Allow checkpoint flags to use stored items when the player respawns.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_respawn_uses_item", true);
                    CHECKPOINT_FLAG_BUCKET_TWEAKS = BUILDER.translation("configuration.marioverse.checkpoint_flag_bucket_tweaks")
                            .comment("Allow checkpoint flags to place bucket liquids and blocks.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_bucket_tweaks", true);
                    CHECKPOINT_FLAG_APPLIES_POWER_UPS = BUILDER.translation("configuration.marioverse.checkpoint_flag_applies_power_ups")
                            .comment("Allow checkpoint flags to apply power ups when the player respawns.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_applies_power_ups", true);
                    CHECKPOINT_FLAG_SPAWNS_MOBS = BUILDER.translation("configuration.marioverse.checkpoint_flag_spawns_mobs")
                            .comment("Allow checkpoint flags to spawn mobs when the player respawns.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_spawns_mobs", true);
                    CHECKPOINT_FLAG_ADD_ITEMS = BUILDER.translation("configuration.marioverse.checkpoint_flag_add_items")
                            .comment("Allow survival players to add items using right-click.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_add_items", true);
                    CHECKPOINT_FLAG_REMOVE_ITEMS = BUILDER.translation("configuration.marioverse.checkpoint_flag_remove_items")
                            .comment("Allow survival players to remove items using right-click.")
                            .comment("§9[Default: true]")
                            .define("checkpoint_flag_remove_items", true);
                BUILDER.pop();

                BUILDER.push(CATEGORY_CLEAR_WARP_PIPES);
                    ALLOW_FAST_TRAVEL = BUILDER.translation("configuration.marioverse.allow_fast_travel")
                            .comment("Allow fast travel through Clear Warp Pipes.")
                            .comment("§9[Default: true]")
                            .define("allow_fast_travel", true);
                    DISABLE_CLEAR_PIPE_TELEPORTING = BUILDER.translation("configuration.marioverse.disable_clear_pipe_teleporting")
                            .comment("Prevent linked Clear Warp Pipes from teleporting entities and contraptions.")
                            .comment("Travel through connected Clear Warp Pipes still works.")
                            .comment("§9[Default: false]")
                            .define("disable_clear_pipe_teleporting", false);
                    REQUIRE_CONNECTED_CLEAR_PIPES = BUILDER.translation("configuration.marioverse.require_connected_clear_pipes")
                            .comment("Only teleport to a linked clear pipe connected to the destination pipe.")
                            .comment("Links between Clear Warp Pipes and other warps stop working.")
                            .comment("§9[Default: false]")
                            .define("require_connected_clear_pipes", false);
                BUILDER.pop();

                BUILDER.push(CATEGORY_DECORATED_POTS);
                    DISABLE_DECORATED_POT_TWEAKS = BUILDER.translation("configuration.marioverse.disable_decorated_pot_tweaks")
                            .comment("Disables mob & power up spawning from decorated pots.")
                            .comment("§9[Default: false]")
                            .define("disable_decorated_pot_tweaks", false);
                    DECORATED_POT_BUCKET_TWEAKS = BUILDER.translation("configuration.marioverse.decorated_pot_bucket_tweaks")
                            .comment("Allow decorated pots to place bucket liquids.")
                            .comment("§9[Default: true]")
                            .define("decorated_pot_bucket_tweaks", true);
                    DECORATED_POT_SPAWNS_POWER_UPS = BUILDER.translation("configuration.marioverse.decorated_pot_spawns_power_ups")
                            .comment("Allow decorated pots to spawn power ups when broken.")
                            .comment("§9[Default: true]")
                            .define("decorated_pot_spawns_power_ups", true);
                    DECORATED_POT_SPAWNS_MOBS = BUILDER.translation("configuration.marioverse.decorated_pot_spawns_mobs")
                            .comment("Allow decorated pots to spawn mobs when broken.")
                            .comment("§9[Default: true]")
                            .define("decorated_pot_spawns_mobs", true);
                BUILDER.pop();

                BUILDER.push(CATEGORY_IRON_SPIKES);
                    IRON_SPIKE_DAMAGE = BUILDER.translation("configuration.marioverse.iron_spike_damage")
                            .comment("Amount of damage iron spikes cause.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("iron_spike_damage", 2.0, 0.0, 16.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_PICKET_FENCES);
                    PICKET_FENCE_PAINT_RANGE = BUILDER.translation("configuration.marioverse.picket_fence_paint_range")
                            .comment("The range a dye can paint in a column.")
                            .defineInRange("picket_fence_paint_range", 3, 0, 8);
                    PICKET_FENCE_PAINT_RATE = BUILDER.translation("configuration.marioverse.picket_fence_paint_rate")
                            .comment("The rate a column of fences are painted in ticks.")
                            .defineInRange("picket_fence_paint_rate", 3, 0, 20);
                    PICKET_FENCE_GATE_PAINT_RANGE = BUILDER.translation("configuration.marioverse.picket_fence_gate_paint_range")
                            .comment("The range a dye can paint in a column.")
                            .defineInRange("picket_fence_gate_paint_range", 3, 0, 8);
                    PICKET_FENCE_GATE_PAINT_RATE = BUILDER.translation("configuration.marioverse.picket_fence_gate_paint_rate")
                            .comment("The rate a column of gates are painted in ticks.")
                            .defineInRange("picket_fence_gate_paint_rate", 3, 0, 20);
                BUILDER.pop();

                BUILDER.push(CATEGORY_QUESTION_BLOCKS);
                    QUESTION_BUCKET_TWEAKS = BUILDER.translation("configuration.marioverse.question_bucket_tweaks")
                            .comment("Allow question blocks to place bucket liquids and blocks.")
                            .comment("§9[Default: true]")
                            .define("question_bucket_tweaks", true);
                    QUESTION_SPAWNS_POWER_UPS = BUILDER.translation("configuration.marioverse.question_spawns_power_ups")
                            .comment("Allow question blocks to spawn power ups.")
                            .comment("§9[Default: true]")
                            .define("question_spawns_power_ups", true);
                    QUESTION_SPAWNS_MOBS = BUILDER.translation("configuration.marioverse.question_spawns_mobs")
                            .comment("Allow question blocks to spawn mobs.")
                            .comment("§9[Default: true]")
                            .define("question_spawns_mobs", true);
                    QUESTION_ADD_ITEMS = BUILDER.translation("configuration.marioverse.question_add_items")
                            .comment("Allow survival players to add items to question blocks using right-click.")
                            .comment("§9[Default: true]")
                            .define("question_add_items", true);
                    QUESTION_REMOVE_ITEMS = BUILDER.translation("configuration.marioverse.question_remove_items")
                            .comment("Allow survival players to activate question blocks using right-click.")
                            .comment("§9[Default: true]")
                            .define("question_remove_items", true);
                    REDSTONE_OPENS_QUESTION = BUILDER.translation("configuration.marioverse.redstone_opens_question")
                            .comment("Allow redstone to activate question blocks.")
                            .comment("§9[Default: true]")
                            .define("redstone_opens_question", true);
                    SELECT_INVISIBLE_QUESTION = BUILDER.translation("configuration.marioverse.select_invisible_question")
                            .comment("Allow invisible question blocks to be selectable in survival.")
                            .comment("§9[Default: false]")
                            .define("select_invisible_question", false);
                BUILDER.pop();

                BUILDER.push(CATEGORY_SPIKE_PANELS);
                    SPIKE_PANEL_DAMAGE = BUILDER.translation("configuration.marioverse.spike_panel_damage")
                            .comment("Amount of damage spike panels cause.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("spike_panel_damage", 2.0, 0.0, 16.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_STAR_COINS);
                    STAR_COINS_COLLECTED_ON_COLLISION = BUILDER.translation("configuration.marioverse.star_coins_collected_on_collision")
                            .comment("Star coins can be collected during collision.")
                            .comment("§9[Default: true]")
                            .define("star_coins_collected_on_collision", true);
                    STAR_COINS_COLLECTED_IN_CREATIVE = BUILDER.translation("configuration.marioverse.star_coins_collected_in_creative")
                            .comment("Star coins can be collected by players in creative.")
                            .comment("§9[Default: true]")
                            .define("star_coins_collected_in_creative", true);
                BUILDER.pop();

                BUILDER.push(CATEGORY_WARP_DOORS);
                    WARP_DOOR_COOLDOWN = BUILDER.translation("configuration.marioverse.warp_door_cooldown")
                            .comment("Cooldown between teleports in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("warp_door_cooldown", 50, 0, 72000);
                    WARP_DOOR_XP_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_door_xp_price_multiplier")
                            .comment("Experience points a player spends per block of distance when teleporting.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_door_xp_price_multiplier", 0.0, 0.0, 5.0);
                    WARP_DOOR_FUEL_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_door_fuel_price_multiplier")
                            .comment("Amount of coins or items in the `warp_fuel` item tag a player spends per block of distance when warping.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_door_fuel_price_multiplier", 0.0, 0.0, 1.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_WARP_PAINTINGS);
                    DISABLE_WARP_PAINTINGS = BUILDER.translation("configuration.marioverse.disable_warp_paintings")
                            .comment("Disables the creation of warp paintings.")
                            .comment("§9[Default: false]")
                            .define("disable_warp_paintings", false);
                    WARP_PAINTING_COOLDOWN = BUILDER.translation("configuration.marioverse.warp_painting_cooldown")
                            .comment("Cooldown between teleports in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("warp_painting_cooldown", 100, 0, 72000);
                    WARP_PAINTING_FUEL_AMT = BUILDER.translation("configuration.marioverse.warp_painting_fuel_amt")
                            .comment("Amount of fuel required to create a warp painting.§b")
                            .defineInRange("warp_painting_fuel_amt", 4, 0, 64);
                    WARP_PAINTING_XP_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_painting_xp_price_multiplier")
                            .comment("Experience points a player spends per block of distance when warping.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_painting_xp_price_multiplier", 0.0, 0.0, 5.0);
                    WARP_PAINTING_FUEL_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_painting_fuel_price_multiplier")
                            .comment("Amount of coins or items in the `warp_fuel` item tag a player spends per block of distance when warping.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_painting_fuel_price_multiplier", 0.0, 0.0, 1.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_WARP_PIPES);

                    BUILDER.push(CATEGORY_WATER_SPOUTS);
                        WATER_SPOUTS_BUCKETABLE = BUILDER.translation("configuration.marioverse.water_spouts_bucketable")
                                .comment("Allow players to bucket water spouts.")
                                .comment("§9[Default: true]")
                                .define("water_spouts_bucketable", true);
                        WATER_SPOUTS_REQUIRE_WATER = BUILDER.translation("configuration.marioverse.water_spouts_require_water")
                                .comment("Water spouts only flow when a connected pipe entrance opens into water.")
                                .comment("Pipe Junction blocks can connect pipes of different colors.")
                                .comment("If true, overrides the checkbox in the pipe gui")
                                .comment("§9[Default: false]")
                                .define("water_spouts_require_water", false);
                        WATER_SPOUT_REGROW_DELAY = BUILDER.translation("configuration.marioverse.water_spout_regrow_delay")
                                .comment("Ticks between each block a water spout grows.")
                                .comment("§6[20 ticks = 1 second]")
                                .comment("§9[Default: 5]§b")
                                .defineInRange("water_spout_regrow_delay", 5, 0, 72000);
                    BUILDER.pop();

                    REQUIRE_CONNECTED_PIPES = BUILDER.translation("configuration.marioverse.require_connected_pipes")
                            .comment("Only teleport to a linked warp pipe connected to the destination pipe by pipes of the same color.")
                            .comment("Pipe Junction blocks can connect pipes of different colors.")
                            .comment("Links between pipes and doors, trapdoors, or paintings stop working.")
                            .comment("If true, overrides the checkbox in the pipe gui")
                            .comment("§9[Default: false]")
                            .define("require_connected_pipes", false);
                    WARP_PIPE_XP_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_pipe_xp_price_multiplier")
                            .comment("Experience points a player spends per block of distance when teleporting")
                            .comment("Overrides the xp price in the pipe gui")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_pipe_xp_price_multiplier", 0.0, 0.0, 5.0);
                    WARP_PIPE_FUEL_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_pipe_fuel_price_multiplier")
                            .comment("Amount of coins or items in the `warp_fuel` item tag a player spends per block of distance when warping.")
                            .comment("Overrides the item price in the pipe gui")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_pipe_fuel_price_multiplier", 0.0, 0.0, 1.0);
                    MAX_STASHED_XP_LEVEL = BUILDER.translation("configuration.marioverse.max_stashed_xp_level")
                            .comment("The maximum level of XP a warp pipe can stash. XP earned above this level is voided.")
                            .comment("Pipes already above this level keep their XP.")
                            .comment("§9[Default: 60]")
                            .defineInRange("max_stashed_xp_level", 60, 1, 1000);
                    WARP_PIPE_COOLDOWN = BUILDER.translation("configuration.marioverse.warp_pipe_cooldown")
                            .comment("Cooldown between teleports in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("warp_pipe_cooldown", 25, 0, 72000);
                    WARP_PIPE_SPAWNS_MOBS = BUILDER.translation("configuration.marioverse.warp_pipe_spawns_mobs")
                            .comment("Allow warp pipes to spawn mobs.")
                            .comment("§9[Default: true]")
                            .define("warp_pipe_spawns_mobs", true);
                    DISABLE_PAYMENTS_TAB = BUILDER.translation("configuration.marioverse.disable_payments_tab")
                            .comment("Disables the payments tab, including collecting, automating, and bottling payments, and transferring ownership.")
                            .comment("Players are still charged and earnings are still saved unless prices are also disabled.")
                            .comment("§9[Default: false]")
                            .define("disable_payments_tab", false);
                    DISABLE_PIPE_PRICES = BUILDER.translation("configuration.marioverse.disable_pipe_prices")
                            .comment("Disables pipe prices and price multipliers completely.")
                            .comment("§9[Default: false]")
                            .define("disable_pipe_prices", false);
                    WAX_DISABLES_BUBBLES = BUILDER.translation("configuration.marioverse.wax_disables_bubbles")
                            .comment("Allows waxing pipes to disable the Pipe Bubbles button.")
                            .comment("§9[Default: true]")
                            .define("wax_disables_bubbles", true);
                    WAX_DISABLES_CLOSING = BUILDER.translation("configuration.marioverse.wax_disables_closing")
                            .comment("Allows waxing pipes to disable the Open/Close button.")
                            .comment("§9[Default: true]")
                            .define("wax_disables_closing", true);
                    WAX_DISABLES_RENAMING = BUILDER.translation("configuration.marioverse.wax_disables_renaming")
                            .comment("Allows waxing pipes to disable the Rename button.")
                            .comment("§9[Default: true]")
                            .define("wax_disables_renaming", true);
                    WAX_DISABLES_WATER_SPOUTS = BUILDER.translation("configuration.marioverse.wax_disables_water_spouts")
                            .comment("Allows waxing pipes to disable the Water Spout button.")
                            .comment("§9[Default: true]")
                            .define("wax_disables_water_spouts", true);
                    CREATIVE_BUBBLES = BUILDER.translation("configuration.marioverse.require_creative_bubbles")
                            .comment("Require creative to turn bubbles on/off.")
                            .comment("§9[Default: false]")
                            .define("require_creative_bubbles", false);
                    CREATIVE_CLOSE_PIPES = BUILDER.translation("configuration.marioverse.require_creative_close_pipes")
                            .comment("Require creative to open/close pipes.")
                            .comment("§9[Default: false]")
                            .define("require_creative_close_pipes", false);
                    CREATIVE_WATER_SPOUT = BUILDER.translation("configuration.marioverse.require_creative_water_spouts")
                            .comment("Require creative to turn water spouts on/off.")
                            .comment("§9[Default: false]")
                            .define("require_creative_water_spouts", false);
                BUILDER.pop();

                BUILDER.push(CATEGORY_WARP_TRAPDOORS);
                    WARP_TRAPDOOR_COOLDOWN = BUILDER.translation("configuration.marioverse.warp_trapdoor_cooldown")
                            .comment("Cooldown between teleports in ticks for trapdoors.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("warp_trapdoor_cooldown", 50, 0, 72000);
                    WARP_TRAPDOOR_XP_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_trapdoor_xp_price_multiplier")
                            .comment("Experience points a player spends per block of distance when teleporting.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_trapdoor_xp_price_multiplier", 0.0, 0.0, 5.0);
                    WARP_TRAPDOOR_FUEL_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_trapdoor_fuel_price_multiplier")
                            .comment("Amount of coins or items in the `warp_fuel` item tag a player spends per block of distance when warping.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("warp_trapdoor_fuel_price_multiplier", 0.0, 0.0, 1.0);
                BUILDER.pop();

            BUILDER.pop();

            BUILDER.push(CATEGORY_GAMEPLAY);

                BUILDER.push(CATEGORY_STOMPING);
                    ENABLE_STOMPABLE_ENEMIES = BUILDER.translation("configuration.marioverse.enable_stompable_enemies")
                            .comment("Enable mobs to stomp other mobs.")
                            .comment("§cMobs must whitelisted in the entity tag \"marioverse:can_stomp_enemies\".")
                            .comment("§9[Default: true]")
                            .define("enable_stompable_enemies", true);
                    ALL_MOBS_CAN_STOMP = BUILDER.translation("configuration.marioverse.all_mobs_can_stomp")
                            .comment("Allow all mobs to stomp other mobs.")
                            .comment("§9[Default: false]")
                            .define("all_mobs_can_stomp", false);
                    STOMP_ALL_MOBS = BUILDER.translation("configuration.marioverse.stomp_all_mobs")
                            .comment("Allow all mobs to be stomped on.")
                            .comment("§9[Default: false]")
                            .define("stomp_all_mobs", false);
                    STOMP_DAMAGE = BUILDER.translation("configuration.marioverse.stomp_damage")
                            .comment("Amount of damage stomping causes.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("stomp_damage", 4.0, 0.0, 100.0);
                    DISABLE_CONSECUTIVE_BOUNCING = BUILDER.translation("configuration.marioverse.disable_consecutive_bouncing")
                            .comment("Disable consecutive bouncing, including the reward.")
                            .comment("§9[Default: false]")
                            .define("disable_consecutive_bouncing", false);
                    STOMP_DIFFERENT_MOBS_REQUIRED = BUILDER.translation("configuration.marioverse.stomp_different_mobs_required")
                            .comment("Require stomping 8 different mobs in a row to get the consecutive bounce reward.")
                            .comment("§9[Default: false]")
                            .define("stomp_different_mobs_required", false);
                    STOMP_BOUNCE_HEIGHT = BUILDER.translation("configuration.marioverse.stomp_bounce_height")
                            .comment("The approx height mobs will bounce when stomping enemies.§b")
                            .defineInRange("stomp_bounce_height", 1.5, 0.0, 100.0);
                    STOMP_BOUNCE_HEIGHT_JUMP = BUILDER.translation("configuration.marioverse.stomp_bounce_height_jump")
                            .comment("The approx height players will bounce when stomping enemies while pressing the jump key.§b")
                            .defineInRange("stomp_bounce_height_jump", 5.5, 0.0, 100.0);
                    STOMP_BOOT_DAMAGE_MULTIPLIER = BUILDER.translation("configuration.marioverse.stomp_boot_damage_multiplier")
                            .comment("Extra stomp damage added per armor point of boots.")
                            .comment("§6[Set to 0 to disable]§b")
                            .defineInRange("stomp_boot_damage_multiplier", 0.5, 0.0, 5.0);
                BUILDER.pop();

                EQUIP_COSTUMES_PLAYERS = BUILDER.translation("configuration.marioverse.equip_costumes_players")
                        .comment("Equips power up costumes on Players.")
                        .comment("§9[Default: true]")
                        .define("equip_costumes_players", true);
                EQUIP_COSTUMES_MOBS = BUILDER.translation("configuration.marioverse.equip_costumes_mobs")
                        .comment("Equips power up costumes humanoid mobs, like zombies.")
                        .comment("§cMobs must whitelisted in the entity tag \"marioverse:costume_whitelist\".")
                        .comment("§9[Default: true]")
                        .define("equip_costumes_mobs", true);
                SHRINK_PLAYERS_AT_HEALTH = BUILDER.translation("configuration.marioverse.shrink_players_at_health")
                        .comment("Health to shrink players at.§b")
                        .defineInRange("shrink_players_at_health", 10.0, 0.0, 100.0);
                SHRINK_MOBS_AT_HEALTH = BUILDER.translation("configuration.marioverse.shrink_mobs_at_health")
                        .comment("Health in percent to shrink mobs at.§b")
                        .defineInRange("shrink_mobs_at_health", 0.2, 0.0, 1.0);
                SHRINK_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.shrink_height_scale")
                        .comment("The height multiplier shrinking will resize the user with.§b")
                        .comment("§6[1.0 is normal height§b")
                        .defineInRange("shrink_height_scale", 0.5, 0.3, 20.0);
                SHRINK_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.shrink_width_scale")
                        .comment("The width multiplier shrinking will resize the user with.§b")
                        .comment("§6[1.0 is normal width§b")
                        .defineInRange("shrink_width_scale", 0.75, 0.3, 20.0);
                PLAY_BOUNCE_SOUND = BUILDER.translation("configuration.marioverse.play_bounce_sound")
                        .comment("Plays a bounce sound when bouncing on mushroom blocks.")
                        .comment("§9[Default: true]")
                        .define("play_bounce_sound", true);

            BUILDER.pop();

            BUILDER.push(CATEGORY_HOLIDAY);

                BUILDER.push(CATEGORY_CHRISTMAS);
                    DISABLE_CHRISTMAS_HATS = BUILDER.translation("configuration.marioverse.disable_christmas_hats")
                            .comment("Ban Boos, Dry Bones, Goombas, Koopas, Snow Pokeys, & Snowmen from wearing hats on Christmas.")
                            .comment("§9[Default: false]")
                            .define("disable_christmas_hats", false);
                    FORCE_CHRISTMAS_HATS = BUILDER.translation("configuration.marioverse.force_christmas_hats")
                            .comment("Force Boos, Dry Bones, Goombas, Koopas, Snow Pokeys, & Snowmen to spawn wearing Christmas hats at any time.")
                            .comment("§9[Default: false]")
                            .define("force_christmas_hats", false);
                BUILDER.pop();

                BUILDER.push(CATEGORY_NEW_YEAR);
                    DISABLE_NEW_YEAR_FIREWORKS = BUILDER.translation("configuration.marioverse.disable_new_year_fireworks")
                            .comment("Ban Toads from staying up late & launching fireworks on New Year's Eve & New Year's Day.")
                            .comment("§9[Default: false]")
                            .define("disable_new_year_fireworks", false);
                    FORCE_NEW_YEAR_FIREWORKS = BUILDER.translation("configuration.marioverse.force_new_year_fireworks")
                            .comment("Force Toads to stay up late & launch fireworks on any night.")
                            .comment("§9[Default: false]")
                            .define("force_new_year_fireworks", false);
                BUILDER.pop();

                BUILDER.push(CATEGORY_HALLOWEEN);
                    DISABLE_MOB_MASKS = BUILDER.translation("configuration.marioverse.disable_mob_masks")
                            .comment("Ban Boos, Dry Bones, Goombas, Koopas, Pokeys, & Snowmen from wearing masks on Halloween.")
                            .comment("§9[Default: false]")
                            .define("disable_mob_masks", false);
                    FORCE_MOB_MASKS = BUILDER.translation("configuration.marioverse.force_mob_masks")
                            .comment("Force Boos, Dry Bones, Goombas, Koopas, Pokeys, & Snowmen to spawn wearing masks at any time.")
                            .comment("§9[Default: false]")
                            .define("force_mob_masks", false);
                BUILDER.pop();

            BUILDER.pop();

            BUILDER.push(CATEGORY_ITEMS);

                BUILDER.push(CATEGORY_LARGE_SNOWBALL);
                    LARGE_SNOWBALL_DAMAGE = BUILDER.translation("configuration.marioverse.large_snowball_damage")
                            .comment("Amount of damage large snowballs cause.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("large_snowball_damage", 2.0, 0.0, 16.0);
                    LARGE_SNOWBALL_FREEZE_DURATION = BUILDER.translation("configuration.marioverse.large_snowball_freeze_duration")
                            .comment("Duration mobs experience the freeze effect in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("large_snowball_freeze_duration", 180, 0, 72000);
                    LARGE_SNOWBALL_MAX_SIZE = BUILDER.translation("configuration.marioverse.large_snowball_max_size")
                            .comment("Max size large snowballs can grow to when rolling on snow.")
                            .comment("§6Set to 1.0 to never grow.§b")
                            .defineInRange("large_snowball_max_size", 2.0, 1.0, 4.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_WARP_DISRUPTOR);
                    DISABLE_PLAYER_WARP_DISRUPTING = BUILDER.translation("configuration.marioverse.disable_player_warp_disrupting")
                            .comment("Prevent the Warp Disruptor from working on players.")
                            .comment("§9[Default: false]")
                            .define("disable_player_warp_disrupting", false);
                    WARP_DISRUPTING_COOLDOWN = BUILDER.translation("configuration.marioverse.warp_disrupting_cooldown")
                            .comment("Cooldown before the player is able to warp again.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("warp_disrupting_cooldown", 4800, 1, 72000);
                BUILDER.pop();

                BUILDER.push(CATEGORY_WRENCH);
                    CREATIVE_WRENCH_LINKING = BUILDER.translation("configuration.marioverse.creative_wrench_linking")
                            .comment("Require creative to link pipes, doors, trapdoors, & paintings.")
                            .comment("§9[Default: false]")
                            .define("creative_wrench_linking", false);
                BUILDER.pop();

            BUILDER.pop();

            BUILDER.push(CATEGORY_MOBS);

                BUILDER.push(CATEGORY_BOO);
                    BOO_LIGHT_SENSITIVITY = BUILDER.translation("configuration.marioverse.boo_light_sensitivity")
                            .comment("The minimum block light level it takes to make a Boo vulnerable to any attacks.")
                            .comment("§61 will make Boos vulnerable while in any light.")
                            .comment("§a16 will make Boos invulnerable to almost all attacks.§b")
                            .defineInRange("boo_light_sensitivity", 8, 1, 16);
                    BOO_SUN_EXPOSURE_LIMIT = BUILDER.translation("configuration.marioverse.boo_sun_exposure_limit")
                            .comment("The minimum day light level for a Boo to disappear.")
                            .comment("§61 will kill Boos in any daylight.")
                            .comment("§a16 will allow Boos to survive in daylight.§b")
                            .defineInRange("boo_sun_exposure_limit", 12, 1, 16);
                BUILDER.pop();

                BUILDER.push(CATEGORY_CHEEP_CHEEPS);

                    BUILDER.push(CATEGORY_CHEEP_CHEEP);
                        CHEEP_CHEEP_LURE_RADIUS = BUILDER.translation("configuration.marioverse.cheep_cheep_lure_radius")
                                .comment("The radius Cheep Cheeps will be lured towards the target mob or player if above water.§b")
                                .defineInRange("cheep_cheep_lure_radius", 8.0, 0.0, 16.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_DEEP_CHEEP);
                        DEEP_CHEEP_LURE_RADIUS = BUILDER.translation("configuration.marioverse.deep_cheep_lure_radius")
                                .comment("The radius Deep Cheeps will be lured towards the target mob or player if above water.§b")
                                .defineInRange("deep_cheep_lure_radius", 8.0, 0.0, 16.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_EEP_CHEEP);
                        EEP_CHEEP_LURE_RADIUS = BUILDER.translation("configuration.marioverse.eep_cheep_lure_radius")
                                .comment("The radius Eep Cheeps will be lured towards the target mob or player if above water.§b")
                                .defineInRange("eep_cheep_lure_radius", 0.0, 0.0, 16.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_SPINY_CHEEP_CHEEP);
                        SPINY_CHEEP_CHEEP_LURE_RADIUS = BUILDER.translation("configuration.marioverse.spiny_cheep_cheep_lure_radius")
                                .comment("The radius Spiny Cheep Cheeps will be lured towards the target mob or player if above water.§b")
                                .defineInRange("spiny_cheep_cheep_lure_radius", 8.0, 0.0, 16.0);
                        SPINY_CHEEP_CHEEP_POISON_DURATION = BUILDER.translation("configuration.marioverse.spiny_cheep_cheep_poison_duration")
                                .comment("The duration Spiny Cheep Cheeps will poison on contact in ticks.§b")
                                .comment("§6[20 ticks = 1 second]§b")
                                .defineInRange("spiny_cheep_cheep_poison_duration", 40, 0, 1200);
                        SPINY_CHEEP_CHEEP_FOOD_POISON_DURATION = BUILDER.translation("configuration.marioverse.spiny_cheep_cheep_food_poison_duration")
                                .comment("The duration the raw Spiny Cheep Cheep item will poison on consumption in ticks.§b")
                                .comment("§6[20 ticks = 1 second]§b")
                                .defineInRange("spiny_cheep_cheep_food_poison_duration", 40, 0, 1200);
                    BUILDER.pop();

                BUILDER.pop();

                BUILDER.push(CATEGORY_DRY_BONES);
                    DRY_BONES_DEATH_DURATION = BUILDER.translation("configuration.marioverse.dry_bones_death_duration")
                            .comment("Duration Dry Bones lay dead before reassembling in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("dry_bones_death_duration", 300, 0, 999);
                    DRY_BONES_REASSEMBLE_DURATION = BUILDER.translation("configuration.marioverse.dry_bones_reassemble_duration")
                            .comment("Duration Dry Bones spend attempting to reassemble in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("dry_bones_reassemble_duration", 600, 0, 999);
                BUILDER.pop();

                BUILDER.push(CATEGORY_KOOPA_TROOPAS);

                    BUILDER.push(CATEGORY_GOLD_KOOPA_TROOPA);
                        GOLD_KOOPA_TROOPA_HIDE_DURATION = BUILDER.translation("configuration.marioverse.gold_koopa_troopa_hide_duration")
                                .comment("Duration gold koopa troopas hide in their shells in ticks.")
                                .comment("§6[20 ticks = 1 second]§b")
                                .defineInRange("gold_koopa_troopa_hide_duration", 160, 0, 999);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_GREEN_KOOPA_TROOPA);
                        GREEN_KOOPA_TROOPA_HIDE_DURATION = BUILDER.translation("configuration.marioverse.green_koopa_troopa_hide_duration")
                                .comment("Duration green koopa troopas hide in their shells in ticks.")
                                .comment("§6[20 ticks = 1 second]§b")
                                .defineInRange("green_koopa_troopa_hide_duration", 280, 0, 999);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_RED_KOOPA_TROOPA);
                        RED_KOOPA_TROOPA_HIDE_DURATION = BUILDER.translation("configuration.marioverse.red_koopa_troopa_hide_duration")
                                .comment("Duration red koopa troopas hide in their shells in ticks.")
                                .comment("§6[20 ticks = 1 second]§b")
                                .defineInRange("red_koopa_troopa_hide_duration", 200, 0, 999);
                    BUILDER.pop();

                BUILDER.pop();

                BUILDER.push(CATEGORY_GOOMBAS);

                    BUILDER.push(CATEGORY_HEFTY_GOOMBA);
                        GOOMBA_SPLIT_COUNT = BUILDER.translation("configuration.marioverse.goomba_split_count")
                                .comment("Base count of goombas to spawn when a hefty goomba splits.§b")
                                .defineInRange("goomba_split_count", 2, 0, 16);
                        GOOMBA_SPLIT_RANDOM_COUNT = BUILDER.translation("configuration.marioverse.goomba_split_random_count")
                                .comment("Random count of goombas to spawn when a hefty goomba splits in addition to \"goomba_split_count\".§b")
                                .defineInRange("goomba_split_random_count", 1, 0, 16);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_MEGA_GOOMBA);
                        HEFTY_GOOMBA_SPLIT_COUNT = BUILDER.translation("configuration.marioverse.hefty_goomba_split_count")
                                .comment("Base count of hefty goombas to spawn when a mega goomba splits.§b")
                                .defineInRange("hefty_goomba_split_count", 2, 0, 8);
                        HEFTY_GOOMBA_SPLIT_RANDOM_COUNT = BUILDER.translation("configuration.marioverse.hefty_goomba_split_random_count")
                                .comment("Random count of hefty goombas to spawn when a mega goomba splits in addition to \"hefty_goomba_split_count\".§b")
                                .defineInRange("hefty_goomba_split_random_count", 1, 0, 8);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_MINI_GOOMBA);
                        MINI_GOOMBAS_ATTACH_ALL_MOBS = BUILDER.translation("configuration.marioverse.mini_goombas_attach_all_mobs")
                                .comment("Allow mini goombas to attach to all mobs.")
                                .comment("§9[Default: false]")
                                .define("mini_goombas_attach_all_mobs", false);
                        MINI_GOOMBAS_PUSH = BUILDER.translation("configuration.marioverse.mini_goombas_push")
                                .comment("Allow mini goombas to push the mobs it is attached to.")
                                .comment("§9[Default: false]")
                                .define("mini_goombas_push", false);
                    BUILDER.pop();

                    MAX_GOOMBA_STACK = BUILDER.translation("configuration.marioverse.max_goomba_stack")
                            .comment("Max stack size goombas can ride.§b")
                            .defineInRange("max_goomba_stack", 5, 0, 16);
                BUILDER.pop();

                BUILDER.push(CATEGORY_PIRANHA_PLANT);
                    PIRANHA_PLANT_HIDE_DURATION = BUILDER.translation("configuration.marioverse.piranha_plant_hide_duration")
                            .comment("Duration piranha plants hide and emerge from pipes in ticks.")
                            .comment("Applies to any block in the '#marioverse:piranha_plant_can_hide' block tag.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("piranha_plant_hide_duration", 200, 80, 72000);
                    CAVE_PIRANHA_PLANT_MAX_Y_SPAWN = BUILDER.translation("configuration.marioverse.cave_piranha_plant_max_y_spawn")
                            .comment("The max y level cave piranha plant variants can spawn.")
                            .comment("For blacklisting biomes, use the '#marioverse:cave_piranha_plant_cannot_spawn' biome tag.§b")
                            .defineInRange("cave_piranha_plant_max_y_spawn", 64, -64, 320);
                    DEEP_CAVE_PIRANHA_PLANT_MAX_Y_SPAWN = BUILDER.translation("configuration.marioverse.deep_cave_piranha_plant_max_y_spawn")
                            .comment("The max y level deep cave piranha plant variants can spawn.")
                            .comment("For blacklisting biomes, use the '#marioverse:deep_cave_piranha_plant_cannot_spawn' biome tag.§b")
                            .defineInRange("deep_cave_piranha_plant_max_y_spawn", 0, -64, 320);
                BUILDER.pop();

                BUILDER.push(CATEGORY_POKEY);
                    MAX_POKEY_HEIGHT = BUILDER.translation("configuration.marioverse.max_pokey_height")
                            .comment("Max height Pokeys can be.§b")
                            .defineInRange("max_pokey_height", 10, 1, 16);
                    POKEY_BLOOM_DURATION = BUILDER.translation("configuration.marioverse.pokey_bloom_duration")
                            .comment("The time Pokeys will spend in bloom in ticks.")
                            .comment("§cIf Duration > Frequency, it will never bloom.")
                            .comment("§6Set to 0 to never bloom.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("pokey_bloom_duration", 200, 0, 6000);
                    POKEY_BLOOM_FREQUENCY = BUILDER.translation("configuration.marioverse.pokey_bloom_frequency")
                            .comment("The time Pokeys will spend in bloom in ticks.")
                            .comment("§cIf Frequency < Duration, it will never bloom.")
                            .comment("§6Set to 0 to always bloom.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("pokey_bloom_frequency", 1000, 0, 12000);
                BUILDER.pop();

                BUILDER.push(CATEGORY_PORCUPUFFER);
                    PORCUPUFFER_LURE_RADIUS = BUILDER.translation("configuration.marioverse.porcupuffer_lure_radius")
                            .comment("The radius Porcupuffers will be lured towards the target mob or player if above water.§b")
                            .defineInRange("porcupuffer_lure_radius", 16.0, 0.0, 32.0);
                    PORCUPUFFER_DAMAGE_THRESHOLD = BUILDER.translation("configuration.marioverse.porcupuffer_damage_threshold")
                            .comment("The amount of damage Porcupuffers can take before spitting out the swallowed mob or player.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("porcupuffer_damage_threshold", 4.0, 0.0, 40.0);
                    PORCUPUFFER_HEALTH_HEALED = BUILDER.translation("configuration.marioverse.porcupuffer_health_healed")
                            .comment("The amount of health Porcupuffers heal after swallowing a mob or player.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("porcupuffer_health_healed", 2.0, 0.0, 40.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_SHELLS);

                    BUILDER.push(CATEGORY_DRY_BONES_SHELL);
                        DRY_BONES_SHELL_DAMAGE = BUILDER.translation("configuration.marioverse.dry_bones_shell_damage")
                                .comment("Amount of damage dry bones shells cause.")
                                .comment("§6[1 point = 1/2 Heart]§b")
                                .defineInRange("dry_bones_shell_damage", 7.0, 0.0, 16.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_GOLD_KOOPA_SHELL);
                        GOLD_KOOPA_SHELL_DAMAGE = BUILDER.translation("configuration.marioverse.gold_koopa_shell_damage")
                                .comment("Amount of damage gold koopa shells cause.")
                                .comment("§6[1 point = 1/2 Heart]§b")
                                .defineInRange("gold_koopa_shell_damage", 6.0, 0.0, 16.0);
                        MAX_GOLD_KOOPA_SHELL_TRAIL_COINS = BUILDER.translation("configuration.marioverse.max_gold_koopa_shell_trail_coins")
                                .comment("Max amount of coins gold koopa shells can place§b")
                                .defineInRange("max_gold_koopa_shell_trail_coins", 16, 0, 64);
                        MAX_GOLD_KOOPA_SHELL_CIRCLE_COINS = BUILDER.translation("configuration.marioverse.max_gold_koopa_shell_circle_coins")
                                .comment("Max amount of coins gold koopa shells can place in a circle§b")
                                .defineInRange("max_gold_koopa_shell_circle_coins", 8, 0, 64);
                        GOLD_KOOPA_SHELL_COIN_CIRCLE_RADIUS = BUILDER.translation("configuration.marioverse.gold_koopa_shell_coin_circle_radius")
                                .comment("Max amount of coins gold koopa shells can place in a circle§b")
                                .defineInRange("gold_koopa_shell_coin_circle_radius", 3, 0, 16);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_GREEN_KOOPA_SHELL);
                        GREEN_KOOPA_SHELL_DAMAGE = BUILDER.translation("configuration.marioverse.green_koopa_shell_damage")
                                .comment("Amount of damage green koopa shells cause.")
                                .comment("§6[1 point = 1/2 Heart]§b")
                                .defineInRange("green_koopa_shell_damage", 6.0, 0.0, 16.0);
                    BUILDER.pop();

                    BUILDER.push(CATEGORY_RED_KOOPA_SHELL);
                        RED_KOOPA_SHELL_DAMAGE = BUILDER.translation("configuration.marioverse.red_koopa_shell_damage")
                                .comment("Amount of damage red koopa shells cause.")
                                .comment("§6[1 point = 1/2 Heart]§b")
                                .defineInRange("red_koopa_shell_damage", 4.0, 0.0, 16.0);
                        RED_KOOPA_SHELL_MOB_DETECTION_RADIUS = BUILDER.translation("configuration.marioverse.red_koopa_shell_mob_detection_radius")
                                .comment("Mob detection radius of red koopa shells.§b")
                                .comment("§6A radius of 0 will disable the shell tracking.§b")
                                .defineInRange("red_koopa_shell_mob_detection_radius", 10, 0, 50);
                        RED_KOOPA_SHELL_PLAYER_DETECTION_RADIUS = BUILDER.translation("configuration.marioverse.red_koopa_shell_player_detection_radius")
                                .comment("Player detection radius of red koopa shells.§b")
                                .comment("§6A radius of 0 will disable the shell tracking.§b")
                                .defineInRange("red_koopa_shell_player_detection_radius", 15, 0, 50);
                    BUILDER.pop();

                    KOOPA_SHELL_DAMAGE_FROM_KILLS = BUILDER.translation("configuration.marioverse.koopa_shell_damage_from_kills")
                            .comment("Damage koopa shells take when insta-killing mobs.§b")
                            .defineInRange("koopa_shell_damage_from_kills", 20, 0, 999);
                    MAX_KOOPA_SHELL_DAMAGE_POINTS = BUILDER.translation("configuration.marioverse.max_koopa_shell_damage_points")
                            .comment("Max amount of damage a shell can take before shattering.")
                            .comment("§6Set to -1 to never break.§b")
                            .defineInRange("max_koopa_shell_damage_points", 200, -1, 999);

                BUILDER.pop();

                BUILDER.push(CATEGORY_SNOW_POKEY);
                    MAX_SNOW_POKEY_HEIGHT = BUILDER.translation("configuration.marioverse.max_snow_pokey_height")
                            .comment("Max height Snow Pokeys can be.§b")
                            .defineInRange("max_snow_pokey_height", 10, 1, 16);
                    SNOW_POKEY_DROPS_SNOWBALL = BUILDER.translation("configuration.marioverse.snow_pokey_drops_snowball")
                            .comment("Allow Snow Pokeys to drop a large snowball on death.")
                            .comment("§9[Default: true]")
                            .define("snow_pokey_drops_snowball", true);
                    SNOW_POKEY_TRAIL = BUILDER.translation("configuration.marioverse.snow_pokey_trail")
                            .comment("Allow Snow Pokeys to leave a snow trail.")
                            .comment("§9[Default: true]")
                            .define("snow_pokey_trail", true);
                BUILDER.pop();

                BUILDER.push(CATEGORY_SNOWMAN);
                    SNOWMAN_ATTACKS_PLAYERS = BUILDER.translation("configuration.marioverse.snowman_attacks_players")
                            .comment("Allow wild Snowmen to attack players.")
                            .comment("§9[Default: true]")
                            .define("snowman_attacks_players", true);
                    SNOWMAN_LARGE_SNOWBALL_CHANCE = BUILDER.translation("configuration.marioverse.snowman_large_snowball_chance")
                            .comment("Chance for Snowmen to throw a large snowball instead of a snowball.§b")
                            .defineInRange("snowman_large_snowball_chance", 0.1, 0.0, 1.0);
                    SNOWMAN_MELTS = BUILDER.translation("configuration.marioverse.snowman_melts")
                            .comment("Allow Snowmen to melt in warm biomes, and snowman blocks to also melt near light.")
                            .comment("§9[Default: true]")
                            .define("snowman_melts", true);
                    SNOWMAN_PROTECTS_OWNER = BUILDER.translation("configuration.marioverse.snowman_protects_owner")
                            .comment("Allow Snowmen to attack mobs & players that fight their owner or their owner's allies.")
                            .comment("§9[Default: true]")
                            .define("snowman_protects_owner", true);
                    SNOWMAN_SNOW_ACCUMULATION = BUILDER.translation("configuration.marioverse.snowman_snow_accumulation")
                            .comment("Allow snow to pile up on snowman blocks when snowing.")
                            .comment("§9[Default: true]")
                            .define("snowman_snow_accumulation", true);
                    SNOWMAN_SNOWBALL_DAMAGE = BUILDER.translation("configuration.marioverse.snowman_snowball_damage")
                            .comment("Amount of damage snowballs thrown by Snowmen cause.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("snowman_snowball_damage", 1.0, 0.0, 16.0);
                    SNOWMAN_TRAIL = BUILDER.translation("configuration.marioverse.snowman_trail")
                            .comment("Allow Snowmen to leave a snow trail.")
                            .comment("§9[Default: true]")
                            .define("snowman_trail", true);
                    SNOWMAN_WEAPON_CHANCE = BUILDER.translation("configuration.marioverse.snowman_weapon_chance")
                            .comment("Chance for Snowmen with arms to spawn holding a weapon.")
                            .comment("§6Multiplied by 5 on Hard difficulty.§b")
                            .defineInRange("snowman_weapon_chance", 0.01, 0.0, 1.0);
                BUILDER.pop();

            BUILDER.pop();

            BUILDER.push(CATEGORY_POWER_UPS);

                RUNNING_ACTIVATES_POWER_UPS = BUILDER.translation("configuration.marioverse.running_activates_power_ups")
                        .comment("Allow running to activate power ups.")
                        .comment("§9[Default: false]")
                        .define("running_activates_power_ups", false);

                BUILDER.push(CATEGORY_FIRE_FLOWER);
                    FIRE_FLOWER_POWERS_ALL_MOBS = BUILDER.translation("configuration.marioverse.fire_flower_powers_all_mobs")
                            .comment("Allow Fire Flowers to power all mobs.")
                            .comment("§9[Default: false]")
                            .define("fire_flower_powers_all_mobs", false);
                    FIRE_FLOWER_DURATION = BUILDER.translation("configuration.marioverse.fire_flower_duration")
                            .comment("Duration until the Fire Flower runs out.")
                            .comment("§eSet to -1 to never run out unless damaged.§b")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("fire_flower_duration", -1, -1, 72000);
                    FIREBALL_COOLDOWN = BUILDER.translation("configuration.marioverse.fireball_cooldown")
                            .comment("Cooldown between max amount of fireballs shot.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("fireball_cooldown", 50, 1, 72000);
                    MAX_PLAYER_FIREBALLS = BUILDER.translation("configuration.marioverse.max_player_fireballs")
                            .comment("Max amount of fireballs that can be shot before a cooldown for the player.§b")
                            .defineInRange("max_player_fireballs", 2, 0, 100);
                    MAX_MOB_FIREBALLS = BUILDER.translation("configuration.marioverse.max_mob_fireballs")
                            .comment("Base amount of fireballs that can be shot before a cooldown for mobs.§b")
                            .defineInRange("max_mob_fireballs", 2, 0, 100);
                    FIREBALL_DAMAGE = BUILDER.translation("configuration.marioverse.fireball_damage")
                            .comment("Amount of damage fireballs cause.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("fireball_damage", 4.0, 0.0, 16.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_ICE_FLOWER);
                    ICE_FLOWER_POWERS_ALL_MOBS = BUILDER.translation("configuration.marioverse.ice_flower_powers_all_mobs")
                            .comment("Allow Ice Flowers to power all mobs.")
                            .comment("§9[Default: false]")
                            .define("ice_flower_powers_all_mobs", false);
                    ICE_FLOWER_DURATION = BUILDER.translation("configuration.marioverse.ice_flower_duration")
                            .comment("Duration until the Fire Flower runs out.")
                            .comment("§eSet to -1 to never run out unless damaged.§b")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("ice_flower_duration", -1, -1, 72000);
                    ICE_BALL_COOLDOWN = BUILDER.translation("configuration.marioverse.ice_ball_cooldown")
                            .comment("Cooldown between max amount of ice_balls shot.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("ice_ball_cooldown", 50, 1, 72000);
                    MAX_ICE_BALL_BOUNCES = BUILDER.translation("configuration.marioverse.max_ice_ball_bounces")
                            .comment("Max amount that ice_balls can bounce before disintegrating.§b")
                            .defineInRange("max_ice_ball_bounces", 1, 0, 100);
                    MAX_PLAYER_ICE_BALLS = BUILDER.translation("configuration.marioverse.max_player_ice_balls")
                            .comment("Max amount of ice_balls that can be shot before a cooldown for the player.§b")
                            .defineInRange("max_player_ice_balls", 2, 0, 100);
                    MAX_MOB_ICE_BALLS = BUILDER.translation("configuration.marioverse.max_mob_ice_balls")
                            .comment("Base amount of ice_balls that can be shot before a cooldown for mobs.§b")
                            .defineInRange("max_mob_ice_balls", 2, 0, 100);
                    ICE_BALL_DAMAGE = BUILDER.translation("configuration.marioverse.ice_ball_damage")
                            .comment("Amount of damage ice balls cause.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("ice_ball_damage", 2.0, 0.0, 16.0);
                    ICE_CUBE_LIFESPAN = BUILDER.translation("configuration.marioverse.ice_cube_lifespan")
                            .comment("Lifespan of ice cubes before it shatters in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("ice_cube_lifespan", 500, 0, 72000);
                    ICE_CUBE_DAMAGE = BUILDER.translation("configuration.marioverse.ice_cube_damage")
                            .comment("Amount of damage ice cubes cause when crushing mobs.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("ice_cube_damage", 5.0, 0.0, 32.0);
                    ICE_CUBE_FREEZE_DURATION = BUILDER.translation("configuration.marioverse.ice_cube_freeze_duration")
                            .comment("Duration mobs experience the freeze effect in ticks.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("ice_cube_freeze_duration", 180, 0, 72000);
                    ICE_CUBE_MAX_CARRY_WIDTH = BUILDER.translation("configuration.marioverse.ice_cube_max_carry_width")
                            .comment("Widest ice cube in blocks that can be picked up and carried.")
                            .comment("§6Set to 0 to disable carrying ice cubes.§b")
                            .defineInRange("ice_cube_max_carry_width", 3.0, 0.0, 16.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_DASH_MUSHROOM);
                    DASH_MUSHROOM_BOOST_STRENGTH = BUILDER.translation("configuration.marioverse.dash_mushroom_boost_strength")
                            .comment("Strength of Dash Mushroom boost.§b")
                            .defineInRange("dash_mushroom_boost_strength", 4.0, 1.0, 50.0);
                    VEHICLE_MUSHROOM_BOOST_STRENGTH = BUILDER.translation("configuration.marioverse.vehicle_mushroom_boost_strength")
                            .comment("Strength of Dash Mushroom boost for vehicles.§b")
                            .defineInRange("vehicle_mushroom_boost_strength", 3.0, 1.0, 50.0);
                    DASH_MUSHROOM_HEALTH_HEALED = BUILDER.translation("configuration.marioverse.dash_mushroom_health_healed")
                            .comment("Amount of health Dash Mushrooms heals.§b")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("dash_mushroom_health_healed", 2.0, 0.0, 100.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_MEGA_MUSHROOM);
                    MEGA_MUSHROOM_POWERS_ALL_MOBS = BUILDER.translation("configuration.marioverse.mega_mushroom_powers_all_mobs")
                            .comment("Allow Mega Mushrooms to power all mobs.")
                            .comment("§9[Default: false]")
                            .define("mega_mushroom_powers_all_mobs", false);
                    MEGA_MUSHROOM_BREAKS_BLOCKS = BUILDER.translation("configuration.marioverse.mega_mushroom_breaks_blocks")
                            .comment("Allow Mega Mushrooms users to break blocks.")
                            .comment("§9[Default: true]")
                            .define("mega_mushroom_breaks_blocks", true);
                    MEGA_MUSHROOM_DURATION = BUILDER.translation("configuration.marioverse.mega_mushroom_duration")
                            .comment("Duration until Mega Mushrooms runs out.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("mega_mushroom_duration", 600, 1, 72000);
                    MEGA_MUSHROOM_AUTO_STEP = BUILDER.translation("configuration.marioverse.mega_mushroom_auto_step")
                            .comment("Additional step height Mega Mushrooms sets your step height to.§b")
                            .comment("§aPlayers default step height is 0.6F")
                            .comment("§6[0.5 added = 1 block step height]§b")
                            .defineInRange("mega_mushroom_auto_step", 0.5, 0.0, 10.0);
                    MEGA_MUSHROOM_HEALTH = BUILDER.translation("configuration.marioverse.mega_mushroom_health")
                            .comment("Additional health Mega Mushrooms sets your max hearts to.§b")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("mega_mushroom_health", 20.0, 1.0, 100.0);
                    MEGA_MUSHROOM_DAMAGE = BUILDER.translation("configuration.marioverse.mega_mushroom_damage")
                            .comment("Amount of damage Mega Mushrooms causes.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("mega_mushroom_damage", 20, 0.0, Float.MAX_VALUE);
                    MEGA_MUSHROOM_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.mega_mushroom_height_scale")
                            .comment("The height scale Mega Mushrooms resize the user.§b")
                            .comment("§6[1.0 is normal height§b")
                            .defineInRange("mega_mushroom_height_scale", 3.0, 0.2, 20.0);
                    MEGA_MUSHROOM_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.mega_mushroom_width_scale")
                            .comment("The width scale Mega Mushrooms resize the user.§b")
                            .comment("§6[1.0 is normal width§b")
                            .defineInRange("mega_mushroom_width_scale", 3.0, 0.2, 20.0);
                    MEGA_MUSHROOM_REACH_DISTANCE = BUILDER.translation("configuration.marioverse.mega_mushroom_reach_distance")
                            .comment("Additional reach distance Mega Mushrooms provide on top of the normal reach distance.§b")
                            .defineInRange("mega_mushroom_reach_distance", 3.0, -4.0, 20.0);
                    MEGA_MUSHROOM_MINING_RADIUS = BUILDER.translation("configuration.marioverse.mega_mushroom_mining_radius")
                            .comment("The radius of blocks broken when mining if not sneaking.")
                            .comment("§6Radius of 0 disables it§b")
                            .defineInRange("mega_mushroom_mining_radius", 1, 0, 5);
                    MEGA_MOBS_BREAK_BLOCKS = BUILDER.translation("configuration.marioverse.mega_mobs_break_blocks")
                            .comment("Allow mega-sized mobs to break blocks it collides with if not sneaking.")
                            .comment("§9[Default: false]")
                            .define("mega_mobs_break_blocks", false);
                    MEGA_MOBS_DROP_ITEMS = BUILDER.translation("configuration.marioverse.mega_mobs_drop_items")
                            .comment("Blocks broken while mega-sized drop items.")
                            .comment("§9[Default: true]")
                            .define("mega_mobs_drop_items", true);
                    MEGA_MOBS_DO_DAMAGE = BUILDER.translation("configuration.marioverse.mega_mobs_do_damage")
                            .comment("Allow mega-sized mobs to damage other mobs.")
                            .comment("§9[Default: true]")
                            .define("mega_mobs_do_damage", true);
                BUILDER.pop();

                BUILDER.push(CATEGORY_MINI_MUSHROOM);
                    MINI_MUSHROOM_POWERS_ALL_MOBS = BUILDER.translation("configuration.marioverse.mini_mushroom_powers_all_mobs")
                            .comment("Allow Mini Mushrooms to power all mobs.")
                            .comment("§9[Default: false]")
                            .define("mini_mushroom_powers_all_mobs", false);
                    MINI_MUSHROOM_HEALTH = BUILDER.translation("configuration.marioverse.mini_mushroom_health")
                            .comment("Amount of health Mini Mushrooms sets your max hearts to.§b")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("mini_mushroom_health", 2.0, 1.0, 40.0);
                    MINI_MUSHROOM_REACH_DISTANCE = BUILDER.translation("configuration.marioverse.mini_mushroom_reach_distance")
                            .comment("Additional reach distance Mini Mushrooms provide on top of the normal reach distance.§b")
                            .defineInRange("mini_mushroom_reach_distance", -1.0, -4.0, 20.0);
                    MINI_MUSHROOM_HEIGHT_SCALE = BUILDER.translation("configuration.marioverse.mini_mushroom_height_scale")
                            .comment("The height scale Mini Mushrooms resize the user.§b")
                            .comment("§6[1.0 is normal height§b")
                            .defineInRange("mini_mushroom_height_scale", 0.25, 0.25, 20.0);
                    MINI_MUSHROOM_WIDTH_SCALE = BUILDER.translation("configuration.marioverse.mini_mushroom_width_scale")
                            .comment("The width scale Mini Mushrooms resize the user.§b")
                            .comment("§6[1.0 is normal width§b")
                            .defineInRange("mini_mushroom_width_scale", 0.35, 0.3, 20.0);
                BUILDER.pop();

                BUILDER.push(CATEGORY_SUPER_MUSHROOM);
                    SUPER_MUSHROOM_POWERS_ALL_MOBS = BUILDER.translation("configuration.marioverse.super_mushroom_powers_all_mobs")
                            .comment("Allow Super Mushrooms to power all mobs.")
                            .comment("§9[Default: false]")
                            .define("super_mushroom_powers_all_mobs", false);
                    SUPER_MUSHROOM_HEALTH_HEALED = BUILDER.translation("configuration.marioverse.super_mushroom_health_healed")
                            .comment("Amount of health Super Mushrooms heals.§b")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("super_mushroom_health_healed", 5.0F, 0.0F, 100.0F);
                BUILDER.pop();

                BUILDER.push(CATEGORY_ONE_UP);
                    ONE_UP_HEALTH_HEALED = BUILDER.translation("configuration.marioverse.one_up_health_healed")
                            .comment("Amount of health 1-Up Mushrooms heals.§b")
                            .defineInRange("one_up_health_healed", 9.0F, 0.0F, 100.0F);
                    ONE_UP_HEALS_ALL_MOBS = BUILDER.translation("configuration.marioverse.one_up_heals_mobs")
                            .comment("Allow 1-Ups to heal all mobs.")
                            .comment("§9[Default: false]")
                            .define("one_up_heals_mobs", false);
                    MAX_ONE_UP_SHELL_KILL_REWARD = BUILDER.translation("configuration.marioverse.max_one_up_shell_kill_reward")
                            .comment("Max amount of 1-Ups that can be rewarded from shell kills.§b")
                            .defineInRange("max_one_up_shell_kill_reward", 1, 0, 64);
                    MAX_ONE_UP_BOUNCE_REWARD = BUILDER.translation("configuration.marioverse.max_one_up_bounce_reward")
                            .comment("Max amount of 1-Ups that can be rewarded from consecutive bounces before the cooldown is applied.§b")
                            .defineInRange("max_one_up_bounce_reward", 2, 0, 64);
                    ONE_UP_COOLDOWN = BUILDER.translation("configuration.marioverse.one_up_cooldown")
                            .comment("Cooldown applied to 1-Ups that can be rewarded from consecutive bounces.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .comment("§6[72,000 ticks = 1 hour]§b")
                            .comment("§6[1,728,000 ticks = 24 hours]§b")
                            .defineInRange("one_up_cooldown", 6000, 0, 1728000);
                BUILDER.pop();

                BUILDER.push(CATEGORY_SUPER_STAR);
                    SUPER_STAR_POWERS_ALL_MOBS = BUILDER.translation("configuration.marioverse.super_star_powers_all_mobs")
                            .comment("Allow Super Stars to power all mobs.")
                            .comment("§9[Default: false]")
                            .define("super_star_powers_all_mobs", false);
                    SUPER_STAR_DURATION = BUILDER.translation("configuration.marioverse.super_star_duration")
                            .comment("Duration until the Super Star runs out.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("super_star_duration", 300, 1, 72000);
                    SUPER_STAR_SPEED_DURATION = BUILDER.translation("configuration.marioverse.super_star_speed_duration")
                            .comment("Duration until the speed effect runs out.")
                            .comment("§6[20 ticks = 1 second]§b")
                            .defineInRange("super_star_speed_duration", 300, 1, 72000);
                    SUPER_STAR_DAMAGE = BUILDER.translation("configuration.marioverse.super_star_damage")
                            .comment("Amount of damage super star causes.")
                            .comment("§6[1 point = 1/2 Heart]§b")
                            .defineInRange("super_star_damage", 1000, 0.0, Float.MAX_VALUE);
                BUILDER.pop();

            BUILDER.pop();

            BUILDER.push(CATEGORY_TELEPORTATION);
                ALLOW_WARP_UNWAXING = BUILDER.translation("configuration.marioverse.allow_warp_unwaxing")
                        .comment("Allow all warp blocks to be unwaxed with an axe.")
                        .comment("§9[Default: false]")
                        .define("allow_warp_unwaxing", false);
                BLINDNESS_EFFECT = BUILDER.translation("configuration.marioverse.blindness_effect")
                        .comment("Warping gives the player a brief blindness effect.")
                        .comment("§9[Default: true]")
                        .define("blindness_effect", true);
                TELEPORT_CONTRAPTIONS = BUILDER.translation("configuration.marioverse.teleport_contraptions")
                        .comment("Allow Sable contraptions to teleport.")
                        .comment("§9[Default: true]")
                        .define("teleport_contraptions", true);
                TELEPORT_MOBS = BUILDER.translation("configuration.marioverse.teleport_mobs")
                        .comment("Allow mobs to teleport.")
                        .comment("§9[Default: true]")
                        .define("teleport_mobs", true);
                TELEPORT_NON_MOBS = BUILDER.translation("configuration.marioverse.teleport_non_mobs")
                        .comment("Allow non-living entities to teleport.")
                        .comment("§9[Default: true]")
                        .define("teleport_non_mobs", true);
                TELEPORT_PLAYERS = BUILDER.translation("configuration.marioverse.teleport_players")
                        .comment("Allow players to teleport.")
                        .comment("§9[Default: true]")
                        .define("teleport_players", true);
                WARP_ENTITY_XP_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_entity_xp_price_multiplier")
                        .comment("Experience points a player spends per block of distance when warping through a linked entity.")
                        .comment("§6[Set to 0 to disable]")
                        .comment("§9[Default: 0.0]§b")
                        .defineInRange("warp_entity_xp_price_multiplier", 0.0, 0.0, 1000.0);
                WARP_ENTITY_FUEL_PRICE_MULTIPLIER = BUILDER.translation("configuration.marioverse.warp_entity_fuel_price_multiplier")
                        .comment("Amount of coins or items in the `warp_fuel` item tag a player spends per block of distance when warping.")
                        .comment("§6[Set to 0 to disable]")
                        .comment("§9[Default: 0.0]§b")
                        .defineInRange("warp_entity_fuel_price_multiplier", 0.0, 0.0, 1000.0);
                WAX_DISABLES_WARP_LINKING = BUILDER.translation("configuration.marioverse.wax_disables_warp_linking")
                        .comment("Allow waxing warp blocks to disable warp linking.")
                        .comment("§9[Default: true]")
                        .define("wax_disables_warp_linking", true);
            BUILDER.pop();

            DISABLE_MARIOVERSE_TABS = BUILDER.translation("configuration.marioverse.disable_marioverse_tabs")
                    .comment("Disable the Marioverse creative tab.")
                    .comment("§cRequires world reload")
                    .comment("§9[Default: false]")
                    .define("disable_marioverse_tabs", false);
            DISABLE_VANILLA_TABS = BUILDER.translation("configuration.marioverse.disable_vanilla_tabs")
                    .comment("Disable items in vanilla creative tabs.")
                    .comment("§cRequires world reload")
                    .comment("§9[Default: false]")
                    .define("disable_vanilla_tabs", false);

        BUILDER.pop();

        BUILDER.comment("Marioverse Config").push(CATEGORY_DEBUG);
            DEBUG_SELECTION_BOX = BUILDER.translation("configuration.marioverse.debug_selection_box")
                    .comment("Enable debug selection box for Clear Warp Pipes.")
                    .comment("§9[Default: false]")
                    .define("debug_selection_box", false);
            DEBUG_SELECTION_BOX_CREATIVE = BUILDER.translation("configuration.marioverse.debug_selection_box_creative")
                    .comment("Enable debug selection box for Clear Warp Pipes in Creative.")
                    .comment("§cCreative Only")
                    .comment("§9[Default: true]")
                    .define("debug_selection_box_creative", true);
            DEBUG_PIPE_BUBBLES_SELECTION_BOX = BUILDER.translation("configuration.marioverse.debug_pipe_bubbles_selection_box")
                    .comment("Enable debug selection box for Pipe Bubbles.")
                    .comment("§cCreative Only")
                    .comment("§9[Default: false]")
                    .define("debug_pipe_bubbles_selection_box", false);
            DEBUG_WATER_SPOUT_SELECTION_BOX = BUILDER.translation("configuration.marioverse.debug_water_spout_selection_box")
                    .comment("Enable debug selection box for Water Spouts.")
                    .comment("§cCreative Only")
                    .comment("§9[Default: false]")
                    .define("debug_water_spout_selection_box", false);
        BUILDER.pop();

        COMMON_SPEC = BUILDER.build();
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, INSTANCE.COMMON_SPEC, "marioverse-common.toml");
        container.registerConfig(ModConfig.Type.STARTUP, INSTANCE.STARTUP_SPEC, "marioverse-startup.toml");
    }

    public static void registerClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
