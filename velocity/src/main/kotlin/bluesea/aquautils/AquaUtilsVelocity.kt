package bluesea.aquautils

import bluesea.aquautils.brigadier.VelocityArgumentTypeRegistry
import bluesea.aquautils.brigadier.VelocityBrigadierMapper
import bluesea.aquautils.common.AquaUtilsConfig
import bluesea.aquautils.common.Constants
import bluesea.aquautils.common.Controller
import bluesea.aquautils.compat.LimboCompat
import bluesea.aquautils.compat.PacketEventsCompat
import com.google.inject.Inject
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent
import com.velocitypowered.api.plugin.Dependency
import com.velocitypowered.api.plugin.Plugin
import com.velocitypowered.api.plugin.PluginContainer
import com.velocitypowered.api.plugin.annotation.DataDirectory
import com.velocitypowered.api.proxy.ProxyServer
import java.nio.file.Files
import java.nio.file.Path
import kotlin.jvm.optionals.getOrNull
import org.incendo.cloud.SenderMapper
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.translations.TranslationBundle
import org.incendo.cloud.translations.velocity.VelocityTranslationBundle
import org.incendo.cloud.velocity.VelocityCommandManager
import org.slf4j.Logger

@Plugin(
    id = Constants.ID,
    name = Constants.NAME,
    version = Constants.VERSION,
    authors = ["bluegreensea"],
    dependencies = [
        Dependency(id = "mckotlin-velocity"),
        Dependency(id = "limboapi", optional = true),
        Dependency(id = "packetevents", optional = true)
    ]
)
class AquaUtilsVelocity @Inject constructor(
    val proxyServer: ProxyServer,
    private val pluginContainer: PluginContainer,
    private val logger: Logger,
    @DataDirectory dataDirectory: Path
) {
    private val pluginListener = PluginListener(this)

    private val config: AquaUtilsConfig

    private lateinit var velocityCommandManager: VelocityCommandManager<VelocityAudience>

    val limboFactory = proxyServer.pluginManager.getPlugin("limboapi").flatMap(PluginContainer::getInstance).getOrNull()
    private val packetEvents = proxyServer.pluginManager.isLoaded("packetevents")

    lateinit var limboCompat: LimboCompat

    private lateinit var packetEventsCompat: PacketEventsCompat

    init {
        if (!Files.exists(dataDirectory)) {
            Files.createDirectory(dataDirectory)
        }
        config = AquaUtilsConfig(dataDirectory)
    }

    @Suppress("UNUSED_PARAMETER")
    @Subscribe
    fun onProxyInitialization(event: ProxyInitializeEvent) {
        config.load()

        val audienceProvider = VelocityAudienceProvider(proxyServer)
        Controller.init(
            VelocityAudience(proxyServer.consoleCommandSource),
            audienceProvider
        )
        velocityCommandManager = VelocityCommandManager(
            pluginContainer,
            proxyServer,
            ExecutionCoordinator.builder<VelocityAudience>().synchronizeExecution().build(),
            SenderMapper.create(audienceProvider::get, VelocityAudience::source)
        )

        val extractor = VelocityLocaleExtractor()
        val coreBundle = TranslationBundle.core(extractor)
        velocityCommandManager.captionRegistry().registerProvider(coreBundle)
        val velocityBundle = VelocityTranslationBundle.velocity(extractor)
        velocityCommandManager.captionRegistry().registerProvider(velocityBundle)

        VelocityArgumentTypeRegistry.replace(logger)
        val velocityBrigadierManager = VelocityBrigadierMapper(velocityCommandManager)
        velocityBrigadierManager.registerMappings()

        Controller.register(velocityCommandManager, audienceProvider)

        PluginCommand.register(velocityCommandManager, proxyServer)

        proxyServer.eventManager.register(this, pluginListener)

        // other plugins
        if (limboFactory != null) {
            limboCompat = LimboCompat(this, limboFactory)
            logger.info("enabled limboAPI support")
        }
        if (packetEvents) {
            packetEventsCompat = PacketEventsCompat(this)
            logger.info("enabled packetevents support")
        }

        logger.info("aquautils 啟動完畢!")
    }

    @Suppress("UNUSED_PARAMETER")
    @Subscribe
    fun onProxyShutdownEvent(event: ProxyShutdownEvent) {
        if (Controller.ytFetcher != null && Controller.ytFetcher!!.chatLooper.isAlive) {
            Controller.ytLiveIdRecord = Controller.ytFetcher!!.liveId
            logger.info("[YTChat] 執行中, 存檔狀態: {}", Controller.ytLiveIdRecord)
            Controller.ytFetcher!!.sendMsgs = false
            Controller.ytFetcher!!.chatLooper.interrupt()
        }
        proxyServer.eventManager.unregisterListener(this, pluginListener)
        proxyServer.eventManager.unregisterListener(this, pluginVVListener)
        if (limboFactory != null) {
            limboCompat.shutdown()
        }
        if (packetEvents) {
            packetEventsCompat.shutdown()
        }

        if (::velocityCommandManager.isInitialized) {
            velocityCommandManager.rootCommands().forEach(proxyServer.commandManager::unregister)
        }
        VelocityArgumentTypeRegistry.restore(logger)

        config.save()

        logger.info("aquautils 已關閉!")
    }
}
