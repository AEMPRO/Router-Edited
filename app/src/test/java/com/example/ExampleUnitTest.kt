package com.example

import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.ConnectionBand
import com.example.data.model.ConnectionSettings
import com.example.data.model.DeviceType
import com.example.data.model.Formatters
import com.example.data.remote.LanNetworkScanner
import com.example.data.remote.ZteRouterClient
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.IbmPlexSansArabicFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.appStringsFor
import com.example.ui.theme.breezeFontFamily
import com.example.ui.theme.wireframeFontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun defaultSettings_startInLiveNetworkMode() {
    val defaults = ConnectionSettings()
    assertEquals(AppMode.LIVE, defaults.mode)
  }

  @Test
  fun lanScannerHelpers_computeSubnetParseArpAndInferTypes() {
    val ips = LanNetworkScanner.computeSubnetHostIps("192.168.8.42", 24, "192.168.8.1")
    assertEquals(254, ips.size)
    assertTrue(ips.contains("192.168.8.1"))
    assertTrue(ips.contains("192.168.8.254"))

    val arp = LanNetworkScanner.parseArpTable(
      listOf(
        "IP address       HW type     Flags       HW address            Mask     Device",
        "192.168.1.1      0x1         0x2         aa:bb:cc:dd:ee:ff     *        wlan0",
        "192.168.1.2      0x1         0x0         00:00:00:00:00:00     *        wlan0",
      )
    )
    assertEquals("AA:BB:CC:DD:EE:FF", arp["192.168.1.1"])
    assertNull(arp["192.168.1.2"])

    val neigh = LanNetworkScanner.parseIpNeighLines(
      listOf("192.168.1.15 dev wlan0 lladdr 12:34:56:78:9a:bc REACHABLE")
    )
    assertEquals("12:34:56:78:9A:BC", neigh["192.168.1.15"])

    assertEquals(
      DeviceType.SMART_TV,
      LanNetworkScanner.inferDeviceType("LivingRoom", listOf(8008), isGateway = false, isSelf = false, serverHint = ""),
    )
    assertEquals(
      DeviceType.LAPTOP,
      LanNetworkScanner.inferDeviceType("DESKTOP-PC", listOf(445), isGateway = false, isSelf = false, serverHint = ""),
    )
    assertEquals("192.168.100.1", LanNetworkScanner.fallbackGatewayForIp("192.168.100.25"))
  }

  @Test
  fun zteRouterClient_parsesHostsTokensAndMacFilterInstId() {
    val client = ZteRouterClient()
    assertEquals("tok_12345", client.extractLoginToken("<ajax_response_xml_root>tok_12345</ajax_response_xml_root>"))
    assertEquals("tok_json", client.extractLoginToken("{\"login_token\":\"tok_json\"}"))

    val hostsXml = """
      <OBJ_ACCESSDEV_ID>
        <Instance>
          <ParaName>MACAddress</ParaName><ParaValue>aa:11:22:33:44:55</ParaValue>
          <ParaName>HostName</ParaName><ParaValue>Galaxy-S24</ParaValue>
          <ParaName>IPAddress</ParaName><ParaValue>192.168.1.12</ParaValue>
          <ParaName>AliasName</ParaName><ParaValue>WLAN-5G</ParaValue>
          <ParaName>Active</ParaName><ParaValue>1</ParaValue>
        </Instance>
      </OBJ_ACCESSDEV_ID>
    """.trimIndent()
    val hosts = client.parseAccessDevXml(hostsXml, AppLanguage.ENGLISH)
    assertEquals(1, hosts.size)
    assertEquals("AA:11:22:33:44:55", hosts[0].mac)
    assertEquals("192.168.1.12", hosts[0].ipAddress)
    assertEquals(ConnectionBand.WIFI_5G, hosts[0].band)

    val macFilterXml = """
      <OBJ_WLAN_MACFILTER_ID>
        <Instance>
          <ParaName>_InstID</ParaName><ParaValue>IGD.LD1.WLANConf1.ACL2</ParaValue>
          <ParaName>MACAddress</ParaName><ParaValue>AA:11:22:33:44:55</ParaValue>
        </Instance>
      </OBJ_WLAN_MACFILTER_ID>
    """.trimIndent()
    assertEquals("IGD.LD1.WLANConf1.ACL2", client.findMacFilterInstId(macFilterXml, "aa:11:22:33:44:55"))
    assertTrue(ZteRouterClient.isPrivateLanHost("192.168.1.1"))
    assertTrue(ZteRouterClient.isPrivateLanHost("10.0.0.1"))
    assertFalse(ZteRouterClient.isPrivateLanHost("8.8.8.8"))
  }

  @Test
  fun designStyles_haveDistinctFontsAndBilingualLabels() {
    assertEquals(IbmPlexSansArabicFontFamily, wireframeFontFamily(AppLanguage.ARABIC))
    assertEquals(OutfitFontFamily, wireframeFontFamily(AppLanguage.ENGLISH))
    assertEquals(ReadexProFontFamily, breezeFontFamily(AppLanguage.ARABIC))
    assertEquals(FigtreeFontFamily, breezeFontFamily(AppLanguage.ENGLISH))
    assertNotEquals(CairoFontFamily, wireframeFontFamily(AppLanguage.ARABIC))
    assertNotEquals(wireframeFontFamily(AppLanguage.ARABIC), breezeFontFamily(AppLanguage.ARABIC))
    assertNotEquals(CairoFontFamily, breezeFontFamily(AppLanguage.ARABIC))

    AppDesignStyle.entries.forEach { style ->
      assertTrue(style.label(AppLanguage.ARABIC).isNotBlank())
      assertTrue(style.label(AppLanguage.ENGLISH).isNotBlank())
      assertTrue(style.description(AppLanguage.ARABIC).isNotBlank())
      assertTrue(style.description(AppLanguage.ENGLISH).isNotBlank())
    }
  }

  @Test
  fun formatters_produceExpectedArabicAndEnglishStrings() {
    assertEquals("1 س 30 د", Formatters.formatDurationMinutes(90, AppLanguage.ARABIC))
    assertEquals("1h 30m", Formatters.formatDurationMinutes(90, AppLanguage.ENGLISH))

    assertEquals("08:00 ص", Formatters.formatClockMinutes(8 * 60, AppLanguage.ARABIC))
    assertEquals("08:00 AM", Formatters.formatClockMinutes(8 * 60, AppLanguage.ENGLISH))

    assertEquals("كل يوم", Formatters.formatDaysMask(0b1111111, AppLanguage.ARABIC))
    assertEquals("Every day", Formatters.formatDaysMask(0b1111111, AppLanguage.ENGLISH))

    assertEquals("السبت", Formatters.translateHistoryLabel("السبت", AppLanguage.ARABIC))
    assertEquals("Sat", Formatters.translateHistoryLabel("السبت", AppLanguage.ENGLISH))
  }

  @Test
  fun appStrings_matchLanguageSelection() {
    val ar = appStringsFor(AppLanguage.ARABIC)
    val en = appStringsFor(AppLanguage.ENGLISH)
    assertEquals(AppLanguage.ARABIC, ar.language)
    assertEquals(AppLanguage.ENGLISH, en.language)
    assertEquals("درع الشبكة", ar.appTitle)
    assertEquals("NetShield", en.appTitle)
  }
}
