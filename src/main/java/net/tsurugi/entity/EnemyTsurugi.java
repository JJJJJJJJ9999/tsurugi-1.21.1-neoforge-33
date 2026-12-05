package net.tsurugi.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A Rokuhara Tsurugi. It patrols the air above its base and fights like a player in a Tsurugi: it climbs above its
 * target, dives down onto it (the faster the dive the harder the hit) and swings back up for another pass.
 * Wears the same default (red) Tsurugi as the player.
 */
public class EnemyTsurugi extends Monster {
    /** Blocks per tick, the same top speed as a player (35 blocks per second). */
    public static final double MAX_SPEED = 1.75;
    public static final float BASE_DAMAGE = 10.0F;
    public static final float MAX_DAMAGE = 40.0F;
    private static final int CLIMB = 0;
    private static final int DIVE = 1;

    private int phase = CLIMB;
    private int phaseTicks;
    private int hitCooldown;
    private Vec3 patrolPoint;
    private int patrolTicks;

    public EnemyTsurugi(EntityType<? extends EnemyTsurugi> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource src) {
        return false;
    }

    /** Flies: velocity is set by the AI below and applied as it is, with no gravity or friction. */
    @Override
    public void travel(Vec3 input) {
        move(MoverType.SELF, getDeltaMovement());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (hitCooldown > 0) hitCooldown--;
        LivingEntity t = getTarget();
        Vec3 v = getDeltaMovement();
        if (t == null || !t.isAlive() || distanceToSqr(t) > 90.0 * 90.0) {
            if (t != null) setTarget(null);
            patrol(v);
        } else {
            attack(t, v);
        }
        Vec3 nv = getDeltaMovement();
        if (nv.horizontalDistanceSqr() > 0.0004) {
            float yaw = (float) (Mth.atan2(nv.z, nv.x) * Mth.RAD_TO_DEG) - 90.0F;
            setYRot(yaw);
            yBodyRot = yaw;
            yHeadRot = yaw;
        }
        if (nv.lengthSqr() > 0.6 && level() instanceof ServerLevel sl && tickCount % 2 == 0) {
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.9, getZ(), 1, 0.2, 0.2, 0.2, 0.01);
        }
    }

    private void steer(Vec3 dir, double accel, double max, double drag) {
        Vec3 v = getDeltaMovement().scale(drag).add(dir.normalize().scale(accel));
        double len = v.length();
        if (len > max) v = v.scale(max / len);
        setDeltaMovement(v);
    }

    private void patrol(Vec3 v) {
        BlockPos home = hasRestriction() ? getRestrictCenter() : blockPosition();
        int radius = hasRestriction() ? (int) Math.max(20, getRestrictRadius() - 10) : 40;
        if (patrolPoint == null || patrolTicks-- <= 0 || position().distanceToSqr(patrolPoint) < 36.0) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double r = random.nextDouble() * radius;
            patrolPoint = new Vec3(home.getX() + Math.cos(ang) * r, home.getY() + 12 + random.nextInt(20), home.getZ() + Math.sin(ang) * r);
            patrolTicks = 200;
        }
        steer(patrolPoint.subtract(position()), 0.04, 0.55, 0.96);
    }

    private void attack(LivingEntity t, Vec3 v) {
        Vec3 tp = t.position().add(0.0, t.getBbHeight() * 0.5, 0.0);
        phaseTicks++;
        if (phase == CLIMB) {
            // get above and back off, building height for the next dive
            Vec3 away = position().subtract(tp);
            Vec3 flat = new Vec3(away.x, 0.0, away.z);
            if (flat.lengthSqr() < 1.0E-4) flat = new Vec3(1.0, 0.0, 0.0);
            Vec3 goal = tp.add(flat.normalize().scale(10.0)).add(0.0, 22.0, 0.0);
            steer(goal.subtract(position()), 0.12, 1.0, 0.97);
            if ((getY() > tp.y + 14.0 && position().distanceTo(goal) < 14.0) || phaseTicks > 90) {
                phase = DIVE;
                phaseTicks = 0;
            }
        } else {
            Vec3 dir = tp.subtract(position());
            steer(dir, 0.11, MAX_SPEED, 0.99);
            double speed = getDeltaMovement().length();
            if (dir.length() < 2.4 && hitCooldown == 0) {
                float f = (float) Mth.clamp(speed / MAX_SPEED, 0.0, 1.0);
                float dmg = BASE_DAMAGE + (MAX_DAMAGE - BASE_DAMAGE) * f;
                if (t.hurt(damageSources().mobAttack(this), dmg)) {
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.8F);
                    if (level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getY() + t.getBbHeight() * 0.5, t.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                    }
                }
                hitCooldown = 20;
                phase = CLIMB;
                phaseTicks = 0;
                setDeltaMovement(getDeltaMovement().scale(0.4).add(0.0, 0.7, 0.0));
            } else if (phaseTicks > 70 || dir.length() < 1.0) {
                phase = CLIMB;
                phaseTicks = 0;
            }
        }
    }
}
