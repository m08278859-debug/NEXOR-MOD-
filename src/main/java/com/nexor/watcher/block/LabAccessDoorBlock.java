package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LabAccessDoorBlock extends Block {
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape NORTH = Block.box(0, 0, 0, 16, 16, 3);
    private static final VoxelShape SOUTH = Block.box(0, 0, 13, 16, 16, 16);
    private static final VoxelShape WEST = Block.box(0, 0, 0, 3, 16, 16);
    private static final VoxelShape EAST = Block.box(13, 0, 0, 16, 16, 16);
    private final int requiredLevel;
    private final boolean codeLock;

    public LabAccessDoorBlock(Properties properties, int requiredLevel) {
        this(properties, requiredLevel, false);
    }

    public LabAccessDoorBlock(Properties properties, int requiredLevel, boolean codeLock) {
        super(properties);
        this.requiredLevel = requiredLevel;
        this.codeLock = codeLock;
        registerDefaultState(stateDefinition.any().setValue(OPEN, false).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return panelShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : panelShape(state);
    }

    private static VoxelShape panelShape(BlockState state) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos lowerPos = level.getBlockState(pos.below()).is(this) ? pos.below() : pos;
        BlockState lowerState = level.getBlockState(lowerPos);
        boolean open = lowerState.getValue(OPEN);
        if (!open && !hasAccess(player)) {
            player.displayClientMessage(Component.literal(codeLock
                ? "§cКОДОВЫЙ ЗАМОК: НУЖНА СЛУЖЕБНАЯ ЗАПИСКА С КОДОМ 872"
                : "§cДОСТУП ЗАПРЕЩЁН — ТРЕБУЕТСЯ КАРТА УРОВНЯ " + requiredLevel), true);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 0.7F);
            return InteractionResult.CONSUME;
        }

        boolean nextOpen = !open;
        level.setBlock(lowerPos, lowerState.setValue(OPEN, nextOpen), 3);
        BlockPos upperPos = lowerPos.above();
        BlockState upperState = level.getBlockState(upperPos);
        if (upperState.is(this)) level.setBlock(upperPos, upperState.setValue(OPEN, nextOpen), 3);

        level.playSound(null, pos, nextOpen ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
            SoundSource.BLOCKS, 0.8F, nextOpen ? 1.0F : 0.85F);
        player.displayClientMessage(Component.literal(nextOpen ? "§aЗАМОК ОТКРЫТ" : "§7ЗАМОК ЗАКРЫТ"), true);
        return InteractionResult.CONSUME;
    }

    private boolean hasAccess(Player player) {
        if (player.getAbilities().instabuild) return true;
        if (codeLock) return hasCodeNote(player);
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

    private static boolean hasCodeNote(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(Items.WRITTEN_BOOK)) continue;
            CompoundTag tag = stack.getTag();
            if (tag == null || !tag.contains("pages", Tag.TAG_LIST)) continue;
            ListTag pages = tag.getList("pages", Tag.TAG_STRING);
            for (int page = 0; page < pages.size(); page++) {
                if (pages.getString(page).contains("872")) return true;
            }
        }
        return false;
    }
}
