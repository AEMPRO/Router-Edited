package com.example.ui.breeze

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Router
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
import androidx.compose.ui.text.input.KeyboardType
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
import java.util.Locale

@Composable
fun BreezeStatusDialog(
    status: RouterConnectionStatus,
    onlineCount: Int,
    blockedCount: Int,
    palette: BreezePalette,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.Router, contentDescription = null, tint = palette.primaryText, modifier = Modifier.size(20.dp))
                Text(strings.wfDialogStatusTitle, style = BreezeTitleLg, color = palette.ink)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(status.routerModel, style = BreezeTitleMd, color = palette.ink)
                Text(
                    text = if (isAr) {
                        "5 GHz و 2.4 GHz متصلان · $onlineCount متصل · $blockedCount مفصول"
                    } else {
                        "5 GHz & 2.4 GHz online · $onlineCount active · $blockedCount blocked"
                    },
                    style = BreezeBodyMd,
                    color = palette.ink2,
                )
                if (status.message.isNotBlank()) {
                    Text(status.message, style = BreezeLabelMd, color = palette.ink2)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onRefresh(); onDismiss() }) {
                Text(strings.bzDialogScanNetwork, color = palette.primaryText, style = BreezeLabelLg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun BreezeAlertsDialog(
    alerts: List<AlertEventUi>,
    palette: BreezePalette,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.Notifications, contentDescription = null, tint = palette.primaryText, modifier = Modifier.size(20.dp))
                Text(strings.wfDialogAlertsTitle, style = BreezeTitleLg, color = palette.ink)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (alerts.isEmpty()) {
                    Text(strings.wfDialogNoAlerts, style = BreezeBodyMd, color = palette.ink2)
                } else {
                    alerts.take(5).forEachIndexed { idx, alert ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(alert.title, style = BreezeLabelLg, color = palette.ink)
                            Text(alert.message, style = BreezeLabelSm, color = palette.ink2)
                            Text(
                                Formatters.formatRelativeTime(alert.timestampEpochMs, lang = lang),
                                style = BreezeLabelSm,
                                color = palette.ink2,
                            )
                        }
                        if (idx < alerts.take(5).lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = palette.line)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onMarkAllRead(); onDismiss() }) {
                Text(strings.bzDialogMarkRead, color = palette.primaryText, style = BreezeLabelLg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun <T> BreezeOptionPickerDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    palette: BreezePalette,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = NetShieldThemeExt.strings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(title, style = BreezeTitleLg, color = palette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (value, label) ->
                    val isSel = value == selected
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(value) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) palette.primarySoft else palette.surface2,
                        border = BorderStroke(1.dp, if (isSel) palette.primary else palette.line),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = label,
                                style = BreezeBodyMd.copy(fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal),
                                color = if (isSel) palette.onPrimarySoft else palette.ink,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSel) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = strings.selectedCd,
                                    tint = palette.primaryText,
                                    modifier = Modifier.size(18.dp),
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
                Text(strings.close, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun BreezeEditDeviceDialog(
    device: DeviceUiModel,
    palette: BreezePalette,
    onDismiss: () -> Unit,
    onSave: (String, DeviceType) -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var name by remember { mutableStateOf(device.displayName) }
    var type by remember { mutableStateOf(device.deviceType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(strings.bzDialogEditDeviceTitle, style = BreezeTitleLg, color = palette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.bzDialogDeviceNameLabel, style = BreezeLabelMd) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.bzDialogDeviceTypeLabel, style = BreezeLabelMd, color = palette.ink2)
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
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { type = t },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) palette.primarySoft else palette.surface2,
                                    border = BorderStroke(1.dp, if (sel) palette.primary else palette.line),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = t.label(lang),
                                            style = BreezeLabelSm,
                                            color = if (sel) palette.onPrimarySoft else palette.ink,
                                            maxLines = 1,
                                        )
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
                Text(strings.save, color = palette.primaryText, style = BreezeLabelLg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun BreezeQuotaDialog(
    device: DeviceUiModel,
    palette: BreezePalette,
    onDismiss: () -> Unit,
    onSaveQuotas: (dailyMb: Double?, weeklyMb: Double?, monthlyMb: Double?) -> Unit,
) {
    val strings = NetShieldThemeExt.strings
    var dailyGb by remember(device.dailyQuotaMb) {
        mutableStateOf(device.dailyQuotaMb?.let { String.format(Locale.US, "%.1f", it / 1024.0) }.orEmpty())
    }
    var weeklyGb by remember(device.weeklyQuotaMb) {
        mutableStateOf(device.weeklyQuotaMb?.let { String.format(Locale.US, "%.1f", it / 1024.0) }.orEmpty())
    }
    var monthlyGb by remember(device.monthlyQuotaMb) {
        mutableStateOf(device.monthlyQuotaMb?.let { String.format(Locale.US, "%.1f", it / 1024.0) }.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(strings.wfDialogQuotasTitle, style = BreezeTitleLg, color = palette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    strings.bzDialogQuotasDesc.replace("%s", device.displayName),
                    style = BreezeLabelSm,
                    color = palette.ink2,
                )
                OutlinedTextField(
                    value = dailyGb,
                    onValueChange = { dailyGb = it },
                    label = { Text(strings.detailDailyLimitGb, style = BreezeLabelMd) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = weeklyGb,
                    onValueChange = { weeklyGb = it },
                    label = { Text(strings.detailWeeklyLimitGb, style = BreezeLabelMd) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = monthlyGb,
                    onValueChange = { monthlyGb = it },
                    label = { Text(strings.detailMonthlyLimitGb, style = BreezeLabelMd) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val d = dailyGb.toDoubleOrNull()?.takeIf { it > 0.0 }?.times(1024.0)
                val w = weeklyGb.toDoubleOrNull()?.takeIf { it > 0.0 }?.times(1024.0)
                val m = monthlyGb.toDoubleOrNull()?.takeIf { it > 0.0 }?.times(1024.0)
                onSaveQuotas(d, w, m)
                onDismiss()
            }) {
                Text(strings.wfDialogSaveQuotas, color = palette.primaryText, style = BreezeLabelLg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun BreezeApplyScheduleDialog(
    devices: List<DeviceUiModel>,
    defaultDayBit: Int,
    palette: BreezePalette,
    onDismiss: () -> Unit,
    onSave: (mac: String, daysMask: Int, startMin: Int, endMin: Int, label: String) -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var selectedMac by remember { mutableStateOf(devices.firstOrNull()?.mac.orEmpty()) }
    var label by remember(lang) { mutableStateOf(strings.bzDialogDefaultBedtime) }
    var startHour by remember { mutableIntStateOf(8) }
    var endHour by remember { mutableIntStateOf(21) }
    var daysMask by remember { mutableIntStateOf(1 shl defaultDayBit) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(strings.bzDialogAddScheduleTitle, style = BreezeTitleLg, color = palette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(strings.wfDialogScheduleLabel, style = BreezeLabelMd) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (devices.isNotEmpty()) {
                    Text(strings.bzDialogDeviceSelect, style = BreezeLabelMd, color = palette.ink2)
                    devices.take(3).forEach { dev ->
                        val isSel = selectedMac == dev.mac
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMac = dev.mac },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) palette.primarySoft else palette.surface2,
                            border = BorderStroke(1.dp, if (isSel) palette.primary else palette.line),
                        ) {
                            Text(
                                dev.displayName,
                                style = BreezeLabelMd,
                                color = if (isSel) palette.onPrimarySoft else palette.ink,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { startHour = (startHour + 1) % 24 },
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface2,
                        border = BorderStroke(1.dp, palette.line),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bzDialogStart, style = BreezeLabelSm, color = palette.ink2)
                            Text(Formatters.formatClockMinutes(startHour * 60, lang), style = BreezeLabelLg, color = palette.ink)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { endHour = (endHour + 1) % 24 },
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface2,
                        border = BorderStroke(1.dp, palette.line),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.bzDialogEnd, style = BreezeLabelSm, color = palette.ink2)
                            Text(Formatters.formatClockMinutes(endHour * 60, lang), style = BreezeLabelLg, color = palette.ink)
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
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) palette.primary else palette.surface2)
                                .clickable { daysMask = daysMask xor (1 shl bit) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = lbl.take(2),
                                style = BreezeLabelMd,
                                color = if (active) palette.onPrimary else palette.ink2,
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
                Text(strings.wfDialogSaveSchedule, color = palette.primaryText, style = BreezeLabelLg)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun BreezeRouterSettingsDialog(
    settings: ConnectionSettings,
    feedback: TestFeedback,
    palette: BreezePalette,
    onSave: (ConnectionSettings) -> Unit,
    onTest: (ConnectionSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = NetShieldThemeExt.strings
    var host by remember { mutableStateOf(settings.routerHost) }
    var user by remember { mutableStateOf(settings.routerUsername) }
    var pass by remember { mutableStateOf(settings.routerPassword) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(strings.bzSettingsSuperuserAccess, style = BreezeTitleLg, color = palette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text(strings.wfDialogRouterIp, style = BreezeLabelMd) }, singleLine = true)
                OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text(strings.settingsUsernameLabel, style = BreezeLabelMd) }, singleLine = true)
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text(strings.settingsPasswordLabel, style = BreezeLabelMd) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                feedback.routerResult?.let { msg ->
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(msg, style = BreezeLabelSm, color = if (feedback.routerSuccess == true) palette.success else palette.danger)
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = {
                    onTest(settings.copy(routerHost = host.trim(), routerUsername = user.trim(), routerPassword = pass))
                }) {
                    Text(if (feedback.isTestingRouter) strings.settingsTesting else strings.wfDialogTest, color = palette.ink2, style = BreezeLabelLg)
                }
                TextButton(onClick = {
                    onSave(settings.copy(routerHost = host.trim(), routerUsername = user.trim(), routerPassword = pass))
                }) {
                    Text(strings.save, color = palette.primaryText, style = BreezeLabelLg)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}

@Composable
fun BreezeDnsSettingsDialog(
    settings: ConnectionSettings,
    feedback: TestFeedback,
    palette: BreezePalette,
    onSave: (ConnectionSettings) -> Unit,
    onTest: (ConnectionSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var provider by remember { mutableStateOf(settings.dnsProvider) }
    var profileId by remember { mutableStateOf(settings.nextDnsProfileId) }
    var apiKey by remember { mutableStateOf(settings.nextDnsApiKey) }
    var adGuardHost by remember { mutableStateOf(settings.adGuardHost) }
    var adGuardUser by remember { mutableStateOf(settings.adGuardUsername) }
    var adGuardPass by remember { mutableStateOf(settings.adGuardPassword) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(strings.wfDialogDnsTitle, style = BreezeTitleLg, color = palette.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    DnsProvider.entries.forEach { p ->
                        val isSel = provider == p
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { provider = p },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) palette.primarySoft else palette.surface2,
                            border = BorderStroke(1.dp, if (isSel) palette.primary else palette.line),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    p.label(lang),
                                    style = BreezeLabelSm,
                                    color = if (isSel) palette.onPrimarySoft else palette.ink,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                if (provider == DnsProvider.NEXTDNS) {
                    OutlinedTextField(value = profileId, onValueChange = { profileId = it }, label = { Text(strings.settingsNextDnsProfileId, style = BreezeLabelMd) }, singleLine = true)
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text(strings.settingsNextDnsApiKey, style = BreezeLabelMd) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                } else if (provider == DnsProvider.ADGUARD_HOME) {
                    OutlinedTextField(value = adGuardHost, onValueChange = { adGuardHost = it }, label = { Text(strings.settingsAdGuardHost, style = BreezeLabelMd) }, singleLine = true)
                    OutlinedTextField(value = adGuardUser, onValueChange = { adGuardUser = it }, label = { Text(strings.settingsUsernameLabel, style = BreezeLabelMd) }, singleLine = true)
                    OutlinedTextField(
                        value = adGuardPass,
                        onValueChange = { adGuardPass = it },
                        label = { Text(strings.settingsPasswordLabel, style = BreezeLabelMd) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
                feedback.dnsResult?.let { msg ->
                    Text(msg, style = BreezeLabelSm, color = if (feedback.dnsSuccess == true) palette.success else palette.danger)
                }
            }
        },
        confirmButton = {
            Row {
                if (provider != DnsProvider.NONE) {
                    TextButton(onClick = {
                        onTest(
                            settings.copy(
                                dnsProvider = provider,
                                nextDnsProfileId = profileId.trim(),
                                nextDnsApiKey = apiKey.trim(),
                                adGuardHost = adGuardHost.trim(),
                                adGuardUsername = adGuardUser.trim(),
                                adGuardPassword = adGuardPass,
                            )
                        )
                    }) {
                        Text(if (feedback.isTestingDns) strings.settingsTesting else strings.wfDialogTest, color = palette.ink2, style = BreezeLabelLg)
                    }
                }
                TextButton(onClick = {
                    onSave(
                        settings.copy(
                            dnsProvider = provider,
                            nextDnsProfileId = profileId.trim(),
                            nextDnsApiKey = apiKey.trim(),
                            adGuardHost = adGuardHost.trim(),
                            adGuardUsername = adGuardUser.trim(),
                            adGuardPassword = adGuardPass,
                        )
                    )
                }) {
                    Text(strings.save, color = palette.primaryText, style = BreezeLabelLg)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = palette.ink2, style = BreezeLabelLg)
            }
        },
    )
}
