package com.nexor.watcher.ai;

import com.nexor.watcher.block.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Locale;

public final class NexorLabAiModule {
    private NexorLabAiModule() {}

    public static String answer(String rawQuestion, BlockPos terminalPos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return "NEXOR LAB CORE: НЕТ ДАННЫХ ОБ ИГРОВОМ МИРЕ.";
        Level level = mc.level;
        BlockPos playerPos = mc.player.blockPosition();
        String q = rawQuestion.toLowerCase(Locale.ROOT);

        if (containsAny(q, "координат", "где я", "моя позиция", "позиция игрока", "where am i")) {
            return "NEXOR LAB CORE // КООРДИНАТЫ\nИгрок: X=" + playerPos.getX()
                + " Y=" + playerPos.getY() + " Z=" + playerPos.getZ()
                + "\nТерминал: " + (terminalPos == null ? "не определён" : terminalPos.toShortString())
                + "\nИзмерение: " + level.dimension().location();
        }
        if (containsAny(q, "скан", "объект", "лаборатор", "состояни", "систем", "status", "статус")) {
            int cameras = 0, generators = 0, pipes = 0, relays = 0, computers = 0;
            BlockPos center = terminalPos == null ? playerPos : terminalPos;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-16, -8, -16), center.offset(16, 8, 16))) {
                if (!level.hasChunkAt(p)) continue;
                var state = level.getBlockState(p);
                if (state.is(ModBlocks.SECURITY_CAMERA.get())) cameras++;
                if (state.is(ModBlocks.LAB_GENERATOR.get())) generators++;
                if (state.is(ModBlocks.GAS_PIPE.get())) pipes++;
                if (state.is(ModBlocks.SIGNAL_RELAY.get())) relays++;
                if (state.is(ModBlocks.LOCATION_COMPUTER.get())) computers++;
            }
            return "NEXOR LAB CORE // СКАН СЕКТОРА (РАДИУС 16 БЛОКОВ)\n"
                + "Камеры наблюдения: " + cameras + "\n"
                + "Лабораторные генераторы: " + generators + "\n"
                + "Газовые трубы: " + pipes + "\n"
                + "Ретрансляторы сигнала: " + relays + "\n"
                + "Терминалы: " + computers + "\n"
                + "Координаты узла: " + center.toShortString();
        }
        if (containsAny(q, "камера", "cctv", "наблюден")) {
            return "NEXOR LAB CORE: МОДУЛЬ КАМЕР РАБОТАЕТ ЧЕРЕЗ ПАНЕЛЬ CCTV. ВВЕДИТЕ CAMERAS ИЛИ КОМАНДУ «КАМЕРЫ» ДЛЯ СПИСКА УЗЛОВ. ТЕКУЩАЯ ПОЗИЦИЯ: "
                + playerPos.toShortString();
        }
        if (containsAny(q, "помощ", "help", "что умеешь")) {
            return "NEXOR LAB CORE — КОМАНДЫ:\n«координаты» — позиция игрока и терминала\n«скан лаборатории» — подсчёт систем рядом\n«камеры» — справка по CCTV\n«статус» — сводка доступных блоков.";
        }
        return null;
    }

    private static boolean containsAny(String text, String... values) {
        for (String value : values) if (text.contains(value)) return true;
        return false;
    }
}
