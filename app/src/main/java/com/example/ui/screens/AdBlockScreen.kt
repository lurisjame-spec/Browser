package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AdRuleEntity
import com.example.engine.AdBlockEngine
import com.example.engine.AdCheckResult
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VelaShieldGreen
import com.example.viewmodel.BlockedRequestEntry

@Composable
fun AdBlockScreen(
    adBlockEnabled: Boolean,
    totalBlocked: Int,
    compiledRuleCount: Int,
    currentSiteUrl: String,
    adRules: List<AdRuleEntity>,
    recentBlocked: List<BlockedRequestEntry>,
    adBlockEngine: AdBlockEngine,
    onBack: () -> Unit,
    onToggleMaster: (Boolean) -> Unit,
    onToggleSiteAllowlist: (String) -> Unit,
    onToggleRuleList: (Long, Boolean) -> Unit,
    onSaveRuleList: (AdRuleEntity) -> Unit,
    onImportRuleFile: (String, String) -> Unit,
    onDeleteRuleList: (AdRuleEntity) -> Unit,
    onClearBlockedLog: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var editingRule by remember { mutableStateOf<AdRuleEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var testUrl by remember { mutableStateOf("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js") }
    var testResult by remember { mutableStateOf<AdCheckResult?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            val fileName = resolveFileName(context, uri) ?: "custom_rules.txt"
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (text.isBlank()) {
                onShowMessage("Selected rule file is empty.")
            } else {
                onImportRuleFile(fileName, text.take(500_000))
            }
        }.onFailure {
            onShowMessage("Unable to import rule file.")
        }
    }

    val currentHost = adBlockEngine.parseHost(currentSiteUrl)
    val isCurrentSitePaused = currentHost.isNotEmpty() && adBlockEngine.isSiteAllowlisted(currentHost)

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
                        Text("Ad Shield & Rule Files", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$compiledRuleCount compiled rules active",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { importLauncher.launch(arrayOf("text/*", "*/*")) }) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = "Import rule file", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("add_rule_list_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create custom rule list")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Master Shield Hero Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            if (adBlockEnabled) VelaShieldGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(VelaShieldGreen.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = VelaShieldGreen, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$totalBlocked Requests Blocked",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (adBlockEnabled) "EasyList, hosts & cosmetic CSS active" else "Protection paused",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = adBlockEnabled, onCheckedChange = onToggleMaster)
                        }

                        if (currentHost.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onToggleSiteAllowlist(currentHost) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (isCurrentSitePaused) "Resume Shield on $currentHost"
                                    else "Pause Shield on $currentHost"
                                )
                            }
                        }
                    }
                }
            }

            // Import Rule File Action
            item {
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("text/*", "*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_rule_file_button")
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Import Custom Rule File (.txt / .rules / hosts)")
                }
            }

            // Rule Lists
            item {
                Text(
                    text = "Filter Rule Lists",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(adRules, key = { it.id }) { rule ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    "${rule.ruleCount} rules • ${rule.sourceLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Switch(checked = rule.enabled, onCheckedChange = { onToggleRuleList(rule.id, it) })
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(rule.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { editingRule = rule }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit Rules")
                            }
                            if (!rule.builtIn) {
                                TextButton(onClick = { onDeleteRuleList(rule) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Rule Tester
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Rule Tester", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        OutlinedTextField(
                            value = testUrl,
                            onValueChange = { testUrl = it },
                            label = { Text("URL or domain to test") },
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = MonoFontFamily, fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { testResult = adBlockEngine.checkUrl(testUrl) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Test Against Active Rules")
                        }
                        testResult?.let { res ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (res.blocked) MaterialTheme.colorScheme.errorContainer
                                        else VelaShieldGreen.copy(alpha = 0.14f)
                                    )
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (res.blocked) Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (res.blocked) MaterialTheme.colorScheme.error else VelaShieldGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (res.blocked) "BLOCKED by ${res.matchedRule} (${res.listName})"
                                    else "ALLOWED — no matching block rule",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            // Recent Blocked Inspector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Blocked (${recentBlocked.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (recentBlocked.isNotEmpty()) {
                        TextButton(onClick = onClearBlockedLog) { Text("Clear Log") }
                    }
                }
            }

            if (recentBlocked.isEmpty()) {
                item {
                    Text(
                        text = "No blocked requests recorded yet. Browse a webpage to inspect intercepted ads and trackers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(recentBlocked.take(20), key = { it.id }) { entry ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = entry.host,
                                style = TextStyle(fontFamily = MonoFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Matched: ${entry.matchedRule} • ${entry.listName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        RuleListEditorDialog(
            initial = AdRuleEntity(
                name = "",
                description = "Custom user filter list",
                sourceLabel = "Custom Rules",
                content = "! One rule per line\n||ads.example.com^\n0.0.0.0 tracker.example.net\n##.promo-banner\n",
                enabled = true,
                builtIn = false
            ),
            isNew = true,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSaveRuleList(it)
                showAddDialog = false
            }
        )
    }

    editingRule?.let { rule ->
        RuleListEditorDialog(
            initial = rule,
            isNew = false,
            onDismiss = { editingRule = null },
            onSave = {
                onSaveRuleList(it)
                editingRule = null
            }
        )
    }
}

@Composable
private fun RuleListEditorDialog(
    initial: AdRuleEntity,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (AdRuleEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var description by remember { mutableStateOf(initial.description) }
    var content by remember { mutableStateOf(initial.content) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "New Ad-Block Rule File" else "Edit Rule File") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("List name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Rules (EasyList / hosts / ##css)") },
                    minLines = 8,
                    maxLines = 14,
                    textStyle = TextStyle(fontFamily = MonoFontFamily, fontSize = 11.5.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(initial.copy(name = name.trim(), description = description.trim(), content = content))
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save Rules")
            }
        }
    )
}
