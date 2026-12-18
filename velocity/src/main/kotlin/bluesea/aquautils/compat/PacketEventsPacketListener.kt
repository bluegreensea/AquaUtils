package bluesea.aquautils.compat

import bluesea.aquautils.AquaUtilsVelocity
import bluesea.aquautils.common.PuzzleSolverUtil
import com.github.retrooper.packetevents.event.PacketListener
import com.github.retrooper.packetevents.event.PacketReceiveEvent
import com.github.retrooper.packetevents.event.PacketSendEvent
import com.github.retrooper.packetevents.exception.PacketProcessException
import com.github.retrooper.packetevents.manager.server.ServerVersion
import com.github.retrooper.packetevents.protocol.component.ComponentTypes
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemBlockStateProperties
import com.github.retrooper.packetevents.protocol.item.ItemStack
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes
import com.github.retrooper.packetevents.protocol.packettype.PacketType
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientClickWindow
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetCursorItem
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems
import java.util.UUID
import kotlin.concurrent.thread
import net.kyori.adventure.text.Component

class PacketEventsPacketListener(private val plugin: AquaUtilsVelocity) : PacketListener {
    companion object {
        val puzzles = hashMapOf<UUID, PuzzleSolverUtil.PuzzleData>()
        val puzzleSolvers = hashMapOf<UUID, PuzzleSolverUtil.PuzzleSolver>()

        fun resetPlayerPuzzle(uuid: UUID) {
            if (puzzles.contains(uuid)) {
                puzzles.remove(uuid)
            }
            if (puzzleSolvers.contains(uuid)) {
                val executor = puzzleSolvers[uuid]!!.executor
                if (executor.isAlive && !executor.isInterrupted) {
                    executor.interrupt()
                }
                puzzleSolvers.remove(uuid)
            }
        }
    }

    // Serverbound
    override fun onPacketReceive(event: PacketReceiveEvent) {
        if (event.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_21_2)) {
            onContainerClick(event)
            onContainerClose(event)
        }
    }

    // Clientbound
    override fun onPacketSend(event: PacketSendEvent) {
        if (event.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_21_2)) {
            onContainerSetContent(event)
        }
    }

    private fun onContainerSetContent(event: PacketSendEvent) {
        if (event.packetType !== PacketType.Play.Server.WINDOW_ITEMS) return
        val setContent: WrapperPlayServerWindowItems
        try {
            setContent = WrapperPlayServerWindowItems(event)
        } catch (_: PacketProcessException) {
            return
        }
        if (setContent.items.size - 36 < 53) {
            return
        }
        var puzzleType = PuzzleSolverUtil.Type.UNDETERMINE
        var extraData: Any? = null
        var boardSize = 0
        var boardLines = 0
        var boardIndex = 0
        val temp = ArrayList<List<Int>>()
        val temp2 = ArrayList<Int>()
        for (i in 0..53) {
            val item = setContent.items[i]
            val boardValue = item.components.get(ComponentTypes.CUSTOM_MODEL_DATA_LISTS)?.strings?.firstOrNull()
            if (boardValue != null && boardValue != "none") {
                if (puzzleType == PuzzleSolverUtil.Type.UNDETERMINE) {
                    puzzleType = PuzzleSolverUtil.checkType(boardValue)
                    boardSize = PuzzleSolverUtil.getBoardSize(puzzleType)
                }
                if (boardSize != 0) {
                    val value = PuzzleSolverUtil.convertValue(puzzleType, boardValue)
                    temp2.add(value)
                    if (puzzleType == PuzzleSolverUtil.Type.PUZZLE && value == 0) {
                        extraData = Pair(boardLines, boardIndex)
                    }
                    boardIndex++
                    if (boardIndex == boardSize) {
                        temp.add(temp2.toList())
                        temp2.clear()
                        boardLines++
                        boardIndex = 0
                    }
                }
            }
        }
        if (puzzleType == PuzzleSolverUtil.Type.UNDETERMINE) {
            return
        }
        puzzles[event.user.uuid] = PuzzleSolverUtil.PuzzleData(puzzleType, temp.toList(), extraData)
        val hintItem = ItemStack.Builder()
        hintItem.type(ItemTypes.LIGHT)
        hintItem.component(ComponentTypes.CUSTOM_NAME, Component.text("自動解題"))
        hintItem.component(ComponentTypes.BLOCK_STATE, ItemBlockStateProperties(mapOf("level" to "15")))
        hintItem.user(event.user)
        setContent.items[53] = hintItem.build()
    }

    private fun onContainerClick(event: PacketReceiveEvent) {
        if (event.packetType !== PacketType.Play.Client.CLICK_WINDOW) return
        val clickWindow = WrapperPlayClientClickWindow(event)
        if (puzzles.contains(event.user.uuid) && clickWindow.slot == 53) {
            event.isCancelled = true
            if (puzzleSolvers.contains(event.user.uuid)) {
                event.user.sendMessage(Component.text("已在自動解題中"))
                return
            }
            val puzzleData = puzzles[event.user.uuid]!!
            for ((_, solver) in puzzleSolvers) {
                if (solver.type == puzzleData.type) {
                    event.user.sendMessage(Component.text("他人自動解題中"))
                    return
                }
            }
            puzzleSolvers[event.user.uuid] = PuzzleSolverUtil.PuzzleSolver(
                puzzleData.type,
                thread {
                    try {
                        val setCursorItem = WrapperPlayServerSetCursorItem(ItemStack.builder().type(ItemTypes.AIR).user(event.user).build())
                        event.user.sendPacket(setCursorItem)
                        puzzleData.solve(event.user::sendMessage) { slot ->
                            val click = WrapperPlayClientClickWindow(
                                clickWindow.windowId,
                                clickWindow.stateId.get(),
                                slot,
                                0,
                                WrapperPlayClientClickWindow.WindowClickType.PICKUP,
                                null,
                                null
                            )
                            event.user.receivePacketSilently(click)
                            Thread.sleep(75)
                        }
                        event.user.sendMessage(Component.text("已完成自動解題"))
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                        event.user.sendMessage(Component.text("已中斷自動解題"))
                    }
                    resetPlayerPuzzle(event.user.uuid)
                }
            )
        }
    }

    private fun onContainerClose(event: PacketReceiveEvent) {
        if (event.packetType !== PacketType.Play.Client.CLOSE_WINDOW) return
        resetPlayerPuzzle(event.user.uuid)
    }
}
