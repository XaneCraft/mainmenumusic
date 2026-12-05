
package com.xanecraft.mainmenumusic;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "mainmenumusic")
public class SpawnLootChest {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String CLAIM_TAG =
            "mainmenumusic_spawn_loot_claimed";

    private static final Item[] RANDOM_ARMOR = {
            Items.DIAMOND_HELMET,
            Items.DIAMOND_CHESTPLATE,
            Items.DIAMOND_LEGGINGS,
            Items.DIAMOND_BOOTS
    };

    // Find the chest three blocks east of world spawn.
    private static BlockPos getChestPosition(ServerLevel level) {

        BlockPos spawn = level.getRespawnData()
                .globalPos()
                .pos();

        int x = spawn.getX() + 3;
        int z = spawn.getZ();

        int y = level.getHeight(
                Heightmap.Types.MOTION_BLOCKING,
                x,
                z
        );

        BlockPos position = new BlockPos(x, y, z);

        // The height calculation can return one block above
        // the chest after it has already been placed.
        // Check below and return the actual chest position.
        BlockPos below = position.below();

        if (level.getBlockState(below).is(Blocks.CHEST)) {
            return below;
        }

        return position;
    }

    // Place the chest when the world starts.
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {

        ServerLevel level = event.getServer().overworld();

        BlockPos chestPosition = getChestPosition(level);

        if (level.getBlockState(chestPosition).isAir()) {

            level.setBlockAndUpdate(
                    chestPosition,
                    Blocks.CHEST.defaultBlockState()
            );

            LOGGER.info(
                    "MainMenuMusic loot chest placed at {}",
                    chestPosition
            );

        } else if (!level.getBlockState(chestPosition).is(Blocks.CHEST)) {

            LOGGER.warn(
                    "Could not place loot chest: location occupied at {}",
                    chestPosition
            );
        }
    }

    // Give each player their own rewards when they right-click.
    @SubscribeEvent
    public static void onChestRightClick(
            PlayerInteractEvent.RightClickBlock event
    ) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        BlockPos chestPosition = getChestPosition(level);

        if (!event.getPos().equals(chestPosition)) {
            return;
        }

        if (!level.getBlockState(chestPosition).is(Blocks.CHEST)) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Stop the normal shared chest inventory from opening.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        // Check whether this player already claimed rewards.
        if (player.getPersistentData().getBooleanOr(CLAIM_TAG, false)) {

            player.sendSystemMessage(
                    Component.literal(
                            "You have already claimed your spawn rewards!"
                    )
            );

            return;
        }

        // Save this player's claim.
        player.getPersistentData().putBoolean(CLAIM_TAG, true);

        // Give one diamond sword.
        player.getInventory().placeItemBackInInventory(
                new ItemStack(Items.DIAMOND_SWORD)
        );

        // Choose exactly one random diamond armor piece.
        Item randomArmor = RANDOM_ARMOR[
                level.getRandom().nextInt(RANDOM_ARMOR.length)
        ];

        player.getInventory().placeItemBackInInventory(
                new ItemStack(randomArmor)
        );

        player.sendSystemMessage(
                Component.literal(
                        "You received a diamond sword and "
                                + "a random piece of diamond armor!"
                )
        );
    }
}
