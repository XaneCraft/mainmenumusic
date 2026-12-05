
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
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

@Mod("mainmenumusic")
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

    // Find a position three blocks away from world spawn.
    private static BlockPos getChestPosition(ServerLevel level) {
        BlockPos spawn = level.getSharedSpawnPos();

        int x = spawn.getX() + 3;
        int z = spawn.getZ();

        int y = level.getHeight(
                Heightmap.Types.MOTION_BLOCKING,
                x,
                z
        );

        return new BlockPos(x, y, z);
    }

    // Place the chest when the server starts.
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {

        ServerLevel level = event.getServer().overworld();

        BlockPos chestPosition = getChestPosition(level);

        if (level.getBlockState(chestPosition).isAir()) {

            level.setBlockAndUpdate(
                    chestPosition,
                    Blocks.CHEST.defaultBlockState()
            );

            LOGGER.info("MainMenuMusic spawn loot chest placed at {}",
                    chestPosition);

        } else if (!level.getBlockState(chestPosition).is(Blocks.CHEST)) {

            LOGGER.warn(
                    "Could not place MainMenuMusic loot chest: spawn location is occupied at {}",
                    chestPosition
            );
        }
    }

    // Give each player their own rewards when they click the chest.
    @SubscribeEvent
    public static void onChestRightClick(
            PlayerInteractEvent.RightClickBlock event
    ) {

        // Only give rewards on the server.
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        BlockPos chestPosition = getChestPosition(level);

        // Only respond to clicks on our spawn chest.
        if (!event.getPos().equals(chestPosition)) {
            return;
        }

        if (!level.getBlockState(chestPosition).is(Blocks.CHEST)) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Prevent the normal shared chest inventory from opening.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        // Check whether this player already claimed their rewards.
        if (player.getTags().contains(CLAIM_TAG)) {

            player.sendSystemMessage(
                    Component.literal(
                            "You have already claimed your spawn rewards!"
                    )
            );

            return;
        }

        // Mark this player as having claimed their rewards.
        player.addTag(CLAIM_TAG);

        // Give the player one diamond sword.
        player.getInventory().placeItemBackInInventory(
                new ItemStack(Items.DIAMOND_SWORD)
        );

        // Choose one random diamond armor piece.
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
