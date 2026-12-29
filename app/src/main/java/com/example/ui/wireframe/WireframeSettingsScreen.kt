package com.example.ui.wireframe

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.AppThemeMode
import com.example.data.model.ConnectionSettings
import com.example.data.model.DnsProvider
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.TestFeedback

/**
 * Faithful implementation of `settings_c5a533b6.html`, keeping the flat hairline-separated
 * top switch rows and grouped "System Preferences" card — including live Language, Design Style &
 * Theme Mode switchers.
 */
@Composable
fun WireframeSettingsScreen(
    settings: ConnectionSettings,
    devicesCount: Int,
    unreadAlertsCount: Int,
    feedback: TestFeedback,
    onSaveSettings: (ConnectionSettings) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectDesignStyle: (AppDesignStyle) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onTestRouter: (ConnectionSettings) -> Unit,
    onTestDns: (ConnectionSettings) -> Unit,
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    var firmwareCheckEnabled by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showDesignDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showRouterDialog by remember { mutableStateOf(false) }
    var showDnsDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        WfTopHeader(
            title = strings.navSettings,
            unreadAlertsCount = unreadAlertsCount,
            onToggleTheme = onToggleTheme,
            onStatusClick = onStatusClick,
            onAlertsClick = onAlertsClick,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("wf_settings_scroll"),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item(key = "top_switches") {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    WfFlatSwitchRow(
                        icon = Icons.Outlined.Shield,
                        title = strings.bzSettingsSuperuserLogin,
                        subtitle = if (settings.mode == AppMode.LIVE) {
                            "${strings.bzSettingsAdminSession} ${settings.routerHost}"
                        } else {
                            "${strings.bzSettingsPreviewSession} ${settings.routerHost}"
                        },
                        checked = settings.mode == AppMode.LIVE,
                        onCheckedChange = { live ->
                            onSaveSettings(settings.copy(mode = if (live) AppMode.LIVE else AppMode.PREVIEW))
                        },
                        tag = "wf_settings_superuser_switch",
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = wf.border,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    WfFlatSwitchRow(
                        icon = Icons.Outlined.Memory,
                        title = strings.bzSettingsFirmwareCheck,
                        subtitle = strings.bzSettingsFirmwareUpToDate,
                        checked = firmwareCheckEnabled,
                        onCheckedChange = { firmwareCheckEnabled = it },
                        tag = "wf_settings_firmware_switch",
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = wf.border,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    WfFlatSwitchRow(
                        icon = Icons.Outlined.Tune,
                        title = strings.bzSettingsQuotaEnforcements,
                        subtitle = "$devicesCount ${strings.bzSettingsDevicesMonitored}",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            onSaveSettings(settings.copy(notificationsEnabled = enabled))
                        },
                        tag = "wf_settings_quota_switch",
                    )
                }
            }

            item(key = "system_preferences") {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                    WfCard(
                        contentPadding = 18.dp,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = strings.bzSettingsSysPrefs,
                            style = WfCardTitle,
                            color = wf.foreground,
                        )
                        Spacer(modifier = Modifier.height(2.dp))

                        WfPreferenceRow(
                            icon = Icons.Outlined.Translate,
                            label = strings.wfSettingsLanguage,
                            description = strings.bzSettingsLanguageSub,
                            value = settings.language.label(lang),
                            onClick = { showLanguageDialog = true },
                            tag = "wf_pref_language",
                        )
                        HorizontalDivider(thickness = 1.dp, color = wf.border)

                        WfPreferenceRow(
                            icon = Icons.Outlined.Palette,
                            label = strings.wfSettingsDesignStyle,
                            description = strings.wfSettingsDesignSub,
                            value = settings.designStyle.label(lang),
                            onClick = { showDesignDialog = true },
                            tag = "wf_pref_design_style",
                        )
                        HorizontalDivider(thickness = 1.dp, color = wf.border)

                        WfPreferenceRow(
                            icon = Icons.Outlined.Settings,
                            label = strings.settingsThemeTitle,
                            description = if (isAr) {
                                "داكن، فاتح، أو حسب مظهر النظام"
                            } else {
                                "Dark, Light, or follow system appearance"
                            },
                            value = settings.themeMode.label(lang),
                            onClick = { showThemeDialog = true },
                            tag = "wf_pref_theme_mode",
                        )
                        HorizontalDivider(thickness = 1.dp, color = wf.border)

                        WfPreferenceRow(
                            icon = Icons.Outlined.Settings,
                            label = strings.bzSettingsSuperuserAccess,
                            description = "${strings.bzSettingsAdminCredsFor} ${settings.routerHost}",
                            value = if (settings.mode == AppMode.LIVE) strings.bzSettingsEnabled else strings.bzSettingsPreview,
                            onClick = { showRouterDialog = true },
                            tag = "wf_pref_router",
                        )
                        HorizontalDivider(thickness = 1.dp, color = wf.border)

                        WfPreferenceRow(
                            icon = Icons.Outlined.Settings,
                            label = strings.bzSettingsDualBandOp,
                            description = strings.bzSettingsDualBandOnlineHint,
                            value = when (settings.dnsProvider) {
                                DnsProvider.NONE -> "5 GHz & 2.4 GHz"
                                DnsProvider.NEXTDNS -> "NextDNS"
                                DnsProvider.ADGUARD_HOME -> "AdGuard"
                            },
                            onClick = { showDnsDialog = true },
                            tag = "wf_pref_dns",
                        )
                        HorizontalDivider(thickness = 1.dp, color = wf.border)

                        WfPreferenceRow(
                            icon = Icons.Outlined.Settings,
                            label = strings.bzSettingsFirmwareVersion,
                            description = strings.bzSettingsFirmwareSub,
                            value = "V1.0",
                            onClick = onStatusClick,
                            tag = "wf_pref_firmware",
                        )
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        WfOptionPickerDialog(
            title = strings.wfSettingsLanguage,
            options = AppLanguage.entries.map { it to it.label(lang) },
            selected = settings.language,
            onSelect = { selectedLang ->
                onSelectLanguage(selectedLang)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showDesignDialog) {
        WfOptionPickerDialog(
            title = strings.wfSettingsDesignStyle,
            options = AppDesignStyle.entries.map {
                it to "${it.label(lang)} — ${it.description(lang)}"
            },
            selected = settings.designStyle,
            onSelect = { style ->
                onSelectDesignStyle(style)
                showDesignDialog = false
            },
            onDismiss = { showDesignDialog = false },
        )
    }

    if (showThemeDialog) {
        WfOptionPickerDialog(
            title = strings.settingsThemeTitle,
            options = AppThemeMode.entries.map { it to it.label(lang) },
            selected = settings.themeMode,
            onSelect = { mode ->
                onSelectThemeMode(mode)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showRouterDialog) {
        WfRouterSettingsDialog(
            settings = settings,
            feedback = feedback,
            onSave = { updated ->
                onSaveSettings(updated)
                showRouterDialog = false
            },
            onTest = onTestRouter,
            onDismiss = { showRouterDialog = false },
        )
    }

    if (showDnsDialog) {
        WfDnsSettingsDialog(
            settings = settings,
            feedback = feedback,
            onSave = { updated ->
                onSaveSettings(updated)
                showDnsDialog = false
            },
            onTest = onTestDns,
            onDismiss = { showDnsDialog = false },
        )
    }
}

@Composable
private fun WfFlatSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    val wf = rememberWfPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WfIconTile(icon = icon)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = WfBodySm.copy(fontWeight = FontWeight.Medium),
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = WfBodySm,
                color = wf.mutedForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        WfSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            contentDescription = title,
            tag = tag,
        )
    }
}

@Composable
private fun WfPreferenceRow(
    icon: ImageVector,
    label: String,
    description: String,
    value: String,
    onClick: () -> Unit,
    tag: String,
) {
    val wf = rememberWfPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(tag)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = wf.mutedForeground,
            modifier = Modifier.size(16.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = WfLabelSm,
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = description,
                style = WfXs,
                color = wf.mutedForeground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = WfLabelSm.copy(fontWeight = FontWeight.Normal),
                color = wf.mutedForeground,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = wf.mutedForeground,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
