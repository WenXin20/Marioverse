package com.wenxin2.marioverse.datagen;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.data.TradeSet;
import com.wenxin2.marioverse.data.VillagerTrade;
import com.wenxin2.marioverse.loot.SetRandomDyesFunction;
import com.wenxin2.marioverse.loot.SetRandomPotionFunction;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.MobProfessionRegistry;
import com.wenxin2.marioverse.registries.TradeRegistry;
import com.wenxin2.marioverse.utils.WarpPrice;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.EntitySubPredicates;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.FilteredFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class ToadTradeGen {
    private static final ItemLike CURRENCY = BlockRegistry.COIN;
    private static final ItemLike LARGE_CURRENCY = ItemRegistry.STAR_COIN;
    private static final int TRADES_PER_LEVEL = 2;
    private static final int MAX_COINS = 45;
    private static final int MAX_STAR_COINS = 64;
    private static final float DISCOUNT = 0.05F;
    private static final float GEAR_DISCOUNT = 0.2F;
    private final BootstrapContext<VillagerTrade> context;
    private final VillagerProfession profession;

    private ToadTradeGen(BootstrapContext<VillagerTrade> context, VillagerProfession profession) {
        this.context = context;
        this.profession = profession;
    }

    public static void bootstrapTrades(BootstrapContext<VillagerTrade> context) {
        ToadTradeGen.armorer(new ToadTradeGen(context, VillagerProfession.ARMORER));
        ToadTradeGen.butcher(new ToadTradeGen(context, VillagerProfession.BUTCHER));
        ToadTradeGen.cartographer(new ToadTradeGen(context, VillagerProfession.CARTOGRAPHER));
        ToadTradeGen.cleric(new ToadTradeGen(context, VillagerProfession.CLERIC));
        ToadTradeGen.farmer(new ToadTradeGen(context, VillagerProfession.FARMER));
        ToadTradeGen.fisherman(new ToadTradeGen(context, VillagerProfession.FISHERMAN));
        ToadTradeGen.fletcher(new ToadTradeGen(context, VillagerProfession.FLETCHER));
        ToadTradeGen.leatherworker(new ToadTradeGen(context, VillagerProfession.LEATHERWORKER));
        ToadTradeGen.librarian(new ToadTradeGen(context, VillagerProfession.LIBRARIAN));
        ToadTradeGen.mason(new ToadTradeGen(context, VillagerProfession.MASON));
        ToadTradeGen.shepherd(new ToadTradeGen(context, VillagerProfession.SHEPHERD));
        ToadTradeGen.toolsmith(new ToadTradeGen(context, VillagerProfession.TOOLSMITH));
        ToadTradeGen.weaponsmith(new ToadTradeGen(context, VillagerProfession.WEAPONSMITH));
    }

    public static void bootstrapSets(BootstrapContext<TradeSet> context) {
        for (VillagerProfession profession : MobProfessionRegistry.TOAD_PROFESSIONS) {
            if (profession == VillagerProfession.NITWIT)
                continue;

            for (int level = VillagerData.MIN_VILLAGER_LEVEL; level <= VillagerData.MAX_VILLAGER_LEVEL; level++) {
                ResourceKey<TradeSet> key = MobProfessionRegistry.getToadTradeSet(profession, level);
                TagKey<VillagerTrade> trades = TagKey.create(TradeRegistry.VILLAGER_TRADE, key.location());

                context.register(key, new TradeSet(context.lookup(TradeRegistry.VILLAGER_TRADE).getOrThrow(trades),
                        ConstantValue.exactly(TRADES_PER_LEVEL), false, Optional.of(key.location().withPrefix("trade_set/"))));
            }
        }
    }

    private static void armorer(ToadTradeGen trades) {
        trades.buy(1, Items.COAL, 15, 9, 16, 2);
        trades.sell(1, Items.IRON_LEGGINGS, 63, 1, 12, 1, GEAR_DISCOUNT);
        trades.sell(1, Items.IRON_BOOTS, 36, 1, 12, 1, GEAR_DISCOUNT);
        trades.sell(1, Items.IRON_HELMET, 45, 1, 12, 1, GEAR_DISCOUNT);
        trades.sell(1, Items.IRON_CHESTPLATE, 81, 1, 12, 1, GEAR_DISCOUNT);
        trades.buy(2, Items.IRON_INGOT, 4, 9, 12, 10);
        trades.sell(2, Items.BELL, 324, 1, 12, 5, GEAR_DISCOUNT);
        trades.sell(2, Items.CHAINMAIL_BOOTS, 9, 1, 12, 5, GEAR_DISCOUNT);
        trades.sell(2, Items.CHAINMAIL_LEGGINGS, 27, 1, 12, 5, GEAR_DISCOUNT);
        trades.buy(3, Items.LAVA_BUCKET, 1, 9, 12, 20);
        trades.buy(3, Items.DIAMOND, 1, 9, 12, 20);
        trades.sell(3, Items.CHAINMAIL_HELMET, 9, 1, 12, 10, GEAR_DISCOUNT);
        trades.sell(3, Items.CHAINMAIL_CHESTPLATE, 36, 1, 12, 10, GEAR_DISCOUNT);
        trades.sell(3, Items.SHIELD, 45, 1, 12, 10, GEAR_DISCOUNT);
        trades.sellEnchanted(4, Items.DIAMOND_LEGGINGS, 126, 3, 15, GEAR_DISCOUNT);
        trades.sellEnchanted(4, Items.DIAMOND_BOOTS, 72, 3, 15, GEAR_DISCOUNT);
        trades.sellEnchanted(5, Items.DIAMOND_HELMET, 72, 3, 30, GEAR_DISCOUNT);
        trades.sellEnchanted(5, Items.DIAMOND_CHESTPLATE, 144, 3, 30, GEAR_DISCOUNT);
    }

    private static void butcher(ToadTradeGen trades) {
        trades.buy(1, Items.CHICKEN, 14, 9, 16, 2);
        trades.buy(1, Items.PORKCHOP, 7, 9, 16, 2);
        trades.buy(1, Items.RABBIT, 4, 9, 16, 2);
        trades.sell(1, Items.RABBIT_STEW, 9, 1, 12, 1);
        trades.buy(2, Items.COAL, 15, 9, 16, 2);
        trades.sell(2, Items.COOKED_PORKCHOP, 9, 5, 16, 5);
        trades.sell(2, Items.COOKED_CHICKEN, 9, 8, 16, 5);
        trades.buy(3, Items.MUTTON, 7, 9, 16, 20);
        trades.buy(3, Items.BEEF, 10, 9, 16, 20);
        trades.buy(4, Items.DRIED_KELP_BLOCK, 10, 9, 12, 30);
        trades.buy(5, Items.SWEET_BERRIES, 10, 9, 12, 30);
    }

    private static void cartographer(ToadTradeGen trades) {
        trades.buy(1, Items.PAPER, 24, 9, 16, 2);
        trades.sell(1, Items.MAP, 63, 1, 12, 1);
        trades.buy(2, Items.GLASS_PANE, 11, 9, 16, 10);
        trades.sellMap(2, 117, StructureTags.ON_OCEAN_EXPLORER_MAPS, "filled_map.monument", MapDecorationTypes.OCEAN_MONUMENT, 12, 5);
        trades.buy(3, Items.COMPASS, 1, 9, 12, 20);
        trades.sellMap(3, 126, StructureTags.ON_WOODLAND_EXPLORER_MAPS, "filled_map.mansion", MapDecorationTypes.WOODLAND_MANSION, 12, 10);
        trades.sellMap(3, 108, StructureTags.ON_TRIAL_CHAMBERS_MAPS, "filled_map.trial_chambers", MapDecorationTypes.TRIAL_CHAMBERS, 12, 10);
        trades.sell(4, Items.ITEM_FRAME, 63, 1, 12, 15);
        trades.sell(5, Items.GLOBE_BANNER_PATTERN, 72, 1, 12, 30);

        for (DyeColor color : DyeColor.values()) {
            trades.sell(4, ToadTradeGen.getColored(color, "banner"), 27, 1, 12, 15);
        }
    }

    private static void cleric(ToadTradeGen trades) {
        trades.buy(1, Items.ROTTEN_FLESH, 32, 9, 16, 2);
        trades.sell(1, Items.REDSTONE, 9, 2, 12, 1);
        trades.buy(2, Items.GOLD_INGOT, 3, 9, 12, 10);
        trades.sell(2, Items.LAPIS_LAZULI, 9, 1, 12, 5);
        trades.buy(3, Items.RABBIT_FOOT, 2, 9, 12, 20);
        trades.sell(3, Items.GLOWSTONE, 36, 1, 12, 10);
        trades.buy(4, Items.TURTLE_SCUTE, 4, 9, 12, 30);
        trades.buy(4, Items.GLASS_BOTTLE, 9, 9, 12, 30);
        trades.sell(4, Items.ENDER_PEARL, 45, 1, 12, 15);
        trades.buy(5, Items.NETHER_WART, 22, 9, 12, 30);
        trades.sell(5, Items.EXPERIENCE_BOTTLE, 27, 1, 12, 30);
    }

    private static void farmer(ToadTradeGen trades) {
        trades.buy(1, Items.WHEAT, 20, 9, 16, 2);
        trades.buy(1, Items.POTATO, 26, 9, 16, 2);
        trades.buy(1, Items.CARROT, 22, 9, 16, 2);
        trades.buy(1, Items.BEETROOT, 15, 9, 16, 2);
        trades.sell(1, Items.BREAD, 9, 6, 16, 1);
        trades.buy(2, Items.PUMPKIN, 6, 9, 12, 10);
        trades.sell(2, Items.PUMPKIN_PIE, 9, 4, 12, 5);
        trades.sell(2, Items.APPLE, 9, 4, 16, 5);
        trades.sell(3, Items.COOKIE, 27, 18, 12, 10);
        trades.buy(3, Items.MELON, 4, 9, 12, 20);
        trades.sell(4, Items.CAKE, 9, 1, 12, 15);
        trades.sellStew(4, MobEffects.NIGHT_VISION, 100, 15);
        trades.sellStew(4, MobEffects.JUMP, 160, 15);
        trades.sellStew(4, MobEffects.WEAKNESS, 140, 15);
        trades.sellStew(4, MobEffects.BLINDNESS, 120, 15);
        trades.sellStew(4, MobEffects.POISON, 280, 15);
        trades.sellStew(4, MobEffects.SATURATION, 7, 15);
        trades.sell(5, Items.GOLDEN_CARROT, 27, 3, 12, 30);
        trades.sell(5, Items.GLISTERING_MELON_SLICE, 36, 3, 12, 30);
    }

    private static void fisherman(ToadTradeGen trades) {
        trades.buy(1, Items.STRING, 20, 9, 16, 2);
        trades.buy(1, Items.COAL, 10, 9, 16, 2);
        trades.exchange(1, Items.COD, 6, 9, Items.COOKED_COD, 6, 16, 1);
        trades.sell(1, Items.COD_BUCKET, 27, 1, 16, 1);
        trades.buy(2, Items.COD, 15, 9, 16, 10);
        trades.exchange(2, Items.SALMON, 6, 9, Items.COOKED_SALMON, 6, 16, 5);
        trades.sell(2, Items.CAMPFIRE, 18, 1, 12, 5);
        trades.buy(3, Items.SALMON, 13, 9, 16, 20);
        trades.sellEnchanted(3, Items.FISHING_ROD, 27, 3, 10, GEAR_DISCOUNT);
        trades.buy(4, Items.TROPICAL_FISH, 6, 9, 12, 30);
        trades.buy(5, Items.PUFFERFISH, 4, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.PLAINS, Items.OAK_BOAT, 1, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.TAIGA, Items.SPRUCE_BOAT, 1, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.SNOW, Items.SPRUCE_BOAT, 1, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.DESERT, Items.JUNGLE_BOAT, 1, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.JUNGLE, Items.JUNGLE_BOAT, 1, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.SAVANNA, Items.ACACIA_BOAT, 1, 9, 12, 30);
        trades.buyInBiome(5, VillagerType.SWAMP, Items.DARK_OAK_BOAT, 1, 9, 12, 30);
    }

    private static void fletcher(ToadTradeGen trades) {
        trades.buy(1, Items.STICK, 32, 9, 16, 2);
        trades.sell(1, Items.ARROW, 9, 16, 12, 1);
        trades.exchange(1, Items.GRAVEL, 10, 9, Items.FLINT, 10, 12, 1);
        trades.buy(2, Items.FLINT, 26, 9, 12, 10);
        trades.sell(2, Items.BOW, 18, 1, 12, 5);
        trades.buy(3, Items.STRING, 14, 9, 16, 20);
        trades.sell(3, Items.CROSSBOW, 27, 1, 12, 10);
        trades.buy(4, Items.FEATHER, 24, 9, 16, 30);
        trades.sellEnchanted(4, Items.BOW, 18, 3, 15, DISCOUNT);
        trades.buy(5, Items.TRIPWIRE_HOOK, 8, 9, 12, 30);
        trades.sellEnchanted(5, Items.CROSSBOW, 27, 3, 15, DISCOUNT);
        trades.sellTippedArrows(5, 5, 18, 5, 12, 30);
    }

    private static void leatherworker(ToadTradeGen trades) {
        trades.buy(1, Items.LEATHER, 6, 9, 16, 2);
        trades.sellDyed(1, Items.LEATHER_LEGGINGS, 27, 12, 1);
        trades.sellDyed(1, Items.LEATHER_CHESTPLATE, 63, 12, 1);
        trades.buy(2, Items.FLINT, 26, 9, 12, 10);
        trades.sellDyed(2, Items.LEATHER_HELMET, 45, 12, 5);
        trades.sellDyed(2, Items.LEATHER_BOOTS, 36, 12, 5);
        trades.buy(3, Items.RABBIT_HIDE, 9, 9, 12, 20);
        trades.sellDyed(3, Items.LEATHER_CHESTPLATE, 63, 12, 1);
        trades.buy(4, Items.TURTLE_SCUTE, 4, 9, 12, 30);
        trades.sellDyed(4, Items.LEATHER_HORSE_ARMOR, 54, 12, 15);
        trades.sell(5, Items.SADDLE, 54, 1, 12, 30, GEAR_DISCOUNT);
        trades.sellDyed(5, Items.LEATHER_HELMET, 45, 12, 30);
    }

    private static void librarian(ToadTradeGen trades) {
        trades.buy(1, Items.PAPER, 24, 9, 16, 2);
        trades.sellEnchantedBook(1, 1);
        trades.sell(1, Items.BOOKSHELF, 81, 1, 12, 1);
        trades.buy(2, Items.BOOK, 4, 9, 12, 10);
        trades.sellEnchantedBook(2, 5);
        trades.sell(2, Items.LANTERN, 9, 1, 12, 5);
        trades.buy(3, Items.INK_SAC, 5, 9, 12, 20);
        trades.sellEnchantedBook(3, 10);
        trades.sell(3, Items.GLASS, 9, 4, 12, 10);
        trades.buy(4, Items.WRITABLE_BOOK, 2, 9, 12, 30);
        trades.sellEnchantedBook(4, 15);
        trades.sell(4, Items.CLOCK, 45, 1, 12, 15);
        trades.sell(4, Items.COMPASS, 36, 1, 12, 15);
        trades.sell(5, Items.NAME_TAG, 180, 1, 12, 30);
    }

    private static void mason(ToadTradeGen trades) {
        trades.buy(1, Items.CLAY_BALL, 10, 9, 16, 2);
        trades.sell(1, Items.BRICK, 9, 10, 16, 1);
        trades.buy(2, Items.STONE, 20, 9, 16, 10);
        trades.sell(2, Items.CHISELED_STONE_BRICKS, 9, 4, 16, 5);
        trades.buy(3, Items.GRANITE, 16, 9, 16, 20);
        trades.buy(3, Items.ANDESITE, 16, 9, 16, 20);
        trades.buy(3, Items.DIORITE, 16, 9, 16, 20);
        trades.sell(3, Items.DRIPSTONE_BLOCK, 9, 4, 16, 10);
        trades.sell(3, Items.POLISHED_ANDESITE, 9, 4, 16, 10);
        trades.sell(3, Items.POLISHED_DIORITE, 9, 4, 16, 10);
        trades.sell(3, Items.POLISHED_GRANITE, 9, 4, 16, 10);
        trades.buy(4, Items.QUARTZ, 12, 9, 12, 30);
        trades.sell(5, Items.QUARTZ_PILLAR, 9, 1, 12, 30);
        trades.sell(5, Items.QUARTZ_BLOCK, 9, 1, 12, 30);

        for (DyeColor color : DyeColor.values()) {
            trades.sell(4, ToadTradeGen.getColored(color, "terracotta"), 9, 1, 12, 15);
            trades.sell(4, ToadTradeGen.getColored(color, "glazed_terracotta"), 9, 1, 12, 15);
        }
    }

    private static void shepherd(ToadTradeGen trades) {
        trades.buy(1, Items.WHITE_WOOL, 18, 9, 16, 2);
        trades.buy(1, Items.BROWN_WOOL, 18, 9, 16, 2);
        trades.buy(1, Items.BLACK_WOOL, 18, 9, 16, 2);
        trades.buy(1, Items.GRAY_WOOL, 18, 9, 16, 2);
        trades.sell(1, Items.SHEARS, 18, 1, 12, 1);
        trades.buy(2, Items.WHITE_DYE, 12, 9, 16, 10);
        trades.buy(2, Items.GRAY_DYE, 12, 9, 16, 10);
        trades.buy(2, Items.BLACK_DYE, 12, 9, 16, 10);
        trades.buy(2, Items.LIGHT_BLUE_DYE, 12, 9, 16, 10);
        trades.buy(2, Items.LIME_DYE, 12, 9, 16, 10);
        trades.buy(3, Items.YELLOW_DYE, 12, 9, 16, 20);
        trades.buy(3, Items.LIGHT_GRAY_DYE, 12, 9, 16, 20);
        trades.buy(3, Items.ORANGE_DYE, 12, 9, 16, 20);
        trades.buy(3, Items.RED_DYE, 12, 9, 16, 20);
        trades.buy(3, Items.PINK_DYE, 12, 9, 16, 20);
        trades.buy(4, Items.BROWN_DYE, 12, 9, 16, 30);
        trades.buy(4, Items.PURPLE_DYE, 12, 9, 16, 30);
        trades.buy(4, Items.BLUE_DYE, 12, 9, 16, 30);
        trades.buy(4, Items.GREEN_DYE, 12, 9, 16, 30);
        trades.buy(4, Items.MAGENTA_DYE, 12, 9, 16, 30);
        trades.buy(4, Items.CYAN_DYE, 12, 9, 16, 30);
        trades.sell(5, Items.PAINTING, 18, 3, 12, 30);

        for (DyeColor color : DyeColor.values()) {
            trades.sell(2, ToadTradeGen.getColored(color, "wool"), 9, 1, 16, 5);
            trades.sell(2, ToadTradeGen.getColored(color, "carpet"), 9, 4, 16, 5);
            trades.sell(3, ToadTradeGen.getColored(color, "bed"), 27, 1, 12, 10);
            trades.sell(4, ToadTradeGen.getColored(color, "banner"), 27, 1, 12, 15);
        }
    }

    private static void toolsmith(ToadTradeGen trades) {
        trades.buy(1, Items.COAL, 15, 9, 16, 2);
        trades.sell(1, Items.STONE_AXE, 9, 1, 12, 1, GEAR_DISCOUNT);
        trades.sell(1, Items.STONE_SHOVEL, 9, 1, 12, 1, GEAR_DISCOUNT);
        trades.sell(1, Items.STONE_PICKAXE, 9, 1, 12, 1, GEAR_DISCOUNT);
        trades.sell(1, Items.STONE_HOE, 9, 1, 12, 1, GEAR_DISCOUNT);
        trades.buy(2, Items.IRON_INGOT, 4, 9, 12, 10);
        trades.sell(2, Items.BELL, 324, 1, 12, 5, GEAR_DISCOUNT);
        trades.buy(3, Items.FLINT, 30, 9, 12, 20);
        trades.sellEnchanted(3, Items.IRON_AXE, 9, 3, 10, GEAR_DISCOUNT);
        trades.sellEnchanted(3, Items.IRON_SHOVEL, 18, 3, 10, GEAR_DISCOUNT);
        trades.sellEnchanted(3, Items.IRON_PICKAXE, 27, 3, 10, GEAR_DISCOUNT);
        trades.sell(3, Items.DIAMOND_HOE, 36, 1, 3, 10, GEAR_DISCOUNT);
        trades.buy(4, Items.DIAMOND, 1, 9, 12, 30);
        trades.sellEnchanted(4, Items.DIAMOND_AXE, 108, 3, 15, GEAR_DISCOUNT);
        trades.sellEnchanted(4, Items.DIAMOND_SHOVEL, 45, 3, 15, GEAR_DISCOUNT);
        trades.sellEnchanted(5, Items.DIAMOND_PICKAXE, 117, 3, 30, GEAR_DISCOUNT);
    }

    private static void weaponsmith(ToadTradeGen trades) {
        trades.buy(1, Items.COAL, 15, 9, 16, 2);
        trades.sell(1, Items.IRON_AXE, 27, 1, 12, 1, GEAR_DISCOUNT);
        trades.sellEnchanted(1, Items.IRON_SWORD, 18, 3, 1, DISCOUNT);
        trades.buy(2, Items.IRON_INGOT, 4, 9, 12, 10);
        trades.sell(2, Items.BELL, 324, 1, 12, 5, GEAR_DISCOUNT);
        trades.buy(3, Items.FLINT, 24, 9, 12, 20);
        trades.buy(4, Items.DIAMOND, 1, 9, 12, 30);
        trades.sellEnchanted(4, Items.DIAMOND_AXE, 108, 3, 15, GEAR_DISCOUNT);
        trades.sellEnchanted(5, Items.DIAMOND_SWORD, 72, 3, 30, GEAR_DISCOUNT);
    }

    private void buy(int level, ItemLike item, int count, int coins, int maxUses, int xp) {
        this.register(level, ToadTradeGen.getName(item) + "_" + ToadTradeGen.getName(CURRENCY), new VillagerTrade(ToadTradeGen.cost(item, count),
                Optional.empty(), new ItemStack(CURRENCY, coins), List.of(), ConstantValue.exactly(maxUses), ConstantValue.exactly(DISCOUNT),
                ConstantValue.exactly(xp), Optional.empty()));
    }

    private void buyInBiome(int level, VillagerType type, ItemLike item, int count, int coins, int maxUses, int xp) {
        LootItemCondition isType = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS,
                EntityPredicate.Builder.entity().subPredicate(EntitySubPredicates.VILLAGER.createPredicate(type))).build();

        this.register(level, type + "_" + ToadTradeGen.getName(item) + "_" + ToadTradeGen.getName(CURRENCY),
                new VillagerTrade(ToadTradeGen.cost(item, count), Optional.empty(), new ItemStack(CURRENCY, coins), List.of(),
                        ConstantValue.exactly(maxUses), ConstantValue.exactly(DISCOUNT), ConstantValue.exactly(xp), Optional.of(isType)));
    }

    private void sell(int level, ItemLike item, int price, int count, int maxUses, int xp) {
        this.sell(level, item, price, count, maxUses, xp, DISCOUNT);
    }

    private void sell(int level, ItemLike item, int price, int count, int maxUses, int xp, float discount) {
        this.sell(level, ToadTradeGen.getName(item), Optional.empty(), new ItemStack(item, count), price, price, maxUses, xp, discount);
    }

    private void sell(int level, String name, Optional<VillagerTrade.TradeCost> additionalWants, ItemStack gives, int minPrice, int maxPrice,
                      int maxUses, int xp, float discount, LootItemFunction... modifiers) {
        boolean usesStarCoins = maxPrice > MAX_COINS;
        ItemLike currency = usesStarCoins ? LARGE_CURRENCY : CURRENCY;
        int min = usesStarCoins ? ToadTradeGen.getStarCoins(minPrice) : minPrice;
        int max = usesStarCoins ? ToadTradeGen.getStarCoins(maxPrice) : maxPrice;
        NumberProvider price = min == max ? ConstantValue.exactly(min) : UniformGenerator.between(min, max);

        this.register(level, ToadTradeGen.getName(currency) + "_" + name, new VillagerTrade(new VillagerTrade.TradeCost(
                currency.asItem().builtInRegistryHolder(), price, DataComponentPredicate.EMPTY), additionalWants, gives, Arrays.asList(modifiers),
                ConstantValue.exactly(maxUses), ConstantValue.exactly(discount), ConstantValue.exactly(xp), Optional.empty()));
    }

    private void exchange(int level, ItemLike item, int itemCount, int price, ItemLike result, int resultCount, int maxUses, int xp) {
        this.sell(level, ToadTradeGen.getName(item) + "_" + ToadTradeGen.getName(result), Optional.of(ToadTradeGen.cost(item, itemCount)),
                new ItemStack(result, resultCount), price, price, maxUses, xp, DISCOUNT);
    }

    private void sellDyed(int level, ItemLike item, int price, int maxUses, int xp) {
        this.sell(level, "dyed_" + ToadTradeGen.getName(item), Optional.empty(), new ItemStack(item), price, price, maxUses, xp,
                GEAR_DISCOUNT, SetRandomDyesFunction.setRandomDyes(UniformGenerator.between(1.0F, 2.0F)).build());
    }

    private void sellEnchanted(int level, ItemLike item, int price, int maxUses, int xp, float discount) {
        this.sell(level, "enchanted_" + ToadTradeGen.getName(item), Optional.empty(), new ItemStack(item),
                price + 45, price + 171, maxUses, xp, discount,
                new EnchantWithLevelsFunction.Builder(UniformGenerator.between(5.0F, 19.0F)).fromOptions(this.context
                        .lookup(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_TRADED_EQUIPMENT)).build());
    }

    private void sellEnchantedBook(int level, int xp) {
        this.sell(level, "book_enchanted_book", Optional.of(ToadTradeGen.cost(Items.BOOK, 1)), new ItemStack(Items.ENCHANTED_BOOK),
                45, 360, 12, xp, GEAR_DISCOUNT, EnchantRandomlyFunction.randomEnchantment().withOneOf(this.context
                        .lookup(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.TRADEABLE)).allowingIncompatibleEnchantments().build());
    }

    private void sellMap(int level, int price, TagKey<Structure> destination, String name, Holder<MapDecorationType> decoration, int maxUses, int xp) {
        this.sell(level, "compass_" + destination.location().getPath(), Optional.of(ToadTradeGen.cost(Items.COMPASS, 1)), new ItemStack(Items.MAP),
                price, price, maxUses, xp, GEAR_DISCOUNT, ExplorationMapFunction.makeExplorationMap().setDestination(destination)
                        .setMapDecoration(decoration).setSearchRadius(100).build(),
                new FilteredFunction(List.of(), ItemPredicate.Builder.item().of(Items.MAP).build(),
                        SetItemCountFunction.setCount(ConstantValue.exactly(0.0F)).build()),
                SetNameFunction.setName(Component.translatable(name), SetNameFunction.Target.ITEM_NAME).build());
    }

    private void sellStew(int level, Holder<MobEffect> effect, int duration, int xp) {
        ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);

        stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(new SuspiciousStewEffects.Entry(effect, duration))));
        this.sell(level, effect.unwrapKey().orElseThrow().location().getPath() + "_stew", Optional.empty(), stew,
                9, 9, 12, xp, DISCOUNT);
    }

    private void sellTippedArrows(int level, int arrows, int price, int count, int maxUses, int xp) {
        this.sell(level, "arrow_tipped_arrow", Optional.of(ToadTradeGen.cost(Items.ARROW, arrows)), new ItemStack(Items.TIPPED_ARROW, count),
                price, price, maxUses, xp, DISCOUNT, SetRandomPotionFunction.setRandomPotion().build());
    }

    private void register(int level, String name, VillagerTrade trade) {
        this.context.register(ResourceKey.create(TradeRegistry.VILLAGER_TRADE,
                Marioverse.id("toad/" + this.profession.name() + "/" + level + "/" + name)), trade);
    }

    private static VillagerTrade.TradeCost cost(ItemLike item, int count) {
        return new VillagerTrade.TradeCost(item.asItem().builtInRegistryHolder(), ConstantValue.exactly(count), DataComponentPredicate.EMPTY);
    }

    private static int getStarCoins(int coins) {
        return Mth.clamp(Mth.positiveCeilDiv(coins, WarpPrice.STAR_COIN_VALUE), 1, MAX_STAR_COINS);
    }

    private static Item getColored(DyeColor color, String name) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(color.getName() + "_" + name));
    }

    private static String getName(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }
}