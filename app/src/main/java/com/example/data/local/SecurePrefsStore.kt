package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.AppThemeMode
import com.example.data.model.BreezeAccent
import com.example.data.model.ConnectionSettings
import com.example.data.model.DnsProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.netShieldDataStore by preferencesDataStore(name = "netshield_prefs")

class SecurePrefsStore(private val context: Context) {

    private val encryptedPrefs =
        context.getSharedPreferences("netshield_secure_secrets", Context.MODE_PRIVATE)

    private object Keys {
        val MODE = stringPreferencesKey("mode")
        val USER_SELECTED_MODE = booleanPreferencesKey("user_selected_mode")
        val ROUTER_HOST = stringPreferencesKey("router_host")
        val ROUTER_USER = stringPreferencesKey("router_username")
        val DNS_PROVIDER = stringPreferencesKey("dns_provider")
        val NEXTDNS_PROFILE_ID = stringPreferencesKey("nextdns_profile_id")
        val ADGUARD_HOST = stringPreferencesKey("adguard_host")
        val ADGUARD_USER = stringPreferencesKey("adguard_username")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DESIGN_STYLE = stringPreferencesKey("design_style")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BREEZE_ACCENT = stringPreferencesKey("breeze_accent")
        val LANGUAGE = stringPreferencesKey("app_language")
        val SECRET_VERSION = stringPreferencesKey("secret_version")
    }

    private val secretCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    @Volatile
    private var cachedSecretKey: SecretKey? = null

    val settingsFlow: Flow<ConnectionSettings> = context.netShieldDataStore.data.map { prefs ->
        val userExplicit = prefs[Keys.USER_SELECTED_MODE] ?: false
        val mode = if (userExplicit) {
            prefs[Keys.MODE]?.let { runCatching { AppMode.valueOf(it) }.getOrNull() } ?: AppMode.LIVE
        } else {
            AppMode.LIVE
        }
        val dnsProvider =
            prefs[Keys.DNS_PROVIDER]?.let { runCatching { DnsProvider.valueOf(it) }.getOrNull() }
                ?: DnsProvider.NONE
        val designStyle = prefs[Keys.DESIGN_STYLE]
            ?.let { runCatching { AppDesignStyle.valueOf(it) }.getOrNull() }
            ?: AppDesignStyle.DEFAULT
        val themeMode = prefs[Keys.THEME_MODE]
            ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
            ?: AppThemeMode.DARK
        val breezeAccent = prefs[Keys.BREEZE_ACCENT]
            ?.let { runCatching { BreezeAccent.valueOf(it) }.getOrNull() }
            ?: BreezeAccent.ORANGE
        val language = prefs[Keys.LANGUAGE]
            ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.ARABIC
        ConnectionSettings(
            mode = mode,
            routerHost = prefs[Keys.ROUTER_HOST] ?: "192.168.1.1",
            routerUsername = prefs[Keys.ROUTER_USER] ?: "admin",
            routerPassword = getSecretCached(KEY_ROUTER_PASSWORD),
            dnsProvider = dnsProvider,
            nextDnsProfileId = prefs[Keys.NEXTDNS_PROFILE_ID] ?: "",
            nextDnsApiKey = getSecretCached(KEY_NEXTDNS_API_KEY),
            adGuardHost = prefs[Keys.ADGUARD_HOST] ?: "http://192.168.1.10:3000",
            adGuardUsername = prefs[Keys.ADGUARD_USER] ?: "admin",
            adGuardPassword = getSecretCached(KEY_ADGUARD_PASSWORD),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            designStyle = designStyle,
            themeMode = themeMode,
            breezeAccent = breezeAccent,
            language = language,
        )
    }

    suspend fun getSettings(): ConnectionSettings = settingsFlow.first()

    suspend fun saveSettings(settings: ConnectionSettings) {
        encryptSecret(KEY_ROUTER_PASSWORD, settings.routerPassword)
        encryptSecret(KEY_NEXTDNS_API_KEY, settings.nextDnsApiKey)
        encryptSecret(KEY_ADGUARD_PASSWORD, settings.adGuardPassword)
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.MODE] = settings.mode.name
            prefs[Keys.USER_SELECTED_MODE] = true
            prefs[Keys.ROUTER_HOST] = settings.routerHost.trim().ifBlank { "192.168.1.1" }
            prefs[Keys.ROUTER_USER] = settings.routerUsername.trim().ifBlank { "admin" }
            prefs[Keys.DNS_PROVIDER] = settings.dnsProvider.name
            prefs[Keys.NEXTDNS_PROFILE_ID] = settings.nextDnsProfileId.trim()
            prefs[Keys.ADGUARD_HOST] = settings.adGuardHost.trim()
            prefs[Keys.ADGUARD_USER] = settings.adGuardUsername.trim()
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.DESIGN_STYLE] = settings.designStyle.name
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.BREEZE_ACCENT] = settings.breezeAccent.name
            prefs[Keys.LANGUAGE] = settings.language.name
            // Bump version token so settingsFlow re-emits when only a secret changes
            prefs[Keys.SECRET_VERSION] = System.currentTimeMillis().toString()
        }
    }

    suspend fun setMode(mode: AppMode) {
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.MODE] = mode.name
            prefs[Keys.USER_SELECTED_MODE] = true
        }
    }

    suspend fun setRouterHost(host: String) {
        val clean = host.trim()
        if (clean.isBlank()) return
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.ROUTER_HOST] = clean
        }
    }

    suspend fun setDesignStyle(style: AppDesignStyle) {
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.DESIGN_STYLE] = style.name
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setBreezeAccent(accent: BreezeAccent) {
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.BREEZE_ACCENT] = accent.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.netShieldDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.name
        }
    }

    private fun getSecretCached(prefKey: String): String {
        secretCache[prefKey]?.let { return it }
        val decrypted = decryptSecret(prefKey)
        secretCache[prefKey] = decrypted
        return decrypted
    }

    private fun getOrCreateKey(): SecretKey {
        cachedSecretKey?.let { return it }
        synchronized(this) {
            cachedSecretKey?.let { return it }
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = keyStore.getEntry(KEYSTORE_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (existing != null) {
                cachedSecretKey = existing.secretKey
                return existing.secretKey
            }

            val generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore",
            )
            val spec = KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            generator.init(spec)
            return generator.generateKey().also { cachedSecretKey = it }
        }
    }

    private fun encryptSecret(prefKey: String, value: String) {
        secretCache[prefKey] = value
        if (value.isEmpty()) {
            encryptedPrefs.edit().remove(prefKey).apply()
            return
        }
        runCatching {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + encrypted.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
            encryptedPrefs.edit()
                .putString(prefKey, Base64.encodeToString(combined, Base64.NO_WRAP))
                .apply()
        }
    }

    private fun decryptSecret(prefKey: String): String {
        val raw = encryptedPrefs.getString(prefKey, null) ?: return ""
        return runCatching {
            val combined = Base64.decode(raw, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LENGTH) return@runCatching ""
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val encrypted = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        }.getOrDefault("")
    }

    companion object {
        private const val KEYSTORE_ALIAS = "netshield_credentials_key"
        private const val KEY_ROUTER_PASSWORD = "router_password"
        private const val KEY_NEXTDNS_API_KEY = "nextdns_api_key"
        private const val KEY_ADGUARD_PASSWORD = "adguard_password"
        private const val GCM_IV_LENGTH = 12
    }
}
