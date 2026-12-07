package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

public class LabAccessDoorBlock extends Block {
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final IntegerProperty DAMAGE = IntegerProperty.create("damage", 0, 3);
    private final int requiredLevel;

    public LabAccessDoorBlock(Properties properties, int requiredLevel) {
        super(properties);
        this.requiredLevel = requiredLevel;
        registerDefaultState(stateDefinition.any().setValue(OPEN, false).setValue(DAMAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, DAMAGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : Block.box(0, 0, 0, 16, 16, 16);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!state.getValue(OPEN) && !hasAccess(player)) {
            player.displayClientMessage(Component.literal("§cДОСТУП ЗАПРЕЩЁН — ТРЕБУЕТСЯ КАРТА УРОВНЯ " + requiredLevel), true);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 0.7F);
            return InteractionResult.CONSUME;
        }
        boolean open = !state.getValue(OPEN);
        level.setBlock(pos, state.setValue(OPEN, open), 3);
        level.playSound(null, pos, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
            SoundSource.BLOCKS, 0.8F, open ? 1.0F : 0.85F);
        player.displayClientMessage(Component.literal(open ? "§aДВЕРЬ ОТКРЫТА" : "§7ДВЕРЬ ЗАКРЫТА"), true);
        return InteractionResult.CONSUME;
    }

    private boolean hasAccess(Player player) {
        if (player.getAbilities().instabuild) return true;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (requiredLevel == 1 && (stack.is(ModItems.ACCESS_CARD_BLUE.get())
                    || stack.is(ModItems.ACCESS_CARD_RED.get()) || stack.is(ModItems.ACCESS_CARD_BLACK.get()))) return true;
            if (requiredLevel == 2 && (stack.is(ModItems.ACCESS_CARD_RED.get())
                    || stack.is(ModItems.ACCESS_CARD_BLACK.get()))) return true;
            if (requiredLevel == 3 && stack.is(ModItems.ACCESS_CARD_BLACK.get())) return true;
        }
        return false;
    }
}
