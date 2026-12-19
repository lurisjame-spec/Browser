package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.ProxyProfileEntity
import com.example.data.prefs.SecuritySettings
import com.example.engine.DiagnosticResult
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VelaAmberContainerDark
import com.example.ui.theme.VelaAmberContainerLight
import com.example.ui.theme.VelaAmberWarning
import com.example.ui.theme.VelaShieldGreen
import com.example.viewmodel.DnsProvider
import com.example.viewmodel.SearchEngine
import com.example.viewmodel.UserAgentPreset

@Composable
fun SecurityVpnScreen(
    settings: SecuritySettings,
    proxyProfiles: List<ProxyProfileEntity>,
    dnsDiagnostic: DiagnosticResult?,
    proxyDiagnostic: DiagnosticResult?,
    isTestingNetwork: Boolean,
    onBack: () -> Unit,
    onSetBool: (String, Boolean) -> Unit,
    onSetString: (String, String) -> Unit,
    onSaveProxy: (ProxyProfileEntity) -> Unit,
    onToggleProxyActive: (ProxyProfileEntity) -> Unit,
    onDeleteProxy: (ProxyProfileEntity) -> Unit,
    onTestProxy: (String, Int, String) -> Unit,
    onTestDoh: (DnsProvider) -> Unit,
    onClearAllData: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAddProxy by remember { mutableStateOf(false) }
    var vpnEndpointInput by remember(settings.vpnServerEndpoint) { mutableStateOf(settings.vpnServerEndpoint) }
    val selectedDns = DnsProvider.fromId(settings.dnsProviderId)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Proxy, VPN & Security", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Hardened controls & privacy diagnostics",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Built-in VPN Honest Configuration Section
            item {
                SectionCard(title = "Privacy VPN Tunnel", icon = Icons.Rounded.VpnLock) {
                    Surface(
                        color = if (MaterialTheme.colorScheme.background.red < 0.5f) VelaAmberContainerDark else VelaAmberContainerLight,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = VelaAmberWarning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.vpn_honest_notice),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("WireGuard", "OpenVPN", "SOCKS5").forEach { proto ->
                            FilterChip(
                                selected = settings.vpnProtocol == proto,
                                onClick = { onSetString("vpn_protocol", proto) },
                                label = { Text(proto) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = vpnEndpointInput,
                        onValueChange = { vpnEndpointInput = it },
                        label = { Text("VPN server endpoint (host:port)") },
                        placeholder = { Text("vpn.yourdomain.example:51820") },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = MonoFontFamily, fontSize = 12.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSetString("vpn_endpoint", vpnEndpointInput.trim()) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (vpnEndpointInput.isBlank()) "Status: Disconnected (No Server)" else "Save Server Endpoint")
                    }
                }
            }

            // Custom Proxy Profiles Section
            item {
                SectionCard(title = "Custom Proxy Settings", icon = Icons.Rounded.Router) {
                    if (proxyProfiles.isEmpty()) {
                        Text(
                            "No proxy profiles configured. Add an HTTP, HTTPS, or SOCKS5 proxy profile to manage endpoints and test TCP reachability.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        proxyProfiles.forEach { profile ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(profile.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(
                                                "${profile.protocol}://${profile.host}:${profile.port}",
                                                style = TextStyle(fontFamily = MonoFontFamily, fontSize = 11.5.sp),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Switch(
                                            checked = profile.active,
                                            onCheckedChange = { onToggleProxyActive(profile) }
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { onTestProxy(profile.host, profile.port, profile.protocol) }) {
                                            Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Ping")
                                        }
                                        TextButton(onClick = { onDeleteProxy(profile) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Delete", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    proxyDiagnostic?.let { DiagnosticBadge(it) }
                    OutlinedButton(
                        onClick = { showAddProxy = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_proxy_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Proxy Profile")
                    }
                }
            }

            // Encrypted DNS-over-HTTPS (DoH) Section
            item {
                SectionCard(title = "Encrypted DNS (DoH)", icon = Icons.Rounded.Dns) {
                    DnsProvider.entries.forEach { provider ->
                        FilterChip(
                            selected = settings.dnsProviderId == provider.id,
                            onClick = { onSetString("dns_provider", provider.id) },
                            label = { Text("${provider.label} — ${provider.detail}") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedButton(
                        onClick = { onTestDoh(selectedDns) },
                        enabled = !isTestingNetwork,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_doh_button")
                    ) {
                        if (isTestingNetwork) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Test ${selectedDns.label} Latency")
                    }
                    dnsDiagnostic?.let { DiagnosticBadge(it) }
                }
            }

            // Hardened WebView Security Toggles
            item {
                SectionCard(title = "Advanced Security Controls", icon = Icons.Rounded.Security) {
                    ToggleRow("Force HTTPS Upgrade", "Rewrites HTTP links to HTTPS", settings.forceHttps) { onSetBool("force_https", it) }
                    ToggleRow("Safe Browsing", "Warn against known phishing & malware", settings.safeBrowsing) { onSetBool("safe_browsing", it) }
                    ToggleRow("Block 3rd-Party Cookies", "Stops cross-site tracking cookies", settings.blockThirdPartyCookies) { onSetBool("block_3p_cookies", it) }
                    ToggleRow("Block Mixed Content", "Disallow HTTP assets on HTTPS pages", settings.blockMixedContent) { onSetBool("block_mixed_content", it) }
                    ToggleRow("Block Pop-ups", "Stop scripts opening new windows", settings.blockPopups) { onSetBool("block_popups", it) }
                    ToggleRow("Do Not Track & GPC", "Send DNT:1 and Sec-GPC:1 headers", settings.doNotTrack) { onSetBool("do_not_track", it) }
                    ToggleRow("Incognito Screen Lock", "Prevent screenshots in incognito (FLAG_SECURE)", settings.incognitoFlagSecure) { onSetBool("incognito_flag_secure", it) }
                    ToggleRow("JavaScript Engine", "Required by most modern sites & extensions", settings.javascriptEnabled) { onSetBool("js_enabled", it) }
                    ToggleRow("Data Saver (Block Images)", "Faster loads & lower mobile data use", settings.blockImagesDataSaver) { onSetBool("block_images", it) }
                }
            }

            // Search Engine, User Agent & Appearance
            item {
                SectionCard(title = "Browser Preferences", icon = Icons.Rounded.Speed) {
                    Text("Search Engine", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SearchEngine.entries.forEach { se ->
                            FilterChip(
                                selected = settings.searchEngineId == se.id,
                                onClick = { onSetString("search_engine", se.id) },
                                label = { Text(se.label) }
                            )
                        }
                    }
                    Text("User-Agent", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserAgentPreset.entries.forEach { ua ->
                            FilterChip(
                                selected = settings.userAgentId == ua.id,
                                onClick = { onSetString("user_agent", ua.id) },
                                label = { Text(ua.label) }
                            )
                        }
                    }
                    Text("Theme", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (id, label) ->
                            FilterChip(
                                selected = settings.themeMode == id,
                                onClick = { onSetString("theme_mode", id) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // Wipe Browsing Data
            item {
                OutlinedButton(
                    onClick = onClearAllData,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Wipe History, Cookies, Cache & Storage")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showAddProxy) {
        AddProxyDialog(
            onDismiss = { showAddProxy = false },
            onSave = {
                onSaveProxy(it)
                showAddProxy = false
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DiagnosticBadge(result: DiagnosticResult) {
    Surface(
        color = if (result.ok) VelaShieldGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (result.ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = if (result.ok) VelaShieldGreen else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(result.detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AddProxyDialog(
    onDismiss: () -> Unit,
    onSave: (ProxyProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var protocol by remember { mutableStateOf("HTTP") }
    var host by remember { mutableStateOf("") }
    var portStr by remember { mutableStateOf("8080") }
    var bypass by remember { mutableStateOf("localhost,127.0.0.1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Proxy Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Profile name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("HTTP", "HTTPS", "SOCKS5").forEach { p ->
                        FilterChip(selected = protocol == p, onClick = { protocol = p }, label = { Text(p) })
                    }
                }
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("Host / IP") },
                    placeholder = { Text("proxy.example.com") },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = MonoFontFamily, fontSize = 12.sp)
                )
                OutlinedTextField(
                    value = portStr,
                    onValueChange = { portStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Port (1–65535)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = bypass,
                    onValueChange = { bypass = it },
                    label = { Text("Bypass hosts") },
                    singleLine = true
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            val port = portStr.toIntOrNull() ?: 0
            Button(
                onClick = {
                    onSave(
                        ProxyProfileEntity(
                            name = name.trim(),
                            protocol = protocol,
                            host = host.trim(),
                            port = port,
                            bypassList = bypass.trim()
                        )
                    )
                },
                enabled = name.isNotBlank() && host.isNotBlank() && port in 1..65535
            ) {
                Text("Save")
            }
        }
    )
}
