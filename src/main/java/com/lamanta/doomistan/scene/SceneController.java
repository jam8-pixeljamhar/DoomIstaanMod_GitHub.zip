package com.lamanta.doomistan.scene;

import com.lamanta.doomistan.DoomIstanMod;
import com.lamanta.doomistan.entity.DoomEntity;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.*;

public final class SceneController {
    private static final Map<UUID, Integer> SCENES = new HashMap<>();
    private static final Map<UUID, List<BlockSnapshot>> SNAPSHOTS = new HashMap<>();
    private static final Map<UUID, UUID> DOOM_ENTITIES = new HashMap<>();
    private static final Map<UUID, Integer> TICKS = new HashMap<>();

    private SceneController() {}

    public static void registerCommands() {
        MinecraftForge.EVENT_BUS.register(SceneController.class);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("doom")
                .then(Commands.literal("scene").then(Commands.literal("1")
                        .executes(ctx -> startHook(ctx.getSource().getPlayerOrException()))))
                .then(Commands.literal("next").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    return startHook(player);
                }))
                .then(Commands.literal("reset").executes(ctx -> reset(player(ctx.getSource().getPlayerOrException())))));
    }

    private static ServerPlayer player(ServerPlayer p) { return p; }

    private static int startHook(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        UUID id = player.getUUID();
        reset(player);
        SCENES.put(id, 1);
        TICKS.put(id, 0);
        BlockPos origin = player.blockPosition();
        // Hook staging area: house footprint is left intact; only roof blocks are snapshotted/removed.
        // For this first pass the mod builds a small cinematic house if the area is clear.
        BlockPos base = origin.offset(3, 0, 0);
        buildHookHouse(level, base, id);
        player.teleportTo(level, base.getX() + 3.5, base.getY() + 1, base.getZ() - 0.5, 0.0F, 0.0F);
        player.sendSystemMessage(Component.literal("§6[DOOM-ISTAAN] §fScene 1: Hook started."));
        player.sendSystemMessage(Component.literal("§eAap: §fDoston, 47 din! Poore 47 din laga kar ye ghar banaya hai. Ab is duniya mein koi takat ise hila nahi sakti."));
        return 1;
    }

    private static void buildHookHouse(ServerLevel level, BlockPos base, UUID id) {
        List<BlockSnapshot> saved = SNAPSHOTS.computeIfAbsent(id, k -> new ArrayList<>());
        // Clear a compact 9x9x6 staging volume, preserving every original block for reset.
        for (int x = -1; x <= 7; x++) for (int y = 0; y <= 6; y++) for (int z = -1; z <= 8; z++) {
            BlockPos p = base.offset(x, y, z);
            saved.add(new BlockSnapshot(p, level.getBlockState(p)));
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        // 7x7 oak-and-stone comedy-video house.
        for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++) {
            level.setBlock(base.offset(x, 0, z), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            if (x == 0 || x == 6 || z == 0 || z == 6) {
                for (int y = 1; y <= 3; y++)
                    level.setBlock(base.offset(x, y, z), Blocks.OAK_PLANKS.defaultBlockState(), 3);
            }
        }
        for (int y = 1; y <= 2; y++) level.setBlock(base.offset(3, y, 0), Blocks.AIR.defaultBlockState(), 3);
        for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++)
            if (x == 0 || x == 6 || z == 0 || z == 6)
                level.setBlock(base.offset(x, 4, z), Blocks.SPRUCE_STAIRS.defaultBlockState(), 3);
        for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++)
            level.setBlock(base.offset(x, 5, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
        level.setBlock(base.offset(2, 1, 0), Blocks.OAK_DOOR.defaultBlockState(), 3);
    }

    private static int reset(ServerPlayer player) {
        UUID id = player.getUUID();
        ServerLevel level = player.serverLevel();
        List<BlockSnapshot> saved = SNAPSHOTS.remove(id);
        if (saved != null) {
            for (BlockSnapshot s : saved) level.setBlock(s.pos(), s.state(), 3);
        }
        UUID doomId = DOOM_ENTITIES.remove(id);
        if (doomId != null) {
            Entity e = level.getEntity(doomId);
            if (e != null) e.discard();
        }
        SCENES.remove(id);
        TICKS.remove(id);
        player.sendSystemMessage(Component.literal("§a[DOOM-ISTAAN] Reset complete."));
        return 1;
    }

    private record BlockSnapshot(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {}
}
