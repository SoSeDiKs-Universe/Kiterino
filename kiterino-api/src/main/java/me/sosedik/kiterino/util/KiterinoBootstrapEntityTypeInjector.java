package me.sosedik.kiterino.util;

import java.util.function.Consumer;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.EntityType;
import org.jspecify.annotations.Nullable;

/**
 * Used for injecting custom EntityTypes.
 * <br>
 * <b>Can be used only during the bootstrap phase.</b>
 */
public final class KiterinoBootstrapEntityTypeInjector {

    static @Nullable IKiterinoBootstrapEntityTypeInjector injector;

    private KiterinoBootstrapEntityTypeInjector() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Inject entity types in the class using the plugin's name as namespace.
     * Keys will be fetched from EntityType field names.
     * <br>
     * <b>Can be used only during the bootstrap phase.</b>
     *
     * @param entityTypesClass       class with public static final EntityType instances
     * @param nmsEntityTypesClass    class with public static final NMS EntityType instances
     * @param entityTypeDataProvider provides EntityTypeData for the entity
     * @param attributeProvider      provides AttributeSupplier for the entity
     * @throws IllegalStateException if not in bootstrap phase
     */
    public static void injectEntityTypes(Class<?> entityTypesClass, Class<?> nmsEntityTypesClass, Function<Key, Object> entityTypeDataProvider, Consumer<Key> attributeProvider) {
        if (injector == null) throw new IllegalStateException("Can't inject EntityType outside bootstrap phase!");
        injector.addEntityTypes(entityTypesClass, nmsEntityTypesClass, entityTypeDataProvider, attributeProvider);
    }

    /**
     * Injects a custom entity type.
     * If the key is null, it will be calculated from Plugin's provided namespace
     * and EntityType field's name as a key.
     * <br>
     * <b>Can be used only during the bootstrap phase.</b>
     *
     * @param key entity type key
     * @return injected EntityType
     * @throws IllegalStateException if not in bootstrap phase
     */
    public static EntityType injectEntityType(Key key) {
        if (injector == null) throw new IllegalStateException("Can't inject EntityType outside bootstrap phase!");
        return (EntityType) injector.allocateEnum(key);
    }

}
