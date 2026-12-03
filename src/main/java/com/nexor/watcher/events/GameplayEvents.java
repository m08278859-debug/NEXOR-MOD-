package com.nexor.watcher.events;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.network.ModNetwork;
import com.nexor.watcher.sound.ModSounds;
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
        if (e.getEntity() instanceof ServerPlayer p) ModNetwork.syncLives(p, lives);
    }
    @SubscribeEvent public static void onClone(PlayerEvent.Clone e) {
        e.getOriginal().reviveCaps();
        e.getEntity().getPersistentData().putInt(LIVES_KEY, getLives(e.getOriginal()));
        e.getOriginal().invalidateCaps();
    }
    @SubscribeEvent public static void onPlayerDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        int lives = Math.max(0, getLives(p) - 1);
        p.getPersistentData().putInt(LIVES_KEY, lives);
        ModNetwork.syncLives(p, lives);
        e.setCanceled(true);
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
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide
                || !(e.player instanceof ServerPlayer player)
                || player.serverLevel().dimension() != Level.OVERWORLD) return;
        ServerPlayer p = player;

        // Text-only cassette transcript: one subtitle line every five seconds.
        if (p.getPersistentData().contains("nexor_tape_started_at")) {
            long elapsed = p.serverLevel().getGameTime() - p.getPersistentData().getLong("nexor_tape_started_at");
            int line = (int)(elapsed / 100L);
            String[] transcript = {
                "§8[ДОКТОР ГАРРЕТТ] §7Запись 07. Если вы это слышите — комплекс уже закрыт.",
                "§8[ДОКТОР ГАРРЕТТ] §7Эксперимент 872 нельзя считать обычным заражённым.",
                "§8[ДОКТОР ГАРРЕТТ] §7Он реагирует на свет, шум и движение за стеклом.",
                "§8[ДОКТОР ГАРРЕТТ] §7Не открывайте камеры содержания, даже если внутри тихо.",
                "§8[ДОКТОР ГАРРЕТТ] §7Сотрудники охраны утверждают, что видели его в коридорах.",
                "§8[ДОКТОР ГАРРЕТТ] §7Но камеры показывают пустые помещения.",
                "§8[ДОКТОР ГАРРЕТТ] §7Если за дверью трижды скребут металл — не отвечайте.",
                "§8[ДОКТОР ГАРРЕТТ] §7Я слышу шаги. Запись окончена."
            };
            if (line >= 0 && line < transcript.length
                    && p.getPersistentData().getInt("nexor_tape_last_line") != line) {
                p.displayClientMessage(net.minecraft.network.chat.Component.literal(transcript[line]), true);
                p.getPersistentData().putInt("nexor_tape_last_line", line);
            }
            if (line >= transcript.length) p.getPersistentData().remove("nexor_tape_started_at");
        }

        long dayTime = p.serverLevel().getDayTime() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;

        if (p.tickCount % 40 == 0 && p.getRandom().nextInt(900) == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, true));
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true));
            p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.ENDERMAN_STARE,
                net.minecraft.sounds.SoundSource.HOSTILE, 0.9F, 0.75F);
        }

        // Daytime sightings: one personal Watcher is repositioned nearby once per minute.
        // At night the existing entity is left in the world and its AI begins the chase.
        if (!night && p.tickCount % 1200 == 0) {
            var nearby = p.serverLevel().getEntitiesOfClass(WatcherEntity.class,
                p.getBoundingBox().inflate(128.0D), w -> w.belongsTo(p));
            double angle = p.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 12.0D + p.getRandom().nextDouble() * 10.0D;
            int x = net.minecraft.util.Mth.floor(p.getX() + Math.cos(angle) * distance);
            int z = net.minecraft.util.Mth.floor(p.getZ() + Math.sin(angle) * distance);
            int y = p.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y > p.serverLevel().getMinBuildHeight() && y + 2 < p.serverLevel().getMaxBuildHeight()) {
                boolean createNew = nearby.isEmpty();
                WatcherEntity watcher = createNew ? ModEntities.WATCHER.get().create(p.serverLevel()) : nearby.get(0);
                if (watcher != null) {
                    watcher.setOwner(p);
                    watcher.moveTo(x + 0.5D, y, z + 0.5D, p.getYRot() + 180.0F, 0.0F);
                    watcher.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                    if (createNew) p.serverLevel().addFreshEntity(watcher);
                    p.serverLevel().playSound(null, p.blockPosition(), ModSounds.WATCHER_AMBIENCE.get(),
                        net.minecraft.sounds.SoundSource.AMBIENT, 0.85F, 0.72F);
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("§8За деревьями кто-то стоит..."), true);
                }
            }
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
    }
}
