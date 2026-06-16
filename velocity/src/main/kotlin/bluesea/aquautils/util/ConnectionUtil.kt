package bluesea.aquautils.util

import bluesea.aquautils.AquaUtilsVelocity
import bluesea.aquautils.common.Controller
import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.util.Dialog
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import net.kyori.adventure.key.Key
import net.kyori.adventure.nbt.CompoundBinaryTag
import net.kyori.adventure.text.Component

object ConnectionUtil {
    private fun isCanChangeConnection(player: Player): Pair<Boolean, InetSocketAddress?> {
        val address = player.remoteAddress.address
        var ip: InetSocketAddress? = null
        var alreadyConnected = true
        try {
            if (Controller.fallbackServerIp.isNotEmpty()) {
                val ipAddress = InetAddress.getByName(Controller.fallbackServerIp)
                ip = InetSocketAddress(ipAddress.hostAddress, Controller.fallbackServerPort)
            } else {
                val url = URI(Controller.serverIpService)
                val urlConnection = url.toURL().openConnection() as HttpURLConnection
                if (urlConnection.responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader(InputStreamReader(urlConnection.inputStream)).use { br ->
                        ip = InetSocketAddress(br.readLine(), Controller.fallbackServerPort)
                    }
                }
            }
            ip?.let {
                alreadyConnected = if (player.virtualHost.get().address != null && it.address != null) {
                    player.virtualHost.get().address.hostAddress == it.address.hostAddress
                } else {
                    player.virtualHost.get().hostName == it.hostName
                }
            }
        } catch (e: Exception) {
            Controller.LOGGER.error("", e)
        }
        return Pair(
            address is Inet4Address && !(address.isAnyLocalAddress || alreadyConnected),
            ip
        )
    }

    fun openServersDialog(player: Player) {
        val dialog = DialogEx(Component.text("伺服器選擇"), Dialog.Type.multi_action)
        dialog.columns(3)
        dialog
            .customDialogAction(Component.text("§d小遊戲伺服器"), "aquautils:server_minigame")
            .customDialogAction(Component.text("§d活動伺服器"), "aquautils:server_event")
            .customDialogAction(Component.text("§d冒險伺服器"), "aquautils:server_adventure")
        if (isCanChangeConnection(player).first) {
            dialog.customDialogAction(Component.text("切換連線"), 50, "aquautils:connection_change")
        } else {
            dialog.body(
                CompoundBinaryTag.builder()
                    .putString("type", "item")
                    .put(
                        "item",
                        CompoundBinaryTag.builder()
                            .putString("id", "lime_wool")
                            .build()
                    )
                    .put(
                        "description",
                        CompoundBinaryTag.builder()
                            .putString("contents", "已使用連線")
                            .build()
                    )
                    .putBoolean("show_tooltip", false)
                    .build()
            )
        }
        dialog.builder().put("actions", dialog.actionsTag.build())
        player.showDialog(dialog)
    }

    fun customAction(plugin: AquaUtilsVelocity, player: Player, actionId: Key) {
        if (actionId.namespace() != "aquautils") return
        when (actionId.value()) {
            "server_minigame" ->
                player.createConnectionRequest(plugin.proxyServer.getServer("minigame").get()).connect()
            "server_event" ->
                player.createConnectionRequest(plugin.proxyServer.getServer("s_event").get()).connect()
            "server_adventure" ->
                player.createConnectionRequest(plugin.proxyServer.getServer("s_adventure").get()).connect()
            "connection_change" -> {
                isCanChangeConnection(player).second?.let {
                    player.transferToHost(it)
                }
            }
        }
    }
}
