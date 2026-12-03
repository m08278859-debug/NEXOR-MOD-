package com.nexor.watcher.block;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
public class LocationComputerBlock extends Block {
 public LocationComputerBlock(Properties p){super(p);}
 @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){
  if(l.isClientSide)return InteractionResult.SUCCESS;
  if(!(player instanceof ServerPlayer sp)||!(l instanceof ServerLevel sl))return InteractionResult.PASS;
  ServerLevel ow=sl.getServer().overworld(); BlockPos spawn=ow.getSharedSpawnPos();
  int lx=spawn.getX()+14,lz=spawn.getZ(),ly=ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,lx,lz);
  int rx=spawn.getX()+52,rz=spawn.getZ(),ry=ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,rx,rz);
  sp.sendSystemMessage(Component.literal("§b§lNEXOR // LOCATION DATABASE"));
  sp.sendSystemMessage(Component.literal("§7Текущая позиция: §f"+sl.dimension().location()+" | X "+player.getBlockX()+" Y "+player.getBlockY()+" Z "+player.getBlockZ()));
  sp.sendSystemMessage(Component.literal("§aЛАБОРАТОРИЯ 872: §f"+lx+" / "+ly+" / "+lz));
  sp.sendSystemMessage(Component.literal("§eКОСМОДРОМ: §f"+rx+" / "+ry+" / "+rz));
  sp.sendSystemMessage(Component.literal("§dДРУГАЯ СТОРОНА: §fnexorwatcher:other_side | вход 0 / 7 / 0"));
  sp.sendSystemMessage(Component.literal("§8До лаборатории: §f"+Math.round(Math.sqrt(player.distanceToSqr(lx,ly,lz)))+" блоков"));
  return InteractionResult.CONSUME;
 }
}