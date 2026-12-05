package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Rare, biome-aware environmental pulses for the Other Side.
 * Effects are scheduled per player so multiplayer players do not share cooldowns.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class OtherSideAtmosphereEvents {
    private static final ResourceLocation OTHER_SIDE = new ResourceLocation(NexorWatcher.MODID, "other_side");
    private static final String NEXT_EVENT = "nexor_other_side_next_atmosphere_event";

    private OtherSideAtmosphereEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        if (!level.dimension().location().equals(OTHER_SIDE)) return;

        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (!data.contains(NEXT_EVENT)) {
            data.putLong(NEXT_EVENT, now + 2400L + player.getRandom().nextInt(3600));
            return;
        }
        if (now < data.getLong(NEXT_EVENT)) return;

        String biome = level.getBiome(player.blockPosition()).unwrapKey()
            .map(key -> key.location().getPath()).orElse("");
        double x = player.getX();
        double y = player.getY() + 0.8D;
        double z = player.getZ();

        switch (biome) {
            case "spore_marsh" -> {
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 45, 0, true, false, true));
                level.sendParticles(ParticleTypes.ASH, x, y, z, 42, 1.8D, 1.0D, 1.8D, 0.015D);
                level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 30, 1.5D, 1.0D, 1.5D, 0.01D);
                player.displayClientMessage(Component.literal("§2[NEXOR] §fСпоровое облако! Задержи дыхание и покинь заражённую область."), true);
            }
            case "crystal_wastes" -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 55, 0, true, false, true));
                level.sendParticles(ParticleTypes.END_ROD, x, y, z, 38, 2.0D, 1.2D, 2.0D, 0.025D);
                level.sendParticles(ParticleTypes.CRIT, x, y, z, 24, 1.4D, 0.8D, 1.4D, 0.08D);
                player.displayClientMessage(Component.literal("§b[NEXOR] §fКристаллический резонанс нарушает движение."), true);
            }
            case "thornwood" -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1, true, false, true));
                level.sendParticles(ParticleTypes.CRIT, x, y, z, 34, 1.5D, 0.8D, 1.5D, 0.04D);
                level.sendParticles(ParticleTypes.SMOKE, x, y, z, 18, 1.2D, 0.7D, 1.2D, 0.02D);
                player.displayClientMessage(Component.literal("§4[NEXOR] §fКолючие заросли пришли в движение. Осторожно!"), true);
            }
            case "violet_grove" -> {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 55, 0, true, false, true));
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 44, 1.8D, 1.1D, 1.8D, 0.08D);
                level.sendParticles(ParticleTypes.ENCHANT, x, y, z, 24, 1.4D, 0.8D, 1.4D, 0.12D);
                player.displayClientMessage(Component.literal("§5[NEXOR] §fЛесной разлом искажает восприятие."), true);
            }
            default -> {
                level.sendParticles(ParticleTypes.PORTAL, x, y, z, 28, 1.2D, 0.8D, 1.2D, 0.06D);
                player.displayClientMessage(Component.literal("§d[NEXOR] §fРядом нестабильный пространственный разлом."), true);
            }
        }

        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.AMBIENT, 0.55F, 0.7F + player.getRandom().nextFloat() * 0.5F);
        data.putLong(NEXT_EVENT, now + 3600L + player.getRandom().nextInt(6000));
    }
}
