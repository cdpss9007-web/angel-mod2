package com.example.angelporcelainfly.item;

import com.example.angelporcelainfly.AngelPorcelainFlyMod;
import com.example.angelporcelainfly.entity.PorcelainAngelFlyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class PorcelainAngelFlyStatueItem extends Item {

    private static final DustColorTransitionOptions SUMMON_PARTICLE =
            new DustColorTransitionOptions(
                    new Vector3f(0.98F, 0.96F, 0.92F),
                    new Vector3f(0.95F, 0.78F, 0.36F),
                    1.1F
            );

    public PorcelainAngelFlyStatueItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockPos spawnPos = clickedPos.relative(face);

        if (level instanceof ServerLevel serverLevel) {
            ItemStack stack = context.getItemInHand();
            PorcelainAngelFlyEntity angel = AngelPorcelainFlyMod.PORCELAIN_ANGEL_FLY.get()
                    .spawn(serverLevel, stack, context.getPlayer(), spawnPos, MobSpawnType.SPAWN_EGG, true, false);

            if (angel != null) {
                if (context.getPlayer() != null) {
                    float yaw = context.getPlayer().getYRot() + 180.0F;
                    angel.setYRot(yaw);
                    angel.setYBodyRot(yaw);
                    angel.setYHeadRot(yaw);
                }

                serverLevel.playSound(
                        null,
                        spawnPos,
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL,
                        0.9F,
                        1.15F
                );

                serverLevel.sendParticles(
                        SUMMON_PARTICLE,
                        angel.getX(),
                        angel.getY() + 1.1D,
                        angel.getZ(),
                        24,
                        0.45D,
                        0.55D,
                        0.45D,
                        0.02D
                );

                if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.CONSUME;
        }

        return InteractionResult.SUCCESS;
    }
}
