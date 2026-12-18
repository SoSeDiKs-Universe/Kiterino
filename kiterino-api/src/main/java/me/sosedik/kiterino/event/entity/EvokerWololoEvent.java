package me.sosedik.kiterino.event.entity;

import org.bukkit.entity.Evoker;
import org.bukkit.entity.Sheep;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;

/**
 * Called when {@link Evoker} finishes wololo spell.
 */
// Kiterino - Add EvokerWololoEvent
public class EvokerWololoEvent extends EntityEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Sheep wololoTarget;

    /**
     * Constructs a new wololo event.
     *
     * @param entity       evoker casting the spell
     * @param wololoTarget sheep targeted by the spell
     */
    public EvokerWololoEvent(Evoker entity, Sheep wololoTarget) {
        super(entity);
        this.wololoTarget = wololoTarget;
    }

    @Override
    public Evoker getEntity() {
        return (Evoker) super.getEntity();
    }

    /**
     * Gets the wololo spell target.
     *
     * @return wololo target
     */
    public Sheep getWololoTarget() {
        return this.wololoTarget;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

}
