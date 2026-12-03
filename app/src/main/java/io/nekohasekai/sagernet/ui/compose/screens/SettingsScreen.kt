package io.nekohasekai.sagernet.ui.compose.screens

import android.content.Intent
import android.widget.Toast
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.GroupOrder
import io.nekohasekai.sagernet.LogLevel
import io.nekohasekai.sagernet.QuickToggleShortcut
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.RouteMode
import io.nekohasekai.sagernet.TunImplementation
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.group.AppUpdater
import io.nekohasekai.sagernet.tasker.TaskerActivity
import io.nekohasekai.sagernet.tasker.TaskerReceiver
import io.nekohasekai.sagernet.ui.compose.ComposeAssetsActivity
import io.nekohasekai.sagernet.ui.compose.ComposeStunActivity
import io.nekohasekai.sagernet.ui.compose.components.DividerItem
import io.nekohasekai.sagernet.ui.compose.components.OwenclaveTopAppBar
import io.nekohasekai.sagernet.ui.compose.components.PreferenceGroup
import io.nekohasekai.sagernet.ui.compose.components.PreferenceHeader
import io.nekohasekai.sagernet.ui.compose.components.PreferenceItem
import io.nekohasekai.sagernet.ui.compose.components.SectionCard
import io.nekohasekai.sagernet.ui.compose.components.SwitchPreferenceItem
import io.nekohasekai.sagernet.utils.Theme
import java.util.Properties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onMenuClick: () -> Unit,
    onThemeChanged: (Int) -> Unit = {},
    onNightThemeChanged: (Int) -> Unit = {},
    onNavBarSizeChanged: (Int) -> Unit = {},
    onServiceModeChanged: () -> Unit = {},
) {
    val context = LocalContext.current
    var showThemePicker by remember { mutableStateOf(false) }
    var showNightModePicker by remember { mutableStateOf(false) }
    var showNavBarSizePicker by remember { mutableStateOf(false) }
    var navBarSize by remember { mutableStateOf(DataStore.navBarSize) }
    var showServiceModePicker by remember { mutableStateOf(false) }
    var showTunPicker by remember { mutableStateOf(false) }
    var showMtuPicker by remember { mutableStateOf(false) }
    var showLogLevelPicker by remember { mutableStateOf(false) }
    var showRootCaPicker by remember { mutableStateOf(false) }
    var showDomainStrategyPicker by remember { mutableStateOf(false) }
    var showRouteModePicker by remember { mutableStateOf(false) }
    var showSpeedIntervalPicker by remember { mutableStateOf(false) }
    var showConnectionTimeoutPicker by remember { mutableStateOf(false) }
    var showOutboundStrategyPicker by remember { mutableStateOf(false) }
    var showOutboundDirectStrategyPicker by remember { mutableStateOf(false) }
    var showOutboundServerStrategyPicker by remember { mutableStateOf(false) }
    var showRemoteDnsQueryPicker by remember { mutableStateOf(false) }
    var showDirectDnsQueryPicker by remember { mutableStateOf(false) }
    var showRulesProviderPicker by remember { mutableStateOf(false) }
    var showFabStylePicker by remember { mutableStateOf(false) }
    var showFragmentMethodPicker by remember { mutableStateOf(false) }
    var editingText by remember { mutableStateOf<Pair<String, String>>(Pair("", "")) }
    var editingTextKey by remember { mutableStateOf("") }
    var editingTextValue by remember { mutableStateOf("") }
    var showTextEditDialog by remember { mutableStateOf(false) }

    var socksProxyChain by remember { mutableStateOf(DataStore.socksProxyChainEnabled) }
    var enableTwps2 by remember { mutableStateOf(DataStore.enableTwps2) }
    var enableFragment by remember { mutableStateOf(DataStore.enableFragment) }
    var interruptReusedConnections by remember { mutableStateOf(DataStore.interruptReusedConnections) }
    var profileSecurityAdvisory by remember { mutableStateOf(DataStore.profileSecurityAdvisory) }
    var enableUnlockRu by remember { mutableStateOf(DataStore.enableUnlockRu) }
    var directProxyMode by remember { mutableStateOf(DataStore.directProxyMode) }
    var realityDisableX25519Mlkem768 by remember { mutableStateOf(DataStore.realityDisableX25519Mlkem768) }
    var hysteria2OmitMaxDatagramFrameSize by remember { mutableStateOf(DataStore.hysteria2OmitMaxDatagramFrameSize) }
    var grpcServiceNameCompat by remember { mutableStateOf(DataStore.grpcServiceNameCompat) }
    var enableFragmentForDirect by remember { mutableStateOf(DataStore.enableFragmentForDirect) }
    var persistAcrossReboot by remember { mutableStateOf(DataStore.persistAcrossReboot) }
    var presetProfileFields by remember { mutableStateOf(DataStore.presetProfileFields) }
    var sendHwid by remember { mutableStateOf(DataStore.sendHwid) }
    var showHwidConsentDialog by remember { mutableStateOf(false) }
    var spoofDeviceOs by remember { mutableStateOf(DataStore.spoofDeviceOs) }
    var spoofDeviceOsVersion by remember { mutableStateOf(DataStore.spoofDeviceOsVersion) }
    var spoofDeviceModel by remember { mutableStateOf(DataStore.spoofDeviceModel) }
    var spoofUserAgent by remember { mutableStateOf(DataStore.spoofUserAgent) }
    var showSpoofUserAgentPresets by remember { mutableStateOf(false) }
    var connectionTestConcurrency by remember { mutableStateOf(DataStore.connectionTestConcurrency) }
    var showConnectionTestConcurrencyPicker by remember { mutableStateOf(false) }

    var trafficSniffing by remember { mutableStateOf(DataStore.trafficSniffing) }
    var destinationOverride by remember { mutableStateOf(DataStore.destinationOverride) }
    var enableDnsRouting by remember { mutableStateOf(DataStore.enableDnsRouting) }
    var enableFakeDns by remember { mutableStateOf(DataStore.enableFakeDns) }
    var hijackDns by remember { mutableStateOf(DataStore.hijackDns) }
    var bypassLan by remember { mutableStateOf(DataStore.bypassLan) }
    var proxyApps by remember { mutableStateOf(DataStore.proxyApps) }
    var allowAppsBypassVpn by remember { mutableStateOf(DataStore.allowAppsBypassVpn) }
    var enableVPNIPv6 by remember { mutableStateOf(DataStore.enableVPNInterfaceIPv6Address) }
    var meteredNetwork by remember { mutableStateOf(DataStore.meteredNetwork) }
    var enablePcap by remember { mutableStateOf(DataStore.enablePcap) }
    var discardICMP by remember { mutableStateOf(DataStore.discardICMP) }
    var showDirectSpeed by remember { mutableStateOf(DataStore.showDirectSpeed) }
    var appTrafficStats by remember { mutableStateOf(DataStore.appTrafficStatistics) }
    var profileTrafficStats by remember { mutableStateOf(DataStore.profileTrafficStatistics) }

    var requireSocks by remember { mutableStateOf(DataStore.requireSocks) }
    var socksUDP by remember { mutableStateOf(DataStore.socksUDP) }
    var requireHttp by remember { mutableStateOf(DataStore.requireHttp) }
    var appendHttpProxy by remember { mutableStateOf(DataStore.appendHttpProxy) }
    var requireTransproxy by remember { mutableStateOf(DataStore.requireTransproxy) }
    var requireDnsInbound by remember { mutableStateOf(DataStore.requireDnsInbound) }
    var allowAccess by remember { mutableStateOf(DataStore.allowAccess) }
    var useLocalDnsAsDirectDns by remember { mutableStateOf(DataStore.useLocalDnsAsDirectDns) }
    var useLocalDnsAsBootstrapDns by remember { mutableStateOf(DataStore.useLocalDnsAsBootstrapDns) }

    var showGroupName by remember { mutableStateOf(DataStore.showGroupName) }
    var alwaysShowAddress by remember { mutableStateOf(DataStore.alwaysShowAddress) }
    var acquireWakeLock by remember { mutableStateOf(DataStore.acquireWakeLock) }
    var useIECUnit by remember { mutableStateOf(DataStore.useIECUnit) }
    var queryAllPackagesAlternativeMethod by remember { mutableStateOf(DataStore.queryAllPackagesAlternativeMethod) }
    var disableToggleShortcut by remember { mutableStateOf(DataStore.disableToggleShortcut) }
    var disableTaskerIntegration by remember { mutableStateOf(DataStore.disableTaskerIntegration) }

    // Reactive state for preference subtitles — DataStore reads are synchronous
    // but don't trigger recomposition, so we mirror values into State here.
    var serviceMode by remember { mutableStateOf(DataStore.serviceMode) }
    var tunImplementation by remember { mutableStateOf(DataStore.tunImplementation) }
    var mtu by remember { mutableStateOf(DataStore.mtu) }
    var speedInterval by remember { mutableStateOf(DataStore.speedInterval) }
    var logLevel by remember { mutableStateOf(DataStore.logLevel) }
    var providerRootCA by remember { mutableStateOf(DataStore.providerRootCA) }
    var domainStrategy by remember { mutableStateOf(DataStore.domainStrategy) }
    var routeMode by remember { mutableStateOf(DataStore.routeMode) }
    var outboundDomainStrategy by remember { mutableStateOf(DataStore.outboundDomainStrategy) }
    var outboundDomainStrategyForDirect by remember { mutableStateOf(DataStore.outboundDomainStrategyForDirect) }
    var outboundDomainStrategyForServer by remember { mutableStateOf(DataStore.outboundDomainStrategyForServer) }
    var remoteDnsQueryStrategy by remember { mutableStateOf(DataStore.remoteDnsQueryStrategy) }
    var directDnsQueryStrategy by remember { mutableStateOf(DataStore.directDnsQueryStrategy) }
    var rulesProvider by remember { mutableStateOf(DataStore.rulesProvider) }
    val rulesProviders = stringArrayResource(R.array.rules_dat_provider_entry)
        .zip(stringArrayResource(R.array.rules_dat_provider_value).map(String::toInt))
    var fabStyle by remember { mutableStateOf(DataStore.fabStyle) }
    var fragmentMethod by remember { mutableStateOf(DataStore.fragmentMethod) }
    var connectionTestURL by remember { mutableStateOf(DataStore.connectionTestURL) }
    var connectionTestTimeout by remember { mutableStateOf(DataStore.connectionTestTimeout) }
    var remoteDns by remember { mutableStateOf(DataStore.remoteDns) }
    var directDns by remember { mutableStateOf(DataStore.directDns) }
    var bootstrapDns by remember { mutableStateOf(DataStore.bootstrapDns ?: "") }
    var ednsClientIp by remember { mutableStateOf(DataStore.ednsClientIp ?: "") }
    var hosts by remember { mutableStateOf(DataStore.hosts ?: "") }
    var socksPort by remember { mutableStateOf(DataStore.socksPort) }
    var httpPort by remember { mutableStateOf(DataStore.httpPort) }
    var transproxyPort by remember { mutableStateOf(DataStore.transproxyPort) }
    var localDNSPort by remember { mutableStateOf(DataStore.localDNSPort) }
    var socksUsername by remember { mutableStateOf(DataStore.socksUsername ?: "") }
    var socksPassword by remember { mutableStateOf(DataStore.socksPassword ?: "") }
    var httpUsername by remember { mutableStateOf(DataStore.httpUsername ?: "") }
    var httpPassword by remember { mutableStateOf(DataStore.httpPassword ?: "") }
    var httpProxyException by remember { mutableStateOf(DataStore.httpProxyException ?: "") }
    var stunServers by remember { mutableStateOf(DataStore.stunServers ?: "") }
    var goDebug by remember { mutableStateOf(DataStore.goDebug) }
    var environmentVariables by remember { mutableStateOf(DataStore.environmentVariables) }
    var pprofServer by remember { mutableStateOf(DataStore.pprofServer ?: "") }
    var experimentalFlags by remember { mutableStateOf(DataStore.experimentalFlags) }
    var rulesGeositeUrl by remember { mutableStateOf(DataStore.rulesGeositeUrl) }
    var rulesGeoipUrl by remember { mutableStateOf(DataStore.rulesGeoipUrl) }
    var socksProxyChainHost by remember { mutableStateOf(DataStore.socksProxyChainHost ?: "") }
    var socksProxyChainPort by remember { mutableStateOf(DataStore.socksProxyChainPort) }
    var socksProxyChainUsername by remember { mutableStateOf(DataStore.socksProxyChainUsername ?: "") }
    var socksProxyChainPassword by remember { mutableStateOf(DataStore.socksProxyChainPassword ?: "") }

    var appAutoUpdate by remember { mutableStateOf(DataStore.appAutoUpdate) }
    var updateInfo by remember { mutableStateOf<AppUpdater.UpdateInfo?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateError by remember { mutableStateOf<String?>(null) }

    // ── Dialogs ──
    if (showThemePicker) {
        val themes = listOf(
            "Pink" to Theme.PINK, "Red" to Theme.RED, "Purple" to Theme.PURPLE,
            "Deep Purple" to Theme.DEEP_PURPLE, "Indigo" to Theme.INDIGO, "Blue" to Theme.BLUE,
            "Light Blue" to Theme.LIGHT_BLUE, "Cyan" to Theme.CYAN, "Teal" to Theme.TEAL,
            "Green" to Theme.GREEN, "Light Green" to Theme.LIGHT_GREEN, "Lime" to Theme.LIME,
            "Yellow" to Theme.YELLOW, "Amber" to Theme.AMBER, "Orange" to Theme.ORANGE,
            "Deep Orange" to Theme.DEEP_ORANGE, "Brown" to Theme.BROWN, "Grey" to Theme.GREY,
            "Blue Grey" to Theme.BLUE_GREY, "Black" to Theme.BLACK, "Dynamic" to Theme.DYNAMIC,
            "Unrecovery" to Theme.UNRECOVERY,
        )
        SingleChoiceDialog(
            title = "Theme",
            items = themes,
            selected = DataStore.appTheme,
            onSelect = { DataStore.appTheme = it; onThemeChanged(it); showThemePicker = false },
            onDismiss = { showThemePicker = false },
        )
    }

    if (showNightModePicker) {
        SingleChoiceDialog(
            title = "Night Mode",
            items = listOf("Follow system" to 0, "Always dark" to 1, "Always light" to 2),
            selected = DataStore.nightTheme,
            onSelect = { DataStore.nightTheme = it; onNightThemeChanged(it); showNightModePicker = false },
            onDismiss = { showNightModePicker = false },
        )
    }

    if (showNavBarSizePicker) {
        SingleChoiceDialog(
            title = "Navigation Bar Size",
            items = listOf("Small" to 0, "Medium" to 1, "Large" to 2),
            selected = navBarSize,
            onSelect = { DataStore.navBarSize = it; navBarSize = it; onNavBarSizeChanged(it); showNavBarSizePicker = false },
            onDismiss = { showNavBarSizePicker = false },
        )
    }

    if (showServiceModePicker) {
        SingleChoiceDialog(
            title = "Service Mode",
            items = listOf("VPN" to "vpn", "Proxy" to "proxy"),
            selected = DataStore.serviceMode,
            onSelect = { DataStore.serviceMode = it; serviceMode = it; showServiceModePicker = false; onServiceModeChanged() },
            onDismiss = { showServiceModePicker = false },
        )
    }

    if (showTunPicker) {
        SingleChoiceDialog(
            title = "TUN Implementation",
            items = listOf("gVisor" to TunImplementation.GVISOR, "System" to TunImplementation.SYSTEM),
            selected = DataStore.tunImplementation,
            onSelect = { DataStore.tunImplementation = it; tunImplementation = it; showTunPicker = false },
            onDismiss = { showTunPicker = false },
        )
    }

    if (showMtuPicker) {
        var mtuValue by remember { mutableStateOf(DataStore.mtu.toString()) }
        io.nekohasekai.sagernet.ui.compose.components.ExpressiveDialog(onDismissRequest = { showMtuPicker = false }) {
            Text(
                text = "MTU",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            io.nekohasekai.sagernet.ui.compose.components.ExpressiveTextField(
                value = mtuValue,
                onValueChange = { mtuValue = it.filter { c -> c.isDigit() } },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                ),
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showMtuPicker = false }) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    DataStore.mtu = mtuValue.toIntOrNull() ?: 1500
                    mtu = DataStore.mtu
                    showMtuPicker = false
                }) { Text("OK") }
            }
        }
    }

    if (showLogLevelPicker) {
        SingleChoiceDialog(
            title = "Log Level",
            items = listOf("None" to LogLevel.NONE, "Error" to LogLevel.ERROR, "Warning" to LogLevel.WARNING, "Info" to LogLevel.INFO, "Debug" to LogLevel.DEBUG),
            selected = DataStore.logLevel,
            onSelect = { DataStore.logLevel = it; logLevel = it; showLogLevelPicker = false },
            onDismiss = { showLogLevelPicker = false },
        )
    }

    if (showRootCaPicker) {
        SingleChoiceDialog(
            title = "Root CA Provider",
            items = listOf("Mozilla" to 0, "Go" to 1, "Android" to 2, "Custom" to 3),
            selected = DataStore.providerRootCA,
            onSelect = { DataStore.providerRootCA = it; providerRootCA = it; showRootCaPicker = false },
            onDismiss = { showRootCaPicker = false },
        )
    }

    if (showDomainStrategyPicker) {
        SingleChoiceDialog(
            title = "Domain Strategy",
            items = listOf("AsIs" to "AsIs", "IPIfNonMatch" to "IPIfNonMatch", "IPOnDemand" to "IPOnDemand"),
            selected = DataStore.domainStrategy,
            onSelect = { DataStore.domainStrategy = it; domainStrategy = it; showDomainStrategyPicker = false },
            onDismiss = { showDomainStrategyPicker = false },
        )
    }

    if (showRouteModePicker) {
        SingleChoiceDialog(
            title = "Route Mode",
            items = listOf("Rule" to RouteMode.RULE, "Global" to RouteMode.GLOBAL, "Direct" to RouteMode.DIRECT),
            selected = DataStore.routeMode,
            onSelect = { DataStore.routeMode = it; routeMode = it; showRouteModePicker = false },
            onDismiss = { showRouteModePicker = false },
        )
    }

    if (showSpeedIntervalPicker) {
        SingleChoiceDialog(
            title = "Speed Interval",
            items = listOf(
                "0.5s" to 500,
                "1s" to 1000,
                "3s" to 3000,
                "10s" to 10000,
                "60s" to 60000,
                "180s" to 180000,
            ),
            selected = DataStore.speedInterval,
            onSelect = { DataStore.speedInterval = it; speedInterval = it; showSpeedIntervalPicker = false },
            onDismiss = { showSpeedIntervalPicker = false },
        )
    }

    if (showConnectionTimeoutPicker) {
        SingleChoiceDialog(
            title = "Connection Test Timeout",
            items = listOf(
                "2s" to 2000,
                "5s" to 5000,
                "10s" to 10000,
                "15s" to 15000,
                "30s" to 30000,
            ),
            selected = connectionTestTimeout,
            onSelect = { DataStore.connectionTestTimeout = it; connectionTestTimeout = it; showConnectionTimeoutPicker = false },
            onDismiss = { showConnectionTimeoutPicker = false },
        )
    }

    if (showConnectionTestConcurrencyPicker) {
        SingleChoiceDialog(
            title = "Connection Test Concurrency",
            items = listOf(
                "1 (sequential)" to 1,
                "2 workers" to 2,
                "3 workers" to 3,
                "5 workers" to 5,
                "10 workers" to 10,
                "15 workers" to 15,
                "20 workers" to 20,
            ),
            selected = connectionTestConcurrency,
            onSelect = { DataStore.connectionTestConcurrency = it; connectionTestConcurrency = it; showConnectionTestConcurrencyPicker = false },
            onDismiss = { showConnectionTestConcurrencyPicker = false },
        )
    }

    if (showSpoofUserAgentPresets) {
        SingleChoiceDialog(
            title = "Default User-Agent",
            items = listOf("Use device default (Owenclave)" to "") +
                io.nekohasekai.sagernet.ktx.USER_AGENT_PRESETS.map { it to it } +
                listOf("Custom" to " custom"),
            selected = spoofUserAgent,
            onSelect = {
                showSpoofUserAgentPresets = false
                if (it == " custom") {
                    editingTextKey = "spoofUserAgent"
                    editingText = Pair("Default User-Agent", spoofUserAgent)
                    editingTextValue = spoofUserAgent
                    showTextEditDialog = true
                } else {
                    DataStore.spoofUserAgent = it
                    spoofUserAgent = it
                }
            },
            onDismiss = { showSpoofUserAgentPresets = false },
        )
    }

    if (showOutboundStrategyPicker) {
        SingleChoiceDialog(
            title = "Resolve Destination",
            items = listOf("Disable" to "AsIs", "IPv4 only" to "UseIPv4", "Prefer IPv4" to "PreferIPv4", "IPv4 and IPv6" to "UseIP", "Prefer IPv6" to "PreferIPv6", "IPv6 only" to "UseIPv6"),
            selected = DataStore.outboundDomainStrategy,
            onSelect = { DataStore.outboundDomainStrategy = it; outboundDomainStrategy = it; showOutboundStrategyPicker = false },
            onDismiss = { showOutboundStrategyPicker = false },
        )
    }

    if (showOutboundDirectStrategyPicker) {
        SingleChoiceDialog(
            title = "Resolve Destination (direct)",
            items = listOf("Disable" to "AsIs", "IPv4 only" to "UseIPv4", "Prefer IPv4" to "PreferIPv4", "IPv4 and IPv6" to "UseIP", "Prefer IPv6" to "PreferIPv6", "IPv6 only" to "UseIPv6"),
            selected = DataStore.outboundDomainStrategyForDirect,
            onSelect = { DataStore.outboundDomainStrategyForDirect = it; outboundDomainStrategyForDirect = it; showOutboundDirectStrategyPicker = false },
            onDismiss = { showOutboundDirectStrategyPicker = false },
        )
    }

    if (showOutboundServerStrategyPicker) {
        SingleChoiceDialog(
            title = "Resolve Destination (server)",
            items = listOf("Disable" to "AsIs", "IPv4 only" to "UseIPv4", "Prefer IPv4" to "PreferIPv4", "IPv4 and IPv6" to "UseIP", "Prefer IPv6" to "PreferIPv6", "IPv6 only" to "UseIPv6"),
            selected = DataStore.outboundDomainStrategyForServer,
            onSelect = { DataStore.outboundDomainStrategyForServer = it; outboundDomainStrategyForServer = it; showOutboundServerStrategyPicker = false },
            onDismiss = { showOutboundServerStrategyPicker = false },
        )
    }

    if (showRemoteDnsQueryPicker) {
        SingleChoiceDialog(
            title = "Remote DNS Query Strategy",
            items = listOf("IPv4 and IPv6" to "UseIP", "IPv4 only" to "UseIPv4", "IPv6 only" to "UseIPv6"),
            selected = DataStore.remoteDnsQueryStrategy,
            onSelect = { DataStore.remoteDnsQueryStrategy = it; remoteDnsQueryStrategy = it; showRemoteDnsQueryPicker = false },
            onDismiss = { showRemoteDnsQueryPicker = false },
        )
    }

    if (showDirectDnsQueryPicker) {
        SingleChoiceDialog(
            title = "Direct DNS Query Strategy",
            items = listOf("IPv4 and IPv6" to "UseIP", "IPv4 only" to "UseIPv4", "IPv6 only" to "UseIPv6"),
            selected = DataStore.directDnsQueryStrategy,
            onSelect = { DataStore.directDnsQueryStrategy = it; directDnsQueryStrategy = it; showDirectDnsQueryPicker = false },
            onDismiss = { showDirectDnsQueryPicker = false },
        )
    }

    if (showRulesProviderPicker) {
        SingleChoiceDialog(
            title = stringResource(R.string.route_rules_provider),
            items = rulesProviders,
            selected = rulesProvider,
            onSelect = { DataStore.rulesProvider = it; rulesProvider = it; showRulesProviderPicker = false },
            onDismiss = { showRulesProviderPicker = false },
        )
    }

    if (showFabStylePicker) {
        SingleChoiceDialog(
            title = "FAB Style",
            items = listOf("SagerNet" to 0, "Shadowsocks" to 1),
            selected = DataStore.fabStyle,
            onSelect = { DataStore.fabStyle = it; fabStyle = it; showFabStylePicker = false },
            onDismiss = { showFabStylePicker = false },
        )
    }

    if (showFragmentMethodPicker) {
        SingleChoiceDialog(
            title = "Fragmentation Method",
            items = listOf("TLS record" to 0, "TCP segmentation" to 1, "TLS + TCP" to 2),
            selected = DataStore.fragmentMethod,
            onSelect = { DataStore.fragmentMethod = it; fragmentMethod = it; showFragmentMethodPicker = false },
            onDismiss = { showFragmentMethodPicker = false },
        )
    }

    if (showTextEditDialog) {
        io.nekohasekai.sagernet.ui.compose.components.ExpressiveDialog(onDismissRequest = { showTextEditDialog = false }) {
            Text(
                text = editingText.first,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            io.nekohasekai.sagernet.ui.compose.components.ExpressiveTextField(
                value = editingTextValue,
                onValueChange = { editingTextValue = it },
                singleLine = editingTextKey !in listOf("hosts", "httpProxyException", "environmentVariables", "experimentalFlags"),
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showTextEditDialog = false }) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    when (editingTextKey) {
                        "connectionTestURL" -> { DataStore.connectionTestURL = editingTextValue; connectionTestURL = editingTextValue }
                        "spoofDeviceOs" -> { DataStore.spoofDeviceOs = editingTextValue; spoofDeviceOs = editingTextValue }
                        "spoofDeviceOsVersion" -> { DataStore.spoofDeviceOsVersion = editingTextValue; spoofDeviceOsVersion = editingTextValue }
                        "spoofDeviceModel" -> { DataStore.spoofDeviceModel = editingTextValue; spoofDeviceModel = editingTextValue }
                        "spoofUserAgent" -> { DataStore.spoofUserAgent = editingTextValue; spoofUserAgent = editingTextValue }
                        "remoteDns" -> { DataStore.remoteDns = editingTextValue; remoteDns = editingTextValue }
                        "directDns" -> { DataStore.directDns = editingTextValue; directDns = editingTextValue }
                        "bootstrapDns" -> { DataStore.bootstrapDns = editingTextValue; bootstrapDns = editingTextValue }
                        "ednsClientIp" -> { DataStore.ednsClientIp = editingTextValue; ednsClientIp = editingTextValue }
                        "hosts" -> { DataStore.hosts = editingTextValue; hosts = editingTextValue }
                        "socksUsername" -> { DataStore.socksUsername = editingTextValue; socksUsername = editingTextValue }
                        "socksPassword" -> { DataStore.socksPassword = editingTextValue; socksPassword = editingTextValue }
                        "httpUsername" -> { DataStore.httpUsername = editingTextValue; httpUsername = editingTextValue }
                        "httpPassword" -> { DataStore.httpPassword = editingTextValue; httpPassword = editingTextValue }
                        "httpProxyException" -> { DataStore.httpProxyException = editingTextValue; httpProxyException = editingTextValue }
                        "socksPort" -> { DataStore.socksPort = editingTextValue.toIntOrNull() ?: 2080; socksPort = DataStore.socksPort }
                        "httpPort" -> { DataStore.httpPort = editingTextValue.toIntOrNull() ?: 9080; httpPort = DataStore.httpPort }
                        "transproxyPort" -> { DataStore.transproxyPort = editingTextValue.toIntOrNull() ?: 9200; transproxyPort = DataStore.transproxyPort }
                        "localDNSPort" -> { DataStore.localDNSPort = editingTextValue.toIntOrNull() ?: 6450; localDNSPort = DataStore.localDNSPort }
                        "stunServers" -> { DataStore.stunServers = editingTextValue; stunServers = editingTextValue }
                        "goDebug" -> { DataStore.goDebug = editingTextValue; goDebug = editingTextValue }
                        "environmentVariables" -> { DataStore.environmentVariables = editingTextValue; environmentVariables = editingTextValue }
                        "pprofServer" -> { DataStore.pprofServer = editingTextValue; pprofServer = editingTextValue }
                        "experimentalFlags" -> {
                            try {
                                Properties().load(editingTextValue.reader())
                            } catch (e: IllegalArgumentException) {
                                Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                                return@TextButton
                            }
                            DataStore.configureExperimentalFlags(editingTextValue)
                            DataStore.experimentalFlags = editingTextValue
                            experimentalFlags = editingTextValue
                            Toast.makeText(context, R.string.kill_and_restart, Toast.LENGTH_SHORT).show()
                        }
                        "rulesGeositeUrl" -> { DataStore.rulesGeositeUrl = editingTextValue; rulesGeositeUrl = editingTextValue }
                        "rulesGeoipUrl" -> { DataStore.rulesGeoipUrl = editingTextValue; rulesGeoipUrl = editingTextValue }
                        "socksProxyChainHost" -> { DataStore.socksProxyChainHost = editingTextValue; socksProxyChainHost = editingTextValue }
                        "socksProxyChainPort" -> { DataStore.socksProxyChainPort = editingTextValue.toIntOrNull() ?: 0; socksProxyChainPort = DataStore.socksProxyChainPort }
                        "socksProxyChainUsername" -> { DataStore.socksProxyChainUsername = editingTextValue; socksProxyChainUsername = editingTextValue }
                        "socksProxyChainPassword" -> { DataStore.socksProxyChainPassword = editingTextValue; socksProxyChainPassword = editingTextValue }
                        "subscriptionAutoUpdateDelay" -> {}
                    }
                    showTextEditDialog = false
                }) { Text("OK") }
            }
        }
    }

    if (showHwidConsentDialog) {
        io.nekohasekai.sagernet.ui.compose.components.ExpressiveDialog(onDismissRequest = { showHwidConsentDialog = false }) {
            Text(
                text = "Send HWID?",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Text(
                text = "A device identifier will be sent with every subscription update, for panels that enforce a per-device limit. You can turn this off or reset the identifier at any time.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showHwidConsentDialog = false }) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    sendHwid = true
                    DataStore.sendHwid = true
                    showHwidConsentDialog = false
                }) { Text("Enable") }
            }
        }
    }

    // ── Update Dialog ──
    if (showUpdateDialog && updateInfo != null) {
        val info = updateInfo!!
        io.nekohasekai.sagernet.ui.compose.components.ExpressiveDialog(
            onDismissRequest = {
                if (!downloadingUpdate) showUpdateDialog = false
            },
        ) {
            Text(
                text = "Update Available",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Text(
                text = "v${info.versionName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            val releaseNotesClean = AppUpdater.markdownToPlainText(info.releaseNotes)
            val releaseNotesTrimmed = releaseNotesClean.lines().take(30).joinToString("\n")
            Text(
                text = releaseNotesTrimmed.ifEmpty { "Release notes not available." },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = {
                        AppUpdater.openReleasesPage(context)
                        showUpdateDialog = false
                    },
                    enabled = !downloadingUpdate,
                ) { Text("Open in Browser") }
                Spacer(Modifier.width(8.dp))
                TextButton(
                    onClick = {
                        if (!AppUpdater.canInstallApk(context)) {
                            AppUpdater.requestInstallPermission(context as android.app.Activity)
                        } else {
                            downloadingUpdate = true
                            io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher {
                                try {
                                    AppUpdater.downloadAndInstall(context, info)
                                } catch (e: Exception) {
                                    updateError = e.message ?: "Download failed"
                                }
                                downloadingUpdate = false
                            }
                        }
                    },
                    enabled = !downloadingUpdate,
                ) { Text(if (downloadingUpdate) "Downloading..." else "Download & Install") }
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            OwenclaveTopAppBar(
                title = "Settings",
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(bottom = io.nekohasekai.sagernet.ui.compose.components.StatsBarBottomInset)) {
                // ── General ──
                PreferenceHeader("General")
                PreferenceGroup {
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Auto Connect",
                            subtitle = "Restore connection after device boot",
                            checked = persistAcrossReboot,
                            onCheckedChange = { persistAcrossReboot = it; DataStore.persistAcrossReboot = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Preset Profile Fields",
                            subtitle = "Pick known values from a list instead of typing them",
                            checked = presetProfileFields,
                            onCheckedChange = { presetProfileFields = it; DataStore.presetProfileFields = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Theme",
                            subtitle = "Choose app color theme",
                            icon = Icons.Filled.Palette,
                            onClick = { showThemePicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Night Mode",
                            subtitle = when (DataStore.nightTheme) { 0 -> "Follow system"; 1 -> "Always dark"; 2 -> "Always light"; else -> "Auto" },
                            icon = Icons.Filled.WbSunny,
                            onClick = { showNightModePicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Navigation Bar Size",
                            subtitle = when (navBarSize) { 0 -> "Small"; 2 -> "Large"; else -> "Medium" },
                            icon = Icons.Filled.Dashboard,
                            onClick = { showNavBarSizePicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Language",
                            subtitle = "System default",
                            icon = Icons.Filled.Translate,
                            onClick = {
                                try {
                                    val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                        .setData(Uri.parse("package:" + context.packageName))
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                }
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Service Mode",
                            subtitle = serviceMode,
                            icon = Icons.Filled.Dashboard,
                            onClick = { showServiceModePicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "TUN Implementation",
                            subtitle = if (tunImplementation == TunImplementation.GVISOR) "gVisor" else "System",
                            icon = Icons.Filled.Lan,
                            onClick = { showTunPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "MTU",
                            subtitle = "$mtu",
                            icon = Icons.Filled.Public,
                            onClick = { showMtuPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Metered Network",
                            subtitle = "Treat VPN as metered",
                            icon = Icons.Filled.Wifi,
                            checked = meteredNetwork,
                            onCheckedChange = { meteredNetwork = it; DataStore.meteredNetwork = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Enable PCAP",
                            subtitle = "Capture packets to file",
                            icon = Icons.Filled.Construction,
                            checked = enablePcap,
                            onCheckedChange = { enablePcap = it; DataStore.enablePcap = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Discard ICMP",
                            checked = discardICMP,
                            onCheckedChange = { discardICMP = it; DataStore.discardICMP = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "App Traffic Statistics",
                            icon = Icons.Filled.Speed,
                            checked = appTrafficStats,
                            onCheckedChange = { appTrafficStats = it; DataStore.appTrafficStatistics = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Profile Traffic Statistics",
                            checked = profileTrafficStats,
                            onCheckedChange = { profileTrafficStats = it; DataStore.profileTrafficStatistics = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Show Direct Speed",
                            checked = showDirectSpeed,
                            onCheckedChange = { showDirectSpeed = it; DataStore.showDirectSpeed = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Speed Interval",
                            subtitle = when (speedInterval) {
                                500 -> "0.5s"
                                1000 -> "1s"
                                3000 -> "3s"
                                10000 -> "10s"
                                60000 -> "60s"
                                180000 -> "180s"
                                else -> "${speedInterval}ms"
                            },
                            icon = Icons.Filled.Speed,
                            onClick = { showSpeedIntervalPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Log Level",
                            subtitle = when (logLevel) { 0 -> "None"; 1 -> "Error"; 2 -> "Warning"; 3 -> "Info"; 4 -> "Debug"; else -> "Unknown" },
                            icon = Icons.Filled.Tune,
                            onClick = { showLogLevelPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Root CA Provider",
                            subtitle = when (providerRootCA) { 0 -> "Mozilla"; 1 -> "Go"; 2 -> "Android"; 3 -> "Custom"; else -> "Unknown" },
                            icon = Icons.Filled.Security,
                            onClick = { showRootCaPicker = true },
                            shape = shape,
                        )
                    }
                }

                // ── Route ──
                PreferenceHeader("Route")
                PreferenceGroup {
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "IPv6 Address on VPN Interface",
                            checked = enableVPNIPv6,
                            onCheckedChange = { enableVPNIPv6 = it; DataStore.enableVPNInterfaceIPv6Address = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Per-App Proxy",
                            subtitle = if (proxyApps) {
                                if (DataStore.bypass) "Bypass mode" else "Proxy mode"
                            } else {
                                "Disabled"
                            },
                            icon = Icons.Filled.Apps,
                            onClick = {
                                proxyApps = true; DataStore.proxyApps = true
                                context.startActivity(Intent(context, io.nekohasekai.sagernet.ui.compose.ComposeAppListActivity::class.java))
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Allow Apps to Bypass VPN",
                            checked = allowAppsBypassVpn,
                            onCheckedChange = { allowAppsBypassVpn = it; DataStore.allowAppsBypassVpn = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Bypass LAN",
                            checked = bypassLan,
                            onCheckedChange = { bypassLan = it; DataStore.bypassLan = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Traffic Sniffing",
                            checked = trafficSniffing,
                            onCheckedChange = { trafficSniffing = it; DataStore.trafficSniffing = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Destination Override",
                            checked = destinationOverride,
                            onCheckedChange = { destinationOverride = it; DataStore.destinationOverride = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Hijack DNS",
                            checked = hijackDns,
                            onCheckedChange = { hijackDns = it; DataStore.hijackDns = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Domain Strategy",
                            subtitle = domainStrategy,
                            onClick = { showDomainStrategyPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Resolve Destination",
                            subtitle = outboundDomainStrategy,
                            onClick = { showOutboundStrategyPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Resolve Destination (direct)",
                            subtitle = outboundDomainStrategyForDirect,
                            onClick = { showOutboundDirectStrategyPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Resolve Destination (server)",
                            subtitle = outboundDomainStrategyForServer,
                            onClick = { showOutboundServerStrategyPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = stringResource(R.string.route_rules_provider),
                            subtitle = rulesProviders.firstOrNull { it.second == rulesProvider }?.first ?: "Unknown",
                            onClick = { showRulesProviderPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = stringResource(R.string.route_manage_assets),
                            onClick = { context.startActivity(Intent(context, ComposeAssetsActivity::class.java)) },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Route Mode",
                            subtitle = when (routeMode) { 0 -> "Rule"; 1 -> "Global"; 2 -> "Direct"; else -> "Unknown" },
                            icon = Icons.Filled.Route,
                            onClick = { showRouteModePicker = true },
                            shape = shape,
                        )
                    }
                }

                // ── Protocol ──
                PreferenceHeader("Protocol")
                PreferenceGroup {
                    item { shape ->
                        PreferenceItem(
                            title = "Connection Test URL",
                            subtitle = connectionTestURL,
                            icon = Icons.Filled.Public,
                            onClick = {
                                editingTextKey = "connectionTestURL"
                                editingText = Pair("Connection Test URL", DataStore.connectionTestURL)
                                editingTextValue = connectionTestURL
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Connection Test Timeout",
                            subtitle = when (connectionTestTimeout) {
                                2000 -> "2s"
                                5000 -> "5s"
                                10000 -> "10s"
                                15000 -> "15s"
                                30000 -> "30s"
                                else -> "${connectionTestTimeout}ms"
                            },
                            icon = Icons.Filled.Speed,
                            onClick = { showConnectionTimeoutPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "SOCKS Proxy Chain",
                            subtitle = "Route SOCKS through another proxy",
                            checked = socksProxyChain,
                            onCheckedChange = { socksProxyChain = it; DataStore.socksProxyChainEnabled = it },
                            shape = shape,
                        )
                    }
                    if (socksProxyChain) {
                        item { shape ->
                            PreferenceItem(
                                title = "Chain Host",
                                subtitle = socksProxyChainHost.ifEmpty { "None" },
                                onClick = {
                                    editingTextKey = "socksProxyChainHost"
                                    editingTextValue = socksProxyChainHost
                                    editingText = Pair("Chain Host", editingTextValue)
                                    showTextEditDialog = true
                                },
                                shape = shape,
                            )
                        }
                        item { shape ->
                            PreferenceItem(
                                title = "Chain Port",
                                subtitle = "$socksProxyChainPort",
                                onClick = {
                                    editingTextKey = "socksProxyChainPort"
                                    editingTextValue = socksProxyChainPort.toString()
                                    editingText = Pair("Chain Port", editingTextValue)
                                    showTextEditDialog = true
                                },
                                shape = shape,
                            )
                        }
                        item { shape ->
                            PreferenceItem(
                                title = "Chain Username",
                                subtitle = socksProxyChainUsername.ifEmpty { "None" },
                                onClick = {
                                    editingTextKey = "socksProxyChainUsername"
                                    editingTextValue = socksProxyChainUsername
                                    editingText = Pair("Chain Username", editingTextValue)
                                    showTextEditDialog = true
                                },
                                shape = shape,
                            )
                        }
                        item { shape ->
                            PreferenceItem(
                                title = "Chain Password",
                                subtitle = if (socksProxyChainPassword.isEmpty()) "None" else "****",
                                onClick = {
                                    editingTextKey = "socksProxyChainPassword"
                                    editingTextValue = socksProxyChainPassword
                                    editingText = Pair("Chain Password", editingTextValue)
                                    showTextEditDialog = true
                                },
                                shape = shape,
                            )
                        }
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Enable TWPS2 (zapret2)",
                            subtitle = "Global DPI bypass using twps2",
                            checked = enableTwps2,
                            onCheckedChange = { enableTwps2 = it; DataStore.enableTwps2 = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Unlock AI and EN Services (Russia)",
                            checked = enableUnlockRu,
                            onCheckedChange = { enableUnlockRu = it; DataStore.enableUnlockRu = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Direct Proxy Mode",
                            subtitle = "Direct traffic through device using zapret2",
                            checked = directProxyMode,
                            onCheckedChange = { directProxyMode = it; DataStore.directProxyMode = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Disable REALITY X25519MLKEM768",
                            checked = realityDisableX25519Mlkem768,
                            onCheckedChange = { realityDisableX25519Mlkem768 = it; DataStore.realityDisableX25519Mlkem768 = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Hysteria 2 OmitMaxDatagramFrameSize",
                            checked = hysteria2OmitMaxDatagramFrameSize,
                            onCheckedChange = { hysteria2OmitMaxDatagramFrameSize = it; DataStore.hysteria2OmitMaxDatagramFrameSize = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "gRPC Service Name Compatibility",
                            checked = grpcServiceNameCompat,
                            onCheckedChange = { grpcServiceNameCompat = it; DataStore.grpcServiceNameCompat = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Enable TLS Fragment",
                            subtitle = "May help circumvent SNI censorship",
                            checked = enableFragment,
                            onCheckedChange = { enableFragment = it; DataStore.enableFragment = it },
                            shape = shape,
                        )
                    }
                    if (enableFragment) {
                        item { shape ->
                            PreferenceItem(
                                title = "Fragmentation Method",
                                subtitle = when (fragmentMethod) { 0 -> "TLS record"; 1 -> "TCP segmentation"; 2 -> "TLS + TCP"; else -> "Unknown" },
                                onClick = { showFragmentMethodPicker = true },
                                shape = shape,
                            )
                        }
                        item { shape ->
                            SwitchPreferenceItem(
                                title = "Fragment for Direct",
                                checked = enableFragmentForDirect,
                                onCheckedChange = { enableFragmentForDirect = it; DataStore.enableFragmentForDirect = it },
                                shape = shape,
                            )
                        }
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Interrupt Reused Connections",
                            checked = interruptReusedConnections,
                            onCheckedChange = { interruptReusedConnections = it; DataStore.interruptReusedConnections = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Profile Security Advisory",
                            checked = profileSecurityAdvisory,
                            onCheckedChange = { profileSecurityAdvisory = it; DataStore.profileSecurityAdvisory = it },
                            shape = shape,
                        )
                    }
                }

                // ── DNS ──
                PreferenceHeader("DNS")
                PreferenceGroup {
                    item { shape ->
                        PreferenceItem(
                            title = "Remote DNS",
                            subtitle = remoteDns,
                            icon = Icons.Filled.Dns,
                            onClick = {
                                editingTextKey = "remoteDns"
                                editingTextValue = remoteDns
                                editingText = Pair("Remote DNS", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Remote DNS Query Strategy",
                            subtitle = remoteDnsQueryStrategy,
                            onClick = { showRemoteDnsQueryPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "EDNS Client IP",
                            subtitle = ednsClientIp.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "ednsClientIp"
                                editingTextValue = ednsClientIp
                                editingText = Pair("EDNS Client IP", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Direct DNS",
                            subtitle = directDns,
                            onClick = {
                                editingTextKey = "directDns"
                                editingTextValue = directDns
                                editingText = Pair("Direct DNS", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Direct DNS Query Strategy",
                            subtitle = directDnsQueryStrategy,
                            onClick = { showDirectDnsQueryPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Bootstrap DNS",
                            subtitle = bootstrapDns.ifEmpty { "Auto" },
                            onClick = {
                                editingTextKey = "bootstrapDns"
                                editingTextValue = bootstrapDns
                                editingText = Pair("Bootstrap DNS", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Domain Rewriting",
                            subtitle = hosts.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "hosts"
                                editingTextValue = hosts
                                editingText = Pair("Domain Rewriting", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Use Local DNS as Direct DNS",
                            checked = useLocalDnsAsDirectDns,
                            onCheckedChange = { useLocalDnsAsDirectDns = it; DataStore.useLocalDnsAsDirectDns = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Use Local DNS as Bootstrap DNS",
                            checked = useLocalDnsAsBootstrapDns,
                            onCheckedChange = { useLocalDnsAsBootstrapDns = it; DataStore.useLocalDnsAsBootstrapDns = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Enable DNS Routing",
                            checked = enableDnsRouting,
                            onCheckedChange = { enableDnsRouting = it; DataStore.enableDnsRouting = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Enable FakeDNS",
                            checked = enableFakeDns,
                            onCheckedChange = { enableFakeDns = it; DataStore.enableFakeDns = it },
                            shape = shape,
                        )
                    }
                }

                // ── Inbound ──
                PreferenceHeader("Inbound")
                PreferenceGroup {
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Require SOCKS",
                            checked = requireSocks,
                            onCheckedChange = { requireSocks = it; DataStore.requireSocks = it },
                            shape = shape,
                        )
                    }
                    if (requireSocks) {
                        item { shape ->
                            SwitchPreferenceItem(
                                title = "SOCKS UDP",
                                checked = socksUDP,
                                onCheckedChange = { socksUDP = it; DataStore.socksUDP = it },
                                shape = shape,
                            )
                        }
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "SOCKS Port",
                            subtitle = "$socksPort",
                            icon = Icons.Filled.Cable,
                            onClick = {
                                editingTextKey = "socksPort"
                                editingTextValue = socksPort.toString()
                                editingText = Pair("SOCKS Port", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "SOCKS Username",
                            subtitle = socksUsername.ifEmpty { "None" },
                            trailingContent = {
                                if (socksUsername.isEmpty()) {
                                    androidx.compose.material3.TextButton(
                                        onClick = {
                                            val user = "user_" + java.util.UUID.randomUUID().toString().take(8)
                                            val pass = java.util.UUID.randomUUID().toString().take(12)
                                            socksUsername = user; socksPassword = pass
                                            DataStore.socksUsername = user; DataStore.socksPassword = pass
                                        },
                                    ) { Text("Generate") }
                                }
                            },
                            onClick = {
                                editingTextKey = "socksUsername"
                                editingTextValue = socksUsername
                                editingText = Pair("SOCKS Username", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "SOCKS Password",
                            subtitle = if (socksPassword.isEmpty()) "None" else "****",
                            onClick = {
                                editingTextKey = "socksPassword"
                                editingTextValue = socksPassword
                                editingText = Pair("SOCKS Password", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Require HTTP",
                            checked = requireHttp,
                            onCheckedChange = { requireHttp = it; DataStore.requireHttp = it },
                            shape = shape,
                        )
                    }
                    if (requireHttp) {
                        item { shape ->
                            SwitchPreferenceItem(
                                title = "Append HTTP Proxy",
                                checked = appendHttpProxy,
                                onCheckedChange = { appendHttpProxy = it; DataStore.appendHttpProxy = it },
                                shape = shape,
                            )
                        }
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "HTTP Port",
                            subtitle = "$httpPort",
                            onClick = {
                                editingTextKey = "httpPort"
                                editingTextValue = httpPort.toString()
                                editingText = Pair("HTTP Port", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "HTTP Username",
                            subtitle = httpUsername.ifEmpty { "None" },
                            trailingContent = {
                                if (httpUsername.isEmpty()) {
                                    androidx.compose.material3.TextButton(
                                        onClick = {
                                            val user = "user_" + java.util.UUID.randomUUID().toString().take(8)
                                            val pass = java.util.UUID.randomUUID().toString().take(12)
                                            httpUsername = user; httpPassword = pass
                                            DataStore.httpUsername = user; DataStore.httpPassword = pass
                                        },
                                    ) { Text("Generate") }
                                }
                            },
                            onClick = {
                                editingTextKey = "httpUsername"
                                editingTextValue = httpUsername
                                editingText = Pair("HTTP Username", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "HTTP Password",
                            subtitle = if (httpPassword.isEmpty()) "None" else "****",
                            onClick = {
                                editingTextKey = "httpPassword"
                                editingTextValue = httpPassword
                                editingText = Pair("HTTP Password", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    if (requireHttp) {
                        item { shape ->
                            PreferenceItem(
                            title = "HTTP Proxy Exception",
                            subtitle = httpProxyException.ifEmpty { "None" },
                                onClick = {
                                    editingTextKey = "httpProxyException"
                                    editingTextValue = httpProxyException
                                    editingText = Pair("HTTP Proxy Exception", editingTextValue)
                                    showTextEditDialog = true
                                },
                                shape = shape,
                            )
                        }
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Require Transproxy",
                            checked = requireTransproxy,
                            onCheckedChange = { requireTransproxy = it; DataStore.requireTransproxy = it },
                            shape = shape,
                        )
                    }
                    if (requireTransproxy) {
                        item { shape ->
                            PreferenceItem(
                                title = "Transproxy Port",
                                subtitle = "$transproxyPort",
                                onClick = {
                                    editingTextKey = "transproxyPort"
                                    editingTextValue = transproxyPort.toString()
                                    editingText = Pair("Transproxy Port", editingTextValue)
                                    showTextEditDialog = true
                                },
                                shape = shape,
                            )
                        }
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Require DNS Inbound",
                            checked = requireDnsInbound,
                            onCheckedChange = { requireDnsInbound = it; DataStore.requireDnsInbound = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Local DNS Port",
                            subtitle = "$localDNSPort",
                            onClick = {
                                editingTextKey = "localDNSPort"
                                editingTextValue = localDNSPort.toString()
                                editingText = Pair("Local DNS Port", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Allow Access from Other Devices",
                            checked = allowAccess,
                            onCheckedChange = { allowAccess = it; DataStore.allowAccess = it },
                            shape = shape,
                        )
                    }
                }

                // ── Misc ──
                PreferenceHeader("Misc")
                PreferenceGroup {
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Send HWID",
                            subtitle = "Report a device identifier on subscription updates, for panels enforcing a device limit",
                            checked = sendHwid,
                            onCheckedChange = {
                                if (it) {
                                    showHwidConsentDialog = true
                                } else {
                                    sendHwid = false
                                    DataStore.sendHwid = false
                                }
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Reset HWID",
                            subtitle = "Regenerate the locally stored device identifier",
                            onClick = {
                                io.nekohasekai.sagernet.ktx.Hwid.resetHwid()
                                android.widget.Toast.makeText(context, "HWID reset", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Spoofed Device OS",
                            subtitle = spoofDeviceOs.ifEmpty { "Use device default (Android)" },
                            onClick = {
                                editingTextKey = "spoofDeviceOs"
                                editingText = Pair("Spoofed Device OS", spoofDeviceOs)
                                editingTextValue = spoofDeviceOs
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Spoofed OS Version",
                            subtitle = spoofDeviceOsVersion.ifEmpty { "Use device default" },
                            onClick = {
                                editingTextKey = "spoofDeviceOsVersion"
                                editingText = Pair("Spoofed OS Version", spoofDeviceOsVersion)
                                editingTextValue = spoofDeviceOsVersion
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Spoofed Device Model",
                            subtitle = spoofDeviceModel.ifEmpty { "Use device default" },
                            onClick = {
                                editingTextKey = "spoofDeviceModel"
                                editingText = Pair("Spoofed Device Model", spoofDeviceModel)
                                editingTextValue = spoofDeviceModel
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Default User-Agent",
                            subtitle = spoofUserAgent.ifEmpty { "Owenclave (real identity), unless a subscription overrides it" },
                            onClick = { showSpoofUserAgentPresets = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Connection Test Concurrency",
                            subtitle = "$connectionTestConcurrency worker" + if (connectionTestConcurrency == 1) "" else "s",
                            onClick = { showConnectionTestConcurrencyPicker = true },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Show Group Name",
                            checked = showGroupName,
                            onCheckedChange = { showGroupName = it; DataStore.showGroupName = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Always Show Address",
                            checked = alwaysShowAddress,
                            onCheckedChange = { alwaysShowAddress = it; DataStore.alwaysShowAddress = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Acquire Wake Lock",
                            checked = acquireWakeLock,
                            onCheckedChange = { acquireWakeLock = it; DataStore.acquireWakeLock = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Use IEC Unit",
                            checked = useIECUnit,
                            onCheckedChange = { useIECUnit = it; DataStore.useIECUnit = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Query All Packages (Alternative Method)",
                            checked = queryAllPackagesAlternativeMethod,
                            onCheckedChange = { queryAllPackagesAlternativeMethod = it; DataStore.queryAllPackagesAlternativeMethod = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = stringResource(R.string.disable_toggle_shortcut),
                            checked = disableToggleShortcut,
                            onCheckedChange = {
                                DataStore.disableToggleShortcut = it
                                disableToggleShortcut = it
                                QuickToggleShortcut.enabled = !it
                                SagerNet.setDynamicShortcuts(context, it)
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        SwitchPreferenceItem(
                            title = stringResource(R.string.disable_tasker_integration),
                            checked = disableTaskerIntegration,
                            onCheckedChange = {
                                DataStore.disableTaskerIntegration = it
                                disableTaskerIntegration = it
                                TaskerReceiver.enabled = !it
                                TaskerActivity.enabled = !it
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "STUN Servers",
                            subtitle = stunServers.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "stunServers"
                                editingTextValue = stunServers
                                editingText = Pair("STUN Servers", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "pprof Server",
                            subtitle = pprofServer.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "pprofServer"
                                editingTextValue = pprofServer
                                editingText = Pair("pprof Server", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "FAB Style",
                            subtitle = when (fabStyle) { 0 -> "SagerNet"; 1 -> "Shadowsocks"; else -> "Unknown" },
                            onClick = { showFabStylePicker = true },
                            shape = shape,
                        )
                    }
                    if (rulesProvider == 3) item { shape ->
                        PreferenceItem(
                            title = "geosite.dat URL",
                            subtitle = rulesGeositeUrl,
                            onClick = {
                                editingTextKey = "rulesGeositeUrl"
                                editingTextValue = rulesGeositeUrl
                                editingText = Pair("geosite.dat URL", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    if (rulesProvider == 3) item { shape ->
                        PreferenceItem(
                            title = "geoip.dat URL",
                            subtitle = rulesGeoipUrl,
                            onClick = {
                                editingTextKey = "rulesGeoipUrl"
                                editingTextValue = rulesGeoipUrl
                                editingText = Pair("geoip.dat URL", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "GODEBUG",
                            subtitle = goDebug.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "goDebug"
                                editingTextValue = goDebug
                                editingText = Pair("GODEBUG (restart required)", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Environment variables",
                            subtitle = environmentVariables.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "environmentVariables"
                                editingTextValue = environmentVariables
                                editingText = Pair("Environment variables (restart required)", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = "Experimental Flags",
                            subtitle = experimentalFlags.ifEmpty { "None" },
                            onClick = {
                                editingTextKey = "experimentalFlags"
                                editingTextValue = experimentalFlags
                                editingText = Pair("Experimental Flags (restart required)", editingTextValue)
                                showTextEditDialog = true
                            },
                            shape = shape,
                        )
                    }
                }

                // ── About ──
                PreferenceHeader("About")
                PreferenceGroup {
                    item { shape ->
                        SwitchPreferenceItem(
                            title = "Auto Check for Updates",
                            subtitle = "Check GitHub for new releases on app start",
                            icon = Icons.Filled.SystemUpdate,
                            checked = appAutoUpdate,
                            onCheckedChange = { appAutoUpdate = it; DataStore.appAutoUpdate = it },
                            shape = shape,
                        )
                    }
                    item { shape ->
                        PreferenceItem(
                            title = if (checkingUpdate) "Checking..." else "Check for Updates",
                            subtitle = updateError ?: updateInfo?.let { "Update available: v${it.versionName}" } ?: "Current: ${io.nekohasekai.sagernet.BuildConfig.VERSION_NAME}",
                            icon = Icons.Filled.Download,
                            onClick = {
                                checkingUpdate = true
                                updateError = null
                                io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher {
                                    try {
                                        val info = AppUpdater.checkForUpdate()
                                        updateInfo = info
                                        if (info != null) {
                                            showUpdateDialog = true
                                        }
                                    } catch (e: Exception) {
                                        updateError = e.message ?: "Check failed"
                                    }
                                    checkingUpdate = false
                                    DataStore.appLastUpdateCheck = System.currentTimeMillis()
                                }
                            },
                            shape = shape,
                        )
                    }
                }

                Text(
                    text = "sponsored by openlibrecommunity",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun <T> SingleChoiceDialog(
    title: String,
    items: List<Pair<String, T>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    io.nekohasekai.sagernet.ui.compose.components.ExpressiveDialog(onDismissRequest = onDismiss) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        Column(
            modifier = Modifier
                .heightIn(max = 420.dp)
                .clip(io.nekohasekai.sagernet.ui.compose.components.GroupContainerShape)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp),
        ) {
            items.forEachIndexed { index, (label, value) ->
                val isSelected = value == selected
                androidx.compose.material3.Surface(
                    onClick = { onSelect(value) },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                    color = if (isSelected)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
        ) {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    }
}
