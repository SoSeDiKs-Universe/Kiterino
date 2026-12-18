package me.sosedik.kiterino.util;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
interface IKiterinoBootstrapEnumInjector {

    void injectEnums(Class<?> enumsClass);

    Object allocateEnum(Key key);

}
