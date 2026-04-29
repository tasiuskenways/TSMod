package my.id.tasius.tsmod.config

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.outputStream

class JsonConfigLoader {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val configDir: Path = FabricLoader.getInstance().configDir.resolve("tsmod")

    init {
        configDir.createDirectories()
    }

    fun load(): ModConfigBundle {
        val classes = loadList("classes.json", "data/tsmod/defaults/classes.json", Array<ClassConfig>::class.java)?.toList() ?: emptyList()
        val races = loadList("races.json", "data/tsmod/defaults/races.json", Array<RaceConfig>::class.java)?.toList() ?: emptyList()
        val ui = loadObject("ui.json", "data/tsmod/defaults/ui.json", UiConfig::class.java) ?: UiConfig()
        val logging = loadObject("logging.json", "data/tsmod/defaults/logging.json", LoggingConfig::class.java) ?: LoggingConfig()
        val assetPipeline = loadObject("asset_pipeline.json", "data/tsmod/defaults/asset_pipeline.json", AssetPipelineConfig::class.java) ?: AssetPipelineConfig()
        return ModConfigBundle(classes, races, ui, logging, assetPipeline)
    }

    fun saveUiConfig(config: UiConfig) {
        save(configDir.resolve("ui.json"), config)
    }

    private fun <T> loadObject(fileName: String, resourcePath: String, type: Class<T>): T? {
        val path = ensureDefault(fileName, resourcePath)
        return try {
            Files.newBufferedReader(path).use { reader ->
                gson.fromJson(reader, type)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun <T> loadList(fileName: String, resourcePath: String, type: Class<T>): T? {
        val path = ensureDefault(fileName, resourcePath)
        return try {
            Files.newBufferedReader(path).use { reader ->
                gson.fromJson(reader, type)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun ensureDefault(fileName: String, resourcePath: String): Path {
        val path = configDir.resolve(fileName)
        if (!path.exists()) {
            javaClass.classLoader.getResourceAsStream(resourcePath)?.use { input ->
                path.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Missing bundled config resource: $resourcePath")
        }
        return path
    }

    private fun save(path: Path, value: Any) {
        Files.newBufferedWriter(path).use { writer ->
            gson.toJson(value, writer)
        }
    }
}
