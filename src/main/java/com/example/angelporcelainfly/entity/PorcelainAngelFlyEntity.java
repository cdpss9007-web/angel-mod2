package com.example.angelporcelainfly.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class PorcelainAngelFlyEntity extends PathfinderMob {

    // 白金高光 (#FAF6EC) -> 暖金色 (#F2C75C) 過渡粒子配置
    private static final DustColorTransitionOptions BACK_HALO_PARTICLE =
            new DustColorTransitionOptions(
                    new Vector3f(0.98F, 0.96F, 0.92F),
                    new Vector3f(0.95F, 0.78F, 0.36F),
                    1.15F
            );

    // 周身漂浮微塵粒子（較小粒徑、柔和白金暖光）
    private static final DustColorTransitionOptions FLOATING_MOTE_PARTICLE =
            new DustColorTransitionOptions(
                    new Vector3f(1.00F, 0.98F, 0.94F),
                    new Vector3f(0.92F, 0.74F, 0.34F),
                    0.72F
            );

    private float flapTime;
    private float prevFlapTime;
    private float forwardTilt;
    private float prevForwardTilt;

    public PorcelainAngelFlyEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.FLYING_SPEED, 0.55D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        // 懸停時的微幅自然呼吸起伏
        if (!this.level().isClientSide && this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
        }

        // 計算水平飛行速度以驅動翅膀頻率與前傾姿態
        Vec3 motion = this.getDeltaMovement();
        double horizontalSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);

        this.prevFlapTime = this.flapTime;
        float flapIncrement = (float) (0.18D + Mth.clamp(horizontalSpeed * 1.35D, 0.0D, 0.28D));
        this.flapTime += flapIncrement;

        this.prevForwardTilt = this.forwardTilt;
        float targetTilt = (float) Mth.clamp(horizontalSpeed * 2.2D, 0.0D, 0.56D); // 最大約 32 度前傾
        this.forwardTilt = Mth.lerp(0.14F, this.forwardTilt, targetTilt);

        if (this.level().isClientSide) {
            this.spawnPlatinumGoldParticles(horizontalSpeed, flapIncrement);
        }
    }

    /**
     * 生成三層白金光與漂浮粒子效果：
     * 1. 背後白金光核心光暈與飛行拖尾
     * 2. 周身無重力緩慢升騰的漂浮光塵（漂浮粒子）
     * 3. 隨振翅節奏從翼尖散落的微光粒子
     */
    private void spawnPlatinumGoldParticles(double horizontalSpeed, float flapIncrement) {
        float bodyYawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double backDirX = Math.sin(bodyYawRad);
        double backDirZ = -Math.cos(bodyYawRad);
        double rightDirX = Math.cos(bodyYawRad);
        double rightDirZ = Math.sin(bodyYawRad);

        // 1. 背後白金光核心粒子（每 tick 穩定生成，飛行加速時更密集）
        int backCount = horizontalSpeed > 0.06D ? 2 : 1;
        for (int i = 0; i < backCount; i++) {
            double spread = 0.22D;
            double px = this.getX() + backDirX * 0.36D + (this.random.nextDouble() - 0.5D) * spread;
            double py = this.getY() + 1.18D + (this.random.nextDouble() - 0.5D) * 0.32D;
            double pz = this.getZ() + backDirZ * 0.36D + (this.random.nextDouble() - 0.5D) * spread;

            double vx = backDirX * (0.015D + horizontalSpeed * 0.12D) + (this.random.nextDouble() - 0.5D) * 0.01D;
            double vy = 0.008D + (this.random.nextDouble() - 0.3D) * 0.012D;
            double vz = backDirZ * (0.015D + horizontalSpeed * 0.12D) + (this.random.nextDouble() - 0.5D) * 0.01D;

            this.level().addParticle(BACK_HALO_PARTICLE, px, py, pz, vx, vy, vz);
        }

        // 2. 周身漂浮粒子（低速緩慢漂浮、環繞天使周圍）
        if (this.tickCount % 2 == 0) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.45D + this.random.nextDouble() * 0.85D;
            double px = this.getX() + Math.cos(angle) * radius;
            double py = this.getY() + 0.35D + this.random.nextDouble() * 1.55D;
            double pz = this.getZ() + Math.sin(angle) * radius;

            // 緩慢螺旋上升與微風橫移
            double driftX = -Math.sin(angle) * 0.008D + (this.random.nextDouble() - 0.5D) * 0.006D;
            double driftY = 0.012D + this.random.nextDouble() * 0.014D;
            double driftZ = Math.cos(angle) * 0.008D + (this.random.nextDouble() - 0.5D) * 0.006D;

            this.level().addParticle(FLOATING_MOTE_PARTICLE, px, py, pz, driftX, driftY, driftZ);
        }

        // 每隔數 tick 點綴一顆高亮度白金星芒（END_ROD 柔和漂浮點）
        if (this.tickCount % 7 == 0) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.55D + this.random.nextDouble() * 0.75D;
            double px = this.getX() + Math.cos(angle) * radius;
            double py = this.getY() + 0.60D + this.random.nextDouble() * 1.25D;
            double pz = this.getZ() + Math.sin(angle) * radius;

            this.level().addParticle(
                    ParticleTypes.END_ROD,
                    px, py, pz,
                    (this.random.nextDouble() - 0.5D) * 0.008D,
                    0.016D,
                    (this.random.nextDouble() - 0.5D) * 0.008D
            );
        }

        // 3. 振翅下拍瞬間，從左右翼尖釋放漂浮微光
        float prevSin = Mth.sin(this.flapTime - flapIncrement);
        float currSin = Mth.sin(this.flapTime);
        if (prevSin < 0.0F && currSin >= 0.0F) {
            for (int side : new int[]{-1, 1}) {
                double wingSpan = 0.72D * side;
                double wx = this.getX() + backDirX * 0.28D + rightDirX * wingSpan;
                double wy = this.getY() + 1.28D;
                double wz = this.getZ() + backDirZ * 0.28D + rightDirZ * wingSpan;

                this.level().addParticle(
                        FLOATING_MOTE_PARTICLE,
                        wx, wy, wz,
                        rightDirX * side * 0.018D,
                        -0.006D,
                        rightDirZ * side * 0.018D
                );
            }
        }
    }

    public float getInterpolatedFlapTime(float partialTick) {
        return Mth.lerp(partialTick, this.prevFlapTime, this.flapTime);
    }

    public float getInterpolatedForwardTilt(float partialTick) {
        return Mth.lerp(partialTick, this.prevForwardTilt, this.forwardTilt);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        // 飛行實體免疫墜落判定
    }
}
