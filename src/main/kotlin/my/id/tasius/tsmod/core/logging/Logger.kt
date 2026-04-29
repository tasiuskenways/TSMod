package my.id.tasius.tsmod.core.logging

enum class LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR;

    companion object {
        fun parse(value: String): LogLevel = entries.firstOrNull { it.name == value.uppercase() } ?: INFO
    }
}

interface Logger {
    fun debug(message: String, throwable: Throwable? = null)
    fun info(message: String, throwable: Throwable? = null)
    fun warn(message: String, throwable: Throwable? = null)
    fun error(message: String, throwable: Throwable? = null)
}

interface LoggerFactory {
    fun tagged(tag: String): Logger
}
