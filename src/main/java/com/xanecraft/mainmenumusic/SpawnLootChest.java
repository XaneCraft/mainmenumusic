
package com.xanecraft.mainmenumusic;

import com.mojang.logging.LogUtils;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "mainmenumusic")
public class SpawnLootChest {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String CLAIM_TAG =
            "mainmenumusic_spawn_loot_claimed";

    private static final String COMPASS_TAG =
            "mainmenumusic_spawn_compass_given";

    private static final Item[] RANDOM_ARMOR = {
            Items.DIAMOND_HELMET,
            Items.DIAMOND_CHESTPLATE,
            Items.DIAMOND_LEGGINGS,
            Items.DIAMOND_BOOTS
    };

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
        BlockPos below = position.below();

        if (level.getBlockState(below).is(Blocks.CHEST)) {
            return below;
        }

        return position;
    }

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

    // Give each player a Spawn Chest Compass when they join.
    @SubscribeEvent
    public static void onPlayerLogin(
            PlayerEvent.PlayerLoggedInEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        if (player.getPersistentData().getBooleanOr(
                COMPASS_TAG, false)) {
            return;
        }

        BlockPos chestPosition = getChestPosition(level);

        ItemStack compass = new ItemStack(Items.COMPASS);

        compass.set(
                DataComponents.LODESTONE_TRACKER,
                new LodestoneTracker(
                        Optional.of(
                                GlobalPos.of(
                                        level.dimension(),
                                        chestPosition
                                )
                        ),
                        false
                )
        );

        compass.set(
                DataComponents.CUSTOM_NAME,
                Component.literal("Spawn Chest Compass")
        );

        player.getInventory().placeItemBackInInventory(compass);

        player.getPersistentData().putBoolean(COMPASS_TAG, true);

        player.sendSystemMessage(
                Component.literal(
                        "You received a Spawn Chest Compass!"
                )
        );
    }

    @SubscribeEvent
    public static void onChestRightClick(
            PlayerInteractEvent.RightClickBlock event) {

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

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (player.getPersistentData().getBooleanOr(
                CLAIM_TAG, false)) {

            player.sendSystemMessage(
                    Component.literal(
                            "You have already claimed your spawn rewards!"
                    )
            );

            return;
        }

        player.getPersistentData().putBoolean(CLAIM_TAG, true);

        player.getInventory().placeItemBackInInventory(
                new ItemStack(Items.DIAMOND_SWORD)
        );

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
