package com.nexor.watcher.block;
import net.minecraft.core.BlockPos;
import com.nexor.watcher.network.ModNetwork;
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
  ModNetwork.openLabComputer(sp);
  return InteractionResult.CONSUME;
 }
}