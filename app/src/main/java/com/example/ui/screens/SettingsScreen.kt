package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.AppThemeMode
import com.example.data.model.ConnectionSettings
import com.example.data.model.DnsProvider
import com.example.ui.components.GlowCard
import com.example.ui.theme.BreezeDarkBackground
import com.example.ui.theme.BreezeDarkLine
import com.example.ui.theme.BreezeDarkSurface
import com.example.ui.theme.BreezeLightBackground
import com.example.ui.theme.BreezeLightLine
import com.example.ui.theme.BreezeLightSurface
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.theme.WfDarkBackground
import com.example.ui.theme.WfDarkBorder
import com.example.ui.theme.WfDarkCard
import com.example.ui.theme.WfDarkPrimary
import com.example.ui.theme.WfLightBackground
import com.example.ui.theme.WfLightBorder
import com.example.ui.theme.WfLightPrimary
import com.example.ui.viewmodel.TestFeedback

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: ConnectionSettings,
    feedback: TestFeedback,
    onSaveSettings: (ConnectionSettings) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectDesignStyle: (AppDesignStyle) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleTheme: () -> Unit,
    onTestRouter: (ConnectionSettings) -> Unit,
    onTestDns: (ConnectionSettings) -> Unit,
    onDetectGateway: () -> String? = { null },
    modifier: Modifier = Modifier,
) {
    val statusColors = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC

    var draftMode by remember(settings.mode) { mutableStateOf(settings.mode) }
    var routerHost by remember(settings.routerHost) { mutableStateOf(settings.routerHost) }
    var routerUser by remember(settings.routerUsername) { mutableStateOf(settings.routerUsername) }
    var routerPassword by remember(settings.routerPassword) { mutableStateOf(settings.routerPassword) }
    var showRouterPass by remember { mutableStateOf(false) }

    var dnsProvider by remember(settings.dnsProvider) { mutableStateOf(settings.dnsProvider) }
    var nextDnsProfile by remember(settings.nextDnsProfileId) { mutableStateOf(settings.nextDnsProfileId) }
    var nextDnsApiKey by remember(settings.nextDnsApiKey) { mutableStateOf(settings.nextDnsApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    var adGuardHost by remember(settings.adGuardHost) { mutableStateOf(settings.adGuardHost) }
    var adGuardUser by remember(settings.adGuardUsername) { mutableStateOf(settings.adGuardUsername) }
    var adGuardPass by remember(settings.adGuardPassword) { mutableStateOf(settings.adGuardPassword) }
    var showAdGuardPass by remember { mutableStateOf(false) }

    var notificationsEnabled by remember(settings.notificationsEnabled) { mutableStateOf(settings.notificationsEnabled) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsEnabled = granted
    }

    fun currentDraft() = ConnectionSettings(
        mode = draftMode,
        routerHost = routerHost,
        routerUsername = routerUser,
        routerPassword = routerPassword,
        dnsProvider = dnsProvider,
        nextDnsProfileId = nextDnsProfile,
        nextDnsApiKey = nextDnsApiKey,
        adGuardHost = adGuardHost,
        adGuardUsername = adGuardUser,
        adGuardPassword = adGuardPass,
        notificationsEnabled = notificationsEnabled,
        designStyle = settings.designStyle,
        themeMode = settings.themeMode,
        breezeAccent = settings.breezeAccent,
        language = settings.language,
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.settingsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("settings_theme_toggle"),
                ) {
                    Icon(
                        imageVector = if (tokens.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = strings.toggleThemeCd,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        // Language & Layout Direction Switcher
        item {
            LanguagePickerCard(
                selectedLanguage = settings.language,
                onSelectLanguage = onSelectLanguage,
            )
        }

        // Design & Theme Style Switcher (instant apply & persisted)
        item {
            DesignStylePickerCard(
                selectedStyle = settings.designStyle,
                selectedThemeMode = settings.themeMode,
                breezeAccentColor = Color(settings.breezeAccent.swatchHex),
                onSelectStyle = onSelectDesignStyle,
                onSelectThemeMode = onSelectThemeMode,
            )
        }

        // Mode switcher
        item {
            GlowCard {
                Text(
                    text = strings.settingsOperationMode,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(if (tokens.isWireframe) 10.dp else 14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(if (tokens.isWireframe) 10.dp else 14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AppMode.entries.forEach { mode ->
                        val selected = draftMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_mode_${mode.name.lowercase()}")
                                .clip(RoundedCornerShape(if (tokens.isWireframe) 7.dp else 10.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { draftMode = mode },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (draftMode == AppMode.PREVIEW) {
                        strings.settingsModePreviewDesc
                    } else {
                        strings.settingsModeLiveDesc
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Router Configuration Card
        item {
            GlowCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Router, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = strings.settingsRouterTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = routerHost,
                    onValueChange = { routerHost = it },
                    label = { Text(strings.settingsRouterIpLabel) },
                    placeholder = { Text("192.168.1.1") },
                    singleLine = true,
                    trailingIcon = {
                        Surface(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onDetectGateway()?.let { detected ->
                                        routerHost = detected
                                    }
                                },
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = if (isAr) "تلقائي" else "Auto",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("settings_router_host"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = routerUser,
                    onValueChange = { routerUser = it },
                    label = { Text(strings.settingsUsernameLabel) },
                    placeholder = { Text("admin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_router_user"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = routerPassword,
                    onValueChange = { routerPassword = it },
                    label = { Text(strings.settingsPasswordLabel) },
                    singleLine = true,
                    visualTransformation = if (showRouterPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showRouterPass = !showRouterPass }) {
                            Icon(
                                imageVector = if (showRouterPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showRouterPass) {
                                    if (isAr) "إخفاء" else "Hide"
                                } else {
                                    if (isAr) "إظهار" else "Show"
                                },
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("settings_router_password"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onTestRouter(currentDraft()) },
                    enabled = !feedback.isTestingRouter,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_router_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (feedback.isTestingRouter) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (feedback.isTestingRouter) strings.settingsTesting else strings.settingsTestRouterConn)
                }
                feedback.routerResult?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    FeedbackBanner(msg, feedback.routerSuccess == true)
                }
            }
        }

        // DNS Provider Card
        item {
            GlowCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Dns, contentDescription = null, tint = statusColors.cyan)
                    Text(
                        text = strings.settingsDnsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.settingsDnsDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DnsProvider.entries.forEach { provider ->
                        val selected = dnsProvider == provider
                        FilterChip(
                            selected = selected,
                            onClick = { dnsProvider = provider },
                            label = { Text(provider.label(lang), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("dns_provider_${provider.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary,
                            ),
                        )
                    }
                }

                when (dnsProvider) {
                    DnsProvider.NEXTDNS -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = nextDnsProfile,
                            onValueChange = { nextDnsProfile = it },
                            label = { Text(strings.settingsNextDnsProfileId) },
                            placeholder = { Text("a1b2c3") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = nextDnsApiKey,
                            onValueChange = { nextDnsApiKey = it },
                            label = { Text(strings.settingsNextDnsApiKey) },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showApiKey) {
                                            if (isAr) "إخفاء" else "Hide"
                                        } else {
                                            if (isAr) "إظهار" else "Show"
                                        },
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    DnsProvider.ADGUARD_HOME -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = adGuardHost,
                            onValueChange = { adGuardHost = it },
                            label = { Text(strings.settingsAdGuardHost) },
                            placeholder = { Text("http://192.168.1.10:3000") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = adGuardUser,
                            onValueChange = { adGuardUser = it },
                            label = { Text(strings.settingsUsernameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = adGuardPass,
                            onValueChange = { adGuardPass = it },
                            label = { Text(strings.settingsPasswordLabel) },
                            singleLine = true,
                            visualTransformation = if (showAdGuardPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showAdGuardPass = !showAdGuardPass }) {
                                    Icon(
                                        imageVector = if (showAdGuardPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showAdGuardPass) {
                                            if (isAr) "إخفاء" else "Hide"
                                        } else {
                                            if (isAr) "إظهار" else "Show"
                                        },
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    DnsProvider.NONE -> Unit
                }

                if (dnsProvider != DnsProvider.NONE) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { onTestDns(currentDraft()) },
                        enabled = !feedback.isTestingDns,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("test_dns_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        if (feedback.isTestingDns) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(if (feedback.isTestingDns) strings.settingsTesting else strings.settingsTestDnsConn)
                    }
                }
                feedback.dnsResult?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    FeedbackBanner(msg, feedback.dnsSuccess == true)
                }
            }
        }

        // Notifications toggle
        item {
            GlowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = statusColors.warning)
                        Column {
                            Text(
                                text = strings.settingsNotificationsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.settingsNotificationsDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notificationsEnabled = enable
                            }
                        },
                    )
                }
            }
        }

        // Local encryption security note
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = statusColors.safeContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, statusColors.safe.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = statusColors.safe)
                    Text(
                        text = if (isAr) {
                            "يتم حفظ كلمات مرور الراوتر ومفاتيح API مشفّرة محلياً داخل هاتفك فقط باستخدام Android Keystore (AES-256-GCM)."
                        } else {
                            "Router passwords and API keys are stored encrypted locally on your device using Android Keystore (AES-256-GCM)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Save button
        item {
            Button(
                onClick = { onSaveSettings(currentDraft()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_settings_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.settingsSaveEncrypted, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun FeedbackBanner(message: String, isSuccess: Boolean) {
    val statusColors = NetShieldThemeExt.status
    val accent = if (isSuccess) statusColors.safe else statusColors.danger
    val bg = if (isSuccess) statusColors.safeContainer else statusColors.dangerContainer
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun LanguagePickerCard(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
) {
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    GlowCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.settingsLanguageTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.settingsLanguageSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(if (tokens.isWireframe) 10.dp else 14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(if (tokens.isWireframe) 10.dp else 14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AppLanguage.entries.forEach { option ->
                val selected = selectedLanguage == option
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("settings_language_${option.name.lowercase()}")
                        .clip(RoundedCornerShape(if (tokens.isWireframe) 7.dp else 10.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { onSelectLanguage(option) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignStylePickerCard(
    selectedStyle: AppDesignStyle,
    selectedThemeMode: AppThemeMode,
    breezeAccentColor: Color,
    onSelectStyle: (AppDesignStyle) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
) {
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    GlowCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.settingsDesignTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.settingsDesignSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppDesignStyle.entries.chunked(2).forEach { rowStyles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowStyles.forEach { style ->
                        val isSelected = selectedStyle == style
                        DesignOptionTile(
                            style = style,
                            title = style.label(lang),
                            description = style.description(lang),
                            selected = isSelected,
                            isDarkPreview = tokens.isDark,
                            breezeAccentColor = breezeAccentColor,
                            onClick = { onSelectStyle(style) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_design_${style.name.lowercase()}"),
                        )
                    }
                    if (rowStyles.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (selectedStyle == AppDesignStyle.WIREFRAME || selectedStyle == AppDesignStyle.BREEZE) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.settingsThemeTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AppThemeMode.entries.forEach { mode ->
                    val selected = selectedThemeMode == mode
                    val icon = when (mode) {
                        AppThemeMode.DARK -> Icons.Rounded.DarkMode
                        AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                        AppThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_theme_${mode.name.lowercase()}")
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { onSelectThemeMode(mode) }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = mode.label(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesignOptionTile(
    style: AppDesignStyle,
    title: String,
    description: String,
    selected: Boolean,
    isDarkPreview: Boolean,
    breezeAccentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    val corner = if (tokens.isWireframe) 10.dp else 14.dp
    val borderColor = if (selected) {
        if (tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outline
    }
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(corner),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Miniature visual preview swatch
            val previewBg = when (style) {
                AppDesignStyle.DEFAULT -> NavyBackground
                AppDesignStyle.WIREFRAME -> if (isDarkPreview) WfDarkBackground else WfLightBackground
                AppDesignStyle.BREEZE -> if (isDarkPreview) BreezeDarkBackground else BreezeLightBackground
            }
            val previewCard = when (style) {
                AppDesignStyle.DEFAULT -> NavySurface
                AppDesignStyle.WIREFRAME -> if (isDarkPreview) WfDarkCard else WfLightBackground
                AppDesignStyle.BREEZE -> if (isDarkPreview) BreezeDarkSurface else BreezeLightSurface
            }
            val previewBorder = when (style) {
                AppDesignStyle.DEFAULT -> ElectricBlue.copy(alpha = 0.45f)
                AppDesignStyle.WIREFRAME -> if (isDarkPreview) WfDarkBorder else WfLightBorder
                AppDesignStyle.BREEZE -> if (isDarkPreview) BreezeDarkLine else BreezeLightLine
            }
            val previewAccent = when (style) {
                AppDesignStyle.DEFAULT -> CyanAccent
                AppDesignStyle.WIREFRAME -> if (isDarkPreview) WfDarkPrimary else WfLightPrimary
                AppDesignStyle.BREEZE -> breezeAccentColor
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(previewBg)
                    .border(1.dp, previewBorder, RoundedCornerShape(8.dp))
                    .padding(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(previewAccent),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(previewCard)
                                .border(1.dp, previewBorder, RoundedCornerShape(4.dp)),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(previewCard)
                                .border(1.dp, previewBorder, RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
