package com.nexor.watcher.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import com.nexor.watcher.block.ModBlocks;

public class StationKitItem extends Item {
    private static final int REQUIRED_HULL = 24;
    private static final int REQUIRED_SOLAR = 4;

    public StationKitItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack kit = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(kit);
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.fail(kit);
        }

        if (level.dimension() != Level.OVERWORLD) {
            serverPlayer.sendSystemMessage(Component.literal("§cОРБИТАЛЬНЫЙ МОДУЛЬ МОЖНО РАЗВЕРНУТЬ ТОЛЬКО В ОСНОВНОЙ РЕАЛЬНОСТИ."));
            return InteractionResultHolder.fail(kit);
        }
        if (serverPlayer.getY() < 180.0D
                || serverPlayer.getPersistentData().getInt("nexor_space_program_stage") < 3) {
            serverPlayer.sendSystemMessage(Component.literal("§cКОМПЛЕКТ ДОСТУПЕН ТОЛЬКО ПОСЛЕ ВЫХОДА НА ОРБИТУ."));
            return InteractionResultHolder.fail(kit);
        }
        if (serverPlayer.getPersistentData().getBoolean("nexor_kit_station_built")) {
            serverPlayer.sendSystemMessage(Component.literal("§eОРБИТАЛЬНЫЙ АВАНПОСТ УЖЕ РАЗВЁРНУТ. Используй его терминал возврата."));
            return InteractionResultHolder.fail(kit);
        }

        if (!level.canSeeSky(player.blockPosition())) {
            serverPlayer.sendSystemMessage(Component.literal("§cВыйди на открытую площадку станции, чтобы развернуть модуль."));
            return InteractionResultHolder.fail(kit);
        }

        if (count(serverPlayer, ModItems.STATION_CORE.get()) < 1
                || count(serverPlayer, ModItems.SOLAR_PANEL.get()) < REQUIRED_SOLAR
                || count(serverPlayer, ModItems.STATION_HULL.get()) < REQUIRED_HULL) {
            serverPlayer.sendSystemMessage(Component.literal("§cНЕ ХВАТАЕТ ДЕТАЛЕЙ: 1 ЯДРО, 4 СОЛНЕЧНЫЕ ПАНЕЛИ, 24 СЕКЦИИ КОРПУСА."));
            return InteractionResultHolder.fail(kit);
        }

        int y = player.getBlockY() - 1;
        if (y < level.getMinBuildHeight() || y + 12 >= level.getMaxBuildHeight()) {
            serverPlayer.sendSystemMessage(Component.literal("§cНедостаточно высоты для орбитального модуля."));
            return InteractionResultHolder.fail(kit);
        }

        // Build a separate outpost nearby at the same orbital altitude and load its chunk.
        BlockPos center = new BlockPos(player.getBlockX() + 32, y, player.getBlockZ() + 32);
        serverLevel.getChunkAt(center);

        // Main pressure-deck footprint.
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean rim = Math.abs(dx) == 6 || Math.abs(dz) == 6;
                serverLevel.setBlock(center.offset(dx, 0, dz),
                    rim ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
            }
        }

        // Central habitat module with a visible airlock opening.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 2;
                for (int dy = 1; dy <= 4; dy++) {
                    if (!wall || (dz == 2 && dx == 0 && dy <= 2)) continue;
                    serverLevel.setBlock(center.offset(dx, dy, dz),
                        dy == 4 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.TINTED_GLASS.defaultBlockState(), 3);
                }
            }
        }

        // Pressure-sealed roof: the habitat must count as a safe oxygen zone.
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++)
            serverLevel.setBlock(center.offset(dx, 5, dz),
                (dx == 0 && dz == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState(), 3);

        // Reinforced observation window and interior equipment.
        serverLevel.setBlock(center.offset(0, 2, -2), Blocks.GLASS.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(0, 1, -1), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(1, 1, -1), Blocks.BARREL.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(-1, 1, -1), Blocks.LANTERN.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(2, 1, 1), Blocks.LECTERN.defaultBlockState(), 3);

        // Expand the outpost into a small functional orbital base: command wing to the
        // north and crew/medical wing to the south, joined to the central habitat.
        for (int dx = -15; dx <= 15; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                if (Math.abs(dx) > 6 || Math.abs(dz) > 6)
                    serverLevel.setBlock(center.offset(dx, 0, dz),
                        (Math.abs(dx) == 15 || Math.abs(dz) == 12)
                            ? Blocks.IRON_BLOCK.defaultBlockState()
                            : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
            }
        }

        // Pressurised command wing (north). Two-block doorway faces the central habitat.
        for (int dx = -4; dx <= 4; dx++) for (int dz = -12; dz <= -6; dz++) {
            boolean wall = Math.abs(dx) == 4 || dz == -12 || dz == -6;
            if (!wall) continue;
            for (int dy = 1; dy <= 4; dy++) {
                if (dz == -6 && dx == 0 && dy <= 2) continue;
                serverLevel.setBlock(center.offset(dx, dy, dz),
                    dy == 4 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
        }
        for (int dx = -4; dx <= 4; dx++) for (int dz = -12; dz <= -6; dz++)
            serverLevel.setBlock(center.offset(dx, 5, dz),
                (dx == 0 && dz == -9) ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(0, 1, -10), ModBlocks.SPACE_STATION_COMPUTER.get().defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(-2, 1, -10), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(2, 1, -10), Blocks.BARREL.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(0, 1, -8), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(-3, 2, -9), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(3, 2, -9), Blocks.SEA_LANTERN.defaultBlockState(), 3);

        // Crew and medical wing (south), with beds, storage and a recovery station.
        for (int dx = -4; dx <= 4; dx++) for (int dz = 6; dz <= 12; dz++) {
            boolean wall = Math.abs(dx) == 4 || dz == 6 || dz == 12;
            if (!wall) continue;
            for (int dy = 1; dy <= 4; dy++) {
                if (dz == 6 && dx == 0 && dy <= 2) continue;
                serverLevel.setBlock(center.offset(dx, dy, dz),
                    dy == 4 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
        }
        for (int dx = -4; dx <= 4; dx++) for (int dz = 6; dz <= 12; dz++)
            serverLevel.setBlock(center.offset(dx, 5, dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(-2, 1, 9), Blocks.WHITE_BED.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(2, 1, 9), Blocks.WHITE_BED.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(-2, 1, 11), Blocks.BARREL.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(2, 1, 11), Blocks.BREWING_STAND.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(0, 1, 11), Blocks.CHEST.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(-3, 2, 9), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(3, 2, 9), Blocks.SEA_LANTERN.defaultBlockState(), 3);

        // Corridors connect both wings to the original airlock without leaving gaps.
        for (int dz = -6; dz <= 6; dz++) {
            if (dz < -2 || dz > 2) continue;
            serverLevel.setBlock(center.offset(0, 0, dz), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        }
        for (int dz = -6; dz <= -3; dz++) for (int dx = -1; dx <= 1; dx++)
            serverLevel.setBlock(center.offset(dx, 0, dz), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        for (int dz = 3; dz <= 6; dz++) for (int dx = -1; dx <= 1; dx++)
            serverLevel.setBlock(center.offset(dx, 0, dz), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);

        // Fixed orbital relay beacons: deliberately stationary, with no orbit animation.
        for (int[] relay : new int[][]{{-14, -10}, {14, -10}, {-14, 10}, {14, 10}}) {
            BlockPos relayBase = center.offset(relay[0], 1, relay[1]);
            serverLevel.setBlock(relayBase, Blocks.IRON_BLOCK.defaultBlockState(), 3);
            serverLevel.setBlock(relayBase.above(), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
            serverLevel.setBlock(relayBase.above(2), Blocks.END_ROD.defaultBlockState(), 3);
            serverLevel.setBlock(relayBase.east(), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        // Four deployable solar wings with reinforced outer rails.
        for (int side : new int[]{-1, 1}) {
            for (int offset = -2; offset <= 2; offset++) {
                for (int distance = 8; distance <= 12; distance++) {
                    boolean frame = distance == 8 || distance == 12 || offset == -2 || offset == 2;
                    var wingBlock = frame ? Blocks.IRON_BLOCK.defaultBlockState()
                        : ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState();
                    serverLevel.setBlock(center.offset(side * distance, 0, offset), wingBlock, 3);
                    serverLevel.setBlock(center.offset(offset, 0, side * distance), wingBlock, 3);
                }
            }
        }
        // Docking collar, antenna mast and external service lights make the station readable
        // as a constructed orbital facility rather than a free-floating glass box.
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
            int ring = dx * dx + dz * dz;
            if (ring >= 49 && ring <= 64)
                serverLevel.setBlock(center.offset(dx, 0, dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        // Antenna mast is mounted above the pressure roof, never through the habitat interior.
        serverLevel.setBlock(center.offset(-2, 1, 0), Blocks.BEACON.defaultBlockState(), 3);
        for (int dy = 7; dy <= 10; dy++)
            serverLevel.setBlock(center.offset(0, dy, 0), Blocks.IRON_BARS.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(0, 6, 0), Blocks.END_ROD.defaultBlockState(), 3);
        serverLevel.setBlock(center.offset(0, 11, 0), Blocks.END_ROD.defaultBlockState(), 3);
        for (int side : new int[]{-1, 1}) {
            serverLevel.setBlock(center.offset(side * 7, 1, 0), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            serverLevel.setBlock(center.offset(side * 7, 2, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        if (!serverPlayer.getAbilities().instabuild) {
            consume(serverPlayer, ModItems.STATION_CORE.get(), 1);
            consume(serverPlayer, ModItems.SOLAR_PANEL.get(), REQUIRED_SOLAR);
            consume(serverPlayer, ModItems.STATION_HULL.get(), REQUIRED_HULL);
        }
        serverPlayer.getPersistentData().putBoolean("nexor_kit_station_built", true);
        serverPlayer.getPersistentData().putInt("nexor_kit_station_x", center.getX());
        serverPlayer.getPersistentData().putInt("nexor_kit_station_y", center.getY());
        serverPlayer.getPersistentData().putInt("nexor_kit_station_z", center.getZ());
        serverPlayer.teleportTo(serverLevel, center.getX() + 0.5D, center.getY() + 1.1D, center.getZ() + 0.5D,
                serverPlayer.getYRot(), serverPlayer.getXRot());
        serverPlayer.sendSystemMessage(Component.literal("§b§lNEXOR ORBITAL OUTPOST"));
        serverPlayer.sendSystemMessage(Component.literal("§fВторой модуль собран на высоте " + y + ". Терминал на кафедре вернёт тебя на космодром."));
        if (!serverPlayer.getAbilities().instabuild) kit.shrink(1);
        return InteractionResultHolder.consume(kit);
    }

    private static int count(ServerPlayer player, Item item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static boolean consume(ServerPlayer player, Item item, int amount) {
        if (count(player, item) < amount) return false;
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) break;
            if (!stack.is(item)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
        return remaining == 0;
    }
}
