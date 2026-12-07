package com.nexor.watcher.network;
import com.nexor.watcher.NexorWatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Optional;
public final class ModNetwork {
 private static final String PROTOCOL="1";
 public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(NexorWatcher.MODID,"main"),()->PROTOCOL,PROTOCOL::equals,PROTOCOL::equals);
 private static int id=0;
 private ModNetwork(){}
 public static void register(){
  CHANNEL.registerMessage(id++,LivesSyncPacket.class,LivesSyncPacket::encode,LivesSyncPacket::decode,LivesSyncPacket::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  CHANNEL.registerMessage(id++,SurvivalNeedsSyncPacket.class,SurvivalNeedsSyncPacket::encode,SurvivalNeedsSyncPacket::decode,SurvivalNeedsSyncPacket::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  CHANNEL.registerMessage(id++,JumpscarePacket.class,JumpscarePacket::encode,JumpscarePacket::decode,JumpscarePacket::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  CHANNEL.registerMessage(id++,OpenLabComputerPacket.class,OpenLabComputerPacket::encode,OpenLabComputerPacket::decode,OpenLabComputerPacket::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  CHANNEL.registerMessage(id++,ShuttleControlPacket.class,ShuttleControlPacket::encode,ShuttleControlPacket::decode,ShuttleControlPacket::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));
  CHANNEL.registerMessage(id++,OpenWirePuzzlePacket.class,OpenWirePuzzlePacket::encode,OpenWirePuzzlePacket::decode,OpenWirePuzzlePacket::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
  CHANNEL.registerMessage(id++,CompleteWirePuzzlePacket.class,CompleteWirePuzzlePacket::encode,CompleteWirePuzzlePacket::decode,CompleteWirePuzzlePacket::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));
 }
 public static void openWirePuzzle(ServerPlayer player, BlockPos pos){CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new OpenWirePuzzlePacket(pos));}\n public static void openLabComputer(ServerPlayer player, BlockPos pos){CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new OpenLabComputerPacket(pos));}
 public static void syncLives(ServerPlayer player,int lives){CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new LivesSyncPacket(lives));}
 public static void syncNeeds(ServerPlayer player,int thirst,int temperature){CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SurvivalNeedsSyncPacket(thirst,temperature));}
 public static void showJumpscare(ServerPlayer player,int durationTicks){CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new JumpscarePacket(durationTicks));}
}