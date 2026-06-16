package bluesea.aquautils.compat

import bluesea.aquautils.AquaUtilsVelocity
import bluesea.aquautils.util.ConnectionUtil
import java.util.concurrent.TimeUnit
import net.elytrium.limboapi.api.Limbo
import net.elytrium.limboapi.api.LimboSessionHandler
import net.elytrium.limboapi.api.player.LimboPlayer

class LimboHandler(private val plugin: AquaUtilsVelocity) : LimboSessionHandler {
    private lateinit var player: LimboPlayer

    override fun onSpawn(server: Limbo, player: LimboPlayer) {
        this.player = player
        this.player.disableFalling()
        plugin.limboCompat.limbo.players.add(player)

        plugin.proxyServer.scheduler
            .buildTask(plugin) { _ ->
                ConnectionUtil.openServersDialog(player.proxyPlayer)
            }
            .repeat(5L, TimeUnit.SECONDS)
            .schedule()
    }

    override fun onDisconnect() {
        plugin.limboCompat.limbo.players.remove(this.player)
    }
}
