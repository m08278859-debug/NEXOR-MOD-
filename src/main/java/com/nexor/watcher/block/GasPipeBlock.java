package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class GasPipeBlock extends Block {
    public static final BooleanProperty LEAKING = BooleanProperty.create("leaking");
    public static final BooleanProperty VALVE_CLOSED = BooleanProperty.create("valve_closed");
    public static final IntegerProperty FAILURE = IntegerProperty.create("failure", 0, 2);
    public static final BooleanProperty ARMED = BooleanProperty.create("armed");

    public GasPipeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
            .setValue(LEAKING, false).setValue(VALVE_CLOSED, false).setValue(FAILURE, 0).setValue(ARMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEAKING, VALVE_CLOSED, FAILURE, ARMED);
    }

    private static int nextFailure(RandomSource random) {
        return random.nextInt(3);
    }

    // Different pipe sections fail after different in-game intervals: 10–40 minutes.
    private static int nextFailureDelay(RandomSource random) {
        return 12000 + random.nextInt(36001);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !state.getValue(LEAKING)) {
            level.setBlock(pos, state.setValue(ARMED, true), 3);
            level.scheduleTick(pos, this, nextFailureDelay(level.getRandom()));
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        boolean leaking = state.getValue(LEAKING);
        boolean valveClosed = state.getValue(VALVE_CLOSED);
        var held = player.getItemInHand(hand);

        if (held.is(ModItems.GAS_VALVE_KEY.get())) {
            if (!leaking) {
                player.displayClientMessage(Component.literal("§7Клапан исправен. Аварийное перекрытие не требуется."), true);
            } else if (!valveClosed) {
                level.setBlock(pos, state.setValue(VALVE_CLOSED, true), 3);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.9F, 0.75F);
                player.displayClientMessage(Component.literal("§eПОДАЧА ГАЗА ПЕРЕКРЫТА. Теперь нужен инструмент для ремонта трубы."), true);
            } else {
                player.displayClientMessage(Component.literal("§eКлапан уже закрыт. Сначала устраните повреждение трубы."), true);
            }
            return InteractionResult.CONSUME;
        }

        if (held.is(ModItems.PIPE_WRENCH.get()) || held.is(ModItems.SEALANT_KIT.get())) {
            if (!leaking) {
                player.displayClientMessage(Component.literal("§aТруба исправна. Повреждений не обнаружено."), true);
                return InteractionResult.CONSUME;
            }
            if (!valveClosed) {
                player.displayClientMessage(Component.literal("§cСначала перекройте подачу газа специальным ключом клапана!"), true);
                return InteractionResult.CONSUME;
            }

            int failure = state.getValue(FAILURE);
            boolean correctTool = failure == 0
                ? held.is(ModItems.PIPE_WRENCH.get())
                : held.is(ModItems.SEALANT_KIT.get());
            if (!correctTool) {
                String required = failure == 0 ? "трубный ключ" : "комплект герметика";
                player.displayClientMessage(Component.literal("§eДля этого повреждения нужен: " + required + "."), true);
                return InteractionResult.CONSUME;
            }

            // A queued 20-tick leak-effect tick may still exist. It will arm a fresh long timer.
            level.setBlock(pos, defaultBlockState().setValue(ARMED, false), 3);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.85F, 1.2F);
            player.displayClientMessage(Component.literal("§aРЕМОНТ ЗАВЕРШЁН. Газовая линия восстановлена."), true);
            return InteractionResult.CONSUME;
        }

        player.displayClientMessage(Component.literal(leaking
            ? "§cУТЕЧКА ГАЗА! Перекройте клапан ключом, затем используйте нужный ремонтный инструмент."
            : "§7Газовая линия работает. Для проверки аварийного клапана нужен специальный ключ."), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LEAKING)) {
            if (!state.getValue(ARMED)) {
                level.setBlock(pos, state.setValue(ARMED, true), 3);
                level.scheduleTick(pos, this, nextFailureDelay(random));
                return;
            }
            int failure = nextFailure(random);
            BlockState damaged = state.setValue(LEAKING, true).setValue(VALVE_CLOSED, false)
                .setValue(FAILURE, failure).setValue(ARMED, false);
            level.setBlock(pos, damaged, 3);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.65F, 0.65F);
            String reason = switch (failure) {
                case 0 -> "ослабло соединение труб";
                case 1 -> "появилась трещина в трубе";
                default -> "коррозия повредила участок трубы";
            };
            for (Player nearby : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(24.0D))) {
                nearby.displayClientMessage(Component.literal("§cАВАРИЯ ГАЗОВОЙ СИСТЕМЫ: " + reason + "! Найдите трубу и устраните утечку."), false);
            }
            level.scheduleTick(pos, this, 20);
            return;
        }

        if (!state.getValue(VALVE_CLOSED)) {
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                5, 0.22D, 0.18D, 0.22D, 0.005D);
            level.sendParticles(ParticleTypes.CLOUD,
                pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D,
                3, 0.3D, 0.15D, 0.3D, 0.01D);

            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(4.0D))) {
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0, true, true));
                if (level.getGameTime() % 60L == 0L) {
                    player.displayClientMessage(Component.literal("§cОПАСНО: ВЫ В ЗОНЕ УТЕЧКИ! Отойдите и перекройте подачу газа."), true);
                }
            }
        }
        level.scheduleTick(pos, this, 20);
    }
}
