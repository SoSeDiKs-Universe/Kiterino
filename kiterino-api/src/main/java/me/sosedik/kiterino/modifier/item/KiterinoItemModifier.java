package me.sosedik.kiterino.modifier.item;


/**
 * Handles visual modification for injected items.
 */
@FunctionalInterface
public interface KiterinoItemModifier {

    /**
     * Modifies an item before sending it to the client.
     * <p><b>Implementations must override the item type to match one of the vanilla ones.</b>
     *
     * @param contextBox item data
     */
    void modify(ItemContextBox contextBox);

}
