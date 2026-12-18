package me.sosedik.kiterino.util;

import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;

import static me.sosedik.kiterino.util.KiterinoUnsafeUtil.getField;
import static me.sosedik.kiterino.util.KiterinoUnsafeUtil.objectFieldOffset;

@SuppressWarnings("unchecked")
@NullMarked
public abstract class KiterinoEnumExtender<T extends Enum<T>> implements IKiterinoBootstrapEnumInjector {

    protected final Field enumNameField = getField(Enum.class, "name");
    protected final Field enumOrdinalField = getField(Enum.class, "ordinal");
    protected final long enumMapKeyUniverse = objectFieldOffset(EnumMap.class, "keyUniverse");
    protected final long enumMapVals = objectFieldOffset(EnumMap.class, "vals");
    protected final Class<T> clazz;
    protected final int originalEnumCount;
    protected final List<T> allocated = new ArrayList<>();

    protected KiterinoEnumExtender() {
        this.clazz = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        this.originalEnumCount = this.clazz.getEnumConstants().length;
    }

    public abstract void injectEnum(T value) throws Exception;

    @Override
    public void injectEnums(Class<?> enumsClass) {
        try {
            for (Field field : enumsClass.getDeclaredFields()) {
                if (field.getType() != this.clazz) continue;

                int modifiers = field.getModifiers();
                if (!Modifier.isPublic(modifiers)) continue;
                if (!Modifier.isStatic(modifiers)) continue;
                if (!Modifier.isFinal(modifiers)) continue;

                T value = (T) field.get(null);
                injectEnum(value);
            }
        } catch (Exception e) {
            throw new KiterinoEnumExtenderRuntimeException("Couldn't inject enum in " + enumsClass, e);
        }
    }

    protected void growEnumMap(EnumMap<?, ?> map, int requiredIndex) {
        Object[] vals = (Object[]) KiterinoUnsafeUtil.getObject(map, this.enumMapVals);
        if (requiredIndex < vals.length) return;
        int newLen = Math.max(vals.length * 2, requiredIndex + 1);
        Object[] newVals = new Object[newLen];
        System.arraycopy(vals, 0, newVals, 0, vals.length);
        Object universe = KiterinoUnsafeUtil.getObject(map, this.enumMapKeyUniverse);
        Object newUniverse = Array.newInstance(universe.getClass().getComponentType(), newLen);
        System.arraycopy(universe, 0, newUniverse, 0, Array.getLength(universe));
        KiterinoUnsafeUtil.putObject(map, this.enumMapVals, newVals);
        KiterinoUnsafeUtil.putObject(map, this.enumMapKeyUniverse, newUniverse);
    }

    @SuppressWarnings({"java:S3011"})
    @Override
    public T allocateEnum(Key key) {
        try {
            T value = KiterinoUnsafeUtil.allocateInstance(this.clazz);

            int ordinal = this.originalEnumCount + this.allocated.size();
            this.enumOrdinalField.set(value, ordinal);
            this.allocated.add(value);

            String enumName = toEnumName(key);
            this.enumNameField.set(value, enumName);

            return value;
        } catch (Exception e) {
            throw new KiterinoEnumExtenderRuntimeException("Couldn't allocate enum: " + key, e);
        }
    }

    @SuppressWarnings("java:S3011")
    protected void injectAllocated() {
        try {
            if (this.allocated.isEmpty()) return;

            T[] newValues = (T[]) Array.newInstance(this.clazz, this.originalEnumCount + this.allocated.size());
            for (int i = 0; i < this.allocated.size(); i++) {
                T material = this.allocated.get(i);
                int ordinal = this.originalEnumCount + i;
                this.enumOrdinalField.set(material, ordinal);
                newValues[ordinal] = material;
            }

            System.arraycopy(this.clazz.getEnumConstants(), 0, newValues, 0, this.originalEnumCount);
            Field valuesField = this.clazz.getDeclaredField("$VALUES");
            KiterinoUnsafeUtil.setField(valuesField, newValues);

            Field enumConstants = Class.class.getDeclaredField("enumConstants");
            enumConstants.setAccessible(true);
            enumConstants.set(this.clazz, null);
            Field enumConstantDirectory = Class.class.getDeclaredField("enumConstantDirectory");
            enumConstantDirectory.setAccessible(true);
            enumConstantDirectory.set(this.clazz, null);
        } catch (Exception e) {
            throw new KiterinoEnumExtenderRuntimeException("Couldn't extend enum", e);
        }
    }

    private static String toEnumName(Key key) {
        return key.asString().toUpperCase(Locale.US).replace(':', '_');
    }

}
