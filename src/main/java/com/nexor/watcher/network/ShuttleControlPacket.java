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
            ServerPlayer player = context.getSender();
            if (player == null) return;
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
                case "dismount":
                    data.putBoolean("nexor_shuttle_engine", false);
                    data.putBoolean("nexor_shuttle_ascend", false);
                    data.putBoolean("nexor_shuttle_descend", false);
                    player.stopRiding();
                    player.displayClientMessage(Component.literal("§eВы покинули кабину ракеты."), true);
                    break;
                default: break;
            }
        });
        context.setPacketHandled(true);
    }
    private static void deployBase(ServerPlayer player, SpaceShuttleEntity shuttle) {
        if (!player.serverLevel().dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION) || player.getY() < 130.0D) {
            player.displayClientMessage(Component.literal("§cПОДНИМИСЬ В ОТКРЫТЫЙ КОСМОС: БАЗУ НЕЛЬЗЯ РАЗВЕРНУТЬ НА ПОВЕРХНОСТИ ПЛАНЕТЫ."), true);
            return;
        }
        var data = player.getPersistentData();
        if (data.getBoolean("nexor_shuttle_base_built")) {
            player.displayClientMessage(Component.literal("§eКОСМИЧЕСКАЯ БАЗА УЖЕ СОЗДАНА. КООРДИНАТЫ СОХРАНЕНЫ."), true);
            return;
        }
        if (!player.getAbilities().instabuild
                && (count(player, ModItems.STATION_CORE.get()) < 1
                || count(player, ModItems.SOLAR_PANEL.get()) < 4
                || count(player, ModItems.STATION_HULL.get()) < 24)) {
            player.displayClientMessage(Component.literal("§cНУЖНЫ ДЕТАЛИ: 1 ЯДРО, 4 СОЛНЕЧНЫЕ ПАНЕЛИ И 24 СЕКЦИИ КОРПУСА."), true);
            return;
        }

        var level = player.serverLevel();
        BlockPos center = BlockPos.containing(shuttle.getX() + 12.0D, shuttle.getY() - 3.0D, shuttle.getZ() + 12.0D);
        level.getChunkAt(center);

        // Reinforced docking deck, pressure-rated outer ring and lit approach markings.
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            boolean rim = Math.abs(x) == 8 || Math.abs(z) == 8;
            level.setBlock(center.offset(x, 0, z),
                    rim ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
            if ((Math.abs(x) == 7 || Math.abs(z) == 7) && (x + z) % 3 == 0)
                level.setBlock(center.offset(x, 1, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        // Sealed habitat with a two-block airlock opening.
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
            for (int y = 1; y <= 4; y++) {
                if (wall && !(z == 3 && x == 0 && y <= 2))
                    level.setBlock(center.offset(x, y, z),
                            y == 4 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
            level.setBlock(center.offset(x, 5, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        level.setBlock(center.offset(0, 2, -3), Blocks.GLASS.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 1, 0), com.nexor.watcher.block.ModBlocks.SPACE_STATION_COMPUTER.get().defaultBlockState(), 3);
        level.setBlock(center.offset(1, 1, 0), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(center.offset(-1, 1, 0), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 1, -2), Blocks.LECTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(2, 1, 1), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(-2, 1, 1), Blocks.SEA_LANTERN.defaultBlockState(), 3);

        // Solar wings: four fixed arrays with iron frames.
        for (int side : new int[]{-1, 1}) for (int offset = -2; offset <= 2; offset++)
            for (int distance = 9; distance <= 14; distance++) {
                boolean frame = distance == 9 || distance == 14 || Math.abs(offset) == 2;
                var panel = frame ? Blocks.IRON_BLOCK.defaultBlockState()
                        : com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState();
                level.setBlock(center.offset(side * distance, 0, offset), panel, 3);
                level.setBlock(center.offset(offset, 0, side * distance), panel, 3);
            }

        // Fixed docking arm points toward the parked shuttle. It does not orbit or move.
        for (int step = 4; step <= 12; step++) {
            for (int width = -1; width <= 1; width++) {
                level.setBlock(center.offset(-step, 2, -step + width), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            level.setBlock(center.offset(-12 + x, 2, -12 + z),
                    (Math.abs(x) == 3 || Math.abs(z) == 3)
                            ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        }
        for (int side : new int[]{-1, 1}) {
            level.setBlock(center.offset(side * 4, 1, 0), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            level.setBlock(center.offset(side * 4, 2, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }
        for (int y = 6; y <= 10; y++) level.setBlock(center.offset(0, y, 0), Blocks.IRON_BARS.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 11, 0), Blocks.END_ROD.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 6, 0), Blocks.BEACON.defaultBlockState(), 3);

        if (!player.getAbilities().instabuild) {
            consume(player, ModItems.STATION_CORE.get(), 1);
            consume(player, ModItems.SOLAR_PANEL.get(), 4);
            consume(player, ModItems.STATION_HULL.get(), 24);
        }
        data.putBoolean("nexor_shuttle_base_built", true);
        data.putInt("nexor_shuttle_base_x", center.getX());
        data.putInt("nexor_shuttle_base_y", center.getY());
        data.putInt("nexor_shuttle_base_z", center.getZ());
        data.putDouble("nexor_shuttle_parked_x", shuttle.getX());
        data.putDouble("nexor_shuttle_parked_y", shuttle.getY());
        data.putDouble("nexor_shuttle_parked_z", shuttle.getZ());
        data.putFloat("nexor_shuttle_parked_yaw", shuttle.getYRot());
        data.putInt("nexor_space_research_stage", Math.max(3, data.getInt("nexor_space_research_stage")));
        player.displayClientMessage(Component.literal("§b§lNEXOR ORBITAL BASE §f— БАЗА РАЗВЁРНУТА. СТЫКОВОЧНАЯ ПЛОЩАДКА И ТЕРМИНАЛ АКТИВНЫ."), false);
        player.displayClientMessage(Component.literal("§7Компьютер в жилом модуле выдаёт исследовательские задания. Терминал у выхода возвращает на орбитальный модуль Земли."), false);
    }
    private static int count(ServerPlayer p, Item item) { int n=0; for(ItemStack s:p.getInventory().items) if(s.is(item)) n+=s.getCount(); return n; }
    private static void consume(ServerPlayer p, Item item, int amount) { int left=amount; for(ItemStack s:p.getInventory().items) { if(left<=0)break; if(s.is(item)){int take=Math.min(left,s.getCount());s.shrink(take);left-=take;} } }
}