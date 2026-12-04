package com.nexor.watcher.network;

import com.nexor.watcher.entity.SpaceShuttleEntity;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.item.SpaceNavigatorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class ShuttleControlPacket {
    private final String action;
    public ShuttleControlPacket(String action) { this.action = action; }
    public static void encode(ShuttleControlPacket msg, FriendlyByteBuf buf) { buf.writeUtf(msg.action, 32); }
    public static ShuttleControlPacket decode(FriendlyByteBuf buf) { return new ShuttleControlPacket(buf.readUtf(32)); }
    public static void handle(ShuttleControlPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context=ctx.get();
        context.enqueueWork(()->{
            if (!(context.getSender() instanceof ServerPlayer player)) return;
            if (!(player.getVehicle() instanceof SpaceShuttleEntity shuttle)) return;
            var data=player.getPersistentData();
            switch(msg.action) {
                case "engine":
                    data.putBoolean("nexor_shuttle_engine",!data.getBoolean("nexor_shuttle_engine"));
                    player.displayClientMessage(Component.literal(data.getBoolean("nexor_shuttle_engine")?"§aДВИГАТЕЛИ: ВКЛЮЧЕНЫ":"§cДВИГАТЕЛИ: ВЫКЛЮЧЕНЫ"),true);
                    break;
                case "throttle_up": data.putInt("nexor_shuttle_throttle",Math.min(5,data.getInt("nexor_shuttle_throttle")+1)); break;
                case "throttle_down": data.putInt("nexor_shuttle_throttle",Math.max(1,data.getInt("nexor_shuttle_throttle")-1)); break;
                case "ascend": data.putBoolean("nexor_shuttle_ascend",!data.getBoolean("nexor_shuttle_ascend")); data.putBoolean("nexor_shuttle_descend",false); break;
                case "descend": data.putBoolean("nexor_shuttle_descend",!data.getBoolean("nexor_shuttle_descend")); data.putBoolean("nexor_shuttle_ascend",false); break;
                case "deploy_base": deployBase(player, shuttle); break;
                default: break;
            }
        });
        context.setPacketHandled(true);
    }
    private static void deployBase(ServerPlayer player, SpaceShuttleEntity shuttle) {
        if (!player.serverLevel().dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION) || player.getY()<130.0D) {
            player.displayClientMessage(Component.literal("§cПОДНИМИСЬ В ОТКРЫТЫЙ КОСМОС: БАЗУ НЕЛЬЗЯ РАЗВЕРНУТЬ НА ПОВЕРХНОСТИ ПЛАНЕТЫ."),true); return;
        }
        var data=player.getPersistentData();
        if(data.getBoolean("nexor_shuttle_base_built")) {
            player.displayClientMessage(Component.literal("§eКОСМИЧЕСКАЯ БАЗА УЖЕ СОЗДАНА. КООРДИНАТЫ СОХРАНЕНЫ."),true); return;
        }
        if(!player.getAbilities().instabuild && (count(player,ModItems.STATION_CORE.get())<1 || count(player,ModItems.SOLAR_PANEL.get())<4 || count(player,ModItems.STATION_HULL.get())<24)) {
            player.displayClientMessage(Component.literal("§cНУЖНЫ ДЕТАЛИ: 1 ЯДРО, 4 СОЛНЕЧНЫЕ ПАНЕЛИ И 24 СЕКЦИИ КОРПУСА."),true); return;
        }
        var level=player.serverLevel();
        BlockPos center=BlockPos.containing(shuttle.getX()+12.0D, shuttle.getY()-3.0D, shuttle.getZ()+12.0D);
        level.getChunkAt(center);
        for(int x=-7;x<=7;x++) for(int z=-7;z<=7;z++) {
            boolean rim=Math.abs(x)==7||Math.abs(z)==7;
            level.setBlock(center.offset(x,0,z),rim?Blocks.IRON_BLOCK.defaultBlockState():Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),3);
        }
        for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++) {
            boolean wall=Math.abs(x)==3||Math.abs(z)==3;
            for(int y=1;y<=4;y++) if(wall && !(z==3&&x==0&&y<=2))
                level.setBlock(center.offset(x,y,z),y==4?Blocks.IRON_BLOCK.defaultBlockState():Blocks.TINTED_GLASS.defaultBlockState(),3);
            level.setBlock(center.offset(x,5,z),Blocks.IRON_BLOCK.defaultBlockState(),3);
        }
        level.setBlock(center.offset(0,2,-3),Blocks.GLASS.defaultBlockState(),3);
        level.setBlock(center.offset(0,1,0),Blocks.CRAFTING_TABLE.defaultBlockState(),3);
        level.setBlock(center.offset(1,1,0),Blocks.BARREL.defaultBlockState(),3);
        level.setBlock(center.offset(-1,1,0),Blocks.SEA_LANTERN.defaultBlockState(),3);
        level.setBlock(center.offset(0,6,0),Blocks.BEACON.defaultBlockState(),3);
        for(int side:new int[]{-1,1}) for(int offset=-2;offset<=2;offset++) for(int distance=9;distance<=14;distance++) {
            boolean frame=distance==9||distance==14||Math.abs(offset)==2;
            var state=frame?Blocks.IRON_BLOCK.defaultBlockState():com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState();
            level.setBlock(center.offset(side*distance,0,offset),state,3);
            level.setBlock(center.offset(offset,0,side*distance),state,3);
        }
        if(!player.getAbilities().instabuild) {
            consume(player,ModItems.STATION_CORE.get(),1); consume(player,ModItems.SOLAR_PANEL.get(),4); consume(player,ModItems.STATION_HULL.get(),24);
        }
        data.putBoolean("nexor_shuttle_base_built",true);
        data.putInt("nexor_shuttle_base_x",center.getX()); data.putInt("nexor_shuttle_base_y",center.getY()); data.putInt("nexor_shuttle_base_z",center.getZ());
        player.displayClientMessage(Component.literal("§b§lNEXOR ORBITAL BASE §f— БАЗА РАЗВЁРНУТА. КООРДИНАТЫ СОХРАНЕНЫ ДЛЯ БУДУЩИХ ПОЛЁТОВ."),false);
    }
    private static int count(ServerPlayer p, Item item) { int n=0; for(ItemStack s:p.getInventory().items) if(s.is(item)) n+=s.getCount(); return n; }
    private static void consume(ServerPlayer p, Item item, int amount) { int left=amount; for(ItemStack s:p.getInventory().items) { if(left<=0)break; if(s.is(item)){int take=Math.min(left,s.getCount());s.shrink(take);left-=take;} } }
}