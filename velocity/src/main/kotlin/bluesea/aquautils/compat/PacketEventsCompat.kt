package bluesea.aquautils.compat

import bluesea.aquautils.AquaUtilsVelocity
import com.github.retrooper.packetevents.PacketEvents
import com.github.retrooper.packetevents.event.PacketListenerCommon
import com.github.retrooper.packetevents.event.PacketListenerPriority

class PacketEventsCompat(plugin: AquaUtilsVelocity) {
    private var packetEventsListener: PacketListenerCommon

    init {
        packetEventsListener = PacketEventsPacketListener(plugin).asAbstract(PacketListenerPriority.NORMAL)
        PacketEvents.getAPI().eventManager.registerListener(packetEventsListener)
        PacketEvents.getAPI().init()
    }

    fun shutdown() {
        PacketEvents.getAPI().eventManager.unregisterListener(packetEventsListener)
        // PacketEvents.getAPI().terminate()
    }
}
