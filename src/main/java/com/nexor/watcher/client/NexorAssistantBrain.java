package com.nexor.watcher.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Locale;

/**
 * Offline in-game assistant. It uses the facility's local database and world data;
 * it does not send player messages to an external service.
 */
public final class NexorAssistantBrain {
    private NexorAssistantBrain() {}

    public static String answer(String prompt, Level level, BlockPos terminalPos) {
        String q = prompt == null ? "" : prompt.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) return "ВВЕДИТЕ ЗАПРОС. Я МОГУ ИСКАТЬ ДАННЫЕ О ЛАБОРАТОРИИ, ОБЪЕКТЕ 872, ПИТАНИИ И СВЯЗИ.";
        if (containsAny(q, "координат", "где лаборатор", "местонахождени", "найти лаборатор")) {
            if (level == null) return "НЕТ СВЯЗИ С ДАННЫМИ МИРА. ПОДКЛЮЧИТЕСЬ К ТЕРМИНАЛУ ЛАБОРАТОРИИ.";
            BlockPos spawn = level.getSharedSpawnPos();
            int x = spawn.getX() + 14;
            int z = spawn.getZ();
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 6;
            return "АРХИВ ОБЪЕКТОВ: ПЕРВАЯ ИССЛЕДОВАТЕЛЬСКАЯ ЛАБОРАТОРИЯ\nКООРДИНАТЫ: X " + x + " / Y " + y + " / Z " + z
                + "\nМЕТКА: СЕКТОР 872. ДАННЫЕ СООТВЕТСТВУЮТ БАЗОВОМУ КОМПЛЕКСУ.";
        }
        if (containsAny(q, "872", "смотрител", "монстр", "существ")) {
            return "ОБЪЕКТ 872: УРОВЕНЬ УГРОЗЫ — КРИТИЧЕСКИЙ. НОЧЬЮ ОН ПЕРЕХОДИТ В РЕЖИМ ОХОТЫ. НЕ ПОЛАГАЙТЕСЬ НА ЗАПЕРТЫЕ ДВЕРИ. ПРИ ПОТЕРЕ КОНТАКТА ПРОВЕРЯЙТЕ КОРИДОРЫ И ВЕНТИЛЯЦИЮ.";
        }
        if (containsAny(q, "питан", "энерг", "генератор", "электр")) {
            return "СИСТЕМА ПИТАНИЯ: ОСНОВНАЯ ЛИНИЯ ПИТАНИЯ ЛАБОРАТОРИИ И РЕЗЕРВНЫЙ ГЕНЕРАТОР РАБОТАЮТ РАЗДЕЛЬНО. ПРОВЕРЬТЕ АВАРИЙНЫЕ ПАНЕЛИ, ПРЕДОХРАНИТЕЛИ И КАБЕЛЬНЫЕ СОЕДИНЕНИЯ.";
        }
        if (containsAny(q, "связ", "сигнал", "антенн", "сеть", "подключ")) {
            return "СЕТЬ NEXOR: ДЛЯ УСТОЙЧИВОЙ СВЯЗИ НУЖНЫ ПИТАНИЕ ТЕРМИНАЛА И ЦЕЛОСТНОСТЬ СИГНАЛЬНОЙ ЛИНИИ. ПРИ ПОМЕХАХ ПРОВЕРЬТЕ КАБЕЛЬ, РЕТРАНСЛЯТОР И БЛИЖАЙШИЙ УЗЕЛ СВЯЗИ.";
        }
        if (containsAny(q, "ракета", "орбит", "космос", "спутник")) {
            return "АРХИВ ORBITAL PROJECT: РАКЕТА ТРЕБУЕТ КОРПУС, ДВИГАТЕЛЬ, СТАБИЛИЗАТОРЫ, ТОПЛИВНЫЕ ЭЛЕМЕНТЫ И КЛЮЧ АВТОРИЗАЦИИ. КЛЮЧ ХРАНИТСЯ В ПОДЗЕМНОМ ХРАНИЛИЩЕ.";
        }
        if (containsAny(q, "двер", "доступ", "ключ")) {
            return "СИСТЕМА ДОСТУПА: СИНИЕ МАРКИРОВКИ — СЛУЖЕБНЫЕ ЗОНЫ; КРАСНЫЕ — ЛАБОРАТОРИИ ВЫСОКОЙ БЕЗОПАСНОСТИ; ЧЁРНЫЕ — УПРАВЛЕНИЕ ОРБИТАЛЬНЫМ ПРОЕКТОМ.";
        }
        if (containsAny(q, "привет", "кто ты", "как тебя зовут")) {
            return "NEXOR ASSISTANT ONLINE. Я ЛОКАЛЬНЫЙ ИССЛЕДОВАТЕЛЬСКИЙ ИНТЕЛЛЕКТ КОМПЛЕКСА. ЗАДАВАЙТЕ ВОПРОСЫ ПО БАЗЕ ДАННЫХ.";
        }
        return "ЗАПРОС ПОЛУЧЕН, НО В ЛОКАЛЬНОЙ БАЗЕ НЕТ ТОЧНОГО СОВПАДЕНИЯ. УТОЧНИТЕ ТЕМУ: ЛАБОРАТОРИЯ, КООРДИНАТЫ, ОБЪЕКТ 872, ПИТАНИЕ, СВЯЗЬ ИЛИ ОРБИТАЛЬНЫЙ ПРОЕКТ.";
    }

    private static boolean containsAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }
}