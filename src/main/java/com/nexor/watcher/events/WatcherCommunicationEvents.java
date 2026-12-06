package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.WatcherEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class WatcherCommunicationEvents {
    private static final String NEXT_MESSAGE = "nexor_watcher_next_message";
    private static final String LAST_CIPHER = "nexor_watcher_last_cipher";
    private static final String PREFIX = "!watcher";
    private WatcherCommunicationEvents() {}

    @SubscribeEvent
    public static void onPlayerChat(ServerChatEvent event) {
        String raw = event.getRawText();
        if (raw == null || !raw.regionMatches(true, 0, PREFIX, 0, PREFIX.length())) return;
        if (raw.length() > PREFIX.length() && !Character.isWhitespace(raw.charAt(PREFIX.length()))) return;

        event.setCanceled(true);
        ServerPlayer player = event.getPlayer();
        String message = raw.substring(PREFIX.length()).trim();
        if (message.isEmpty()) {
            player.sendSystemMessage(Component.literal("§8[THE WATCHER] §7Напиши: §f!watcher <сообщение>"));
            return;
        }
        if (message.length() > 160) message = message.substring(0, 160);
        String reply = makeReply(message);
        WatcherCipher.Type cipher = nextCipher(player);
        sendEncrypted(player, reply, cipher);
        player.getPersistentData().putLong(NEXT_MESSAGE,
            player.serverLevel().getGameTime() + 20L * (360L + player.getRandom().nextInt(361)));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isSpectator() || player.level().dimension() != Level.OVERWORLD) return;
        long now = player.serverLevel().getGameTime();
        var data = player.getPersistentData();
        if (!data.contains(NEXT_MESSAGE)) {
            data.putLong(NEXT_MESSAGE, now + 20L * (240L + player.getRandom().nextInt(241)));
            return;
        }
        if (now < data.getLong(NEXT_MESSAGE)) return;

        boolean night = player.serverLevel().getDayTime() % 24000L >= 13000L
            && player.serverLevel().getDayTime() % 24000L < 23000L;
        boolean watcherNearby = player.serverLevel().getEntitiesOfClass(WatcherEntity.class,
            player.getBoundingBox().inflate(64.0D)).stream().anyMatch(Entity::isAlive);
        if (night || watcherNearby || player.getRandom().nextFloat() < 0.22F) {
            String[] messages = {
                "Я вижу, как ты ищешь выход.",
                "Не оборачивайся. Пока что.",
                "Ты думаешь, что лаборатория пуста?",
                "Мне нравится, когда ты задаёшь вопросы.",
                "Мы уже встречались. Ты просто не помнишь.",
                "Некоторые двери лучше оставить закрытыми.",
                "Я запомнил твой путь."
            };
            String text = messages[player.getRandom().nextInt(messages.length)];
            sendEncrypted(player, text, nextCipher(player));
        }
        data.putLong(NEXT_MESSAGE, now + 20L * (360L + player.getRandom().nextInt(481)));
    }

    private static WatcherCipher.Type nextCipher(ServerPlayer player) {
        var data = player.getPersistentData();
        int previous = data.getInt(LAST_CIPHER) - 1;
        WatcherCipher.Type previousType = previous >= 0 && previous < WatcherCipher.Type.values().length
            ? WatcherCipher.Type.values()[previous] : null;
        WatcherCipher.Type selected = WatcherCipher.randomType(player.getRandom(), previousType);
        data.putInt(LAST_CIPHER, selected.ordinal() + 1);
        return selected;
    }

    private static void sendEncrypted(ServerPlayer player, String message, WatcherCipher.Type cipher) {
        String encoded = WatcherCipher.encode(message, cipher);
        player.sendSystemMessage(Component.literal("§8[§4THE WATCHER§8 | §5" + cipher.name()
            + "§8] §f" + encoded));
    }

    private static String makeReply(String input) {
        String text = input.toLowerCase(java.util.Locale.ROOT);
        if (containsAny(text, "кто", "who", "имя", "name"))
            return "Я тот, кто наблюдает за тобой.";
        if (containsAny(text, "где", "where", "место", "location"))
            return "Там, куда ты боишься посмотреть.";
        if (containsAny(text, "почему", "зачем", "why"))
            return "Потому что ты открыл дверь.";
        if (containsAny(text, "помоги", "help", "друг", "friend"))
            return "Я не твой союзник. Но пока ты мне интересен.";
        if (containsAny(text, "привет", "hello", "hi"))
            return "Ты наконец решил заговорить.";
        if (containsAny(text, "уйди", "исчезни", "leave", "go away"))
            return "Ты не можешь прогнать того, кто уже рядом.";
        if (containsAny(text, "смотритель", "watcher"))
            return "Не произноси это имя без причины.";
        return "Я слышу тебя. Но ты ещё не понимаешь, с кем говоришь.";
    }

    private static boolean containsAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }
}
