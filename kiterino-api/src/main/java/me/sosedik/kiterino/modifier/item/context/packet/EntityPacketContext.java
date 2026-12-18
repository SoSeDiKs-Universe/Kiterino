package me.sosedik.kiterino.modifier.item.context.packet;

import java.util.function.Supplier;
import me.sosedik.kiterino.modifier.item.context.ItemModifierContext;
import me.sosedik.kiterino.modifier.item.context.ItemModifierContextType;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * Wrapper around packet containing an entity.
 */
public abstract class EntityPacketContext extends BasePacketContext {

    protected @Nullable Entity entity;
    protected boolean fetchedEntity;
    private final @Nullable World world;
    private final int entityId;
    private final @Nullable Supplier<@Nullable Entity> entityFetcher;

    /**
     * Constructs wrapper around a packet that contains an entity.
     *
     * @param contextType   context type
     * @param parentContext parent context
     * @param packet        nms packet
     * @param world         world instance
     * @param entityId      internal entity id
     * @param entityFetcher entity supplier
     */
    protected EntityPacketContext(ItemModifierContextType contextType, @Nullable ItemModifierContext parentContext, Object packet, @Nullable World world, int entityId, @Nullable Supplier<@Nullable Entity> entityFetcher) {
        super(contextType, parentContext, packet);
        this.world = world;
        this.entityId = entityId;
        this.entityFetcher = entityFetcher;
        this.fetchedEntity = entityFetcher == null;
    }

    /**
     * Gets the internal entity id.
     *
     * @return the entity id
     */
    public int getEntityId() {
        return this.entityId;
    }

    /**
     * Get the world the entity's in.
     *
     * @return world
     */
    public @Nullable World getWorld() {
        return this.world;
    }

    /**
     * Fetches the Bukkit entity by its internal id.
     *
     * @return bukkit entity
     */
    public @Nullable Entity getEntity() {
        if (this.fetchedEntity) return this.entity;
        this.fetchedEntity = true;
        if (this.entityFetcher != null) this.entity = this.entityFetcher.get();
        return this.entity;
    }

    /**
     * Checks whether the entity was fetched.
     *
     * @return whether the entity was fetched
     */
    public boolean isFetched() {
        return this.fetchedEntity;
    }

}
