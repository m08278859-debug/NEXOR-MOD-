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
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Map;
import java.util.WeakHashMap;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID)
public final class GameplayEvents {
    private static final Map<ServerLevel, Long> NEXT_TIME_GLITCH = new WeakHashMap<>();
    private GameplayEvents() {}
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
        if (e.getEntity() instanceof ServerPlayer p
                && !p.getPersistentData().getBoolean("nexor_intro_sighting_done")) {
            p.getPersistentData().putInt("nexor_first_sighting_timer", 1);
        }
    }

    @SubscribeEvent public static void onOverworldTimeGlitch(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;
        long now = level.getGameTime();
        Long next = NEXT_TIME_GLITCH.get(level);
        if (next == null) {
            NEXT_TIME_GLITCH.put(level, now + 20L * (8L * 60L + level.random.nextInt(7 * 60)));
            return;
        }
        if (now < next) return;

        // Rare time distortions: most of the time the normal day/night cycle remains untouched.
        if (level.random.nextFloat() < 0.28F) {
            long current = level.getDayTime() % 24000L;
            boolean night = current >= 13000L && current < 23000L;
            long dayStart = level.getDayTime() - current;
            level.setDayTime(dayStart + (night ? 1000L : 14000L));
            for (ServerPlayer player : level.players()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    night ? "§eВРЕМЯ РЕЗКО СДВИНУЛОСЬ... НАСТУПИЛО УТРО." :
                            "§4ВРЕМЯ ИСКАЖЕНО... НАСТУПИЛА НОЧЬ."), true);
            }
        }
        NEXT_TIME_GLITCH.put(level, now + 20L * (10L * 60L + level.random.nextInt(9 * 60)));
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

    }
    @SubscribeEvent public static void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof Mob mob) || mob instanceof WatcherEntity || mob.level().isClientSide
                || mob.level().dimension() != Level.OVERWORLD) return;
        // The global freeze is an Earth-night event only. Other Side and space fauna
        // must keep their own AI and remain active in their native dimensions.
        long t = Math.floorMod(mob.level().getDayTime(), 24000L);
        mob.setNoAi(t >= 13000L && t < 23000L);
    }
}