package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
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

        long tapeStart = data.getLong("nexor_tape_started_at");
        if (tapeStart > 0L) {
            long elapsed = gameTime - tapeStart;
            String[] captions = {
                "§8[КАССЕТА: ДОКТОР ЭНДРЮ ГАРРЕТТ]",
                "§fЕсли вы слышите эту запись, эвакуация уже провалена.",
                "§fОбъект 872 реагирует на камеры и запоминает маршруты.",
                "§cНе открывайте северное крыло. Там больше никого нет.",
                "§4Он стоит за стеклом, даже когда камера показывает пустую комнату.",
                "§8[ШУМ ПЛЁНКИ] ... он уже знает, где вы..."
            };
            int line = (int)(elapsed / 40L);
            if (elapsed >= 0L && line < captions.length && line != data.getInt(TAPE_LAST_LINE)) {
                player.displayClientMessage(Component.literal(captions[line]), true);
                data.putInt(TAPE_LAST_LINE, line);
            } else if (elapsed >= captions.length * 40L) {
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
                SoundSource.AMBIENT, 0.9F, 0.68F + player.getRandom().nextFloat() * 0.24F);
            player.displayClientMessage(Component.literal("§8Кажется, за тобой наблюдают..."), true);
        } else data.putInt(PRESENCE_TICKS, presenceTicks);

        // A non-damaging phantom event every four accumulated minutes of night.
        if (night && scareTicks >= 4 * 60 * 20) {
            data.putInt(FALSE_SCARE_TICKS, 0);
            int scare = player.getRandom().nextInt(6);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, false, false, true));
            SoundEvent sting = switch (scare) {
                case 0, 3 -> ModSounds.PHANTOM_STING.get();
                case 1 -> ModSounds.WATCHER_WHISPER.get();
                case 2, 4 -> ModSounds.PHANTOM_RUSH.get();
                default -> ModSounds.FACILITY_ALARM.get();
            };
            player.serverLevel().playSound(null, player.blockPosition(), sting,
                SoundSource.HOSTILE, 1.0F, 0.72F + player.getRandom().nextFloat() * 0.38F);
            player.serverLevel().sendParticles(ParticleTypes.SOUL,
                player.getX() + player.getRandom().nextDouble() * 5.0D - 2.5D,
                player.getY() + 1.0D,
                player.getZ() + player.getRandom().nextDouble() * 5.0D - 2.5D,
                14, 0.7D, 0.8D, 0.7D, 0.015D);
            player.serverLevel().sendParticles(ParticleTypes.ASH,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                10, 1.2D, 0.8D, 1.2D, 0.01D);
            String[] messages = {
                "§4§lОН СТОИТ ПРЯМО ЗА ТОБОЙ",
                "§8§lКАМЕРА ПОТЕРЯЛА СИГНАЛ",
                "§4§lНЕ ОБОРАЧИВАЙСЯ",
                "§8§lКТО-ТО ПРОШЁЛ ПО КОРИДОРУ",
                "§4§lЭТО БЫЛО НЕ В ТВОЕЙ ГОЛОВЕ",
                "§8§lЗАПИСЬ ПОВТОРЯЕТ ТВОЙ ГОЛОС"
            };
            player.displayClientMessage(Component.literal(messages[scare]), true);
        } else data.putInt(FALSE_SCARE_TICKS, scareTicks);

        int nextAmbience = data.getInt(AMBIENCE_NEXT);
        if (nextAmbience <= 0) {
            nextAmbience = 35 * 20 + player.getRandom().nextInt(56 * 20);
            data.putInt(AMBIENCE_NEXT, nextAmbience);
        }
        if (ambienceTicks >= nextAmbience) {
            data.putInt(AMBIENCE_TICKS, 0);
            data.putInt(AMBIENCE_NEXT, 35 * 20 + player.getRandom().nextInt(56 * 20));
            SoundEvent sound = switch (player.getRandom().nextInt(4)) {
                case 0 -> ModSounds.METAL_SCRAPE.get();
                case 1 -> ModSounds.WATCHER_WHISPER.get();
                case 2 -> ModSounds.PHANTOM_RUSH.get();
                default -> ModSounds.WATCHER_AMBIENCE.get();
            };
            player.serverLevel().playSound(null, player.blockPosition(), sound,
                SoundSource.AMBIENT, 0.72F, 0.68F + player.getRandom().nextFloat() * 0.45F);
        } else data.putInt(AMBIENCE_TICKS, ambienceTicks);
    }
}
