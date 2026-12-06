package com.nexor.watcher.item;

import net.minecraft.core.BlockPos;
import com.nexor.watcher.sound.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.nexor.watcher.item.SpaceNavigatorItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Handheld survey scanner for the exploration phase.
 * It samples a compact volume around the player and reports nearby resources.
 */
public final class OrbitalSurveyScannerItem extends Item {
    private static final String LAST_SCAN_KEY = "nexor_orbital_scanner_last";
    private static final String HAS_SCANNED_KEY = "nexor_orbital_scanner_used";
    private static final long SCAN_COOLDOWN = 400L;

    public OrbitalSurveyScannerItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.pass(stack);

        boolean inDeepSpace = serverPlayer.serverLevel().dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION);
        if (serverPlayer.getY() < 180.0D && !inDeepSpace) {
            serverPlayer.displayClientMessage(Component.literal("§cСКАНЕР РАБОТАЕТ ТОЛЬКО НА ОРБИТАЛЬНОЙ СТАНЦИИ ИЛИ НА ПЛАНЕТАХ ГЛУБОКОГО КОСМОСА."), true);
            return InteractionResultHolder.consume(stack);
        }

        long now = level.getGameTime();
        long last = serverPlayer.getPersistentData().getLong(LAST_SCAN_KEY);
        long remaining = SCAN_COOLDOWN - (now - last);
        if (serverPlayer.getPersistentData().getBoolean(HAS_SCANNED_KEY) && remaining > 0L) {
            serverPlayer.displayClientMessage(Component.literal("§eСКАНЕР ПЕРЕЗАРЯЖАЕТСЯ: "
                    + Math.max(1, (remaining + 19) / 20) + " сек."), true);
            return InteractionResultHolder.consume(stack);
        }

        serverPlayer.playSound(ModSounds.ORBITAL_SCAN.get(), 0.75F, 1.0F);

        int iron = 0;
        int copper = 0;
        int ice = 0;
        int water = 0;
        int machinery = 0;
        int amethyst = 0;
        int meteorite = 0;
        BlockPos origin = serverPlayer.blockPosition();
        for (int dx = -7; dx <= 7; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -7; dz <= 7; dz++) {
                    BlockState state = level.getBlockState(origin.offset(dx, dy, dz));
                    if (state.is(BlockTags.IRON_ORES) || state.is(Blocks.IRON_BLOCK) || state.is(Blocks.RAW_IRON_BLOCK)) iron++;
                    if (state.is(BlockTags.COPPER_ORES) || state.is(Blocks.COPPER_BLOCK) || state.is(Blocks.RAW_COPPER_BLOCK)) copper++;
                    if (state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)) ice++;
                    if (state.is(Blocks.AMETHYST_BLOCK)) amethyst++;
                    if (state.is(Blocks.BASALT) || state.is(Blocks.TUFF)
                            || state.is(Blocks.CALCITE) || state.is(Blocks.END_STONE)) meteorite++;
                    if (!state.getFluidState().isEmpty()) water++;
                    if (state.is(Blocks.REDSTONE_BLOCK) || state.is(Blocks.OBSERVER)
                            || state.is(Blocks.PISTON) || state.is(Blocks.IRON_BARS)) machinery++;
                }
            }
        }

        int oldMask = serverPlayer.getPersistentData().getInt("nexor_orbital_discovery_mask");
        int newMask = oldMask;
        if (iron > 0) newMask |= 1;
        if (copper > 0) newMask |= 2;
        if (amethyst > 0) newMask |= 4;
        if (ice > 0) newMask |= 8;
        int newlyFound = newMask & ~oldMask;
        if ((newlyFound & 1) != 0) grantSurveyLog(serverPlayer, "Железный метеорит");
        if ((newlyFound & 2) != 0) grantSurveyLog(serverPlayer, "Медный метеорит");
        if ((newlyFound & 4) != 0) grantSurveyLog(serverPlayer, "Кристаллический астероид");
        if ((newlyFound & 8) != 0) grantSurveyLog(serverPlayer, "Полярный ледяной астероид");
        serverPlayer.getPersistentData().putInt("nexor_orbital_discovery_mask", newMask);
        if (newMask == 15 && oldMask != 15) {
            var advancement = serverPlayer.getServer().getAdvancements().getAdvancement(
                    new ResourceLocation("nexorwatcher", "complete_orbital_survey"));
            if (advancement != null) serverPlayer.getAdvancements().award(advancement, "survey_complete");
            serverPlayer.displayClientMessage(Component.literal("§b§lОРБИТАЛЬНАЯ ЭКСПЕДИЦИЯ ЗАВЕРШЕНА! §fВсе четыре типа астероидов изучены."), false);
        }
        serverPlayer.getPersistentData().putLong(LAST_SCAN_KEY, now);
        serverPlayer.getPersistentData().putBoolean(HAS_SCANNED_KEY, true);
        serverPlayer.displayClientMessage(Component.literal("§b§lNEXOR — ГЕОЛОГИЧЕСКОЕ СКАНИРОВАНИЕ"), false);
        serverPlayer.displayClientMessage(Component.literal("§fЖелезо/железная руда: §e" + iron
                + " §8| §fМедь/медная руда: §6" + copper), false);
        serverPlayer.displayClientMessage(Component.literal("§fАметист: §d" + amethyst
                + " §8| §fМетеоритная порода: §7" + meteorite), false);
        serverPlayer.displayClientMessage(Component.literal("§fЛёд: §b" + ice
                + " §8| §fЖидкости: §3" + water + " §8| §fТех. конструкции: §a" + machinery), false);
        serverPlayer.displayClientMessage(Component.literal("§bНовые типы объектов: §f" + Integer.bitCount(newlyFound)
                + " §8| §fВсего открыто: §a" + Integer.bitCount(newMask) + "/4"), false);
        serverPlayer.displayClientMessage(Component.literal("§7Зона анализа: 15 × 7 × 15 блоков. Следующее сканирование через 20 секунд."), false);
        return InteractionResultHolder.consume(stack);
    }

    private static void grantSurveyLog(ServerPlayer player, String discovery) {
        ItemStack report = new ItemStack(ModItems.ORBITAL_DATA_LOG.get());
        report.setHoverName(Component.literal("§bОтчёт: " + discovery));
        if (!player.getInventory().add(report)) player.drop(report, false);
        player.displayClientMessage(Component.literal("§aНОВОЕ ОТКРЫТИЕ: §f" + discovery + " §7— данные сохранены."), false);
    }
}
