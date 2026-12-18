package me.sosedik.kiterino.event.entity;

import java.util.function.Predicate;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Called when some item needs a projectile for further actions.
 * <p>
 * This is a query rather than a one-off action: it fires whenever the server
 * looks up a projectile, so a single shot may fire it several times
 * (e.g., once when starting to draw a bow, and again when releasing it).
 * Listeners should not have side effects that assume one call per shot.
 */
// Kiterino - Add EntityLoadsProjectileEvent
public class EntityLoadsProjectileEvent extends EntityEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final ItemStack weapon;
    private final Predicate<ItemStack> projectileValidator;
    private ItemStack projectile;

    /**
     * Constructs a new projectile loading event.
     *
     * @param entity              entity firing the weapon
     * @param weapon              weapon requesting the projectile
     * @param projectile          initial projectile, or null for none
     * @param projectileValidator checks whether an item is a valid projectile for the weapon
     */
    public EntityLoadsProjectileEvent(LivingEntity entity, ItemStack weapon, @Nullable ItemStack projectile, Predicate<ItemStack> projectileValidator) {
        super(entity);
        this.weapon = weapon;
        this.projectile = projectile == null ? ItemStack.empty() : projectile;
        this.projectileValidator = projectileValidator;
    }

    /**
     * Returns the entity firing the weapon.
     *
     * @return the entity firing the weapon
     */
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity) this.entity;
    }

    /**
     * Returns the weapon requesting the projectile.
     *
     * @return weapon
     */
    public ItemStack getWeapon() {
        return this.weapon;
    }

    /**
     * Returns the projectile that will be submitted to the weapon.
     * {@link ItemStack#isEmpty()} items mean no projectile.
     *
     * @return projectile
     */
    public ItemStack getProjectile() {
        return this.projectile;
    }

    /**
     * Sets the projectile that will be used by the weapon.
     *
     * @param projectile projectile
     */
    public void setProjectile(@Nullable ItemStack projectile) {
        this.projectile = projectile == null ? ItemStack.empty() : projectile;
    }

    /**
     * Checks whether the provided item can be fired from the weapon.
     * <br>
     * You may still provide a non-fireable projectile to it.
     *
     * @param item projectile item
     * @return whether the provided item can be fired from the weapon
     */
    public boolean canBeFired(@Nullable ItemStack item) {
        return item != null && this.projectileValidator.test(item);
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

}
