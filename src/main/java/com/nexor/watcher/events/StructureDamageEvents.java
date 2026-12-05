package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.block.LabAccessDoorBlock;
import com.nexor.watcher.block.ReinforcedWindowBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class StructureDamageEvents {
    private static final Map<String, Integer> VANILLA_DOOR_DAMAGE = new HashMap<>();
    private StructureDamageEvents() {}

    @SubscribeEvent
    public static void onStructureHit(PlayerInteractEvent.LeftClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START)
            return;

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        if (block instanceof ReinforcedWindowBlock) {
            event.setCanceled(true);
            int damage = state.getValue(ReinforcedWindowBlock.DAMAGE);
            if (damage >= 3) {
                level.destroyBlock(pos, false, event.getEntity());
                level.levelEvent(2001, pos, Block.getId(state));
            } else {
                level.setBlock(pos, state.setValue(ReinforcedWindowBlock.DAMAGE, damage + 1), 3);
                level.levelEvent(2001, pos, Block.getId(state));
            }
            return;
        }

        if (block instanceof LabAccessDoorBlock) {
            event.setCanceled(true);
            int damage = state.getValue(LabAccessDoorBlock.DAMAGE);
            if (damage >= 3) {
                level.destroyBlock(pos, false, event.getEntity());
                level.levelEvent(2001, pos, Block.getId(state));
            } else {
                level.setBlock(pos, state.setValue(LabAccessDoorBlock.DAMAGE, damage + 1), 3);
                level.levelEvent(2001, pos, Block.getId(state));
            }
            return;
        }

        // Generated facility doors are vanilla two-block iron doors. Track their
        // durability separately so their existing open/close behavior is preserved.
        if (block == Blocks.IRON_DOOR) {
            event.setCanceled(true);
            BlockPos lowerPos = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
            String key = level.dimension().location() + ":" + lowerPos.asLong();
            int damage = VANILLA_DOOR_DAMAGE.getOrDefault(key, 0) + 1;
            if (damage >= 5) {
                BlockPos upperPos = lowerPos.above();
                BlockState lower = level.getBlockState(lowerPos);
                BlockState upper = level.getBlockState(upperPos);
                level.setBlock(lowerPos, Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(upperPos, Blocks.AIR.defaultBlockState(), 3);
                level.levelEvent(2001, lowerPos, Block.getId(lower));
                level.levelEvent(2001, upperPos, Block.getId(upper));
                VANILLA_DOOR_DAMAGE.remove(key);
            } else {
                VANILLA_DOOR_DAMAGE.put(key, damage);
                level.levelEvent(2001, pos, Block.getId(state));
                event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "§eПовреждение двери: " + damage + "/5"), true);
            }
        }
    }
}
