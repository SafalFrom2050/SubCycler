package com.subtrack.core.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.core.ui.theme.LocalSubCyclerSwirlColors

private const val SOURCE_URL = "https://github.com/SafalFrom2050/SubCycler"
private const val PRIVACY_URL = "https://dif-subcycler.web.app/privacy"
private const val SUPPORT_EMAIL = "safal.sharma.ss@gmail.com"
private const val EMAIL_UNAVAILABLE = "Couldn’t open an email app. You can email $SUPPORT_EMAIL."

@Composable
internal fun AboutSettingsContent(onOpenPrivacy: () -> Unit, onReportBug: () -> Unit) {
    val context = LocalContext.current
    var linkFailed by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SubCyclerSwirlLogo(
            colors = LocalSubCyclerSwirlColors.current,
            size = 48.dp,
            cornerRadius = 15.dp,
            contentDescriptionText = null
        )
        Column {
            ExpressiveBrandWordmark(fontSize = 23.sp)
            Text(
                text = "Open source by Safal Sharma",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    ExpressiveSectionStack {
        SettingsVaultActionRow(
            index = 0,
            count = 2,
            title = "View on GitHub",
            icon = Icons.Default.Code,
            badgeShape = ExpressiveClover4Shape,
            palette = ExpressivePalettes.softSky(),
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = { linkFailed = !context.openSupportLink(SOURCE_URL) }
        )
        SettingsVaultActionRow(
            index = 1,
            count = 2,
            title = "MIT license",
            icon = Icons.Default.Description,
            badgeShape = ExpressiveArchShape,
            palette = ExpressivePalettes.softLavender(),
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = { linkFailed = !context.openSupportLink("$SOURCE_URL/blob/main/LICENSE") }
        )
    }
    ExpressiveSectionStack {
        SettingsVaultActionRow(
            index = 0,
            count = 2,
            title = "Privacy policy",
            icon = Icons.Default.Lock,
            badgeShape = ExpressiveGemShape,
            palette = ExpressivePalettes.softOcean(),
            onClick = onOpenPrivacy
        )
        SettingsVaultActionRow(
            index = 1,
            count = 2,
            title = "Report a bug",
            icon = Icons.Default.BugReport,
            badgeShape = ExpressiveCookie8Shape,
            palette = ExpressivePalettes.softStone(),
            onClick = onReportBug
        )
    }
    if (linkFailed) SupportFeedback("Couldn’t open the link.")
}

@Composable
internal fun PrivacySettingsContent() {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }

    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ExpressiveSectionRow(
                index = 0,
                count = 1,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                border = null
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Your stack works offline",
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        "SubCycler stores your subscriptions, prices, notes, and settings in private " +
                            "storage on this device. There are no accounts, ads, or analytics.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            ExpressiveSectionStack {
                PrivacySection(
                    index = 0,
                    title = "Reminders and calendars",
                    body = "Reminders run on this device. If you enable calendar suggestions, " +
                        "SubCycler reads events from the calendars you choose. It never edits them."
                )
                PrivacySection(
                    index = 1,
                    title = "Backups and sharing",
                    body = "You choose when and where to share your stack. Android may back up " +
                        "your subscriptions. Calendar selections and the rating timer stay on this device."
                )
                PrivacySection(
                    index = 2,
                    title = "Google Play ratings",
                    body = "A local timer counts time in the app. After 20 minutes, Google Play " +
                        "may ask for a rating. You can edit or delete your review in Google Play."
                )
                PrivacySection(
                    index = 3,
                    title = "Bug reports",
                    body = "If you send a report, Safal Sharma receives your email address and " +
                        "message. He keeps them as needed to investigate and reply."
                )
                PrivacySection(
                    index = 4,
                    title = "Deleting your data",
                    body = "Delete subscriptions here or clear app storage in Android Settings. " +
                        "Manage backups separately. Contact the developer about privacy or to " +
                        "request deletion of a support email."
                )
            }
        }
    }
    ExpressiveSectionStack {
        SettingsVaultActionRow(
            index = 0,
            count = 2,
            title = "Email the developer",
            subtitle = SUPPORT_EMAIL,
            icon = Icons.Outlined.Email,
            badgeShape = ExpressiveCookie8Shape,
            palette = ExpressivePalettes.softOcean(),
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = { error = if (context.openSupportEmail()) null else EMAIL_UNAVAILABLE }
        )
        SettingsVaultActionRow(
            index = 1,
            count = 2,
            title = "View full policy online",
            icon = Icons.Default.Description,
            badgeShape = ExpressiveArchShape,
            palette = ExpressivePalettes.softLavender(),
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = { error = if (context.openSupportLink(PRIVACY_URL)) null else "Couldn’t open the link." }
        )
    }
    error?.let { SelectionContainer { SupportFeedback(it) } }
}

@Composable
private fun PrivacySection(index: Int, title: String, body: String) {
    ExpressiveSectionRow(index = index, count = 5) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun BugReportSettingsContent() {
    val context = LocalContext.current
    var description by rememberSaveable { mutableStateOf("") }
    var steps by rememberSaveable { mutableStateOf("") }
    var emailFailed by remember { mutableStateOf(false) }
    val keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    val fieldColors = dialogTextFieldColors().copy(
        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
    )

    OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("What happened?") },
        colors = fieldColors,
        keyboardOptions = keyboard,
        minLines = 2,
        maxLines = 5,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = steps,
        onValueChange = { steps = it },
        label = { Text("Steps to reproduce (optional)") },
        colors = fieldColors,
        keyboardOptions = keyboard,
        minLines = 2,
        maxLines = 5,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        text = "Review the draft in your email app before sending it to $SUPPORT_EMAIL.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 6.dp)
    )
    Button(
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        enabled = description.isNotBlank(),
        onClick = {
            val body = buildString {
                append(description.trim())
                if (steps.isNotBlank()) {
                    append("\n\nSteps to reproduce\n")
                    append(steps.trim())
                }
            }
            emailFailed = !context.openSupportEmail(body)
        }
    ) {
        Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(20.dp))
        Text("Open email app", modifier = Modifier.padding(start = 8.dp))
    }
    if (emailFailed) {
        SelectionContainer {
            SupportFeedback(EMAIL_UNAVAILABLE)
        }
    }
}

@Composable
private fun SupportFeedback(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(horizontal = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }
    )
}

private fun Context.openSupportLink(url: String): Boolean =
    openSupportActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

private fun Context.openSupportEmail(report: String? = null): Boolean {
    val address = "mailto:$SUPPORT_EMAIL"
    val uri = if (report == null) {
        Uri.parse(address)
    } else {
        val subject = Uri.encode("SubCycler bug report")
        val message = Uri.encode(report.replace("\r\n", "\n").replace("\n", "\r\n"))
        Uri.parse("$address?subject=$subject&body=$message")
    }
    return openSupportActivity(Intent(Intent.ACTION_SENDTO, uri))
}

private fun Context.openSupportActivity(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}
