package bluesea.aquautils.compat

import bluesea.aquautils.AquaUtilsVelocity
import net.elytrium.limboapi.api.LimboFactory
import net.elytrium.limboapi.api.chunk.Dimension

class LimboCompat(private val plugin: AquaUtilsVelocity, private val limboFactory: Any) {
    lateinit var limbo: LimboServer

    init {
        if (limboFactory is LimboFactory) {
            limbo = LimboServer(plugin)
            plugin.proxyServer.eventManager.register(plugin, limbo)
            limbo.world = limboFactory.createVirtualWorld(
                Dimension.OVERWORLD,
                0.0,
                100.0,
                0.0,
                90f,
                0.0f
            )
            limbo.server = limboFactory.createLimbo(limbo.world).setName("LimboLobby").setWorldTime(6000)
        }
    }

    fun shutdown() {
        if (limboFactory is LimboFactory) {
            plugin.proxyServer.eventManager.unregisterListener(this, limbo)
        }
    }
}
