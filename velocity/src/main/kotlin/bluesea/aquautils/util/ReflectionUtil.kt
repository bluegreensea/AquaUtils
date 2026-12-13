package bluesea.aquautils.util

import java.lang.reflect.Field

object ReflectionUtil {
    fun <K, V> reflectionMapRemove(mapField: Field, map: Map<K, V>, keyProperty: (K) -> String, matchKey: String): K {
        val mapClass = mapField.type

        @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
        val mapRemoveMethod = mapClass.getDeclaredMethod("remove", Object::class.java)

        var removed: K? = null
        for ((key, value) in map) {
            if (keyProperty.invoke(key) == matchKey) {
                mapRemoveMethod.invoke(map, key)
                removed = key
                break
            }
        }
        if (removed == null) {
            Exception("Couldn't remove $matchKey in ${mapField.declaringClass.name}.${mapField.name}: not exists")
                .printStackTrace()
        }
        return removed!!
    }
}
