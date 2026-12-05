package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class GasPipeBlock extends Block {
    public static final BooleanProperty LEAKING = BooleanProperty.create("leaking");

    public GasPipeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEAKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEAKING);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && state.getValue(LEAKING)) {
            level.scheduleTick(pos, this, 20);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        boolean leaking = state.getValue(LEAKING);
        if (player.getItemInHand(hand).is(ModItems.SCREWDRIVER.get())) {
            if (!leaking) {
                player.displayClientMessage(Component.literal("§aТРУБА ЦЕЛАЯ. УТЕЧКИ НЕ ОБНАРУЖЕНО."), true);
                return InteractionResult.CONSUME;
            }
            level.setBlock(pos, state.setValue(LEAKING, false), 3);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.15F);
            player.displayClientMessage(Component.literal("§aУТЕЧКА УСТРАНЕНА. ГАЗОВАЯ ЛИНИЯ ГЕРМЕТИЧНА."), true);
            return InteractionResult.CONSUME;
        }

        if (!leaking) {
            level.setBlock(pos, state.setValue(LEAKING, true), 3);
            level.scheduleTick(pos, this, 20);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.65F, 0.7F);
            player.displayClientMessage(Component.literal("§cПОВРЕЖДЕНИЕ ТРУБЫ! ОБНАРУЖЕНА УТЕЧКА ГАЗА."), true);
        } else {
            player.displayClientMessage(Component.literal("§cГАЗ ВЫХОДИТ ИЗ ТРУБЫ. НУЖНА ОТВЁРТКА ДЛЯ РЕМОНТА."), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LEAKING) && random.nextInt(2400) == 0) {
            level.setBlock(pos, state.setValue(LEAKING, true), 3);
            level.scheduleTick(pos, this, 20);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.45F, 0.65F);
            for (Player nearby : level.getEntitiesOfClass(Player.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(12.0D))) {
                nearby.displayClientMessage(Component.literal("§cАВАРИЯ: ДАТЧИК ЗАФИКСИРОВАЛ УТЕЧКУ ГАЗА."), true);
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos,
                     net.minecraft.util.RandomSource random) {
        if (!state.getValue(LEAKING)) return;

        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
            pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
            5, 0.22D, 0.18D, 0.22D, 0.005D);
        level.sendParticles(ParticleTypes.CLOUD,
            pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D,
            3, 0.3D, 0.15D, 0.3D, 0.01D);

        for (Player player : level.getEntitiesOfClass(Player.class,
                new net.minecraft.world.phys.AABB(pos).inflate(4.0D))) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0, true, true));
            if (level.getGameTime() % 60L == 0L) {
                player.displayClientMessage(Component.literal("§cОПАСНО: ВЫ ВДЫХАЕТЕ ГАЗ. ПОКИНЬТЕ ЗОНУ УТЕЧКИ!"), true);
            }
        }
        level.scheduleTick(pos, this, 20);
    }
}
