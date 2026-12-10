package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class WatcherCycleEvents {
    private static final String NEXT_SIGHTING = "nexor_next_sighting";
    private static final String ENTITY_REMOVE_AT = "nexor_remove_at";
    private static final String NIGHT_FORM = "nexor_super_night_form";
    private static final String NEXT_PHANTOM = "nexor_next_phantom_scare";
    private static final String NEXT_REAL_SCARE = "nexor_next_real_scare";
    private static final long ONE_MINUTE = 20L * 60L;
    private static final long SIX_MINUTES = 20L * 60L * 6L;
    private static final long SIGHTING_DURATION = 20L * 12L;
    private static final Map<ServerLevel, Boolean> NIGHT_STATES = new WeakHashMap<>();
    private WatcherCycleEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return;
        long timeOfDay = level.getDayTime() % 24000L;
        boolean nightNow = timeOfDay >= 13000L && timeOfDay < 23000L;
        Boolean wasNight = NIGHT_STATES.put(level, nightNow);
        if (wasNight == null) {
            if (nightNow) beginNightForAllPlayers(level);
        } else if (!wasNight && nightNow) {
            beginNightForAllPlayers(level);
        } else if (wasNight && !nightNow) {
            endNightForAllPlayers(level);
        }
        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (!data.contains(NEXT_PHANTOM)) data.putLong(NEXT_PHANTOM, now + SIX_MINUTES);
        if (!data.contains(NEXT_REAL_SCARE)) data.putLong(NEXT_REAL_SCARE, now + 20L * (9L * 60L + level.random.nextInt(7 * 60)));
        if (now >= data.getLong(NEXT_REAL_SCARE)) {
            triggerRealScreamer(level, player, now);
            data.putLong(NEXT_REAL_SCARE, now + 20L * (10L * 60L + level.random.nextInt(9 * 60)));
        }
        if (now >= data.getLong(NEXT_PHANTOM)) {
            triggerPhantomScare(level, player);
            data.putLong(NEXT_PHANTOM, now + SIX_MINUTES);
        }
        if (!nightNow) {
            if (!data.contains(NEXT_SIGHTING)) data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
            if (now >= data.getLong(NEXT_SIGHTING)) {
                spawnSighting(level, player, now);
                data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
            }
        }
    }

    private static void triggerRealScreamer(ServerLevel level, ServerPlayer player, long now) {
        // Real Watcher scare: full face overlay plus brief damage and atmosphere.
        ModNetwork.showJumpscare(player, 38, false);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 65, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 24, 0, false, false, false));
        player.hurt(level.damageSources().magic(), 2.0F);
        player.displayClientMessage(Component.literal("§4§lОН ЗДЕСЬ."), true);
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR,
            SoundSource.HOSTILE, 1.15F, 0.72F);
        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0D,
            player.getZ(), 28, 0.6D, 0.8D, 0.6D, 0.025D);
        spawnSighting(level, player, now);
    }

    private static void triggerPhantomScare(ServerLevel level, ServerPlayer player) {
        // A harmless fake scare: the same face overlay as a real scare, but no damage.
        // It runs on a six-minute per-player cooldown.
        ModNetwork.showJumpscare(player, 36, true);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 18, 0, false, false, false));
        player.displayClientMessage(Component.literal("§5§l...ТЕБЕ ПОКАЗАЛОСЬ."), true);
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double distance = 7.0D + level.random.nextDouble() * 6.0D;
        BlockPos falseSource = BlockPos.containing(player.getX() + Math.cos(angle) * distance,
            player.getY() + 1.0D, player.getZ() + Math.sin(angle) * distance);
        level.playSound(null, falseSource, SoundEvents.PHANTOM_AMBIENT,
            SoundSource.AMBIENT, 1.25F, 0.52F);
        level.playSound(player, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(),
            SoundSource.AMBIENT, 0.85F, 0.48F);
        level.sendParticles(ParticleTypes.SOUL, falseSource.getX() + 0.5D, falseSource.getY(),
            falseSource.getZ() + 0.5D, 24, 0.7D, 0.9D, 0.7D, 0.025D);
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D,
            player.getZ(), 32, 0.65D, 0.8D, 0.65D, 0.08D);
        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0D,
            player.getZ(), 24, 0.55D, 0.7D, 0.55D, 0.035D);
    }

    public static void spawnIntroSighting(ServerPlayer player) {
        spawnSighting(player.serverLevel(), player, player.serverLevel().getGameTime());
    }

    private static void beginNightForAllPlayers(ServerLevel level) {
        // All players share one persistent hunter instead of spawning a copy per player.
        WatcherEntity existing = null;
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity instanceof WatcherEntity candidate && candidate.isAlive()
                    && candidate.getPersistentData().getBoolean(NIGHT_FORM)) {
                existing = candidate;
                break;
            }
        }
        final WatcherEntity currentHunter = existing;
        ServerPlayer target = level.players().stream().filter(Player::isAlive)
            .min(java.util.Comparator.comparingDouble(p ->
                currentHunter == null ? 0.0D : p.distanceToSqr(currentHunter))).orElse(null);
        if (currentHunter != null) {
            if (target != null) currentHunter.setTarget(target);
            return;
        }
        if (target == null) return;
        WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
        if (watcher == null) return;
        double yaw = Math.toRadians(target.getYRot());
        double x = target.getX() + Math.sin(yaw) * 18.0D;
        double z = target.getZ() - Math.cos(yaw) * 18.0D;
        BlockPos ground = findSafeGround(level, x, z, 8);
        if (ground == null) return;
        x = ground.getX() + 0.5D;
        z = ground.getZ() + 0.5D;
        watcher.moveTo(x, ground.getY(), z, target.getYRot(), 0.0F);
        watcher.setNoAi(false);
        watcher.setSuperForm(true);
        watcher.setTarget(target);
        watcher.getPersistentData().putBoolean(NIGHT_FORM, true);
        watcher.getPersistentData().putLong("nexor_next_teleport", level.getGameTime() + 240L);
        watcher.setCustomName(Component.literal("THE WATCHER"));
        watcher.setCustomNameVisible(false);
        if (watcher.getAttribute(Attributes.MAX_HEALTH) != null) {
            watcher.getAttribute(Attributes.MAX_HEALTH).setBaseValue(220.0D);
            watcher.setHealth(220.0F);
        }
        if (watcher.getAttribute(Attributes.MOVEMENT_SPEED) != null)
            watcher.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.34D);
        if (watcher.getAttribute(Attributes.ATTACK_DAMAGE) != null)
            watcher.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0D);
        if (watcher.getAttribute(Attributes.FOLLOW_RANGE) != null)
            watcher.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(112.0D);
        if (watcher.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null)
            watcher.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.55D);
        level.addFreshEntity(watcher);
        target.displayClientMessage(Component.literal("§4§lTHE WATCHER §c— ОН НАЧАЛ ОХОТУ. ИЩИ УКРЫТИЕ!"), true);
    }

    private static void endNightForAllPlayers(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            for (WatcherEntity watcher : level.getEntitiesOfClass(
                    WatcherEntity.class, player.getBoundingBox().inflate(160.0D))) {
                if (watcher.getPersistentData().getBoolean(NIGHT_FORM)) watcher.discard();
            }
            player.displayClientMessage(Component.literal("§eРАССВЕТ... ПОГОНЯ ОКОНЧЕНА."), true);
        }
    }

    private static void spawnSighting(ServerLevel level, Player player, long now) {
        WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
        if (watcher == null) return;
        double yaw = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double side = level.random.nextBoolean() ? 1.4D : -1.4D;
        double x = player.getX() + forwardX * 5.0D + Math.cos(yaw) * side;
        double z = player.getZ() + forwardZ * 5.0D + Math.sin(yaw) * side;
        BlockPos ground = findSafeGround(level, x, z, 5);
        if (ground == null) {
            watcher.discard();
            return;
        }
        x = ground.getX() + 0.5D;
        z = ground.getZ() + 0.5D;
        double groundY = ground.getY();
        watcher.moveTo(x, groundY, z, player.getYRot() + 180.0F, 0.0F);
        watcher.setNoAi(true);
        watcher.setInvulnerable(true);
        watcher.getPersistentData().putBoolean("nexor_sighting", true);
        watcher.getPersistentData().putLong(ENTITY_REMOVE_AT, now + SIGHTING_DURATION);
        level.addFreshEntity(watcher);
        // The brief apparition materializes in a visible smoke burst.
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, groundY + 0.9D, z,
            22, 0.38D, 0.65D, 0.38D, 0.025D);
        level.sendParticles(ParticleTypes.POOF, x, groundY + 0.9D, z,
            12, 0.28D, 0.45D, 0.28D, 0.035D);
        level.playSound(null, BlockPos.containing(x, groundY, z),
            SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.65F, 0.82F);
    }


    /**
     * Finds a real, collision-free ground position for a brief apparition.
     * The Watcher never uses the player's Y coordinate, so jumping/flying players
     * cannot cause the sighting to materialize in mid-air.
     */
    private static BlockPos findSafeGround(ServerLevel level, double x, double z, int radius) {
        int centerX = net.minecraft.util.Mth.floor(x);
        int centerZ = net.minecraft.util.Mth.floor(z);
        for (int ring = 0; ring <= radius; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    int bx = centerX + dx;
                    int bz = centerZ + dz;
                    int by = level.getHeight(
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                    BlockPos feet = new BlockPos(bx, by, bz);
                    BlockPos floor = feet.below();
                    if (!level.getBlockState(floor).isFaceSturdy(level, floor, net.minecraft.core.Direction.UP)) continue;
                    if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()) continue;
                    if (!level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()) continue;
                    net.minecraft.world.phys.AABB box = ModEntities.WATCHER.get().getDimensions()
                        .makeBoundingBox(bx + 0.5D, by, bz + 0.5D);
                    if (!level.noCollision(box)) continue;
                    return feet;
                }
            }
        }
        return null;
    }

    private static boolean teleportBehindPlayer(ServerLevel level, WatcherEntity watcher, Player target) {
        double yaw = Math.toRadians(target.getYRot());
        double distance = 11.0D + level.random.nextDouble() * 5.0D;
        double side = (level.random.nextDouble() - 0.5D) * 5.0D;
        double x = target.getX() + Math.sin(yaw) * distance + Math.cos(yaw) * side;
        double z = target.getZ() - Math.cos(yaw) * distance + Math.sin(yaw) * side;
        int tx = net.minecraft.util.Mth.floor(x);
        int tz = net.minecraft.util.Mth.floor(z);
        int ty = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        BlockPos feet = new BlockPos(tx, ty, tz);
        BlockPos head = feet.above();
        BlockPos floor = feet.below();

        if (!level.getBlockState(floor).isSolidRender(level, floor)
                || !level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                || !level.getBlockState(head).getCollisionShape(level, head).isEmpty()) return false;

        net.minecraft.world.phys.AABB destination = watcher.getBoundingBox().move(
            tx + 0.5D - watcher.getX(), ty - watcher.getY(), tz + 0.5D - watcher.getZ());
        if (!level.noCollision(watcher, destination)) return false;

        double oldX = watcher.getX();
        double oldY = watcher.getY() + 0.9D;
        double oldZ = watcher.getZ();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, oldX, oldY, oldZ, 24, 0.45D, 0.75D, 0.45D, 0.035D);
        level.sendParticles(ParticleTypes.SMOKE, oldX, oldY, oldZ, 18, 0.35D, 0.6D, 0.35D, 0.02D);
        level.sendParticles(ParticleTypes.POOF, oldX, oldY, oldZ, 10, 0.3D, 0.45D, 0.3D, 0.04D);
        level.playSound(null, watcher.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9F, 0.75F);

        float facing = (float)(Math.atan2(target.getZ() - (tz + 0.5D),
            target.getX() - (tx + 0.5D)) * (180.0D / Math.PI)) - 90.0F;
        watcher.getNavigation().stop();
        watcher.teleportTo(tx + 0.5D, ty, tz + 0.5D);
        watcher.setYRot(facing);
        watcher.setYHeadRot(facing);
        watcher.setTarget(target);

        level.sendParticles(ParticleTypes.LARGE_SMOKE, watcher.getX(), watcher.getY() + 0.9D,
            watcher.getZ(), 28, 0.5D, 0.8D, 0.5D, 0.04D);
        level.sendParticles(ParticleTypes.SMOKE, watcher.getX(), watcher.getY() + 0.9D,
            watcher.getZ(), 22, 0.4D, 0.65D, 0.4D, 0.025D);
        level.sendParticles(ParticleTypes.POOF, watcher.getX(), watcher.getY() + 0.9D,
            watcher.getZ(), 12, 0.35D, 0.5D, 0.35D, 0.045D);
        level.playSound(null, watcher.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9F, 0.9F);
        return true;
    }

    @SubscribeEvent
    public static void onWatcherTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof WatcherEntity watcher) || watcher.level().isClientSide) return;
        if (watcher.getPersistentData().getBoolean("nexor_sighting")) {
            ServerLevel sightingLevel = (ServerLevel) watcher.level();
            long removeAt = watcher.getPersistentData().getLong(ENTITY_REMOVE_AT);
            Player approaching = sightingLevel.getNearestPlayer(watcher, 2.75D);
            if ((approaching != null && approaching.isAlive())
                    || (removeAt > 0L && sightingLevel.getGameTime() >= removeAt)) {
                // Vanish immediately when approached, with a matching smoke effect.
                sightingLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                    watcher.getX(), watcher.getY() + 0.9D, watcher.getZ(),
                    28, 0.42D, 0.72D, 0.42D, 0.03D);
                sightingLevel.sendParticles(ParticleTypes.POOF,
                    watcher.getX(), watcher.getY() + 0.9D, watcher.getZ(),
                    16, 0.32D, 0.5D, 0.32D, 0.04D);
                sightingLevel.playSound(null, watcher.blockPosition(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 0.95F);
                watcher.discard();
            }
            return;
        }
        if (!watcher.getPersistentData().getBoolean(NIGHT_FORM)) return;

        ServerLevel level = (ServerLevel) watcher.level();
        long now = level.getGameTime();
        var data = watcher.getPersistentData();

        // Sudden close-range ambush: the Watcher flashes into view, then the
        // existing three-lives system handles the non-graphic in-game defeat.
        if (watcher.getTarget() instanceof ServerPlayer victim && victim.isAlive()
                && !victim.isCreative() && !victim.isSpectator()
                && watcher.distanceToSqr(victim) <= 5.0D
                && now >= victim.getPersistentData().getLong("nexor_watcher_ambush_cooldown")) {
            victim.getPersistentData().putLong("nexor_watcher_ambush_cooldown", now + 20L * 45L);
            ModNetwork.showJumpscare(victim, 44, false);
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 38, 0, false, false, false));
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 22, 0, false, false, false));
            victim.displayClientMessage(Component.literal("§4§lTHE WATCHER — ТЫ НЕ УСПЕЛ УБЕЖАТЬ."), true);
            level.playSound(null, victim.blockPosition(), SoundEvents.WARDEN_ROAR,
                SoundSource.HOSTILE, 1.6F, 0.68F);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, victim.getX(), victim.getY() + 1.0D,
                victim.getZ(), 24, 0.45D, 0.65D, 0.45D, 0.025D);
            victim.hurt(level.damageSources().mobAttack(watcher), 1000.0F);
            return;
        }

        // Reacquire a player if the original target escaped the normal follow range.
        if (watcher.tickCount % 20 == 0) {
            LivingEntity current = watcher.getTarget();
            if (current == null || !current.isAlive()) {
                Player nearest = level.getNearestPlayer(watcher, 192.0D);
                if (nearest != null && nearest.isAlive()) watcher.setTarget(nearest);
            }
        }

        if (watcher.tickCount % 20 == 0 && watcher.getTarget() instanceof Player target && target.isAlive()) {
            double movedX = watcher.getX() - data.getDouble("nexor_track_x");
            double movedZ = watcher.getZ() - data.getDouble("nexor_track_z");
            double movedSqr = movedX * movedX + movedZ * movedZ;
            if (data.contains("nexor_track_initialized") && movedSqr < 0.25D
                    && watcher.distanceToSqr(target) > 144.0D) {
                data.putInt("nexor_stuck_seconds", data.getInt("nexor_stuck_seconds") + 1);
            } else {
                data.putInt("nexor_stuck_seconds", 0);
            }
            data.putDouble("nexor_track_x", watcher.getX());
            data.putDouble("nexor_track_z", watcher.getZ());
            data.putBoolean("nexor_track_initialized", true);
        }

        long nextTeleport = data.getLong("nexor_next_teleport");
        if (nextTeleport == 0L) {
            data.putLong("nexor_next_teleport", now + 240L);
        } else if (now >= nextTeleport && watcher.getTarget() instanceof Player target && target.isAlive()) {
            double distanceSqr = watcher.distanceToSqr(target);
            boolean tooFarBehind = distanceSqr >= 900.0D;
            boolean stuck = data.getInt("nexor_stuck_seconds") >= 6;
            if (tooFarBehind || stuck) {
                boolean moved = teleportBehindPlayer(level, watcher, target);
                data.putLong("nexor_next_teleport", now + (moved ? 240L : 60L));
                if (moved) data.putInt("nexor_stuck_seconds", 0);
            }
        }

        if (watcher.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.SMOKE, watcher.getX(), watcher.getY() + 0.7D,
                watcher.getZ(), 2, 0.35D, 0.45D, 0.35D, 0.01D);
        }
    }
}