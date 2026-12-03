package com.nexor.watcher.events;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.network.ModNetwork;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID)
public final class GameplayEvents {
    private static final String LIVES_KEY = "nexor_watcher_lives";
    private GameplayEvents() {}
    private static int getLives(Player p) {
        if (!p.getPersistentData().contains(LIVES_KEY)) p.getPersistentData().putInt(LIVES_KEY, 3);
        return p.getPersistentData().getInt(LIVES_KEY);
    }
    @SubscribeEvent public static void onWatcherHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof WatcherEntity) || !(e.getSource().getEntity() instanceof Player attacker)) return;
        if (attacker.getMainHandItem().is(ModItems.GOD_SWORD.get())) e.setAmount(e.getAmount() * 2.5F);
        else e.setAmount(0.0F);
    }
    @SubscribeEvent public static void addRareGodSwordLoot(LootTableLoadEvent e) {
        String path = e.getName().getPath();
        if (path.equals("chests/stronghold_corridor") || path.equals("chests/abandoned_mineshaft") || path.equals("chests/simple_dungeon")) {
            e.getTable().addPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(ModItems.GOD_SWORD.get())
                    .when(LootItemRandomChanceCondition.randomChance(0.008F))).build());
        }
    }
    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        int lives = getLives(e.getEntity());
        if (e.getEntity() instanceof ServerPlayer p) {
            ModNetwork.syncLives(p, lives);
            if (!p.getPersistentData().getBoolean("nexor_intro_sighting_done"))
                p.getPersistentData().putInt("nexor_first_sighting_timer", 1);
        }
    }
    @SubscribeEvent public static void onClone(PlayerEvent.Clone e) {
        e.getOriginal().reviveCaps();
        e.getEntity().getPersistentData().putInt(LIVES_KEY, getLives(e.getOriginal()));
        e.getOriginal().invalidateCaps();
    }

    private static void triggerDeathScreamer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        double yaw = Math.toRadians(player.getYRot());
        WatcherEntity apparition = ModEntities.WATCHER.get().create(level);
        if (apparition != null) {
            apparition.moveTo(player.getX() - Math.sin(yaw) * 1.15D,
                player.getY() + 0.15D, player.getZ() + Math.cos(yaw) * 1.15D,
                player.getYRot() + 180.0F, player.getXRot());
            apparition.setNoAi(true);
            apparition.setInvulnerable(true);
            apparition.getPersistentData().putBoolean("nexor_sighting", true);
            apparition.getPersistentData().putLong("nexor_remove_at", level.getGameTime() + 28L);
            level.addFreshEntity(apparition);
        }
        level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.WARDEN_ROAR,
            net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.72F);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 28, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 28, 1, false, false, false));
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§4§lTHE WATCHER FOUND YOU"), true);
    }

    @SubscribeEvent public static void onPlayerDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        e.setCanceled(true);
        triggerDeathScreamer(p);
        int lives = Math.max(0, getLives(p) - 1);
        p.getPersistentData().putInt(LIVES_KEY, lives);
        ModNetwork.syncLives(p, lives);
        if (lives > 0) {
            p.setHealth(p.getMaxHealth());
            p.removeAllEffects();
            var spawn = p.serverLevel().getSharedSpawnPos();
            p.teleportTo(p.serverLevel(), spawn.getX()+0.5D, spawn.getY()+1.0D, spawn.getZ()+0.5D, p.getYRot(), p.getXRot());
        } else {
            p.setHealth(1.0F);
            p.setGameMode(GameType.SPECTATOR);
        }
    }
    @SubscribeEvent public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide) return;
        Player p = e.player;
        String cassetteText = p.getPersistentData().getString("nexor_cassette_transcript");
        if (!cassetteText.isEmpty() && p.level().getGameTime() >= p.getPersistentData().getLong("nexor_cassette_next")) {
            String[] lines = cassetteText.split("\\n");
            int index = p.getPersistentData().getInt("nexor_cassette_index");
            if (index < lines.length) {
                p.displayClientMessage(net.minecraft.network.chat.Component.literal("§7" + lines[index]), true);
                p.getPersistentData().putInt("nexor_cassette_index", index + 1);
                p.getPersistentData().putLong("nexor_cassette_next", p.level().getGameTime() + 60L);
            } else {
                p.getPersistentData().remove("nexor_cassette_transcript");
                p.getPersistentData().remove("nexor_cassette_index");
                p.getPersistentData().remove("nexor_cassette_next");
            }
        }
        int firstSightingTimer = p.getPersistentData().getInt("nexor_first_sighting_timer");
        if (firstSightingTimer > 0 && p instanceof ServerPlayer serverPlayer) {
            firstSightingTimer++;
            p.getPersistentData().putInt("nexor_first_sighting_timer", firstSightingTimer);
            if (firstSightingTimer >= 60) {
                WatcherCycleEvents.spawnIntroSighting(serverPlayer);
                p.getPersistentData().putBoolean("nexor_intro_sighting_done", true);
                p.getPersistentData().remove("nexor_first_sighting_timer");
            }
        }
        long nextPhantom = p.getPersistentData().getLong("nexor_next_phantom_screamer");
        if (nextPhantom == 0L) {
            p.getPersistentData().putLong("nexor_next_phantom_screamer", p.level().getGameTime() + 7200L);
        } else if (p.level().getGameTime() >= nextPhantom && p instanceof ServerPlayer serverPlayer) {
            p.getPersistentData().putLong("nexor_next_phantom_screamer", p.level().getGameTime() + 7200L);
            double yaw = Math.toRadians(p.getYRot());
            WatcherEntity phantom = ModEntities.WATCHER.get().create(serverPlayer.serverLevel());
            if (phantom != null) {
                phantom.moveTo(p.getX() - Math.sin(yaw) * 1.4D, p.getY(),
                    p.getZ() + Math.cos(yaw) * 1.4D, p.getYRot() + 180.0F, p.getXRot());
                phantom.setNoAi(true);
                phantom.setInvulnerable(true);
                phantom.getPersistentData().putBoolean("nexor_sighting", true);
                phantom.getPersistentData().putLong("nexor_remove_at", p.level().getGameTime() + 34L);
                serverPlayer.serverLevel().addFreshEntity(phantom);
            }
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 34, 0, false, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 90, 0, false, false, false));
            p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.WARDEN_ROAR,
                net.minecraft.sounds.SoundSource.HOSTILE, 1.65F, 1.12F);
            p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.ENDERMAN_SCREAM,
                net.minecraft.sounds.SoundSource.HOSTILE, 0.85F, 0.72F);
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("§8§l[ФАНТОМНЫЙ СКРИМЕР]"), true);
        }
    }
    @SubscribeEvent public static void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof Mob mob) || mob instanceof WatcherEntity || mob.level().isClientSide) return;
        long t = mob.level().getDayTime() % 24000L;
        mob.setNoAi(t >= 13000L && t < 23000L);
    }
    @SubscribeEvent public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level) || level.getGameTime() % 1200L != 0L) return;
        if (level.random.nextInt(4) == 0) {
            long t = level.getDayTime() % 24000L;
            level.setDayTime(level.getDayTime() + (t < 12000L ? 13000L : 9000L));
        }
        if (level.random.nextInt(5) == 0 && !level.players().isEmpty() && level.random.nextInt(3) == 0) {
            Player target = level.players().get(level.random.nextInt(level.players().size()));
            WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
            if (watcher != null) {
                double a = Math.toRadians(target.getYRot());
                watcher.moveTo(target.getX()-Math.sin(a)*12.0D, target.getY(), target.getZ()+Math.cos(a)*12.0D, target.getYRot()+180.0F, 0.0F);
                level.addFreshEntity(watcher);
            }
        }
    }
}