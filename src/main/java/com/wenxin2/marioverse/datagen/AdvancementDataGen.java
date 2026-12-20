package com.wenxin2.marioverse.datagen;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.CriteriaTriggerRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.EnterBlockTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.FilledBucketTrigger;
import net.minecraft.advancements.critereon.FluidPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerInteractTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.SummonedEntityTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class AdvancementDataGen extends AdvancementProvider {
    public AdvancementDataGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, existingFileHelper, List.of(new MyAdvancementGenerator()));
    }

    private static final class MyAdvancementGenerator implements AdvancementProvider.AdvancementGenerator {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
            AdvancementHolder ROOT = Advancement.Builder.advancement()
                    .display(new ItemStack(BlockRegistry.FUNGAL_QUESTION_BLOCK),
                            Component.translatable("advancements.marioverse.root.title"),
                            Component.translatable("advancements.marioverse.root.description"),
                            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "textures/gui/advancements/backgrounds/marioverse.png"),
                            AdvancementType.TASK, false, false, false)
                    .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "root"), existingFileHelper);

            AdvancementHolder WRENCH = Advancement.Builder.advancement().parent(ROOT)
                    .display(new ItemStack(ItemRegistry.WRENCH.get()),
                            Component.translatable("advancements.marioverse.wrench.title"),
                            Component.translatable("advancements.marioverse.wrench.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("wrench", InventoryChangeTrigger.TriggerInstance.hasItems(ItemRegistry.WRENCH.get()))
                    .rewards(AdvancementRewards.Builder.experience(50))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "obtain_wrench"), existingFileHelper);

            AdvancementHolder COSTUME_STITCHER = Advancement.Builder.advancement().parent(ROOT)
                    .display(new ItemStack(ItemRegistry.HAT.get()),
                            Component.translatable("advancements.marioverse.costume_stitcher.title"),
                            Component.translatable("advancements.marioverse.costume_stitcher.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("costume_stitcher", InventoryChangeTrigger
                            .TriggerInstance.hasItems(ItemPredicate.Builder.item().of(TagRegistry.COSTUMES)))
                    .rewards(AdvancementRewards.Builder.experience(50))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "costume_stitcher"), existingFileHelper);

            AdvancementHolder HELMET_BUCKET = Advancement.Builder.advancement().parent(ROOT)
                    .display(new ItemStack(ItemRegistry.PLASTIC_WATER_BUCKET.get()),
                            Component.translatable("advancements.marioverse.helmet_bucket.title"),
                            Component.translatable("advancements.marioverse.helmet_bucket.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("helmet_bucket", FilledBucketTrigger.TriggerInstance
                            .filledBucket(ItemPredicate.Builder.item().of(ItemRegistry.PLASTIC_WATER_BUCKET)))
                    .rewards(AdvancementRewards.Builder.experience(50))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "helmet_bucket"), existingFileHelper);

            AdvancementHolder TRIMMED_OUT = Advancement.Builder.advancement().parent(COSTUME_STITCHER)
                    .display(new ItemStack(ItemRegistry.MARIO_ARMOR_TRIM_SMITHING_TEMPLATE.get()),
                            Component.translatable("advancements.marioverse.trimmed_out.title"),
                            Component.translatable("advancements.marioverse.trimmed_out.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("trimmed_out", InventoryChangeTrigger
                            .TriggerInstance.hasItems(ItemPredicate.Builder.item().of(TagRegistry.CHARACTER_TRIMS)))
                    .rewards(AdvancementRewards.Builder.experience(120))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "trimmed_out"), existingFileHelper);

            AdvancementHolder ABILITY_UNLOCKED = Advancement.Builder.advancement().parent(TRIMMED_OUT)
                    .display(new ItemStack(BlockRegistry.MARIO_ABILITY_BLOCK.get()),
                            Component.translatable("advancements.marioverse.ability_unlocked.title"),
                            Component.translatable("advancements.marioverse.ability_unlocked.description"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("ability_unlocked", InventoryChangeTrigger
                            .TriggerInstance.hasItems(ItemPredicate.Builder.item().of(TagRegistry.ABILITY_BLOCK_ITEMS)))
                    .rewards(AdvancementRewards.Builder.experience(120))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "ability_unlocked"), existingFileHelper);

            AdvancementHolder ABILITIES_GALORE = Advancement.Builder.advancement().parent(ABILITY_UNLOCKED)
                    .display(new ItemStack(BlockRegistry.PEACH_ABILITY_BLOCK.get()),
                            Component.translatable("advancements.marioverse.abilities_galore.title"),
                            Component.translatable("advancements.marioverse.abilities_galore.description"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("daisy_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.DAISY_ABILITY_BLOCK.get()))
                    .addCriterion("luigi_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.LUIGI_ABILITY_BLOCK.get()))
                    .addCriterion("mario_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.MARIO_ABILITY_BLOCK.get()))
                    .addCriterion("peach_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.PEACH_ABILITY_BLOCK.get()))
                    .addCriterion("rosalina_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.ROSALINA_ABILITY_BLOCK.get()))
                    .addCriterion("steve_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.STEVE_ABILITY_BLOCK.get()))
                    .addCriterion("waluigi_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WALUIGI_ABILITY_BLOCK.get()))
                    .addCriterion("wario_ability_block", InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARIO_ABILITY_BLOCK.get()))
                    .rewards(AdvancementRewards.Builder.experience(150))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "abilities_galore"), existingFileHelper);

            AdvancementHolder LAVA_UNPROOF = Advancement.Builder.advancement().parent(HELMET_BUCKET)
                    .display(new ItemStack(ItemRegistry.PLASTIC_BUCKET.get()),
                            Component.translatable("advancements.marioverse.lava_unproof.title"),
                            Component.translatable("advancements.marioverse.lava_unproof.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("lava_unproof", ConsumeItemTrigger.TriggerInstance
                            .usedItem(ItemPredicate.Builder.item().of(ItemRegistry.PLASTIC_BUCKET)))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "lava_unproof"), existingFileHelper);

            AdvancementHolder DANGO_IT = Advancement.Builder.advancement().parent(ROOT)
                    .display(new ItemStack(BlockRegistry.DANGO_BLOSSOM),
                            Component.translatable("advancements.marioverse.dango_it.title"),
                            Component.translatable("advancements.marioverse.dango_it.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("dango_it", PlayerInteractTrigger.TriggerInstance
                            .itemUsedOnEntity(ItemPredicate.Builder.item().of(Items.SHEARS),
                                    Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(EntityRegistry.POKEY.get())))))
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "dango_it"), existingFileHelper);

            AdvancementHolder GOT_YOUR_NOSE = Advancement.Builder.advancement().parent(DANGO_IT)
                    .display(new ItemStack(Items.CARROT),
                            Component.translatable("advancements.marioverse.got_your_nose.title"),
                            Component.translatable("advancements.marioverse.got_your_nose.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("got_your_nose", PlayerInteractTrigger.TriggerInstance
                            .itemUsedOnEntity(ItemPredicate.Builder.item().of(Items.SHEARS),
                                    Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(EntityRegistry.SNOW_POKEY.get())))))
                    .addCriterion("got_snowman_nose", CriteriaTriggerRegistry.SNOWMAN_NOSE_STOLEN.get()
                            .createCriterion(new ConsumeItemTrigger.TriggerInstance(Optional.empty(), Optional.empty())))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "got_your_nose"), existingFileHelper);

            AdvancementHolder DOUBLOON_NOSE = Advancement.Builder.advancement().parent(GOT_YOUR_NOSE)
                    .display(new ItemStack(Items.GOLDEN_CARROT),
                            Component.translatable("advancements.marioverse.doubloon_nose.title"),
                            Component.translatable("advancements.marioverse.doubloon_nose.description"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("doubloon_nose", PlayerInteractTrigger.TriggerInstance
                            .itemUsedOnEntity(ItemPredicate.Builder.item().of(Items.GOLDEN_CARROT),
                                    Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(EntityRegistry.SNOW_POKEY.get())))))
                    .addCriterion("doubloon_snowman_nose", CriteriaTriggerRegistry.SNOWMAN_NOSE_ADDED.get()
                            .createCriterion(new ConsumeItemTrigger.TriggerInstance(Optional.empty(), Optional.of(ItemPredicate.Builder.item()
                                    .of(Items.GOLDEN_CARROT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE).build()))))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .rewards(AdvancementRewards.Builder.experience(120))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "doubloon_nose"), existingFileHelper);

            AdvancementHolder BUILD_A_SNOWMAN = Advancement.Builder.advancement().parent(GOT_YOUR_NOSE)
                    .display(new ItemStack(ItemRegistry.SNOWMAN.get()),
                            Component.translatable("advancements.marioverse.build_a_snowman.title"),
                            Component.translatable("advancements.marioverse.build_a_snowman.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("build_a_snowman", SummonedEntityTrigger.TriggerInstance
                            .summonedEntity(EntityPredicate.Builder.entity().of(EntityRegistry.SNOWMAN.get())))
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "build_a_snowman"), existingFileHelper);

            AdvancementHolder CONFIGURE_PIPES = Advancement.Builder.advancement().parent(WRENCH)
                    .display(new ItemStack(BlockRegistry.WARP_PIPES.get(DyeColor.GREEN)),
                            Component.translatable("advancements.marioverse.configure_pipes.title"),
                            Component.translatable("advancements.marioverse.configure_pipes.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("configure_pipes", ItemUsedOnLocationTrigger.TriggerInstance
                            .itemUsedOnBlock(LocationPredicate.Builder.location()
                                    .setBlock(BlockPredicate.Builder.block().of(TagRegistry.WARP_PIPE_BLOCKS)),
                                        ItemPredicate.Builder.item().of(ItemRegistry.WRENCH)))
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "configure_pipes"), existingFileHelper);

            AdvancementHolder BRUSH_A_PIPE = Advancement.Builder.advancement().parent(CONFIGURE_PIPES)
                    .display(new ItemStack(Items.BRUSH),
                            Component.translatable("advancements.marioverse.brush_a_pipe.title"),
                            Component.translatable("advancements.marioverse.brush_a_pipe.description"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("brush_a_pipe", ItemUsedOnLocationTrigger.TriggerInstance
                            .itemUsedOnBlock(LocationPredicate.Builder.location()
                                    .setBlock(BlockPredicate.Builder.block().of(TagRegistry.WARP_PIPE_BLOCKS)),
                                        ItemPredicate.Builder.item().of(Items.BRUSH)))
                    .rewards(AdvancementRewards.Builder.experience(125))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "brush_a_pipe"), existingFileHelper);

            AdvancementHolder MAKE_A_PIPE_GLOW = Advancement.Builder.advancement().parent(CONFIGURE_PIPES)
                    .display(new ItemStack(Items.GLOW_INK_SAC),
                            Component.translatable("advancements.marioverse.make_a_pipe_glow.title"),
                            Component.translatable("advancements.marioverse.make_a_pipe_glow.description"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("make_a_pipe_glow", ItemUsedOnLocationTrigger.TriggerInstance
                            .itemUsedOnBlock(LocationPredicate.Builder.location()
                                    .setBlock(BlockPredicate.Builder.block().of(TagRegistry.WARP_PIPE_BLOCKS)),
                                        ItemPredicate.Builder.item().of(Items.GLOW_INK_SAC)))
                    .rewards(AdvancementRewards.Builder.experience(125))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "make_a_pipe_glow"), existingFileHelper);

            AdvancementHolder DYE_A_PIPE = Advancement.Builder.advancement().parent(CONFIGURE_PIPES)
                    .display(new ItemStack(Items.RED_DYE),
                            Component.translatable("advancements.marioverse.dye_a_pipe.title"),
                            Component.translatable("advancements.marioverse.dye_a_pipe.description"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("dye_a_pipe", ItemUsedOnLocationTrigger.TriggerInstance
                            .itemUsedOnBlock(LocationPredicate.Builder.location()
                                    .setBlock(BlockPredicate.Builder.block().of(TagRegistry.DYEABLE_WARP_PIPE_BLOCKS)),
                                        ItemPredicate.Builder.item().of(Tags.Items.DYES)))
                    .rewards(AdvancementRewards.Builder.experience(125))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "dye_a_pipe"), existingFileHelper);

            AdvancementHolder ALL_DYEABLE_WARP_PIPES = Advancement.Builder.advancement().parent(DYE_A_PIPE)
                    .display(new ItemStack(BlockRegistry.WARP_PIPES.get(DyeColor.RED)),
                            Component.translatable("advancements.marioverse.dyeable_warp_pipes.title"),
                            Component.translatable("advancements.marioverse.dyeable_warp_pipes.description"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.WHITE).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.WHITE)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.LIGHT_GRAY).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.LIGHT_GRAY)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.GRAY).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.GRAY)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.BLACK).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.BLACK)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.BROWN).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.BROWN)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.RED).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.RED)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.ORANGE).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.ORANGE)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.YELLOW).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.YELLOW)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.LIME).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.LIME)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.GREEN).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.GREEN)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.CYAN).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.CYAN)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.LIGHT_BLUE).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.LIGHT_BLUE)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.BLUE).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.BLUE)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.PURPLE).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.PURPLE)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.MAGENTA).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.MAGENTA)))
                    .addCriterion(BlockRegistry.WARP_PIPES.get(DyeColor.PINK).getRegisteredName(), InventoryChangeTrigger.TriggerInstance.hasItems(BlockRegistry.WARP_PIPES.get(DyeColor.PINK)))
                    .rewards(AdvancementRewards.Builder.experience(150))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "obtain_all_dyeable_warp_pipes"), existingFileHelper);

            AdvancementHolder TRAVEL_IN_CLEAR_PIPE = Advancement.Builder.advancement().parent(CONFIGURE_PIPES)
                    .display(new ItemStack(BlockRegistry.CLEAR_WARP_PIPE.get()),
                            Component.translatable("advancements.marioverse.travel_in_clear_pipe.title"),
                            Component.translatable("advancements.marioverse.travel_in_clear_pipe.description"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("travel_in_clear_pipe", EnterBlockTrigger.TriggerInstance.entersBlock(BlockRegistry.CLEAR_WARP_PIPE.get()))
                    .rewards(AdvancementRewards.Builder.experience(125))
                    .save(saver, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "travel_in_clear_pipe"), existingFileHelper);
        }
    }
}