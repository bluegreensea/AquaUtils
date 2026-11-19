package bluesea.aquautils

import bluesea.aquautils.common.Constants
import bluesea.aquautils.common.Controller
import bluesea.aquautils.compat.PacketEventsPacketListener
import bluesea.aquautils.parser.VelocityPlayers
import bluesea.aquautils.util.ConnectionUtil
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.connection.DisconnectEvent
import com.velocitypowered.api.event.connection.PostLoginEvent
import com.velocitypowered.api.event.player.PlayerChatEvent
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent
import com.velocitypowered.api.event.player.PlayerClientBrandEvent
import com.velocitypowered.api.event.player.PlayerCustomClickEvent
import com.velocitypowered.api.event.player.ServerPostConnectEvent
import com.velocitypowered.api.network.ProtocolVersion
import java.util.Optional
import java.util.UUID
import net.kyori.adventure.text.Component

class PluginListener(private val plugin: AquaUtilsVelocity) {
    private val proxyServer = plugin.proxyServer
    private val lobbyPlayer = HashMap<UUID, Int>()

    @Subscribe
    fun onPlayerChat(event: PlayerChatEvent) {
        val player = event.player
        Controller.onPlayerMessage(
            VelocityAudience(player),
            event.message,
            Optional.of(VelocityAudience(proxyServer.consoleCommandSource)),
            VelocityPlayers.allPlayers(proxyServer)
        )
        val kick = Controller.onPlayerDetectSpam(player, event.message)
        if (kick) {
            if (!player.hasPermission("${Constants.ID}.kick.bypass")) {
                player.disconnect(Component.text("已重複3次(含)以上"))
            }
        }
    }

    @Subscribe
    fun onPlayerChooseInitialServer(event: PlayerChooseInitialServerEvent) {
        val player = event.player
        if (player.protocolVersion.equals(ProtocolVersion.MINECRAFT_1_20) ||
            player.protocolVersion.equals(ProtocolVersion.MINECRAFT_1_21)
        ) {
            event.setInitialServer(plugin.proxyServer.getServer("forge").get())
        }
    }

    @Subscribe
    fun onPlayerLogin(event: PostLoginEvent) {
        val player = event.player
        Controller.onPlayerLogin(
            player,
            Optional.of(VelocityAudience(proxyServer.consoleCommandSource)),
            VelocityPlayers.allPlayers(proxyServer)
        )
        if (player.protocolVersion.noLessThan(ProtocolVersion.MINECRAFT_1_21)) {
            VelocityAudience(player).setServerLinks(Controller.getServerLinks())
        }
    }

    @Subscribe
    fun onPlayerServerConnected(event: ServerPostConnectEvent) {
        val player = event.player
        if (player.protocolVersion.noLessThan(ProtocolVersion.MINECRAFT_1_21_6)) {
            player.currentServer.ifPresent { currentServer ->
                if (currentServer.serverInfo.name == Controller.lobbyServer) {
                    ConnectionUtil.openServersDialog(player)
                }
            }
        }
    }

    @Subscribe
    fun onPlayerCustomClickAction(event: PlayerCustomClickEvent) {
        ConnectionUtil.customAction(plugin, event.player(), event.id())
    }

    @Subscribe
    fun onPlayerDisconnect(event: DisconnectEvent) {
        val player = event.player
        Controller.onPlayerDisconnect(
            player,
            Optional.of(VelocityAudience(proxyServer.consoleCommandSource)),
            VelocityPlayers.allPlayers(proxyServer)
        )
        lobbyPlayer.remove(player.uniqueId)

        if (plugin.packetEvents) {
            PacketEventsPacketListener.resetPlayerPuzzle(player.uniqueId)
        }
    }

    @Subscribe
    fun onPlayerClientBrand(event: PlayerClientBrandEvent) {
        Controller.LOGGER.info(event.player.username + " joined with brand " + event.brand)
        if (event.brand.contains("Feather")) { // Feather fabric
            event.player.disconnect(
                Component.empty()
                    .append(Component.translatable("multiplayer.disconnect.generic"))
                    .append(Component.text("\n備註：\n偵測到 Feather，此模組有問題導致此中斷\n請不要使用 Feather"))
            )
        }
    }
}
