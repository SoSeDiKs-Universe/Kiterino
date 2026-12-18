package me.sosedik.kiterino.util;

import java.util.function.Consumer;
import java.util.function.Function;
import net.kyori.adventure.key.Key;

/**
 * Internal handler for injecting custom EntityTypes.
 */
public interface IKiterinoBootstrapEntityTypeInjector extends IKiterinoBootstrapEnumInjector {

    /**
     * Injects entity types from the provided classes.
     *
     * @param entityTypesClass       class with public static final EntityType instances
     * @param nmsEntityTypesClass    class with public static final NMS EntityType instances
     * @param entityTypeDataProvider provides EntityTypeData for the entity
     * @param attributeProvider      provides AttributeSupplier for the entity
     */
    void addEntityTypes(Class<?> entityTypesClass, Class<?> nmsEntityTypesClass, Function<Key, Object> entityTypeDataProvider, Consumer<Key> attributeProvider);

}
