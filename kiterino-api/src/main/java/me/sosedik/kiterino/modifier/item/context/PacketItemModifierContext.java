package me.sosedik.kiterino.modifier.item.context;


/**
 * Item modifier context that has an NMS packet.
 */
public interface PacketItemModifierContext extends ItemModifierContext {

    /**
     * The item packet that was in the base of this context.
     *
     * @return the item packet, if present
     */
    Object getPacket();

}
