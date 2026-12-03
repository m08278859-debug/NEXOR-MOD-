package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.sound.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class AtmosphereEvents {
    private static final String PRESENCE_TICKS = "nexor_presence_ticks";
    private static final String FALSE_SCARE_TICKS = "nexor_false_scare_ticks";
    private static final String AMBIENCE_TICKS = "nexor_ambience_ticks";
    private static final String AMBIENCE_NEXT = "nexor_ambience_next";
    private static final String TAPE_LAST_LINE = "nexor_tape_last_line";
    private AtmosphereEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.serverLevel().dimension() != Level.OVERWORLD) return;
        var data = player.getPersistentData();
        long gameTime = player.serverLevel().getGameTime();
        long clock = player.serverLevel().getDayTime() % 24000L;
        boolean night = clock >= 13000L && clock < 23000L;

        // Voice cassette captions appear in sequence while the original recording plays.
        long tapeStart = data.getLong("nexor_tape_started_at");
        if (tapeStart > 0L) {
            long elapsed = gameTime - tapeStart;
            String[] captions = {
                "§8[ЗАПИСЬ ДОКТОРА ГАРРЕТТА]",
                "§fОбъект 872 изучил расположение камер.",
                "§fОн может открывать двери, но не ломает стены.",
                "§cНе входите в камеру наблюдения.",
                "§4Не смотрите ему прямо в глаза."
            };
            int line = (int)(elapsed / 55L);
            if (elapsed >= 0L && line < captions.length && line != data.getInt(TAPE_LAST_LINE)) {
                player.displayClientMessage(Component.literal(captions[line]), true);
                data.putInt(TAPE_LAST_LINE, line);
            } else if (elapsed >= 300L) {
                data.remove("nexor_tape_started_at");
                data.remove(TAPE_LAST_LINE);
            }
        }

        int presenceTicks = data.getInt(PRESENCE_TICKS) + 1;
        int scareTicks = data.getInt(FALSE_SCARE_TICKS) + (night ? 1 : 0);
        int ambienceTicks = data.getInt(AMBIENCE_TICKS) + 1;

        if (presenceTicks >= 60 * 20) {
            data.putInt(PRESENCE_TICKS, 0);
            player.serverLevel().playSound(null, player.blockPosition(), ModSounds.WATCHER_AMBIENCE.get(),
                SoundSource.AMBIENT, 0.9F, 0.82F + player.getRandom().nextFloat() * 0.2F);
            player.displayClientMessage(Component.literal("§8Кажется, за тобой наблюдают..."), true);
        } else data.putInt(PRESENCE_TICKS, presenceTicks);

        // A harmless phantom scare every four minutes of accumulated night time.
        if (night && scareTicks >= 4 * 60 * 20) {
            data.putInt(FALSE_SCARE_TICKS, 0);
            int scare = player.getRandom().nextInt(5);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35 + player.getRandom().nextInt(20),
                0, false, false, true));
            player.serverLevel().playSound(null, player.blockPosition(), ModSounds.PHANTOM_STING.get(),
                SoundSource.HOSTILE, 1.0F, 0.78F + player.getRandom().nextFloat() * 0.35F);
            String[] messages = {
                "§4§lОН СТОИТ ПРЯМО ЗА ТОБОЙ",
                "§8§lКАМЕРА ПОТЕРЯЛА СИГНАЛ",
                "§4§lНЕ ОБОРАЧИВАЙСЯ",
                "§8§lКТО-ТО ПРОШЁЛ ПО КОРИДОРУ",
                "§4§lЭТО БЫЛО НЕ В ТВОЕЙ ГОЛОВЕ"
            };
            player.displayClientMessage(Component.literal(messages[scare]), true);
        } else data.putInt(FALSE_SCARE_TICKS, scareTicks);

        int nextAmbience = data.getInt(AMBIENCE_NEXT);
        if (nextAmbience <= 0) {
            nextAmbience = 45 * 20 + player.getRandom().nextInt(46 * 20);
            data.putInt(AMBIENCE_NEXT, nextAmbience);
        }
        if (ambienceTicks >= nextAmbience) {
            data.putInt(AMBIENCE_TICKS, 0);
            data.putInt(AMBIENCE_NEXT, 45 * 20 + player.getRandom().nextInt(46 * 20));
            SoundEvent sound = player.getRandom().nextBoolean()
                ? ModSounds.METAL_SCRAPE.get() : ModSounds.WATCHER_AMBIENCE.get();
            player.serverLevel().playSound(null, player.blockPosition(), sound,
                SoundSource.AMBIENT, 0.72F, 0.72F + player.getRandom().nextFloat() * 0.35F);
        } else data.putInt(AMBIENCE_TICKS, ambienceTicks);
    }
}