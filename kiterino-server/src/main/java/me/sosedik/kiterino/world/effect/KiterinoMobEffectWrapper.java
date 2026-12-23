package me.sosedik.kiterino.world.effect;

import me.sosedik.kiterino.registry.wrapper.KiterinoMobEffectBehaviourWrapper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
// Kiterino - Data-driven mob effects
public class KiterinoMobEffectWrapper extends MobEffect {

    private final KiterinoMobEffectBehaviourWrapper mobEffect;

    public KiterinoMobEffectWrapper(MobEffectCategory category, int color, KiterinoMobEffectBehaviourWrapper mobEffect) {
        super(category, color);
        this.mobEffect = mobEffect;
    }

    public KiterinoMobEffectBehaviourWrapper getWrapper() {
        return this.mobEffect;
    }

    @Override
    public int getBlendInDurationTicks() {
        return this.mobEffect.getBlendInDurationTicks();
    }

    @Override
    public int getBlendOutDurationTicks() {
        return this.mobEffect.getBlendOutDurationTicks();
    }

    @Override
    public int getBlendOutAdvanceTicks() {
        return this.mobEffect.getBlendOutAdvanceTicks();
    }

    @Override
    public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
        return this.mobEffect.applyEffectTick((org.bukkit.entity.LivingEntity) entity.getBukkitEntity(), amplifier);
    }

    @Override
    public void applyInstantaneousEffect(ServerLevel world, @Nullable Entity source, @Nullable Entity attacker, LivingEntity target, int amplifier, double proximity) {
        this.mobEffect.applyInstantaneousEffect(source == null ? null : source.getBukkitEntity(), attacker == null ? null : attacker.getBukkitEntity(), (org.bukkit.entity.LivingEntity) target.getBukkitEntity(), amplifier, proximity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return this.mobEffect.shouldApplyEffectTickThisTick(duration, amplifier);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        this.mobEffect.onEffectStarted((org.bukkit.entity.LivingEntity) entity.getBukkitEntity(), amplifier);
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        this.mobEffect.onEffectAdded((org.bukkit.entity.LivingEntity) entity.getBukkitEntity(), amplifier);
    }

    @Override
    public void onMobRemoved(ServerLevel world, LivingEntity entity, int amplifier, Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED) {
            this.mobEffect.onMobKilled((org.bukkit.entity.LivingEntity) entity.getBukkitEntity(), amplifier);
        }
    }

    @Override
    public void onMobHurt(ServerLevel world, LivingEntity entity, int amplifier, DamageSource source, float amount) {
        this.mobEffect.onMobHurt((org.bukkit.entity.LivingEntity) entity.getBukkitEntity(), amplifier, new CraftDamageSource(source), amount);
    }

    @Override
    public boolean isInstantaneous() {
        return this.mobEffect.isInstantaneous();
    }

}
