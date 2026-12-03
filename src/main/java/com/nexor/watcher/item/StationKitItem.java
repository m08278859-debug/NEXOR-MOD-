package com.nexor.watcher.item;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
public class StationKitItem extends Item {
 public StationKitItem(){super(new Item.Properties().stacksTo(1));}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
  ItemStack stack=p.getItemInHand(h); if(l.isClientSide)return InteractionResultHolder.success(stack);
  if(!(p instanceof ServerPlayer sp)||!(l instanceof ServerLevel sl))return InteractionResultHolder.fail(stack);
  if(!l.canSeeSky(p.blockPosition())){sp.sendSystemMessage(Component.literal("§cДля сборки станции нужно открытое небо."));return InteractionResultHolder.fail(stack);}
  int y=Math.max(p.getBlockY()+28,150); if(y+12>=l.getMaxBuildHeight()){sp.sendSystemMessage(Component.literal("§cНедостаточно высоты."));return InteractionResultHolder.fail(stack);}
  BlockPos c=new BlockPos(p.getBlockX(),y,p.getBlockZ());
  for(int dx=-6;dx<=6;dx++)for(int dz=-6;dz<=6;dz++){boolean edge=Math.abs(dx)==6||Math.abs(dz)==6;sl.setBlock(c.offset(dx,0,dz),edge?Blocks.IRON_BLOCK.defaultBlockState():Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),3);}
  for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=1;dy<=4;dy++){boolean wall=Math.abs(dx)==2||Math.abs(dz)==2;if(wall&&!(dz==2&&dx==0&&dy<=2))sl.setBlock(c.offset(dx,dy,dz),dy==4?Blocks.IRON_BLOCK.defaultBlockState():Blocks.TINTED_GLASS.defaultBlockState(),3);}
  sl.setBlock(c.above(2),Blocks.BEACON.defaultBlockState(),3);sl.setBlock(c.offset(0,1,-1),Blocks.CRAFTING_TABLE.defaultBlockState(),3);sl.setBlock(c.offset(1,1,-1),Blocks.BARREL.defaultBlockState(),3);sl.setBlock(c.offset(-1,1,-1),Blocks.LANTERN.defaultBlockState(),3);
  for(int side:new int[]{-1,1}){for(int dx=8;dx<=12;dx++)for(int dz=-2;dz<=2;dz++){sl.setBlock(c.offset(dx*side,0,dz),Blocks.BLUE_STAINED_GLASS.defaultBlockState(),3);if(dx==8||dx==12||dz==-2||dz==2)sl.setBlock(c.offset(dx*side,0,dz),Blocks.IRON_BLOCK.defaultBlockState(),3);}}
  sp.sendSystemMessage(Component.literal("§b§lNEXOR ORBITAL STATION"));sp.sendSystemMessage(Component.literal("§fСтанция собрана: X "+c.getX()+" Y "+y+" Z "+c.getZ()));
  if(!sp.getAbilities().instabuild)stack.shrink(1);return InteractionResultHolder.consume(stack);
 }
}