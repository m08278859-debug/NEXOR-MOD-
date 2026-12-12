package com.nexor.watcher.entity;

import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.item.SpaceNavigatorItem;
import com.nexor.watcher.events.SpaceDimensionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class SpaceShuttleEntity extends Entity {
 private static final String KEY_AUTH = "nexor_rocket_key_authorized";
 private static final String FUEL_CELLS = "nexor_rocket_fuel_cells";
 private static final String FUEL_TICKS = "nexor_rocket_fuel_ticks";
 private static final String BATTERY_CHARGE = "nexor_rocket_battery_charge";
 private static final int MAX_FUEL_CELLS = 3;
 private static final int TICKS_PER_FUEL_CELL = 1200;
 private static final int BATTERY_CAPACITY = 1800;

 public SpaceShuttleEntity(EntityType<? extends SpaceShuttleEntity> type, Level level) {
  super(type, level);
  this.noPhysics = false;
  this.setNoGravity(true);
 }

 @Override protected void defineSynchedData() {}
 @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
 @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}

 private int fuelCells() { return this.getPersistentData().getInt(FUEL_CELLS); }
 private int batteryCharge() { return this.getPersistentData().getInt(BATTERY_CHARGE); }

 @Override
 public InteractionResult interact(Player player, InteractionHand hand) {
  if (this.level().isClientSide) return InteractionResult.SUCCESS;
  if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
  var data = this.getPersistentData();
  ItemStack held = player.getItemInHand(hand);

  if (held.is(ModItems.LAUNCH_KEY.get())) {
   data.putBoolean(KEY_AUTH, true);
   serverPlayer.displayClientMessage(Component.literal("§b[NEXOR LAUNCH] §fКлюч принят. Авторизация пилота подтверждена."), true);
   return InteractionResult.CONSUME;
  }

  if (held.is(ModItems.FUEL_CELL.get())) {
   int current = fuelCells();
   if (current >= MAX_FUEL_CELLS) {
    serverPlayer.displayClientMessage(Component.literal("§eТопливные баки уже заполнены."), true);
    return InteractionResult.CONSUME;
   }
   data.putInt(FUEL_CELLS, current + 1);
   held.shrink(1);
   serverPlayer.displayClientMessage(Component.literal("§b[NEXOR FUEL] §fТопливный элемент установлен: " + (current + 1) + "/" + MAX_FUEL_CELLS), true);
   return InteractionResult.CONSUME;
  }

  if (held.is(ModItems.BATTERY.get()) || held.is(ModItems.ACCUMULATOR.get())) {
   int charge = batteryCharge();
   if (charge >= BATTERY_CAPACITY) {
    serverPlayer.displayClientMessage(Component.literal("§eБортовая батарея уже заряжена."), true);
    return InteractionResult.CONSUME;
   }
   data.putInt(BATTERY_CHARGE, Math.min(BATTERY_CAPACITY, charge + BATTERY_CAPACITY));
   held.shrink(1);
   serverPlayer.displayClientMessage(Component.literal("§b[NEXOR POWER] §fБортовая батарея установлена и заряжена."), true);
   return InteractionResult.CONSUME;
  }

  if (!held.isEmpty()) return InteractionResult.PASS;

  if (!data.getBoolean(KEY_AUTH) || fuelCells() <= 0 || batteryCharge() <= 0) {
   serverPlayer.displayClientMessage(Component.literal("§cЗАПУСК ЗАБЛОКИРОВАН: нужны ключ, топливные элементы и батарея. §7Топливо: "
       + fuelCells() + "/" + MAX_FUEL_CELLS + " | заряд: " + batteryCharge()), true);
   return InteractionResult.CONSUME;
  }

  if (this.getPassengers().isEmpty() && serverPlayer.startRiding(this, true)) {
   data.putBoolean("nexor_shuttle_engine", true);
   serverPlayer.getPersistentData().putBoolean("nexor_shuttle_engine", true);
   serverPlayer.getPersistentData().putInt("nexor_shuttle_throttle", 2);
   serverPlayer.getPersistentData().putBoolean("nexor_shuttle_ascend", true);
   serverPlayer.getPersistentData().putBoolean("nexor_shuttle_descend", false);
   data.putInt(FUEL_TICKS, 0);
   serverPlayer.displayClientMessage(Component.literal("§b[NEXOR LAUNCH] §fДвигатели запущены. Смотри вверх для набора высоты."), false);
   return InteractionResult.CONSUME;
  }

  if (serverPlayer.getVehicle() == this) {
   serverPlayer.stopRiding();
   data.putBoolean("nexor_shuttle_engine", false);
   serverPlayer.getPersistentData().putBoolean("nexor_shuttle_engine", false);
   serverPlayer.getPersistentData().putBoolean("nexor_shuttle_ascend", false);
   serverPlayer.getPersistentData().putBoolean("nexor_shuttle_descend", false);
   serverPlayer.displayClientMessage(Component.literal("§eДвигатели отключены. Ракета остаётся на месте."), true);
   return InteractionResult.CONSUME;
  }

  return InteractionResult.PASS;
 }

 @Override
 public void tick() {
  super.tick();
  this.setNoGravity(true);
  if (this.level().isClientSide) return;
  if (this.getPassengers().isEmpty()) {
   this.setDeltaMovement(Vec3.ZERO);
   return;
  }
  Entity passenger = this.getFirstPassenger();
  if (!(passenger instanceof ServerPlayer player)) return;

  var pilotData = player.getPersistentData();
  var rocketData = this.getPersistentData();
  if (!pilotData.getBoolean("nexor_shuttle_engine")) {
   this.setDeltaMovement(Vec3.ZERO);
   return;
  }

  int charge = rocketData.getInt(BATTERY_CHARGE);
  int cells = rocketData.getInt(FUEL_CELLS);
  if (charge <= 0 || cells <= 0) {
   pilotData.putBoolean("nexor_shuttle_engine", false);
   this.setDeltaMovement(Vec3.ZERO);
   player.displayClientMessage(Component.literal("§cДВИГАТЕЛЬ ОСТАНОВЛЕН: закончилось топливо или питание."), true);
   return;
  }

  if (this.tickCount % 20 == 0) {
   rocketData.putInt(BATTERY_CHARGE, Math.max(0, charge - 1));
   int usedTicks = rocketData.getInt(FUEL_TICKS) + 20;
   if (usedTicks >= TICKS_PER_FUEL_CELL) {
    rocketData.putInt(FUEL_TICKS, 0);
    rocketData.putInt(FUEL_CELLS, Math.max(0, cells - 1));
    player.displayClientMessage(Component.literal("§e[NEXOR FUEL] §fОсталось топливных элементов: " + Math.max(0, cells - 1)), true);
   } else {
    rocketData.putInt(FUEL_TICKS, usedTicks);
   }
  }

  Vec3 direction = player.getLookAngle();
  int throttle = Math.max(1, Math.min(5, pilotData.getInt("nexor_shuttle_throttle")));
  double thrust = 0.035D + throttle * 0.025D;
  double verticalAssist = pilotData.getBoolean("nexor_shuttle_ascend") ? 0.055D
      : pilotData.getBoolean("nexor_shuttle_descend") ? -0.035D : 0.0D;
  Vec3 desired = direction.scale(thrust).add(0.0D, verticalAssist, 0.0D);
  this.setYRot(player.getYRot());
  this.setXRot(player.getXRot());
  this.setDeltaMovement(this.getDeltaMovement().scale(0.35D).add(desired.scale(0.65D)));
  this.move(MoverType.SELF, this.getDeltaMovement());
  player.fallDistance = 0.0F;
  player.resetFallDistance();

  if (this.getY() >= 256.0D && this.level() instanceof ServerLevel overworld
      && overworld.dimension() == Level.OVERWORLD) {
   ServerLevel space = overworld.getServer().getLevel(SpaceNavigatorItem.SPACE_DIMENSION);
   if (space == null) {
    player.displayClientMessage(Component.literal("§cКосмическое измерение не загружено. Используй навигатор после перезапуска мира."), true);
    return;
   }
   SpaceDimensionEvents.ensureSpaceWorld(space);
   SpaceShuttleEntity orbitalRocket = ModEntities.SPACE_SHUTTLE.get().create(space);
   if (orbitalRocket == null) return;
   orbitalRocket.getPersistentData().merge(this.getPersistentData().copy());
   orbitalRocket.moveTo(4.5D, 106.0D, 4.5D, player.getYRot(), 0.0F);
   space.addFreshEntity(orbitalRocket);
   player.teleportTo(space, 4.5D, 107.0D, 4.5D, player.getYRot(), player.getXRot());
   player.startRiding(orbitalRocket, true);
   // The real rideable shuttle now completes the orbital progression; the old
   // block-assembly checklist is not required for this entity-based launch path.
   player.getPersistentData().putInt("nexor_space_program_stage", 3);
   orbitalRocket.getPersistentData().putInt("nexor_space_program_stage", 3);
   player.displayClientMessage(Component.literal("§b[NEXOR SPACE] §fВыход на орбиту завершён. Добро пожаловать в космос."), false);
   this.discard();
  }
 }

 @Override protected boolean canAddPassenger(Entity passenger) {
  return this.getPassengers().isEmpty() && passenger instanceof Player;
 }
 @Override public double getPassengersRidingOffset() { return 0.52D; }
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket() {
  return NetworkHooks.getEntitySpawningPacket(this);
 }
}