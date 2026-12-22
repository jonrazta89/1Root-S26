package com.one.root

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.one.root.ui.ActionRow
import com.one.root.ui.Glyph
import com.one.root.ui.GlyphIcon
import com.one.root.ui.Group
import com.one.root.ui.GroupDivider
import com.one.root.ui.GroupHeader
import com.one.root.ui.MonoFamily
import com.one.root.ui.Palette
import com.one.root.ui.PrimaryButton
import com.one.root.ui.StatusDot
import com.one.root.ui.Text
import com.one.root.ui.textStyle

/**
 * Minimal one-screen flow: three tappable setup steps on top and a hero card
 * with the primary action. Everything else stays automatic.
 */
@Composable
fun MinimalRootScreen(
    version: String,
    busy: Boolean,
    shizukuStatus: ShizukuStatus,
    exploitMode: String,
    selectedProfile: String,
    profileLabel: String,
    profileKernel: String,
    profileModel: String,
    profileMeta: String,
    profileVerified: Boolean?,
    rootGranted: Boolean,
    profileNote: String?,
    managerLabel: String,
    logs: List<LogEntry>,
    onGrant: () -> Unit,
    onDeploy: () -> Unit,
    onRun: () -> Unit,
    onAuto: () -> Unit,
    onPickExploit: () -> Unit,
    onPickProfile: () -> Unit,
    onPickManager: () -> Unit,
    onVerify: () -> Unit,
    onReport: () -> Unit,
    onClean: () -> Unit,
    onOpenManager: () -> Unit,
    onCopyLog: () -> Unit
) {
    val payloadReady = logs.any {
        it.message.startsWith("Deploy finished") || it.message.startsWith("Deploy up to date")
    }
    val rooted = logs.any { it.message.contains("ROOT DONE") }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("1Root", textStyle(30f, Palette.Text, FontWeight.Bold, letterSpacing = -0.5f))
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Palette.Accent.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("v$version", textStyle(11f, Palette.Accent, FontWeight.Bold))
            }
            Spacer(Modifier.weight(1f))
            StatusDot(
                when {
                    busy -> Palette.Warn
                    rooted -> Palette.Success
                    else -> Palette.Accent
                },
                when {
                    busy -> "Working"
                    rooted -> "Rooted"
                    else -> "Ready"
                }
            )
        }
        Text(
            "${Build.MANUFACTURER} ${Build.MODEL}  ·  Android ${Build.VERSION.RELEASE}  ·  $profileKernel",
            textStyle(12f, Palette.Muted, lineHeight = 16f)
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SetupStep(
                1, "Shizuku",
                if (shizukuStatus == ShizukuStatus.GRANTED) "Ready" else "Grant",
                shizukuStatus == ShizukuStatus.GRANTED,
                !busy, onGrant, Modifier.weight(1f)
            )
            SetupStep(
                2, "Payload",
                if (payloadReady) "Deployed" else "Deploy",
                payloadReady,
                !busy, onDeploy, Modifier.weight(1f)
            )
            SetupStep(
                3, "Exploit",
                if (rooted) "Rooted" else "Run",
                rooted,
                !busy, onRun, Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Palette.Accent.copy(alpha = 0.30f), Palette.Surface)
                    )
                )
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "PROFILE",
                textStyle(10f, Palette.Accent, FontWeight.Bold, letterSpacing = 1.6f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                profileModel,
                textStyle(25f, Palette.Text, FontWeight.Bold, letterSpacing = -0.4f),
                textAlign = TextAlign.Center
            )
            if (profileMeta.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    profileMeta,
                    textStyle(11.5f, Palette.Muted, lineHeight = 15f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                profileKernel,
                textStyle(10.5f, Palette.Muted2, family = MonoFamily, lineHeight = 14f),
                textAlign = TextAlign.Center
            )
            if (profileVerified != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    if (profileVerified) "✓ verified" else "✕ unverified",
                    textStyle(10.5f, if (profileVerified) Palette.Success else Palette.Danger, FontWeight.SemiBold),
                    textAlign = TextAlign.Center
                )
            }
            if (!profileNote.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    profileNote,
                    textStyle(10.5f, Palette.Warn, lineHeight = 14f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                if (busy) "Working…" else "Root now",
                Modifier.fillMaxWidth(),
                enabled = !busy,
                onClick = onAuto
            )
        }
        Spacer(Modifier.height(10.dp))

        GroupHeader("Configure")
        Group {
            ActionRow(
                glyph = Glyph.Bolt,
                title = "Mode",
                subtitle = if (exploitMode == "99491") "CVE-2026-99491 (Wacom HID UAF)"
                else "CVE-2026-98260 (timer/UAF)",
                trailing = exploitMode,
                trailingColor = Palette.Accent,
                enabled = !busy,
                onClick = onPickExploit
            )
            GroupDivider(startPadding = 16.dp)
            ActionRow(
                glyph = Glyph.Info,
                title = "Profile",
                subtitle = profileLabel,
                trailing = if (selectedProfile == "auto") "Auto" else "Custom",
                trailingColor = if (selectedProfile == "auto") Palette.Success else Palette.Accent,
                enabled = !busy,
                onClick = onPickProfile
            )
            GroupDivider(startPadding = 16.dp)
            ActionRow(
                glyph = Glyph.Shield,
                title = "Manager",
                subtitle = managerLabel,
                trailing = "Change",
                trailingColor = if (managerLabel == "Auto") Palette.Accent else Palette.Success,
                enabled = !busy,
                divider = profileVerified != true,
                onClick = onPickManager
            )
            if (profileVerified != true && rootGranted) {
                ActionRow(
                    glyph = Glyph.Export,
                    title = "Verify profile",
                    subtitle = "It works · send the log so it can be marked verified",
                    trailing = "Send",
                    trailingColor = Palette.Success,
                    enabled = !busy,
                    divider = true,
                    onClick = onVerify
                )
            }
            if (profileVerified != true) {
                ActionRow(
                    glyph = Glyph.Warning,
                    title = "Report profile",
                    subtitle = "It does not work · send the log to credit your fix",
                    trailing = "Report",
                    trailingColor = Palette.Danger,
                    enabled = !busy,
                    divider = false,
                    onClick = onReport
                )
            }
        }

        GroupHeader("Quick actions")
        Group {
            ActionRow(
                glyph = Glyph.Shield,
                title = "Open manager",
                subtitle = managerLabel,
                trailing = "Open",
                enabled = !busy,
                onClick = onOpenManager
            )
            GroupDivider(startPadding = 16.dp)
            ActionRow(
                glyph = Glyph.Copy,
                title = "Copy log",
                subtitle = "Save the full output",
                trailing = "Copy",
                enabled = true,
                onClick = onCopyLog
            )
            GroupDivider(startPadding = 16.dp)
            ActionRow(
                glyph = Glyph.Trash,
                title = "Clean work dir",
                subtitle = "Remove staged payload files",
                trailing = "Clean",
                enabled = !busy,
                divider = false,
                onClick = onClean
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun SetupStep(
    number: Int,
    title: String,
    subtitle: String,
    done: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (done) Palette.Success.copy(alpha = 0.12f) else Palette.Surface)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (done) Palette.Success else Palette.Accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    GlyphIcon(Glyph.Check, Color.White, Modifier.size(12.dp))
                } else {
                    Text("$number", textStyle(11f, Palette.Accent, FontWeight.Bold))
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(title, textStyle(12f, Palette.Text, FontWeight.SemiBold), Modifier.weight(1f))
        }
        Spacer(Modifier.height(3.dp))
        Text(subtitle, textStyle(10f, Palette.Muted, lineHeight = 13f))
    }
}
