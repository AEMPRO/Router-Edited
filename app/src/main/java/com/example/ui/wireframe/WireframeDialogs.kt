package com.example.ui.wireframe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AlertEventUi
import com.example.data.model.AppLanguage
import com.example.data.model.ConnectionSettings
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.DnsProvider
import com.example.data.model.Formatters
import com.example.data.model.RouterConnectionStatus
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.TestFeedback

@Composable
fun WfStatusDialog(
    status: RouterConnectionStatus,
    onlineCount: Int,
    blockedCount: Int,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.Wifi, contentDescription = null, tint = wf.foreground, modifier = Modifier.size(18.dp))
                Text(strings.wfDialogStatusTitle, style = WfCardTitle, color = wf.foreground)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(status.routerModel, style = WfBodySm.copy(fontWeight = FontWeight.Medium), color = wf.foreground)
                Text(
                    text = if (isAr) {
                        "نطاق 5 GHz و 2.4 GHz متصل · $onlineCount نشط · $blockedCount محظور"
                    } else {
                        "5 GHz & 2.4 GHz online · $onlineCount active · $blockedCount blocked"
                    },
                    style = WfXs,
                    color = wf.mutedForeground,
                )
                if (status.message.isNotBlank()) {
                    Text(status.message, style = WfXs, color = wf.mutedForeground)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onRefresh(); onDismiss() }) {
                Text(strings.refresh, color = wf.foreground, style = WfLabelSm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}

@Composable
fun WfAlertsDialog(
    alerts: List<AlertEventUi>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.Notifications, contentDescription = null, tint = wf.foreground, modifier = Modifier.size(18.dp))
                Text(strings.wfDialogAlertsTitle, style = WfCardTitle, color = wf.foreground)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (alerts.isEmpty()) {
                    Text(strings.wfDialogNoAlerts, style = WfBodySm, color = wf.mutedForeground)
                } else {
                    alerts.take(5).forEachIndexed { idx, alert ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(alert.title, style = WfLabelSm, color = wf.foreground)
                            Text(alert.message, style = WfXs, color = wf.mutedForeground)
                            Text(
                                Formatters.formatRelativeTime(alert.timestampEpochMs, lang = lang),
                                style = WfXs,
                                color = wf.mutedForeground,
                            )
                        }
                        if (idx < alerts.take(5).lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = wf.border)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onMarkAllRead(); onDismiss() }) {
                Text(strings.bzDialogMarkRead, color = wf.foreground, style = WfLabelSm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}

@Composable
fun <T> WfOptionPickerDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val wf = rememberWfPalette()
    val strings = NetShieldThemeExt.strings
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = { Text(title, style = WfCardTitle, color = wf.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (value, label) ->
                    val isSel = value == selected
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(value) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSel) wf.secondary else wf.card,
                        border = BorderStroke(1.dp, if (isSel) wf.foreground.copy(alpha = 0.35f) else wf.border),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = label,
                                style = WfBodySm,
                                color = wf.foreground,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSel) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = strings.selectedCd,
                                    tint = wf.foreground,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}

@Composable
fun WfEditDeviceDialog(
    device: DeviceUiModel,
    onDismiss: () -> Unit,
    onSave: (String, DeviceType) -> Unit,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var name by remember { mutableStateOf(device.displayName) }
    var type by remember { mutableStateOf(device.deviceType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = { Text(strings.bzDialogEditDeviceTitle, style = WfCardTitle, color = wf.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.bzDialogDeviceNameLabel, style = WfXs) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.bzDialogDeviceTypeLabel, style = WfXs, color = wf.mutedForeground)
                    DeviceType.entries.chunked(3).forEach { chunk ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            chunk.forEach { t ->
                                val sel = type == t
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { type = t },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (sel) wf.secondary else wf.card,
                                    border = BorderStroke(1.dp, if (sel) wf.foreground.copy(alpha = 0.4f) else wf.border),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(t.label(lang), style = WfXs, color = wf.foreground, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim().ifEmpty { device.originalName }, type) }) {
                Text(strings.save, color = wf.foreground, style = WfLabelSm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}

@Composable
fun WfApplyScheduleDialog(
    devices: List<DeviceUiModel>,
    defaultDayBit: Int,
    onDismiss: () -> Unit,
    onSave: (mac: String, daysMask: Int, startMin: Int, endMin: Int, label: String) -> Unit,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var selectedMac by remember { mutableStateOf(devices.firstOrNull()?.mac.orEmpty()) }
    var label by remember(lang) { mutableStateOf(strings.bzDialogDefaultBedtime) }
    var startHour by remember { mutableIntStateOf(8) }
    var endHour by remember { mutableIntStateOf(21) }
    var daysMask by remember { mutableIntStateOf(1 shl defaultDayBit) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = { Text(strings.wfDialogApplySchedule, style = WfCardTitle, color = wf.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(strings.wfDialogScheduleLabel, style = WfXs) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (devices.isNotEmpty()) {
                    Text(strings.bzDialogDeviceSelect, style = WfXs, color = wf.mutedForeground)
                    devices.take(3).forEach { dev ->
                        val isSel = selectedMac == dev.mac
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedMac = dev.mac },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) wf.secondary else wf.card,
                            border = BorderStroke(1.dp, if (isSel) wf.foreground.copy(alpha = 0.4f) else wf.border),
                        ) {
                            Text(
                                dev.displayName,
                                style = WfXs,
                                color = wf.foreground,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { startHour = (startHour + 1) % 24 },
                        shape = RoundedCornerShape(8.dp),
                        color = wf.muted,
                        border = BorderStroke(1.dp, wf.border),
                    ) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bzDialogStart, style = WfXs, color = wf.mutedForeground)
                            Text(
                                Formatters.formatClockMinutes(startHour * 60, lang),
                                style = WfLabelSm,
                                color = wf.foreground,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { endHour = (endHour + 1) % 24 },
                        shape = RoundedCornerShape(8.dp),
                        color = wf.muted,
                        border = BorderStroke(1.dp, wf.border),
                    ) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bzDialogEnd, style = WfXs, color = wf.mutedForeground)
                            Text(
                                Formatters.formatClockMinutes(endHour * 60, lang),
                                style = WfLabelSm,
                                color = wf.foreground,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Formatters.dayLabelsShort(lang).forEachIndexed { bit, lbl ->
                        val active = (daysMask and (1 shl bit)) != 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) wf.secondary else wf.card)
                                .clickable { daysMask = daysMask xor (1 shl bit) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                lbl,
                                style = WfXs.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                color = if (active) wf.foreground else wf.mutedForeground,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (selectedMac.isNotBlank() && daysMask != 0) {
                        onSave(selectedMac, daysMask, startHour * 60, endHour * 60, label.trim())
                    }
                },
            ) {
                Text(strings.apply, color = wf.foreground, style = WfLabelSm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}

@Composable
fun WfRouterSettingsDialog(
    settings: ConnectionSettings,
    feedback: TestFeedback,
    onSave: (ConnectionSettings) -> Unit,
    onTest: (ConnectionSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val wf = rememberWfPalette()
    val strings = NetShieldThemeExt.strings
    var host by remember { mutableStateOf(settings.routerHost) }
    var user by remember { mutableStateOf(settings.routerUsername) }
    var pass by remember { mutableStateOf(settings.routerPassword) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = { Text(strings.bzSettingsSuperuserAccess, style = WfCardTitle, color = wf.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text(strings.wfDialogRouterIp, style = WfXs) }, singleLine = true)
                OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text(strings.settingsUsernameLabel, style = WfXs) }, singleLine = true)
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text(strings.settingsPasswordLabel, style = WfXs) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                feedback.routerResult?.let { msg ->
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(msg, style = WfXs, color = if (feedback.routerSuccess == true) wf.foreground else wf.destructive)
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = {
                    onTest(settings.copy(routerHost = host.trim(), routerUsername = user.trim(), routerPassword = pass))
                }) {
                    Text(if (feedback.isTestingRouter) strings.settingsTesting else strings.wfDialogTest, color = wf.mutedForeground, style = WfLabelSm)
                }
                TextButton(onClick = {
                    onSave(settings.copy(routerHost = host.trim(), routerUsername = user.trim(), routerPassword = pass))
                }) {
                    Text(strings.save, color = wf.foreground, style = WfLabelSm)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}

@Composable
fun WfDnsSettingsDialog(
    settings: ConnectionSettings,
    feedback: TestFeedback,
    onSave: (ConnectionSettings) -> Unit,
    onTest: (ConnectionSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var provider by remember { mutableStateOf(settings.dnsProvider) }
    var profileId by remember { mutableStateOf(settings.nextDnsProfileId) }
    var apiKey by remember { mutableStateOf(settings.nextDnsApiKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wf.card,
        title = { Text(strings.wfDialogDnsTitle, style = WfCardTitle, color = wf.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    DnsProvider.entries.forEach { p ->
                        val isSel = provider == p
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { provider = p },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) wf.secondary else wf.card,
                            border = BorderStroke(1.dp, if (isSel) wf.foreground.copy(alpha = 0.4f) else wf.border),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    p.label(lang),
                                    style = WfXs,
                                    color = wf.foreground,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                if (provider == DnsProvider.NEXTDNS) {
                    OutlinedTextField(value = profileId, onValueChange = { profileId = it }, label = { Text(strings.settingsNextDnsProfileId, style = WfXs) }, singleLine = true)
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text(strings.settingsNextDnsApiKey, style = WfXs) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
                feedback.dnsResult?.let { msg ->
                    Text(msg, style = WfXs, color = if (feedback.dnsSuccess == true) wf.foreground else wf.destructive)
                }
            }
        },
        confirmButton = {
            Row {
                if (provider != DnsProvider.NONE) {
                    TextButton(onClick = {
                        onTest(settings.copy(dnsProvider = provider, nextDnsProfileId = profileId.trim(), nextDnsApiKey = apiKey.trim()))
                    }) {
                        Text(if (feedback.isTestingDns) strings.settingsTesting else strings.wfDialogTest, color = wf.mutedForeground, style = WfLabelSm)
                    }
                }
                TextButton(onClick = {
                    onSave(settings.copy(dnsProvider = provider, nextDnsProfileId = profileId.trim(), nextDnsApiKey = apiKey.trim()))
                }) {
                    Text(strings.save, color = wf.foreground, style = WfLabelSm)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = wf.mutedForeground, style = WfLabelSm)
            }
        },
    )
}
