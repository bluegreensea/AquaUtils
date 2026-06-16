package bluesea.aquautils.compat

import bluesea.aquautils.AquaUtilsVelocity
import com.github.retrooper.packetevents.event.PacketListener
import com.github.retrooper.packetevents.event.PacketReceiveEvent
import com.github.retrooper.packetevents.event.PacketSendEvent

class PacketEventsPacketListener(private val plugin: AquaUtilsVelocity) : PacketListener {

    override fun onPacketReceive(event: PacketReceiveEvent) {
    }

    override fun onPacketSend(event: PacketSendEvent) {
    }
}
