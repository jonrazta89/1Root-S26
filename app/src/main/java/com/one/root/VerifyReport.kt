package com.one.root

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

enum class VerifyKind(val title: String) {
    VERIFY("Verify profile"),
    REPORT("Report profile")
}

/** Builds the "this profile works / does not" report and sends it out. */
object VerifyReport {

    /* No bot is shipped: enter your own token in the verify dialog.  The
     * chat id can stay empty and is discovered from the bot's updates. */
    const val DEFAULT_TG_TOKEN = ""
    const val DEFAULT_TG_CHAT = ""

    private fun appVersion(context: Context): String = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        "${info.versionName} (${info.longVersionCode})"
    }.getOrDefault("?")

    fun build(
        context: Context,
        mode: String,
        profileKey: String,
        profileLabel: String,
        profileMeta: String,
        profileKernel: String,
        verified: Boolean?,
        outcome: String?,
        lastRunInfo: String,
        logText: String,
        username: String,
        userId: String,
        kind: VerifyKind
    ): String {
        val user = username.trim().removePrefix("@")
        val works = kind == VerifyKind.VERIFY
        val stamp = java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        val sb = StringBuilder()

        sb.appendLine("1Root ${if (works) "verification" else "failure report"}")
        sb.appendLine(
            "Result     " + when {
                !works -> "DOES NOT WORK"
                outcome == "ROOTED" -> "WORKS"
                outcome == null -> "NO RUN YET"
                else -> outcome
            }
        )
        sb.appendLine(
            "Reporter   ${if (user.isEmpty()) "unknown" else "@$user"}" +
                if (userId.isNotBlank()) " (verified, id $userId)" else ""
        )
        sb.appendLine("Time       $stamp")
        sb.appendLine()
        sb.appendLine("Profile    $profileKey")
        sb.appendLine("Device     $profileLabel")
        if (profileMeta.isNotBlank()) sb.appendLine("Detail     $profileMeta")
        sb.appendLine("Kernel     $profileKernel")
        sb.appendLine("Mode       $mode")
        sb.appendLine(
            "CVE        " + if (mode == "99491") "CVE-2026-99491 (Wacom HID UAF)"
            else "CVE-2026-98260 (timer/UAF)"
        )
        sb.appendLine()
        sb.appendLine("Phone      ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
        sb.appendLine("Android    ${Build.VERSION.RELEASE} · SDK ${Build.VERSION.SDK_INT}")
        sb.appendLine("Build      ${Build.DISPLAY}")
        sb.appendLine("App        ${appVersion(context)}")
        sb.appendLine("In-app     ${verified?.let { if (it) "verified" else "unverified" } ?: "unknown"}")
        sb.appendLine("Outcome    ${outcome ?: "no run yet"}")
        if (lastRunInfo.isNotBlank()) sb.appendLine("Last run   $lastRunInfo")
        sb.appendLine()
        val logLines = logText.lines().filter { it.isNotBlank() }
        sb.appendLine("──────── log (last ${minOf(logLines.size, 60)} of ${logLines.size} lines) ────────")
        logLines.takeLast(60).forEach { sb.appendLine(it) }
        return sb.toString()
    }

    data class TelegramIdentity(val username: String, val userId: String, val chatId: String)

    private fun getUpdates(token: String): String? = runCatching {
        val url = URL("https://api.telegram.org/bot$token/getUpdates")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    /** Latest chat that talked to the bot, read from getUpdates. */
    suspend fun findChatId(token: String): String? = withContext(Dispatchers.IO) {
        val body = getUpdates(token) ?: return@withContext null
        Regex("\"chat\":\\{\"id\":(-?\\d+)").findAll(body)
            .lastOrNull()?.groupValues?.get(1)
    }

    /**
     * Proves the user owns the Telegram account: they send [code] to the bot
     * and we read the sender of that message back from getUpdates.
     */
    suspend fun linkTelegram(
        token: String,
        code: String,
        timeoutMs: Long = 180000
    ): TelegramIdentity? = withContext(Dispatchers.IO) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val body = getUpdates(token)
            if (body != null) {
                for (chunk in body.split("\"message\":{")) {
                    if (!chunk.contains(code)) continue
                    val username = Regex("\"username\":\"([^\"]+)\"")
                        .find(chunk)?.groupValues?.get(1) ?: continue
                    val uid = Regex("\"from\":\\{\"id\":(\\d+)")
                        .find(chunk)?.groupValues?.get(1) ?: "?"
                    val chat = Regex("\"chat\":\\{\"id\":(-?\\d+)")
                        .find(chunk)?.groupValues?.get(1) ?: ""
                    return@withContext TelegramIdentity(username, uid, chat)
                }
            }
            delay(3000)
        }
        null
    }

    /** Sends the OneSU Manager screenshot to the Telegram bot. */
    suspend fun sendTelegramPhoto(
        token: String,
        chatId: String,
        fileName: String,
        image: ByteArray,
        caption: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val boundary = "----1Root${System.currentTimeMillis()}"
            val url = URL("https://api.telegram.org/bot$token/sendPhoto")
            val conn = url.openConnection() as HttpURLConnection
            try {
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 20000
                conn.readTimeout = 20000
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                conn.outputStream.use { out ->
                    fun field(name: String, value: String) {
                        out.write("--$boundary\r\n".toByteArray(Charsets.UTF_8))
                        out.write(
                            "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                                .toByteArray(Charsets.UTF_8)
                        )
                        out.write(value.toByteArray(Charsets.UTF_8))
                        out.write("\r\n".toByteArray(Charsets.UTF_8))
                    }
                    field("chat_id", chatId)
                    field("caption", caption.take(1000))
                    out.write("--$boundary\r\n".toByteArray(Charsets.UTF_8))
                    out.write(
                        ("Content-Disposition: form-data; name=\"photo\"; " +
                            "filename=\"$fileName\"\r\n").toByteArray(Charsets.UTF_8)
                    )
                    out.write("Content-Type: image/*\r\n\r\n".toByteArray(Charsets.UTF_8))
                    out.write(image)
                    out.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
                if (code !in 200..299) error("Telegram HTTP $code: ${response.take(200)}")
            } finally {
                conn.disconnect()
            }
        }
    }

    /** Sends the report as a .txt document to the Telegram bot. */
    suspend fun sendTelegramDocument(
        token: String,
        chatId: String,
        fileName: String,
        report: String,
        caption: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val boundary = "----1Root${System.currentTimeMillis()}"
            val url = URL("https://api.telegram.org/bot$token/sendDocument")
            val conn = url.openConnection() as HttpURLConnection
            try {
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 20000
                conn.readTimeout = 20000
                conn.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )
                conn.outputStream.use { out ->
                    fun field(name: String, value: String) {
                        out.write("--$boundary\r\n".toByteArray(Charsets.UTF_8))
                        out.write(
                            "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                                .toByteArray(Charsets.UTF_8)
                        )
                        out.write(value.toByteArray(Charsets.UTF_8))
                        out.write("\r\n".toByteArray(Charsets.UTF_8))
                    }
                    field("chat_id", chatId)
                    field("caption", caption.take(1000))
                    out.write("--$boundary\r\n".toByteArray(Charsets.UTF_8))
                    out.write(
                        ("Content-Disposition: form-data; name=\"document\"; " +
                            "filename=\"$fileName\"\r\n").toByteArray(Charsets.UTF_8)
                    )
                    out.write("Content-Type: text/plain\r\n\r\n".toByteArray(Charsets.UTF_8))
                    out.write(report.toByteArray(Charsets.UTF_8))
                    out.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
                if (code !in 200..299) {
                    error("Telegram HTTP $code: ${response.take(200)}")
                }
            } finally {
                conn.disconnect()
            }
        }
    }
}
