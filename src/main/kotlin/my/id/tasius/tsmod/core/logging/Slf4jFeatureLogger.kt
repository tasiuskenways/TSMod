package my.id.tasius.tsmod.core.logging

import my.id.tasius.tsmod.config.ModConfigBundle
import my.id.tasius.tsmod.utils.MOD_ID
import org.slf4j.LoggerFactory as Slf4jLoggerFactory

class Slf4jFeatureLoggerFactory(
    config: ModConfigBundle
) : LoggerFactory {
    private val enabled = config.logging.enabled
    private val minimumLevel = LogLevel.parse(config.logging.level)
    private val delegate = Slf4jLoggerFactory.getLogger(MOD_ID)

    override fun tagged(tag: String): Logger = Slf4jFeatureLogger(tag, enabled, minimumLevel, delegate)
}

private class Slf4jFeatureLogger(
    private val tag: String,
    private val enabled: Boolean,
    private val minimumLevel: LogLevel,
    private val delegate: org.slf4j.Logger
) : Logger {
    override fun debug(message: String, throwable: Throwable?) = log(LogLevel.DEBUG, message, throwable)
    override fun info(message: String, throwable: Throwable?) = log(LogLevel.INFO, message, throwable)
    override fun warn(message: String, throwable: Throwable?) = log(LogLevel.WARN, message, throwable)
    override fun error(message: String, throwable: Throwable?) = log(LogLevel.ERROR, message, throwable)

    private fun log(level: LogLevel, message: String, throwable: Throwable?) {
        if (!enabled || level.ordinal < minimumLevel.ordinal) {
            return
        }
        val taggedMessage = "[$tag] $message"
        when (level) {
            LogLevel.DEBUG -> if (throwable == null) delegate.debug(taggedMessage) else delegate.debug(taggedMessage, throwable)
            LogLevel.INFO -> if (throwable == null) delegate.info(taggedMessage) else delegate.info(taggedMessage, throwable)
            LogLevel.WARN -> if (throwable == null) delegate.warn(taggedMessage) else delegate.warn(taggedMessage, throwable)
            LogLevel.ERROR -> if (throwable == null) delegate.error(taggedMessage) else delegate.error(taggedMessage, throwable)
        }
    }
}
