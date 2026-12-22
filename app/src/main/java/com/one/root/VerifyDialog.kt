package com.one.root

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.one.root.ui.MonoFamily
import com.one.root.ui.Palette
import com.one.root.ui.PrimaryButton
import com.one.root.ui.SecondaryButton
import com.one.root.ui.Text
import com.one.root.ui.textStyle
import kotlinx.coroutines.launch

@Composable
fun VerifyDialog(
    kind: VerifyKind,
    fileBase: String,
    caption: String,
    reportBuilder: (String, String) -> String,
    initialToken: String,
    initialChat: String,
    initialUser: String,
    initialUserId: String,
    onSaveTelegram: (String, String, String, String) -> Unit,
    onVerified: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var shot by remember { mutableStateOf<ByteArray?>(null) }
    val pickShot = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            shot = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
        }
    }
    var token by remember { mutableStateOf(initialToken) }
    var chat by remember { mutableStateOf(initialChat) }
    var user by remember { mutableStateOf(initialUser) }
    var userId by remember { mutableStateOf(initialUserId) }
    var linked by remember { mutableStateOf(initialUserId.isNotBlank()) }
    var linking by remember { mutableStateOf(false) }
    var linkCode by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val report = reportBuilder(user, userId)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Palette.Surface)
                .padding(18.dp)
        ) {
            Text(kind.title, textStyle(21f, Palette.Text, FontWeight.Bold))
            Spacer(Modifier.height(4.dp))
            Text(
                if (kind == VerifyKind.VERIFY) {
                    "Send the log as a .txt so this build can be marked verified."
                } else {
                    "Send the log as a .txt so the failure can be fixed and you credited."
                },
                textStyle(12f, Palette.Muted)
            )
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Palette.SurfaceHigh)
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp)
            ) {
                Text(
                    report,
                    textStyle(10f, Palette.TextDim, family = MonoFamily, lineHeight = 14f)
                )
            }
            Spacer(Modifier.height(12.dp))
            if (kind == VerifyKind.VERIFY) {
                SecondaryButton(
                    if (shot == null) "Attach OneSU Manager screenshot"
                    else "Screenshot attached (${shot!!.size / 1024} KB) · change",
                    Modifier.fillMaxWidth()
                ) { pickShot.launch("image/*") }
                Spacer(Modifier.height(8.dp))
            }

            // Telegram identity: proved by sending a one-time code to the bot.
            if (linked) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Palette.Success.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Linked as @$user",
                        textStyle(12f, Palette.Success, FontWeight.SemiBold),
                        Modifier.weight(1f)
                    )
                    SecondaryButton("Unlink") {
                        linked = false
                        user = ""
                        userId = ""
                        linkCode = null
                    }
                }
            } else {
                MiniInput("Telegram username", user) { user = it }
                Spacer(Modifier.height(6.dp))
                if (linkCode != null) {
                    Text(
                        "Send this code to your bot in Telegram:",
                        textStyle(11f, Palette.Muted)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(linkCode!!, textStyle(16f, Palette.Accent, FontWeight.Bold, family = MonoFamily))
                    Spacer(Modifier.height(6.dp))
                }
                SecondaryButton(
                    if (linking) "Waiting for Telegram…" else "Link account",
                    Modifier.fillMaxWidth(),
                    enabled = !linking && token.isNotBlank()
                ) {
                    val code = "1ROOT-" + (100000..999999).random()
                    linkCode = code
                    scope.launch {
                        linking = true
                        status = "Send $code to your bot in Telegram"
                        val identity = VerifyReport.linkTelegram(token.trim(), code)
                        if (identity != null) {
                            user = identity.username
                            userId = identity.userId
                            if (identity.chatId.isNotEmpty()) chat = identity.chatId
                            linked = true
                            onSaveTelegram(token.trim(), chat.trim(), user, userId)
                            status = "Linked as @${identity.username}"
                        } else {
                            status = "Not linked (timeout); try again"
                        }
                        linking = false
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            MiniInput("Telegram bot token", token) { token = it }
            Spacer(Modifier.height(8.dp))
            MiniInput("Telegram chat id (optional)", chat) { chat = it }
            status?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    it,
                    textStyle(
                        11.5f,
                        when {
                            it.startsWith("Linked") || it == "Sent" || it == "Copied" -> Palette.Success
                            else -> Palette.Warn
                        }
                    )
                )
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                if (sending) "Sending…" else "Send .txt to Telegram",
                Modifier.fillMaxWidth(),
                enabled = !sending && token.isNotBlank() && linked
            ) {
                if (kind == VerifyKind.VERIFY && shot == null) {
                    status = "Attach the OneSU Manager screenshot first"
                    return@PrimaryButton
                }
                scope.launch {
                    sending = true
                    status = null
                    var target = chat.trim()
                    if (target.isEmpty()) {
                        status = "Finding chat id…"
                        target = VerifyReport.findChatId(token.trim()) ?: ""
                        if (target.isNotEmpty()) chat = target
                    }
                    if (target.isEmpty()) {
                        sending = false
                        status = "Message your bot once, then retry"
                        return@launch
                    }
                    onSaveTelegram(token.trim(), target, user, userId)
                    val fileName = "1Root-${kind.name.lowercase()}-$fileBase.txt"
                    var result = VerifyReport.sendTelegramDocument(
                        token.trim(), target, fileName, report, caption
                    )
                    val image = shot
                    if (result.isSuccess && kind == VerifyKind.VERIFY && image != null) {
                        result = VerifyReport.sendTelegramPhoto(
                            token.trim(), target, "OneSU-Manager-$fileBase.png", image,
                            "OneSU Manager · $caption"
                        )
                    }
                    sending = false
                    if (result.isSuccess && kind == VerifyKind.VERIFY) onVerified(user)
                    status = result.fold({ "Sent" }, { "Failed: ${it.message}" })
                }
            }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Close", Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
}

@Composable
private fun MiniInput(label: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, textStyle(10f, Palette.Muted, FontWeight.SemiBold))
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = textStyle(12f, Palette.Text, family = MonoFamily),
            cursorBrush = SolidColor(Palette.Accent),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Palette.SurfaceHigh)
                .padding(horizontal = 10.dp, vertical = 9.dp)
        )
    }
}
