package com.nexor.watcher.ai;

import com.nexor.watcher.block.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Locale;

/**
 * Single offline knowledge module for the NEXOR laboratory terminal.
 * It answers from the mod's authored research archive and live local world data.
 */
public final class NexorLabAiModule {
    private NexorLabAiModule() {}

    public static String answer(String rawQuestion, BlockPos terminalPos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null)
            return "NEXOR LAB AI: НЕТ ДОСТУПА К ДАННЫМ ИГРОВОГО МИРА.";

        Level level = mc.level;
        BlockPos playerPos = mc.player.blockPosition();
        String q = rawQuestion.toLowerCase(Locale.ROOT);

        if (containsAny(q, "help", "помощ", "что умеешь", "команд")) {
            return "NEXOR LAB AI // СПРАВОЧНИК\n"
                + "Можно спрашивать обычным текстом о лаборатории, экспериментах и системах мода.\n"
                + "Примеры: «Что такое эксперимент 872?», «Что известно о параллельном измерении?», "
                + "«Как остановить утечку газа?», «Как открыть двери?», «Где я нахожусь?», "
                + "«Просканируй лабораторию».\n"
                + "Модуль работает автономно и использует встроенный архив и данные загруженного мира.";
        }

        if (containsAny(q, "подземн", "под земл", "секретн", "тайный бункер", "убежищ")) {
            BlockPos worldSpawn = level.getSharedSpawnPos();
            int labX = worldSpawn.getX() + 14;
            int labZ = worldSpawn.getZ();
            int surfaceY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, labX, labZ);
            BlockPos vault = new BlockPos(worldSpawn.getX() + 35, surfaceY - 17, worldSpawn.getZ() + 5);
            return "NEXOR LAB AI // ПОДЗЕМНЫЙ АРХИВ 872\\n"
                + "Координаты входа в шахту: X=" + (worldSpawn.getX() + 21)
                + " Y=" + surfaceY + " Z=" + (worldSpawn.getZ() + 5) + "\\n"
                + "Координаты подземного хранилища: X=" + vault.getX()
                + " Y=" + vault.getY() + " Z=" + vault.getZ() + "\\n"
                + "Вход расположен за служебной зоной лаборатории. Спуск по лестничной шахте.";
        }

        if (containsAny(q, "координат", "где я", "моя позиция", "позиция игрока", "where am i")) {
            return "NEXOR LAB AI // КООРДИНАТЫ\nИгрок: X=" + playerPos.getX()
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
            return "NEXOR LAB AI // СКАН СЕКТОРА (РАДИУС 16 БЛОКОВ)\n"
                + "Камеры наблюдения: " + cameras + "\n"
                + "Генераторы: " + generators + "\nГазовые трубы: " + pipes
                + "\nРетрансляторы: " + relays + "\nТерминалы: " + computers
                + "\nКоординаты узла: " + center.toShortString();
        }

        if (containsAny(q, "872", "инцидент", "эксперимент", "образец")) {
            return "АРХИВ // EXPERIMENT 872\n"
                + "Образец 872 связан с исследовательской программой по нестабильному биологическому агенту. "
                + "В архиве зарегистрированы признаки адаптации и нарушения протокола сдерживания.\n"
                + "После инцидента персоналу предписано не входить в сектор C в одиночку, "
                + "проверять вентиляционные каналы и не отключать аварийное питание.\n"
                + "Уровень достоверности: внутренняя сводка мода; полные лабораторные журналы засекречены.";
        }

        if (containsAny(q, "параллель", "измерени", "портал", "разлом", "реальност")) {
            return "АРХИВ // ПРОЕКТ ПАРАЛЛЕЛЬНОГО ИЗМЕРЕНИЯ\n"
                + "Приборы зарегистрировали сигнал, не соответствующий известным координатам текущего мира. "
                + "Исследователи обозначили источник как соседнее измерение.\n"
                + "Окно наблюдения нестабильно. Не пытайтесь отвечать на голоса, поступающие с другой стороны. "
                + "Любые выводы о природе сигнала требуют подтверждения экспериментальными журналами.";
        }

        if (containsAny(q, "газ", "утеч", "труба", "клапан")) {
            return "ТЕХНИЧЕСКИЙ ПРОТОКОЛ // ГАЗОВАЯ МАГИСТРАЛЬ\n"
                + "При обнаружении утечки сначала перекройте клапан специальным ключом. "
                + "Затем устраните неисправность: трубный ключ нужен для ослабленного соединения, "
                + "герметик — для трещины или коррозии. Не пытайтесь ремонтировать трубу до перекрытия газа.";
        }

        if (containsAny(q, "генератор", "энерги", "питани", "топлив")) {
            return "ТЕХНИЧЕСКИЙ ПРОТОКОЛ // ЭНЕРГОСИСТЕМА\n"
                + "Лабораторный генератор запускается при наличии топливного элемента. "
                + "После запуска он выдаёт сигнал для подключённых систем и автоматически отключается "
                + "по истечении рабочего цикла. Проверяйте топливо и ретрансляторы, если оборудование не отвечает.";
        }

        if (containsAny(q, "камера", "cctv", "наблюден")) {
            return "ТЕХНИЧЕСКИЙ ПРОТОКОЛ // CCTV\n"
                + "Камеры наблюдения должны быть подключены к сигнальной сети. "
                + "В терминале используйте команду «камеры», затем переключайте найденные узлы кнопками «Пред.» и «След.». "
                + "Текущая версия показывает состояние и координаты камеры, но не транслирует живое видео.";
        }

        if (containsAny(q, "двер", "ключ-карт", "пропуск", "доступ")) {
            return "ПРОТОКОЛ ДОСТУПА\n"
                + "Лабораторные двери используют уровни допуска. Синий уровень предназначен для служебных зон, "
                + "красный — для исследовательских секторов, чёрный — для особо закрытых объектов. "
                + "Если карта не подходит, требуется пропуск соответствующего уровня.";
        }

        if (containsAny(q, "вентиляц", "вентилят", "воздух")) {
            return "АРХИВ // ВЕНТИЛЯЦИОННЫЕ КАНАЛЫ\n"
                + "Вентиляционные шахты связывают технические помещения и отдельные сектора комплекса. "
                + "После инцидента 872 все сообщения о движении внутри каналов считаются потенциальной угрозой. "
                + "Перед входом проверьте ближайший сектор и не разделяйте группу.";
        }

        if (containsAny(q, "ракета", "орбит", "космос", "запуск")) {
            return "АРХИВ // ОРБИТАЛЬНЫЙ ПРОЕКТ\n"
                + "Пусковой комплекс требует собранного корпуса, двигателя, стабилизаторов и топливных элементов. "
                + "Для запуска также требуется физический ключ допуска. "
                + "Данные орбитального проекта хранятся отдельно от лабораторного журнала инцидента 872.";
        }

        if (containsAny(q, "наблюдател", "watcher", "смотрител")) {
            return "АРХИВ // НЕИДЕНТИФИЦИРОВАННЫЙ НАБЛЮДАТЕЛЬ\n"
                + "В журналах встречаются сообщения о сущности, обозначенной как WATCHER. "
                + "Её поведение не соответствует стандартным протоколам охраны комплекса. "
                + "Не приближайтесь для визуальной идентификации; при обнаружении следуйте аварийному протоколу.";
        }

        return "NEXOR LAB AI // ЗАПРОС НЕ НАЙДЕН В АРХИВЕ\n"
            + "Я специализируюсь на лаборатории, экспериментах и оборудовании этого мода. "
            + "Попробуйте уточнить тему: эксперимент 872, параллельное измерение, газовая система, "
            + "генератор, камеры, двери, вентиляция или координаты. "
            + "Я не буду придумывать сведения, которых нет в исследовательском архиве.";
    }

    private static boolean containsAny(String text, String... values) {
        for (String value : values) if (text.contains(value)) return true;
        return false;
    }
}
