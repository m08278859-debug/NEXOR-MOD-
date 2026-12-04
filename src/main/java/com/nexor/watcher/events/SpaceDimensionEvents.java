package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.SpaceNavigatorItem;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.SpaceCreatureEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class SpaceDimensionEvents {
    private static final int[] PLANET_X = {0, 500, 1000};
    private static final String[] PLANET_NAMES = {"АСТРА", "КРИОН", "ФЕРРУМ"};
    private SpaceDimensionEvents() {}

    public static void ensureSpaceWorld(ServerLevel level) {
        for (int i = 0; i < PLANET_X.length; i++) {
            BlockPos marker = new BlockPos(PLANET_X[i], 80, 0);
            level.getChunkAt(marker);
            if (!level.getBlockState(marker).is(Blocks.BEDROCK)) buildPlanet(level, i);
        }
    }

    private static void buildPlanet(ServerLevel level, int index) {
        int cx = PLANET_X[index], cy = 80, cz = 0;
        int radius = 20;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (distance > radius || distance < radius - 3) continue;
                    BlockPos pos = new BlockPos(cx + dx, cy + dy, cz + dz);
                    var block = index == 1 ? Blocks.PACKED_ICE
                        : index == 2 ? Blocks.RED_SANDSTONE
                        : (dy > 5 ? Blocks.MOSS_BLOCK : Blocks.END_STONE);
                    if (distance >= radius - 1) {
                        if (index == 1) block = Blocks.BLUE_ICE;
                        else if (index == 2) block = Blocks.RED_SAND;
                        else if (dy > 4) block = Blocks.MOSS_BLOCK;
                    }
                    level.setBlock(pos, block.defaultBlockState(), 3);
                }
            }
        }
        level.setBlock(new BlockPos(cx, cy, cz), Blocks.BEDROCK.defaultBlockState(), 3);
        // Landing pad and a small habitat marker on each world.
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
            level.setBlock(new BlockPos(cx + dx, 101, cz + dz),
                edge ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(cx, 102, cz), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx - 2, 102, cz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, 102, cz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, 102, cz + 2), com.nexor.watcher.block.ModBlocks.SPACE_STATION_COMPUTER.get().defaultBlockState(), 3);
        // Three relay satellites: solar wings, support frame and a repairable lightning-rod antenna.
        int sx = cx + 34, sy = 126, sz = 0;
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean frame = Math.abs(dx) == 3 || Math.abs(dz) == 2;
            level.setBlock(new BlockPos(sx + dx, sy, sz + dz),
                frame ? Blocks.IRON_BLOCK.defaultBlockState() : com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(sx, sy + 1, sz), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 3, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 4, sz), Blocks.END_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx - 5, sy, sz), com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx + 5, sy, sz), com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState(), 3);
    }

    @SubscribeEvent
    public static void onSpaceLifeAndAnomalies(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.serverLevel().dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION)) return;
        ServerLevel level = player.serverLevel();

        // Rare, harmless anomaly waves: a brief low-gravity pulse and visible spatial distortion.
        if (player.getRandom().nextInt(2400) == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 80, 0, true, false));
            level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(),
                42, 2.2D, 1.4D, 2.2D, 0.08D);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(),
                12, 1.4D, 1.0D, 1.4D, 0.015D);
            player.displayClientMessage(Component.literal("§d[NEXOR ANOMALY] §fПРОСТРАНСТВЕННАЯ ВОЛНА. ГРАВИТАЦИЯ ВРЕМЕННО ИЗМЕНЕНА."), false);
            level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                net.minecraft.sounds.SoundSource.AMBIENT, 0.7F, 0.65F);
        }

        // Two peaceful native space species appear occasionally near explored planet surfaces.
        if (player.getRandom().nextInt(1800) == 0
                && level.getEntitiesOfClass(SpaceCreatureEntity.class, player.getBoundingBox().inflate(48.0D)).size() < 4) {
            int dx = player.getRandom().nextBoolean() ? 1 : -1;
            int dz = player.getRandom().nextBoolean() ? 1 : -1;
            int x = player.getBlockX() + dx * (10 + player.getRandom().nextInt(8));
            int z = player.getBlockZ() + dz * (10 + player.getRandom().nextInt(8));
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            var type = player.getRandom().nextBoolean() ? ModEntities.VOID_DRIFTER.get() : ModEntities.CRYSTAL_MITE.get();
            SpaceCreatureEntity creature = type.create(level);
            if (creature != null && y > level.getMinBuildHeight()) {
                creature.moveTo(x + 0.5D, y + 0.1D, z + 0.5D, player.getRandom().nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(creature);
            }
        }
    }

    @SubscribeEvent
    public static void onSatelliteRelayRepair(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)
                || !level.dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION)) return;
        BlockPos pos = event.getPos();
        int index = -1;
        for (int i = 0; i < PLANET_X.length; i++) {
            BlockPos relay = new BlockPos(PLANET_X[i] + 34, 129, 0);
            if (pos.equals(relay) && level.getBlockState(pos).is(Blocks.LIGHTNING_ROD)) { index = i; break; }
        }
        if (index < 0) return;
        event.setCanceled(true);
        String key = "nexor_satellite_relay_" + index;
        if (player.getPersistentData().getBoolean(key)) {
            player.displayClientMessage(Component.literal("§b[NEXOR COMMS] §fРЕТРАНСЛЯТОР " + PLANET_NAMES[index] + " УЖЕ РАБОТАЕТ."), true);
            return;
        }
        if (countItem(player, net.minecraft.world.item.Items.COPPER_INGOT) < 3
                || countItem(player, net.minecraft.world.item.Items.REDSTONE) < 2) {
            player.displayClientMessage(Component.literal("§cНУЖНО ДЛЯ РЕМОНТА: 3 МЕДНЫХ СЛИТКА И 2 РЕДСТОУНА."), true);
            return;
        }
        consume(player, net.minecraft.world.item.Items.COPPER_INGOT, 3);
        consume(player, net.minecraft.world.item.Items.REDSTONE, 2);
        player.getPersistentData().putBoolean(key, true);
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
            net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.4F);
        player.displayClientMessage(Component.literal("§b[NEXOR COMMS] §fСИГНАЛ СПУТНИКА " + PLANET_NAMES[index] + " ВОССТАНОВЛЕН."), false);
        if (player.getPersistentData().getBoolean("nexor_satellite_relay_0")
                && player.getPersistentData().getBoolean("nexor_satellite_relay_1")
                && player.getPersistentData().getBoolean("nexor_satellite_relay_2")) {
            player.getPersistentData().putBoolean("nexor_satellite_network_online", true);
            player.displayClientMessage(Component.literal("§a§lСПУТНИКОВАЯ СЕТЬ NEXOR ВОССТАНОВЛЕНА. СВЯЗЬ МЕЖДУ ТРЕМЯ ПЛАНЕТАМИ УСТАНОВЛЕНА."), false);
            var advancement = player.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(NexorWatcher.MODID, "satellite_network"));
            if (advancement != null) player.getAdvancements().award(advancement, "network_online");
        }
    }

    private static int countItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        int found = 0;
        for (var stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        return found;
    }

    private static boolean consume(ServerPlayer player, net.minecraft.world.item.Item item, int amount) {
        int found = 0;
        for (var stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        if (found < amount) return false;
        int remaining = amount;
        for (var stack : player.getInventory().items) {
            if (remaining <= 0) break;
            if (!stack.is(item)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
        return true;
    }
}
