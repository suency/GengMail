package com.bang.gengmail

import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bang.gengmail.ui.theme.GengmailTheme
import jakarta.mail.FetchProfile
import jakarta.mail.Flags
import jakarta.mail.Folder
import jakarta.mail.Message
import jakarta.mail.Multipart
import jakarta.mail.Part
import jakarta.mail.Session
import jakarta.mail.UIDFolder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Properties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GengmailTheme {
                GengmailApp()
            }
        }
    }
}

private enum class AppTab(val label: String, val icon: ImageVector) {
    Inbox("邮件", Icons.Filled.Inbox),
    Accounts("账号", Icons.Filled.AccountCircle),
    Settings("设置", Icons.Filled.Settings)
}

private enum class MailFolder(val label: String, val icon: ImageVector) {
    All("所有邮件", Icons.Filled.Mail),
    Inbox("收件箱", Icons.Filled.Inbox),
    Unread("未读", Icons.Filled.MarkEmailUnread),
    Recent("最近", Icons.Filled.History),
    Starred("红旗", Icons.Filled.Flag),
    Drafts("草稿箱", Icons.Filled.Drafts),
    Sent("已发送", Icons.AutoMirrored.Filled.Send),
    Spam("垃圾邮件", Icons.Filled.ErrorOutline),
    Trash("垃圾箱", Icons.Filled.Delete)
}

private data class MailAccount(
    val address: String,
    val provider: String,
    val color: Color,
    val secret: String,
    val pop3Host: String,
    val pop3Port: String,
    val imapHost: String,
    val imapPort: String,
    val smtpHost: String,
    val smtpPort: String,
    val pop3Enabled: Boolean,
    val imapEnabled: Boolean,
    val lastSyncLabel: String = "尚未同步",
    val remoteMessageCount: Int = 0
)

private data class DomainPreset(
    val domain: String,
    val pop3Host: String,
    val pop3Port: String,
    val imapHost: String,
    val imapPort: String,
    val smtpHost: String,
    val smtpPort: String,
    val pop3Enabled: Boolean,
    val imapEnabled: Boolean
)

private data class MailMessage(
    val uid: Long,
    val sender: String,
    val senderAddress: String,
    val recipients: String,
    val subject: String,
    val preview: String,
    val body: String,
    val htmlBody: String,
    val time: String,
    val account: String,
    val folder: MailFolder,
    val unread: Boolean,
    val starred: Boolean,
    val hasAttachment: Boolean
)

private enum class SyncMode {
    Headers,
    Full
}

private data class SyncResult(
    val messages: List<MailMessage>,
    val remoteMessageCount: Int
)

private data class FolderFetchResult(
    val messages: List<MailMessage>,
    val remoteMessageCount: Int
)

private const val ACCOUNT_HEADER_RECENT_LIMIT = 10
private const val INBOX_HEADER_SYNC_LIMIT = 80
private const val DEFAULT_HEADER_SYNC_LIMIT = 40
private const val FULL_BODY_SYNC_LIMIT = 20
private const val INCREMENTAL_REFRESH_LIMIT = 20
private const val SYNC_LOG_TAG = "GengmailSync"

private fun elapsedMs(startMs: Long): Long = SystemClock.elapsedRealtime() - startMs

private fun logSync(message: String) {
    Log.d(SYNC_LOG_TAG, message)
}

private val AppShapeLarge = RoundedCornerShape(26.dp)
private val AppShapeMedium = RoundedCornerShape(20.dp)
private val AppShapeSmall = RoundedCornerShape(16.dp)

@Composable
private fun pastelCardColor(index: Int): Color {
    val colors = listOf(
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.primaryContainer,
        Color(0xFFFFF0CC),
        Color(0xFFFFDADA),
        Color(0xFFE7DEFF)
    )
    return colors[index % colors.size]
}

@Composable
private fun playfulBorder(): BorderStroke {
    return BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GengmailApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val accounts = remember { mutableStateListOf<MailAccount>().apply { addAll(loadAccounts(context)) } }
    val messages = remember { mutableStateListOf<MailMessage>().apply { addAll(loadMessages(context)) } }
    val domainPresets = remember { mutableStateListOf<DomainPreset>().apply { addAll(loadDomainPresets(context)) } }
    var currentTab by rememberSaveable { mutableStateOf(AppTab.Inbox) }
    var selectedAccount by rememberSaveable { mutableStateOf(accounts.firstOrNull()?.address.orEmpty()) }
    var selectedFolder by rememberSaveable { mutableStateOf(MailFolder.Inbox) }
    var showAddAccount by rememberSaveable { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<MailAccount?>(null) }
    var deletingAccount by remember { mutableStateOf<MailAccount?>(null) }
    var selectedMessage by remember { mutableStateOf<MailMessage?>(null) }
    var syncingAccounts by remember { mutableStateOf(setOf<String>()) }
    var syncErrors by remember { mutableStateOf(mapOf<String, String>()) }

    if (selectedAccount.isBlank() && accounts.isNotEmpty()) {
        selectedAccount = accounts.first().address
    }
    if (selectedAccount.isNotBlank() && accounts.none { it.address == selectedAccount }) {
        selectedAccount = accounts.firstOrNull()?.address.orEmpty()
    }

    fun saveAll() {
        val startMs = SystemClock.elapsedRealtime()
        saveAccounts(context, accounts)
        saveMessages(context, messages)
        saveDomainPresets(context, domainPresets)
        logSync("saveAll accounts=${accounts.size} messages=${messages.size} presets=${domainPresets.size} took=${elapsedMs(startMs)}ms")
    }

    fun savePresets() {
        saveDomainPresets(context, domainPresets)
    }

    fun syncAccount(account: MailAccount, folder: MailFolder = MailFolder.All, mode: SyncMode = SyncMode.Headers) {
        if (account.secret.isBlank()) {
            syncErrors = syncErrors + (account.address to "请先填写授权码或应用专用密码。")
            return
        }
        if (!account.imapEnabled) {
            syncErrors = syncErrors + (account.address to "请先开启 IMAP。")
            return
        }
        syncingAccounts = syncingAccounts + account.address
        syncErrors = syncErrors - account.address
        scope.launch {
            val syncStartMs = SystemClock.elapsedRealtime()
            val targetFolders = foldersForSync(folder)
            val accountHeaderRecentOnly = folder == MailFolder.All && mode == SyncMode.Headers
            logSync("sync start account=${account.address} folder=${folder.name} mode=$mode targetFolders=${targetFolders.joinToString { it.name }} cachedMessages=${messages.size}")
            try {
                val snapshotStartMs = SystemClock.elapsedRealtime()
                val existingSnapshot = messages
                    .filter { it.account == account.address && it.folder in targetFolders }
                    .toList()
                logSync("sync snapshot account=${account.address} matchingCached=${existingSnapshot.size} took=${elapsedMs(snapshotStartMs)}ms")
                val remoteStartMs = SystemClock.elapsedRealtime()
                val syncResult = syncFolders(
                    account = account,
                    folders = targetFolders,
                    mode = mode,
                    existingMessages = existingSnapshot,
                    recentAcrossFoldersLimit = if (accountHeaderRecentOnly) ACCOUNT_HEADER_RECENT_LIMIT else null
                )
                logSync("sync remote complete account=${account.address} fetched=${syncResult.messages.size} remoteCount=${syncResult.remoteMessageCount} took=${elapsedMs(remoteStartMs)}ms")
                val mergeStartMs = SystemClock.elapsedRealtime()
                val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(System.currentTimeMillis())
                val merged = if (accountHeaderRecentOnly) {
                    mergeRecentSyncedMessages(
                        existing = messages,
                        incoming = syncResult.messages,
                        mode = mode,
                        account = account.address,
                        syncedFolders = targetFolders
                    )
                } else {
                    mergeSyncedMessages(messages, syncResult.messages, mode)
                }
                messages.clear()
                messages.addAll(merged)
                val index = accounts.indexOfFirst { it.address == account.address }
                if (index >= 0) {
                    accounts[index] = account.copy(
                        lastSyncLabel = now,
                        remoteMessageCount = syncResult.remoteMessageCount
                    )
                }
                logSync("sync merge applied account=${account.address} totalMessages=${messages.size} took=${elapsedMs(mergeStartMs)}ms")
                saveAll()
            } catch (error: Throwable) {
                logSync("sync error account=${account.address} took=${elapsedMs(syncStartMs)}ms error=${error.javaClass.simpleName}: ${error.message}")
                syncErrors = syncErrors + (account.address to (error.message ?: "同步失败，请检查授权码、IMAP 配置和网络。"))
            } finally {
                syncingAccounts = syncingAccounts - account.address
                logSync("sync finish account=${account.address} folder=${folder.name} mode=$mode total=${elapsedMs(syncStartMs)}ms")
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MailDrawer(
                accounts = accounts,
                selectedAccount = selectedAccount,
                selectedFolder = selectedFolder,
                folderCounts = folderCountsFor(selectedAccount, messages),
                onSelectFolder = {
                    selectedFolder = it
                    currentTab = AppTab.Inbox
                    accounts.firstOrNull { account -> account.address == selectedAccount }?.let { account ->
                        syncAccount(account, it)
                    }
                    scope.launch { drawerState.close() }
                },
                onSelectAccount = {
                    selectedAccount = it
                    currentTab = AppTab.Inbox
                    scope.launch { drawerState.close() }
                },
                onAddAccount = {
                    showAddAccount = true
                    scope.launch { drawerState.close() }
                },
                onManageAccounts = {
                    currentTab = AppTab.Accounts
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            topBar = {
                TopAppBar(
                    title = {
                        if (selectedMessage != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { selectedMessage = null }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                                }
                                Text("邮件详情", style = MaterialTheme.typography.titleLarge)
                            }
                        } else if (currentTab == AppTab.Inbox) {
                            CurrentMailboxTitle(
                                account = accounts.firstOrNull { it.address == selectedAccount },
                                onClick = { scope.launch { drawerState.open() } }
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(currentTab.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Text(currentTab.label, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (selectedMessage == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, fontWeight = FontWeight.SemiBold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {}
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                if (selectedMessage != null) {
                    MailDetailScreen(
                        message = selectedMessage!!,
                        account = accounts.firstOrNull { it.address == selectedMessage!!.account },
                        onBack = { selectedMessage = null },
                        onMessageLoaded = { loaded ->
                            val index = messages.indexOfFirst { it.account == loaded.account && it.folder == loaded.folder && it.uid == loaded.uid }
                            if (index >= 0) messages[index] = loaded
                            selectedMessage = loaded
                            saveMessages(context, messages)
                        }
                    )
                } else when (currentTab) {
                    AppTab.Inbox -> InboxScreen(
                        accounts = accounts,
                        messages = messages,
                        selectedAccount = selectedAccount,
                        selectedFolder = selectedFolder,
                        syncing = syncingAccounts.contains(selectedAccount),
                        syncError = syncErrors[selectedAccount],
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onAddAccount = { showAddAccount = true },
                        onRefresh = {
                            accounts.firstOrNull { account -> account.address == selectedAccount }?.let { account ->
                                syncAccount(account, selectedFolder)
                            }
                        },
                        onOpenMessage = { selectedMessage = it }
                    )

                    AppTab.Accounts -> AccountsScreen(
                        accounts = accounts,
                        syncingAccounts = syncingAccounts,
                        syncErrors = syncErrors,
                        messageCounts = messages.groupingBy { it.account }.eachCount(),
                        onAddAccount = { showAddAccount = true },
                        onEditAccount = { editingAccount = it },
                        onDeleteAccount = { deletingAccount = it },
                        onSyncHeaders = { syncAccount(it, MailFolder.All, SyncMode.Headers) },
                        onSyncFull = { syncAccount(it, MailFolder.All, SyncMode.Full) }
                    )

                    AppTab.Settings -> SettingsScreen(
                        selectedAccount = accounts.firstOrNull { it.address == selectedAccount },
                        messageCount = messages.count { it.account == selectedAccount },
                        presets = domainPresets,
                        onSavePreset = { preset ->
                            val index = domainPresets.indexOfFirst { it.domain.equals(preset.domain, ignoreCase = true) }
                            if (index >= 0) domainPresets[index] = preset else domainPresets.add(preset)
                            savePresets()
                        }
                    )
                }
            }
        }
    }

    if (showAddAccount) {
        AccountEditorDialog(
            initial = null,
            presets = domainPresets,
            onDismiss = { showAddAccount = false },
            onSave = { account ->
                accounts.removeAll { it.address == account.address }
                accounts.add(account)
                selectedAccount = account.address
                selectedFolder = MailFolder.Inbox
                currentTab = AppTab.Accounts
                showAddAccount = false
                saveAll()
            }
        )
    }

    editingAccount?.let { account ->
        AccountEditorDialog(
            initial = account,
            presets = domainPresets,
            onDismiss = { editingAccount = null },
            onSave = { updated ->
                val index = accounts.indexOfFirst { it.address == account.address }
                if (index >= 0) accounts[index] = updated
                if (account.address != updated.address) {
                    messages.removeAll { it.account == account.address }
                    if (selectedAccount == account.address) selectedAccount = updated.address
                }
                editingAccount = null
                saveAll()
            }
        )
    }

    deletingAccount?.let { account ->
        AlertDialog(
            onDismissRequest = { deletingAccount = null },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            title = { Text("删除邮箱账号") },
            text = { Text("确定删除 ${account.address} 吗？该账号的本地配置和已同步邮件都会删除。") },
            confirmButton = {
                Button(
                    onClick = {
                        accounts.removeAll { it.address == account.address }
                        messages.removeAll { it.account == account.address }
                        syncErrors = syncErrors - account.address
                        if (selectedAccount == account.address) selectedAccount = accounts.firstOrNull()?.address.orEmpty()
                        deletingAccount = null
                        saveAll()
                    }
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAccount = null }) {
                    Text("取消")
                }
            }
        )
    }

    
}

@Composable
private fun CurrentMailboxTitle(account: MailAccount?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(AppShapeMedium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountAvatar(account?.color ?: MaterialTheme.colorScheme.primary, 34.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = account?.address ?: "添加邮箱",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = account?.provider ?: "点击添加或切换邮箱",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Filled.ExpandMore, contentDescription = "打开邮箱列表")
    }
}

@Composable
private fun MailDrawer(
    accounts: List<MailAccount>,
    selectedAccount: String,
    selectedFolder: MailFolder,
    folderCounts: Map<MailFolder, Int>,
    onSelectFolder: (MailFolder) -> Unit,
    onSelectAccount: (String) -> Unit,
    onAddAccount: () -> Unit,
    onManageAccounts: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filteredAccounts = accounts.filter {
        it.address.contains(query, ignoreCase = true) || it.provider.contains(query, ignoreCase = true)
    }

    ModalDrawerSheet(
        modifier = Modifier.fillMaxWidth(0.84f),
        drawerContainerColor = MaterialTheme.colorScheme.background,
        drawerShape = RoundedCornerShape(topEnd = 30.dp, bottomEnd = 30.dp)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Mail, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("邮箱导航", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }
            }
            item {
                DrawerCard {
                    Text("快捷视图", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    MailFolder.entries.forEach { folder ->
                        DrawerFolderRow(
                            folder = folder,
                            count = folderCounts[folder] ?: 0,
                            selected = folder == selectedFolder,
                            onClick = { onSelectFolder(folder) }
                        )
                    }
                }
            }
            item {
                DrawerCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("邮箱", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = onAddAccount) { Text("添加") }
                        TextButton(onClick = onManageAccounts) { Text("管理") }
                    }
                    CompactOutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("搜索邮箱") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                    )
                    Spacer(Modifier.height(8.dp))
                    if (filteredAccounts.isEmpty()) {
                        Text("没有邮箱账号", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp))
                    } else {
                        filteredAccounts.forEach { account ->
                            DrawerAccountRow(
                                account = account,
                                selected = account.address == selectedAccount,
                                onClick = { onSelectAccount(account.address) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false),
        shape = AppShapeLarge,
        color = MaterialTheme.colorScheme.surface,
        border = playfulBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun DrawerFolderRow(folder: MailFolder, count: Int, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapeMedium)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            folder.icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.width(14.dp))
        Text(
            folder.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(count.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DrawerAccountRow(account: MailAccount, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapeMedium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountAvatar(account.color, 30.dp)
        Spacer(Modifier.width(12.dp))
        Text(
            account.address,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge
        )
        if (selected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "当前邮箱", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InboxScreen(
    accounts: List<MailAccount>,
    messages: List<MailMessage>,
    selectedAccount: String,
    selectedFolder: MailFolder,
    syncing: Boolean,
    syncError: String?,
    onOpenDrawer: () -> Unit,
    onAddAccount: () -> Unit,
    onRefresh: () -> Unit,
    onOpenMessage: (MailMessage) -> Unit
) {
    val account = accounts.firstOrNull { it.address == selectedAccount }
    val visibleMessages = messages
        .asSequence()
        .filter { it.account == selectedAccount }
        .filter {
            when (selectedFolder) {
                MailFolder.All -> true
                MailFolder.Unread -> it.unread
                MailFolder.Recent -> true
                MailFolder.Starred -> it.starred
                else -> it.folder == selectedFolder
            }
        }
        .toList()

    PullToRefreshBox(
        isRefreshing = syncing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(1.dp, AppShapeLarge, clip = false)
                        .clickable(onClick = onOpenDrawer),
                    shape = AppShapeLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = playfulBorder()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        MailDoodle(
                            icon = selectedFolder.icon,
                            tint = MaterialTheme.colorScheme.primary,
                            background = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(58.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(selectedFolder.label, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${account?.address ?: "未添加邮箱"} · ${visibleMessages.size} 封" +
                                    if (syncing && visibleMessages.isNotEmpty()) " · 后台同步中" else "",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (syncing && visibleMessages.isNotEmpty()) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                        }
                        Icon(Icons.Filled.ExpandMore, contentDescription = "切换邮箱或文件夹")
                    }
                }
            }
            when {
                accounts.isEmpty() -> item {
                    EmptyStateWithAction(
                        icon = Icons.Filled.Add,
                        title = "先添加邮箱",
                        description = "添加邮箱地址、授权码和 IMAP 配置后，在账号页点击同步按钮。",
                        actionText = "添加邮箱",
                        onAction = onAddAccount
                    )
                }
                syncing && visibleMessages.isEmpty() -> item {
                    LoadingState("正在同步 ${account?.imapHost ?: "邮箱服务器"}")
                }
                syncError != null && visibleMessages.isEmpty() -> item {
                    EmptyState(Icons.Filled.ErrorOutline, "同步失败", syncError)
                }
                visibleMessages.isEmpty() -> item {
                    EmptyState(selectedFolder.icon, "没有邮件", "下拉刷新，或到账号页点击该邮箱的同步按钮。")
                }
                else -> items(visibleMessages) { message ->
                    MailMessageRow(message = message, accountColor = account?.color, onClick = { onOpenMessage(message) })
                }
            }
        }
    }
}

@Composable
private fun MailMessageRow(message: MailMessage, accountColor: Color?, onClick: () -> Unit) {
    val cardColor = pastelCardColor((message.uid % 5).toInt())
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false)
            .clip(AppShapeLarge)
            .background(cardColor, AppShapeLarge)
            .border(BorderStroke(1.5.dp, Color.White.copy(alpha = 0.82f)), AppShapeLarge)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            MailDoodle(
                icon = if (message.unread) Icons.Filled.MarkEmailUnread else Icons.Filled.Mail,
                tint = accountColor ?: MaterialTheme.colorScheme.primary,
                background = Color.White.copy(alpha = 0.64f),
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = message.sender,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (message.unread) FontWeight.SemiBold else FontWeight.Normal,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(message.time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = message.subject,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (message.unread) FontWeight.SemiBold else FontWeight.Normal,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = message.preview,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TinyTag(message.folder.label, message.folder.icon)
                    if (message.hasAttachment) TinyTag("附件", Icons.Filled.AttachFile)
                    if (message.starred) TinyTag("红旗", Icons.Filled.Flag)
                }
            }
        }
    }
}

@Composable
private fun MailDoodle(
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeColor = Color(0xFF232323)
            val path = Path().apply {
                moveTo(size.width * 0.16f, size.height * 0.42f)
                cubicTo(size.width * 0.25f, size.height * 0.08f, size.width * 0.76f, size.height * 0.08f, size.width * 0.86f, size.height * 0.42f)
                cubicTo(size.width * 0.98f, size.height * 0.82f, size.width * 0.62f, size.height * 1.0f, size.width * 0.28f, size.height * 0.86f)
                cubicTo(size.width * 0.06f, size.height * 0.76f, size.width * 0.08f, size.height * 0.54f, size.width * 0.16f, size.height * 0.42f)
            }
            drawPath(path = path, color = background)
            drawPath(path = path, color = strokeColor, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            drawLine(
                color = strokeColor.copy(alpha = 0.72f),
                start = androidx.compose.ui.geometry.Offset(size.width * 0.20f, size.height * 0.22f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.12f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = strokeColor.copy(alpha = 0.72f),
                start = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.20f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height * 0.10f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
        }
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun MailDetailScreen(
    message: MailMessage,
    account: MailAccount?,
    onBack: () -> Unit,
    onMessageLoaded: (MailMessage) -> Unit
) {
    val context = LocalContext.current
    var detailMessage by remember(message.uid, message.account, message.folder) { mutableStateOf(message) }
    var loadingBody by remember(message.uid, message.account, message.folder) { mutableStateOf(false) }
    var bodyError by remember(message.uid, message.account, message.folder) { mutableStateOf<String?>(null) }

    LaunchedEffect(message.uid, message.account, message.folder, account?.secret) {
        if (detailMessage.body.isBlank() && detailMessage.htmlBody.isBlank() && account != null) {
            loadingBody = true
            bodyError = null
            runCatching { loadMessageBody(account, detailMessage) }
                .onSuccess { loaded ->
                    detailMessage = loaded
                    onMessageLoaded(loaded)
                }
                .onFailure { error ->
                    bodyError = error.message ?: "正文加载失败"
                }
            loadingBody = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, AppShapeLarge, clip = false),
                shape = AppShapeLarge,
                color = MaterialTheme.colorScheme.surface,
                border = playfulBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AccountAvatar(providerColor(detailMessage.senderAddress.ifBlank { detailMessage.sender }), 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(detailMessage.sender.ifBlank { "未知发件人" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(detailMessage.time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { copyText(context, "发件人", detailMessage.senderAddress.ifBlank { detailMessage.sender }) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "复制发件人")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(detailMessage.subject, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapeMedium,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailInfoRow("发件人", "${detailMessage.sender} ${detailMessage.senderAddress}".trim()) {
                        copyText(context, "发件人", detailMessage.senderAddress.ifBlank { detailMessage.sender })
                    }
                    DetailInfoRow("收件人", detailMessage.recipients.ifBlank { detailMessage.account }) {
                        copyText(context, "收件人", detailMessage.recipients.ifBlank { detailMessage.account })
                    }
                    DetailInfoRow("主题", detailMessage.subject) {
                        copyText(context, "主题", detailMessage.subject)
                    }
                    DetailInfoRow("时间", detailMessage.time) {
                        copyText(context, "时间", detailMessage.time)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f), shape = AppShapeMedium) {
                    Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("回复")
                }
                OutlinedButton(onClick = { copyText(context, "邮件正文", detailMessage.body.ifBlank { detailMessage.preview }) }, modifier = Modifier.weight(1f), shape = AppShapeMedium) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("复制")
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f), shape = AppShapeMedium) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("关闭")
                }
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapeLarge,
                color = MaterialTheme.colorScheme.surface,
                border = playfulBorder()
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                    when {
                        loadingBody -> LoadingState("正在加载邮件正文")
                        bodyError != null -> Text(
                            text = bodyError ?: "正文加载失败",
                            modifier = Modifier.padding(16.dp),
                            color = Color(0xFFDC2626)
                        )
                        else -> HtmlMailBody(renderBodyHtml(detailMessage))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String, onCopy: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        Text(label, modifier = Modifier.width(58.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "复制$label", modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun HtmlMailBody(html: String) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(900.dp),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.setSupportZoom(true)
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                setInitialScale(100)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(null, wrapHtmlForMobile(html), "text/html; charset=utf-8", "UTF-8", null)
        }
    )
}

private fun renderBodyHtml(message: MailMessage): String {
    if (message.htmlBody.isNotBlank()) return message.htmlBody
    val text = message.body.ifBlank { message.preview }
    return "<pre style=\"white-space:pre-wrap;font-family:sans-serif;line-height:1.55;margin:0;\">${escapeHtml(text)}</pre>"
}

private fun escapeHtml(text: String): String {
    return text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
}

private fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "已复制$label", Toast.LENGTH_SHORT).show()
}

@Composable
private fun AccountsScreen(
    accounts: List<MailAccount>,
    syncingAccounts: Set<String>,
    syncErrors: Map<String, String>,
    messageCounts: Map<String, Int>,
    onAddAccount: () -> Unit,
    onEditAccount: (MailAccount) -> Unit,
    onDeleteAccount: (MailAccount) -> Unit,
    onSyncHeaders: (MailAccount) -> Unit,
    onSyncFull: (MailAccount) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filteredAccounts = accounts.filter {
        it.address.contains(query, ignoreCase = true) || it.provider.contains(query, ignoreCase = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CompactOutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("搜索邮箱账号") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
            )
        }
        item {
            Button(onClick = onAddAccount, modifier = Modifier.fillMaxWidth(), shape = AppShapeMedium) {
                Text("增加邮箱")
            }
        }
        if (filteredAccounts.isEmpty()) {
            item { EmptyState(Icons.Filled.Search, "没有邮箱账号", "点击上方按钮添加邮箱。") }
        } else {
            items(filteredAccounts) { account ->
                AccountRow(
                    account = account,
                    syncing = syncingAccounts.contains(account.address),
                    error = syncErrors[account.address],
                    messageCount = messageCounts[account.address] ?: 0,
                    onEdit = { onEditAccount(account) },
                    onDelete = { onDeleteAccount(account) },
                    onSyncHeaders = { onSyncHeaders(account) },
                    onSyncFull = { onSyncFull(account) }
                )
            }
        }
    }
}

@Composable
private fun AccountRow(
    account: MailAccount,
    syncing: Boolean,
    error: String?,
    messageCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSyncHeaders: () -> Unit,
    onSyncFull: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false),
        shape = AppShapeLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = playfulBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccountAvatar(account.color, 34.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(account.address, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                    val remoteText = if (account.remoteMessageCount > 0) "远程 ${account.remoteMessageCount} 封" else "远程未统计"
                    Text("${account.provider} · 本地 $messageCount 封 · $remoteText · ${account.lastSyncLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                if (syncing) CircularProgressIndicator(modifier = Modifier.size(22.dp))
            }
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFDC2626), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSyncHeaders,
                    enabled = !syncing,
                    modifier = Modifier.weight(1f),
                    shape = AppShapeMedium,
                    contentPadding = PaddingValues(horizontal = 0.dp),
                    colors = ButtonDefaults.buttonColors()
                ) {
                    Text("邮件头", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSyncFull,
                    enabled = !syncing,
                    modifier = Modifier.weight(1f),
                    shape = AppShapeMedium,
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    Text("全量", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = AppShapeMedium,
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    Text("修改", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = AppShapeMedium,
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    Text("删除", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ProtocolSummary(account: MailAccount) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("POP3 ${if (account.pop3Enabled) "开启" else "关闭"} · ${account.pop3Host}:${account.pop3Port}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text("IMAP ${if (account.imapEnabled) "开启" else "关闭"} · ${account.imapHost}:${account.imapPort}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text("SMTP · ${account.smtpHost}:${account.smtpPort}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountEditorDialog(
    initial: MailAccount?,
    presets: List<DomainPreset>,
    onDismiss: () -> Unit,
    onSave: (MailAccount) -> Unit
) {
    var email by rememberSaveable(initial?.address) { mutableStateOf(initial?.address ?: "") }
    var secret by rememberSaveable(initial?.address) { mutableStateOf(initial?.secret ?: "") }
    val initialDomain = initial?.address?.substringAfter("@", "")?.lowercase().orEmpty()
    var selectedDomain by rememberSaveable(initial?.address, presets.size) {
        mutableStateOf(presets.firstOrNull { it.domain == initialDomain }?.domain ?: "自定义")
    }
    val currentPreset = presets.firstOrNull { it.domain == selectedDomain }
    val custom = currentPreset == null
    var expanded by rememberSaveable { mutableStateOf(false) }
    var pop3Enabled by rememberSaveable(initial?.address) { mutableStateOf(initial?.pop3Enabled ?: (currentPreset?.pop3Enabled ?: false)) }
    var imapEnabled by rememberSaveable(initial?.address) { mutableStateOf(initial?.imapEnabled ?: (currentPreset?.imapEnabled ?: true)) }
    var pop3Host by rememberSaveable(initial?.address) { mutableStateOf(initial?.pop3Host ?: (currentPreset?.pop3Host ?: "")) }
    var pop3Port by rememberSaveable(initial?.address) { mutableStateOf(initial?.pop3Port ?: (currentPreset?.pop3Port ?: "995")) }
    var imapHost by rememberSaveable(initial?.address) { mutableStateOf(initial?.imapHost ?: (currentPreset?.imapHost ?: "")) }
    var imapPort by rememberSaveable(initial?.address) { mutableStateOf(initial?.imapPort ?: (currentPreset?.imapPort ?: "993")) }
    var smtpHost by rememberSaveable(initial?.address) { mutableStateOf(initial?.smtpHost ?: (currentPreset?.smtpHost ?: "")) }
    var smtpPort by rememberSaveable(initial?.address) { mutableStateOf(initial?.smtpPort ?: (currentPreset?.smtpPort ?: "465")) }
    val normalized = email.trim().lowercase()
    val provider = detectProvider(normalized)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "增加邮箱" else "修改邮箱账号") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    CompactOutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it.trim()
                            val domain = email.substringAfter("@", "").lowercase()
                            presets.firstOrNull { preset -> preset.domain == domain }?.let { preset ->
                                selectedDomain = preset.domain
                                pop3Enabled = preset.pop3Enabled
                                imapEnabled = preset.imapEnabled
                                pop3Host = preset.pop3Host
                                pop3Port = preset.pop3Port
                                imapHost = preset.imapHost
                                imapPort = preset.imapPort
                                smtpHost = preset.smtpHost
                                smtpPort = preset.smtpPort
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("邮箱地址") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Filled.Mail, contentDescription = null) }
                    )
                }
                item {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        CompactOutlinedTextField(
                            value = selectedDomain,
                            onValueChange = {},
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                                .fillMaxWidth(),
                            readOnly = true,
                            label = { Text("域名配置") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            presets.forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset.domain) },
                                    onClick = {
                                        selectedDomain = preset.domain
                                        pop3Enabled = preset.pop3Enabled
                                        imapEnabled = preset.imapEnabled
                                        pop3Host = preset.pop3Host
                                        pop3Port = preset.pop3Port
                                        imapHost = preset.imapHost
                                        imapPort = preset.imapPort
                                        smtpHost = preset.smtpHost
                                        smtpPort = preset.smtpPort
                                        expanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("自定义") },
                                onClick = {
                                    selectedDomain = "自定义"
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                item {
                    CompactOutlinedTextField(
                        value = secret,
                        onValueChange = { secret = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("授权码 / 应用专用密码") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                }
                item {
                    ProtocolToggleRow("POP3", pop3Enabled, enabled = custom, onChange = { pop3Enabled = it })
                    HostPortRow(
                        host = pop3Host,
                        onHostChange = { pop3Host = it },
                        port = pop3Port,
                        onPortChange = { pop3Port = it },
                        hostLabel = "POP3 主机",
                        portLabel = "端口",
                        enabled = custom
                    )
                }
                item {
                    ProtocolToggleRow("IMAP", imapEnabled, enabled = custom, onChange = { imapEnabled = it })
                    HostPortRow(
                        host = imapHost,
                        onHostChange = { imapHost = it },
                        port = imapPort,
                        onPortChange = { imapPort = it },
                        hostLabel = "IMAP 主机",
                        portLabel = "端口",
                        enabled = custom
                    )
                }
                item {
                    Text("SMTP 设置", fontWeight = FontWeight.SemiBold)
                    HostPortRow(
                        host = smtpHost,
                        onHostChange = { smtpHost = it },
                        port = smtpPort,
                        onPortChange = { smtpPort = it },
                        hostLabel = "SMTP 主机",
                        portLabel = "端口",
                        enabled = custom
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = normalized.contains("@") && normalized.substringAfter("@").contains("."),
                onClick = {
                    val settings = currentPreset ?: providerSettings(normalized)
                    onSave(
                        MailAccount(
                            address = normalized,
                            provider = provider,
                            color = providerColor(normalized),
                            secret = secret,
                            pop3Host = pop3Host.ifBlank { settings.pop3Host },
                            pop3Port = pop3Port.ifBlank { "995" },
                            imapHost = imapHost.ifBlank { settings.imapHost },
                            imapPort = imapPort.ifBlank { "993" },
                            smtpHost = smtpHost.ifBlank { settings.smtpHost },
                            smtpPort = smtpPort.ifBlank { "465" },
                            pop3Enabled = pop3Enabled,
                            imapEnabled = imapEnabled,
                            lastSyncLabel = initial?.lastSyncLabel ?: "尚未同步",
                            remoteMessageCount = initial?.remoteMessageCount ?: 0
                        )
                    )
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun ProtocolToggleRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, enabled = enabled, onCheckedChange = onChange)
        Text("$label 设置", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CompactOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    labelText: String? = null,
    label: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.defaultMinSize(minHeight = 60.dp),
        shape = AppShapeMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        label = labelText?.let {
            {
                Text(
                    text = it,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } ?: label,
        singleLine = singleLine,
        readOnly = readOnly,
        enabled = enabled,
        textStyle = MaterialTheme.typography.bodyMedium,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon
    )
}

@Composable
private fun HostPortRow(
    host: String,
    onHostChange: (String) -> Unit,
    port: String,
    onPortChange: (String) -> Unit,
    hostLabel: String,
    portLabel: String,
    enabled: Boolean = true
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CompactOutlinedTextField(
            value = host,
            onValueChange = onHostChange,
            modifier = Modifier.weight(1f),
            label = { Text(hostLabel) },
            singleLine = true,
            enabled = enabled
        )
        CompactOutlinedTextField(
            value = port,
            onValueChange = onPortChange,
            modifier = Modifier.width(108.dp),
            label = { Text(portLabel) },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

@Composable
private fun SettingsScreen(
    selectedAccount: MailAccount?,
    messageCount: Int,
    presets: List<DomainPreset>,
    onSavePreset: (DomainPreset) -> Unit
) {
    var editingPreset by remember { mutableStateOf<DomainPreset?>(null) }
    var addingPreset by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, AppShapeLarge, clip = false),
                shape = AppShapeLarge,
                color = MaterialTheme.colorScheme.surface,
                border = playfulBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("域名预设配置", fontWeight = FontWeight.SemiBold)
                    Text(selectedAccount?.address ?: "未选择邮箱", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("本地邮件：$messageCount 封", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Button(
                onClick = { addingPreset = true },
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapeMedium
            ) {
                Text("新增域名配置")
            }
        }
        items(presets) { preset ->
            DomainPresetRow(preset = preset, onEdit = { editingPreset = preset })
        }
    }

    if (addingPreset) {
        DomainPresetDialog(
            initial = null,
            onDismiss = { addingPreset = false },
            onSave = {
                onSavePreset(it)
                addingPreset = false
            }
        )
    }

    editingPreset?.let { preset ->
        DomainPresetDialog(
            initial = preset,
            onDismiss = { editingPreset = null },
            onSave = {
                onSavePreset(it)
                editingPreset = null
            }
        )
    }
}

@Composable
private fun DomainPresetRow(preset: DomainPreset, onEdit: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false),
        shape = AppShapeLarge,
        color = MaterialTheme.colorScheme.surface,
        border = playfulBorder()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(preset.domain, fontWeight = FontWeight.SemiBold)
                Text(
                    "IMAP ${preset.imapHost}:${preset.imapPort} · SMTP ${preset.smtpHost}:${preset.smtpPort}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(onClick = onEdit, shape = AppShapeMedium) {
                Text("编辑")
            }
        }
    }
}

@Composable
private fun DomainPresetDialog(
    initial: DomainPreset?,
    onDismiss: () -> Unit,
    onSave: (DomainPreset) -> Unit
) {
    var domain by rememberSaveable(initial?.domain) { mutableStateOf(initial?.domain ?: "") }
    var pop3Enabled by rememberSaveable(initial?.domain) { mutableStateOf(initial?.pop3Enabled ?: false) }
    var imapEnabled by rememberSaveable(initial?.domain) { mutableStateOf(initial?.imapEnabled ?: true) }
    var pop3Host by rememberSaveable(initial?.domain) { mutableStateOf(initial?.pop3Host ?: "") }
    var pop3Port by rememberSaveable(initial?.domain) { mutableStateOf(initial?.pop3Port ?: "995") }
    var imapHost by rememberSaveable(initial?.domain) { mutableStateOf(initial?.imapHost ?: "") }
    var imapPort by rememberSaveable(initial?.domain) { mutableStateOf(initial?.imapPort ?: "993") }
    var smtpHost by rememberSaveable(initial?.domain) { mutableStateOf(initial?.smtpHost ?: "") }
    var smtpPort by rememberSaveable(initial?.domain) { mutableStateOf(initial?.smtpPort ?: "465") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "新增域名配置" else "编辑域名配置") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    CompactOutlinedTextField(
                        value = domain,
                        onValueChange = {
                            domain = it.trim().lowercase()
                            if (initial == null) {
                                val preset = providerSettings(domain)
                                pop3Host = preset.pop3Host
                                pop3Port = preset.pop3Port
                                imapHost = preset.imapHost
                                imapPort = preset.imapPort
                                smtpHost = preset.smtpHost
                                smtpPort = preset.smtpPort
                                pop3Enabled = preset.pop3Enabled
                                imapEnabled = preset.imapEnabled
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Domain") },
                        singleLine = true
                    )
                }
                item {
                    ProtocolToggleRow("POP3", pop3Enabled, onChange = { pop3Enabled = it })
                    HostPortRow(pop3Host, { pop3Host = it }, pop3Port, { pop3Port = it }, "POP3 主机", "端口")
                }
                item {
                    ProtocolToggleRow("IMAP", imapEnabled, onChange = { imapEnabled = it })
                    HostPortRow(imapHost, { imapHost = it }, imapPort, { imapPort = it }, "IMAP 主机", "端口")
                }
                item {
                    Text("SMTP 设置", fontWeight = FontWeight.SemiBold)
                    HostPortRow(smtpHost, { smtpHost = it }, smtpPort, { smtpPort = it }, "SMTP 主机", "端口")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = domain.contains("."),
                onClick = {
                    onSave(
                        DomainPreset(
                            domain = domain.trim().lowercase(),
                            pop3Host = pop3Host,
                            pop3Port = pop3Port,
                            imapHost = imapHost,
                            imapPort = imapPort,
                            smtpHost = smtpHost,
                            smtpPort = smtpPort,
                            pop3Enabled = pop3Enabled,
                            imapEnabled = imapEnabled
                        )
                    )
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun TinyTag(text: String, icon: ImageVector) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(3.dp))
            Text(text, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun AccountAvatar(color: Color, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.62f))
    }
}

@Composable
private fun EmptyState(icon: ImageVector, title: String, description: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false),
        shape = AppShapeLarge,
        color = MaterialTheme.colorScheme.surface,
        border = playfulBorder()
    ) {
        Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            MailDoodle(
                icon = icon,
                tint = MaterialTheme.colorScheme.primary,
                background = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(74.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun EmptyStateWithAction(icon: ImageVector, title: String, description: String, actionText: String, onAction: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false),
        shape = AppShapeLarge,
        color = MaterialTheme.colorScheme.surface,
        border = playfulBorder()
    ) {
        Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            MailDoodle(
                icon = icon,
                tint = MaterialTheme.colorScheme.primary,
                background = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(74.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onAction, shape = AppShapeMedium) { Text(actionText) }
        }
    }
}

@Composable
private fun LoadingState(text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, AppShapeLarge, clip = false),
        shape = AppShapeLarge,
        color = MaterialTheme.colorScheme.surface,
        border = playfulBorder()
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun foldersForSync(folder: MailFolder): List<MailFolder> {
    return when (folder) {
        MailFolder.All -> listOf(MailFolder.Inbox, MailFolder.Sent, MailFolder.Drafts, MailFolder.Spam, MailFolder.Trash)
        MailFolder.Unread, MailFolder.Recent, MailFolder.Starred -> listOf(MailFolder.Inbox)
        MailFolder.Inbox -> listOf(MailFolder.Inbox)
        MailFolder.Sent -> listOf(MailFolder.Sent)
        MailFolder.Drafts -> listOf(MailFolder.Drafts)
        MailFolder.Spam -> listOf(MailFolder.Spam)
        MailFolder.Trash -> listOf(MailFolder.Trash)
    }
}

private fun mergeSyncedMessages(
    existing: List<MailMessage>,
    incoming: List<MailMessage>,
    mode: SyncMode
): List<MailMessage> {
    val incomingByKey = incoming.associateBy { messageCacheKey(it) }
    val existingKeys = existing.asSequence().map { messageCacheKey(it) }.toSet()
    val updatedExisting = existing.map { cached ->
        val fresh = incomingByKey[messageCacheKey(cached)]
        if (fresh != null) {
            mergeMessageBodies(cached, fresh, mode)
        } else {
            cached
        }
    }
    val newMessages = incoming.filter { messageCacheKey(it) !in existingKeys }
    return updatedExisting + newMessages
}

private fun mergeRecentSyncedMessages(
    existing: List<MailMessage>,
    incoming: List<MailMessage>,
    mode: SyncMode,
    account: String,
    syncedFolders: List<MailFolder>
): List<MailMessage> {
    val existingByKey = existing.associateBy { messageCacheKey(it) }
    val recentIncoming = incoming
        .map { fresh ->
            val cached = existingByKey[messageCacheKey(fresh)]
            if (cached != null) mergeMessageBodies(cached, fresh, mode) else fresh
        }
        .sortedByDescending { it.time }
        .take(ACCOUNT_HEADER_RECENT_LIMIT)
    val untouched = existing.filter { it.account != account || it.folder !in syncedFolders }
    return untouched + recentIncoming
}

private fun mergeMessageBodies(cached: MailMessage, fresh: MailMessage, mode: SyncMode): MailMessage {
    return if (mode == SyncMode.Headers && (cached.body.isNotBlank() || cached.htmlBody.isNotBlank())) {
            fresh.copy(
                body = cached.body,
                htmlBody = cached.htmlBody,
                hasAttachment = cached.hasAttachment || fresh.hasAttachment
            )
        } else {
            fresh
        }
}

private fun messageCacheKey(message: MailMessage): String {
    return if (message.uid > 0L) {
        "${message.account}|${message.folder.name}|${message.uid}"
    } else {
        "${message.account}|${message.folder.name}|${message.sender}|${message.subject}|${message.time}"
    }
}

private suspend fun syncFolders(
    account: MailAccount,
    folders: List<MailFolder>,
    mode: SyncMode,
    existingMessages: List<MailMessage>,
    recentAcrossFoldersLimit: Int? = null
): SyncResult = withContext(Dispatchers.IO) {
    val startMs = SystemClock.elapsedRealtime()
    logSync("syncFolders start account=${account.address} folders=${folders.joinToString { it.name }} mode=$mode existing=${existingMessages.size}")
    var remoteMessageCount = 0
    val fetchedMessages = connectImap(account) { store ->
        buildList<MailMessage> {
            folders.forEach { folder ->
                val folderStartMs = SystemClock.elapsedRealtime()
                val existingInFolder = existingMessages.filter { it.folder == folder }
                val folderResult = fetchFolderMessages(
                    store = store,
                    account = account.address,
                    folder = folder,
                    limit = syncLimitFor(folder, mode, recentAcrossFoldersLimit != null),
                    existingMaxUid = if (recentAcrossFoldersLimit != null) 0L else existingInFolder.maxOfOrNull { it.uid } ?: 0L,
                    loadBody = mode == SyncMode.Full
                )
                remoteMessageCount += folderResult.remoteMessageCount
                addAll(folderResult.messages)
                logSync("folder done account=${account.address} folder=${folder.name} existing=${existingInFolder.size} fetched=${folderResult.messages.size} remoteCount=${folderResult.remoteMessageCount} took=${elapsedMs(folderStartMs)}ms")
            }
        }
    }
    val finalMessages = recentAcrossFoldersLimit
        ?.let { limit -> fetchedMessages.sortedByDescending { it.time }.take(limit) }
        ?: fetchedMessages
    logSync("syncFolders finish account=${account.address} fetched=${finalMessages.size} rawFetched=${fetchedMessages.size} remoteCount=$remoteMessageCount took=${elapsedMs(startMs)}ms")
    SyncResult(finalMessages, remoteMessageCount)
}

private fun syncLimitFor(folder: MailFolder, mode: SyncMode, recentAcrossFolders: Boolean): Int {
    if (recentAcrossFolders) return ACCOUNT_HEADER_RECENT_LIMIT
    if (mode == SyncMode.Full) return FULL_BODY_SYNC_LIMIT
    return if (folder == MailFolder.Inbox) INBOX_HEADER_SYNC_LIMIT else DEFAULT_HEADER_SYNC_LIMIT
}

private fun <T> connectImap(account: MailAccount, block: (jakarta.mail.Store) -> T): T {
    val props = Properties().apply {
        put("mail.store.protocol", "imaps")
        put("mail.imaps.host", account.imapHost)
        put("mail.imaps.port", account.imapPort)
        put("mail.imaps.ssl.enable", "true")
        put("mail.imaps.connectiontimeout", "12000")
        put("mail.imaps.timeout", "18000")
        put("mail.imaps.partialfetch", "true")
        put("mail.imaps.fetchsize", "16384")
    }
    val session = Session.getInstance(props)
    val store = session.getStore("imaps")
    val totalStartMs = SystemClock.elapsedRealtime()
    try {
        val connectStartMs = SystemClock.elapsedRealtime()
        logSync("imap connect start account=${account.address} host=${account.imapHost}:${account.imapPort}")
        store.connect(account.imapHost, account.imapPort.toIntOrNull() ?: 993, account.address, account.secret)
        logSync("imap connect done account=${account.address} took=${elapsedMs(connectStartMs)}ms")
        val blockStartMs = SystemClock.elapsedRealtime()
        return block(store).also {
            logSync("imap block done account=${account.address} took=${elapsedMs(blockStartMs)}ms")
        }
    } finally {
        val closeStartMs = SystemClock.elapsedRealtime()
        runCatching { store.close() }
        logSync("imap close account=${account.address} closeTook=${elapsedMs(closeStartMs)}ms total=${elapsedMs(totalStartMs)}ms")
    }
}

private fun fetchFolderMessages(
    store: jakarta.mail.Store,
    account: String,
    folder: MailFolder,
    limit: Int,
    existingMaxUid: Long,
    loadBody: Boolean
): FolderFetchResult {
    val totalStartMs = SystemClock.elapsedRealtime()
    logSync("fetch start account=$account folder=${folder.name} limit=$limit existingMaxUid=$existingMaxUid loadBody=$loadBody")
    val openStartMs = SystemClock.elapsedRealtime()
    val mailFolder = runCatching { findBestFolder(store, folder) }.getOrNull()
    logSync("fetch open account=$account folder=${folder.name} found=${mailFolder != null} took=${elapsedMs(openStartMs)}ms")
    if (mailFolder == null) return FolderFetchResult(emptyList(), 0)
    try {
        val countStartMs = SystemClock.elapsedRealtime()
        val total = mailFolder.messageCount
        logSync("fetch count account=$account folder=${folder.name} total=$total took=${elapsedMs(countStartMs)}ms")
        if (total <= 0) return FolderFetchResult(emptyList(), 0)
        val uidFolder = mailFolder as? UIDFolder
        val selectStartMs = SystemClock.elapsedRealtime()
        val fetched = messagesToFetch(mailFolder, uidFolder, total, limit, existingMaxUid)
        logSync("fetch select account=$account folder=${folder.name} selected=${fetched.size} uidCapable=${uidFolder != null} took=${elapsedMs(selectStartMs)}ms")
        if (fetched.isEmpty()) return FolderFetchResult(emptyList(), total)
        val profile = FetchProfile().apply {
            add(FetchProfile.Item.ENVELOPE)
            add(FetchProfile.Item.FLAGS)
            add(UIDFolder.FetchProfileItem.UID)
        }
        val fetchStartMs = SystemClock.elapsedRealtime()
        mailFolder.fetch(fetched.toTypedArray(), profile)
        logSync("fetch profile account=$account folder=${folder.name} selected=${fetched.size} took=${elapsedMs(fetchStartMs)}ms")
        val mapStartMs = SystemClock.elapsedRealtime()
        val messages = fetched
            .asReversed()
            .mapIndexed { index, message ->
                val itemStartMs = SystemClock.elapsedRealtime()
                val uid = uidFolder?.getUID(message) ?: 0L
                logSync("map item start account=$account folder=${folder.name} index=${index + 1}/${fetched.size} messageNumber=${message.messageNumber} uid=$uid loadBody=$loadBody")
                message.toMailMessage(account, folder, uid, loadBody = loadBody).also {
                    logSync("map item done account=$account folder=${folder.name} index=${index + 1}/${fetched.size} uid=$uid bodyChars=${it.body.length} htmlChars=${it.htmlBody.length} took=${elapsedMs(itemStartMs)}ms")
                }
            }
            .also {
                logSync("fetch map account=$account folder=${folder.name} mapped=${it.size} took=${elapsedMs(mapStartMs)}ms total=${elapsedMs(totalStartMs)}ms")
            }
        return FolderFetchResult(messages, total)
    } finally {
        val closeStartMs = SystemClock.elapsedRealtime()
        runCatching { mailFolder.close(false) }
        logSync("fetch close account=$account folder=${folder.name} took=${elapsedMs(closeStartMs)}ms")
    }
}

private fun messagesToFetch(
    mailFolder: Folder,
    uidFolder: UIDFolder?,
    total: Int,
    limit: Int,
    existingMaxUid: Long
): List<Message> {
    val totalStartMs = SystemClock.elapsedRealtime()
    val recentStartMs = SystemClock.elapsedRealtime()
    val recentMessages = recentFolderMessages(mailFolder, total, if (existingMaxUid > 0L) INCREMENTAL_REFRESH_LIMIT else limit)
    logSync("select recent folder=${mailFolder.fullName} count=${recentMessages.size} took=${elapsedMs(recentStartMs)}ms")
    if (uidFolder == null || existingMaxUid <= 0L) {
        logSync("select finish folder=${mailFolder.fullName} selected=${recentMessages.size} incremental=false took=${elapsedMs(totalStartMs)}ms")
        return recentMessages
    }
    val uidStartMs = SystemClock.elapsedRealtime()
    val newMessages = runCatching {
        uidFolder.getMessagesByUID(existingMaxUid + 1, UIDFolder.LASTUID)
            .filterNotNull()
            .toList()
    }.getOrDefault(emptyList())
    logSync("select uid folder=${mailFolder.fullName} existingMaxUid=$existingMaxUid new=${newMessages.size} took=${elapsedMs(uidStartMs)}ms")
    return (newMessages + recentMessages).distinctBy { it.messageNumber }.also {
        logSync("select finish folder=${mailFolder.fullName} selected=${it.size} incremental=true took=${elapsedMs(totalStartMs)}ms")
    }
}

private fun recentFolderMessages(mailFolder: Folder, total: Int, limit: Int): List<Message> {
    val start = (total - limit + 1).coerceAtLeast(1)
    return mailFolder.getMessages(start, total).toList()
}

private fun findBestFolder(store: jakarta.mail.Store, folder: MailFolder): Folder? {
    val startMs = SystemClock.elapsedRealtime()
    val candidates = when (folder) {
        MailFolder.Sent -> listOf("Sent", "Sent Messages", "Sent Mail", "已发送", "已发送邮件", "[Gmail]/Sent Mail")
        MailFolder.Drafts -> listOf("Drafts", "Draft", "草稿箱", "草稿", "[Gmail]/Drafts")
        MailFolder.Spam -> listOf("Spam", "Junk", "Junk Email", "Junk E-mail", "JunkMail", "Bulk Mail", "垃圾邮件", "垃圾邮箱", "广告邮件", "恶意邮件", "[Gmail]/Spam")
        MailFolder.Trash -> listOf("Trash", "Deleted Messages", "Deleted Items", "Deleted", "已删除", "已删除邮件", "垃圾箱", "废纸篓", "[Gmail]/Trash")
        else -> listOf("INBOX")
    }
    val selected = candidates
        .map { store.getFolder(it) }
        .firstOrNull { runCatching { it.exists() }.getOrDefault(false) }
        ?: findFolderByKeyword(store, candidates)
        ?: if (folder == MailFolder.Inbox) store.getFolder("INBOX") else null
    if (selected == null) {
        logSync("folder find folder=${folder.name} selected=false took=${elapsedMs(startMs)}ms")
        return null
    }
    val openStartMs = SystemClock.elapsedRealtime()
    selected.open(Folder.READ_ONLY)
    logSync("folder find folder=${folder.name} selected=${selected.fullName} openTook=${elapsedMs(openStartMs)}ms total=${elapsedMs(startMs)}ms")
    return selected
}

private fun findFolderByKeyword(store: jakarta.mail.Store, keywords: List<String>): Folder? {
    return runCatching {
        val startMs = SystemClock.elapsedRealtime()
        store.defaultFolder.list("*").firstOrNull { folder ->
            val name = folder.fullName.lowercase()
            keywords.any { key -> name.contains(key.lowercase()) }
        }.also {
            logSync("folder keyword scan selected=${it?.fullName ?: "none"} took=${elapsedMs(startMs)}ms")
        }
    }.getOrNull()
}

private suspend fun loadMessageBody(account: MailAccount, cached: MailMessage): MailMessage = withContext(Dispatchers.IO) {
    connectImap(account) { store ->
        val mailFolder = findBestFolder(store, cached.folder) ?: return@connectImap cached
        try {
            val uidFolder = mailFolder as? UIDFolder
            val message = if (uidFolder != null && cached.uid > 0L) {
                uidFolder.getMessageByUID(cached.uid)
            } else {
                null
            }
            message?.toMailMessage(account.address, cached.folder, cached.uid, loadBody = true) ?: cached
        } finally {
            runCatching { mailFolder.close(false) }
        }
    }
}

private fun Message.toMailMessage(account: String, sourceFolder: MailFolder, uid: Long, loadBody: Boolean): MailMessage {
    val rawFrom = from?.firstOrNull()?.toString().orEmpty()
    val fromText = rawFrom.substringBefore("<").trim().trim('"').ifBlank { rawFrom.ifBlank { "未知发件人" } }
    val fromAddress = rawFrom.substringAfter("<", rawFrom).substringBefore(">").trim()
    val recipientsText = getRecipients(Message.RecipientType.TO)?.joinToString(", ") { it.toString() }.orEmpty()
    val date = receivedDate ?: sentDate
    val time = date?.let { SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.getDefault()).format(it) } ?: ""
    val unread = !flags.contains(Flags.Flag.SEEN)
    val flagged = flags.contains(Flags.Flag.FLAGGED)
    val bodyText = if (loadBody) {
        val startMs = SystemClock.elapsedRealtime()
        logSync("body text start account=$account folder=${sourceFolder.name} uid=$uid messageNumber=$messageNumber")
        extractTextBody(this, 5000).also {
            logSync("body text done account=$account folder=${sourceFolder.name} uid=$uid chars=${it.length} took=${elapsedMs(startMs)}ms")
        }
    } else {
        ""
    }
    val htmlText = if (loadBody) {
        val startMs = SystemClock.elapsedRealtime()
        logSync("body html start account=$account folder=${sourceFolder.name} uid=$uid messageNumber=$messageNumber")
        extractHtmlBody(this, 250000).also {
            logSync("body html done account=$account folder=${sourceFolder.name} uid=$uid chars=${it.length} took=${elapsedMs(startMs)}ms")
        }
    } else {
        ""
    }
    val attachment = if (loadBody) {
        val attachmentStartMs = SystemClock.elapsedRealtime()
        hasAttachment(this).also {
            logSync("attachment check account=$account folder=${sourceFolder.name} uid=$uid loadBody=true hasAttachment=$it took=${elapsedMs(attachmentStartMs)}ms")
        }
    } else {
        false
    }
    return MailMessage(
        uid = uid,
        sender = fromText,
        senderAddress = fromAddress,
        recipients = recipientsText,
        subject = subject ?: "(无主题)",
        preview = bodyText.take(160).ifBlank { if (loadBody) "没有可预览正文" else "点击查看邮件内容" },
        body = bodyText,
        htmlBody = htmlText,
        time = time,
        account = account,
        folder = sourceFolder,
        unread = unread,
        starred = flagged,
        hasAttachment = attachment
    )
}

private fun fastHasAttachment(message: Message): Boolean {
    return runCatching {
        val type = message.contentType.lowercase()
        type.contains("multipart/mixed") || type.contains("attachment")
    }.getOrDefault(false)
}

private fun extractTextBody(part: Part, maxLength: Int): String {
    return runCatching {
        when {
            part.isMimeType("text/plain") -> part.content?.toString() ?: ""
            part.isMimeType("text/html") -> (part.content?.toString() ?: "").replace(Regex("<[^>]*>"), " ")
            part.isMimeType("multipart/*") -> {
                val multipart = part.content as Multipart
                (0 until multipart.count)
                    .asSequence()
                    .map { extractTextBody(multipart.getBodyPart(it), maxLength) }
                    .firstOrNull { it.isNotBlank() } ?: ""
            }
            else -> ""
        }
    }.getOrDefault("")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(maxLength)
}

private fun extractHtmlBody(part: Part, maxLength: Int): String {
    return runCatching {
        when {
            part.isMimeType("text/html") -> part.content?.toString() ?: ""
            part.isMimeType("multipart/*") -> {
                val multipart = part.content as Multipart
                (0 until multipart.count)
                    .asSequence()
                    .map { extractHtmlBody(multipart.getBodyPart(it), maxLength) }
                    .firstOrNull { it.isNotBlank() } ?: ""
            }
            else -> ""
        }
    }.getOrDefault("").take(maxLength)
}

private fun wrapHtmlForMobile(html: String): String {
    val style = """
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=5.0, user-scalable=yes">
        <style>
            html, body { margin: 0; padding: 0; width: 100%; }
            body { font-family: sans-serif; color: #111827; line-height: 1.55; word-break: break-word; overflow-wrap: anywhere; }
            img { max-width: 100% !important; height: auto !important; }
            table { max-width: 100% !important; width: auto; }
            a { color: #0f766e; }
            pre { white-space: pre-wrap; }
        </style>
    """.trimIndent()
    if (html.contains("<html", ignoreCase = true)) {
        return if (html.contains("</head>", ignoreCase = true)) {
            html.replace(Regex("</head>", RegexOption.IGNORE_CASE), "$style</head>")
        } else {
            html.replace(Regex("<html[^>]*>", RegexOption.IGNORE_CASE)) { match ->
                "${match.value}<head>$style</head>"
            }
        }
    }
    return """
        <!doctype html>
        <html>
        <head>
            $style
        </head>
        <body style="padding:16px;">$html</body>
        </html>
    """.trimIndent()
}

private fun hasAttachment(part: Part): Boolean {
    return runCatching {
        when {
            Part.ATTACHMENT.equals(part.disposition, ignoreCase = true) -> true
            part.isMimeType("multipart/*") -> {
                val multipart = part.content as Multipart
                (0 until multipart.count).any { hasAttachment(multipart.getBodyPart(it)) }
            }
            else -> false
        }
    }.getOrDefault(false)
}

private fun folderCountsFor(account: String, messages: List<MailMessage>): Map<MailFolder, Int> {
    val accountMessages = messages.filter { it.account == account }
    return mapOf(
        MailFolder.All to accountMessages.size,
        MailFolder.Inbox to accountMessages.count { it.folder == MailFolder.Inbox },
        MailFolder.Unread to accountMessages.count { it.unread },
        MailFolder.Recent to accountMessages.size.coerceAtMost(50),
        MailFolder.Starred to accountMessages.count { it.starred },
        MailFolder.Drafts to accountMessages.count { it.folder == MailFolder.Drafts },
        MailFolder.Sent to accountMessages.count { it.folder == MailFolder.Sent },
        MailFolder.Spam to accountMessages.count { it.folder == MailFolder.Spam },
        MailFolder.Trash to accountMessages.count { it.folder == MailFolder.Trash }
    )
}

private const val PREFS_NAME = "gengmail_store"
private const val KEY_ACCOUNTS = "accounts"
private const val KEY_MESSAGES = "messages"
private const val KEY_DOMAIN_PRESETS = "domain_presets"

private fun saveAccounts(context: Context, accounts: List<MailAccount>) {
    val array = JSONArray()
    accounts.forEach { account ->
        array.put(
            JSONObject()
                .put("address", account.address)
                .put("secret", account.secret)
                .put("pop3Host", account.pop3Host)
                .put("pop3Port", account.pop3Port)
                .put("imapHost", account.imapHost)
                .put("imapPort", account.imapPort)
                .put("smtpHost", account.smtpHost)
                .put("smtpPort", account.smtpPort)
                .put("pop3Enabled", account.pop3Enabled)
                .put("imapEnabled", account.imapEnabled)
                .put("lastSyncLabel", account.lastSyncLabel)
                .put("remoteMessageCount", account.remoteMessageCount)
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_ACCOUNTS, array.toString()).apply()
}

private fun loadAccounts(context: Context): List<MailAccount> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_ACCOUNTS, null) ?: return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            val address = item.getString("address")
            MailAccount(
                address = address,
                provider = detectProvider(address),
                color = providerColor(address),
                secret = item.optString("secret"),
                pop3Host = item.optString("pop3Host", providerSettings(address).pop3Host),
                pop3Port = item.optString("pop3Port", "995"),
                imapHost = item.optString("imapHost", providerSettings(address).imapHost),
                imapPort = item.optString("imapPort", "993"),
                smtpHost = item.optString("smtpHost", providerSettings(address).smtpHost),
                smtpPort = item.optString("smtpPort", "465"),
                pop3Enabled = item.optBoolean("pop3Enabled", false),
                imapEnabled = item.optBoolean("imapEnabled", true),
                lastSyncLabel = item.optString("lastSyncLabel", "尚未同步"),
                remoteMessageCount = item.optInt("remoteMessageCount", 0)
            )
        }
    }.getOrDefault(emptyList())
}

private fun saveMessages(context: Context, messages: List<MailMessage>) {
    val totalStartMs = SystemClock.elapsedRealtime()
    val jsonStartMs = SystemClock.elapsedRealtime()
    val array = JSONArray()
    messages.forEach { message ->
        array.put(
            JSONObject()
                .put("uid", message.uid)
                .put("sender", message.sender)
                .put("senderAddress", message.senderAddress)
                .put("recipients", message.recipients)
                .put("subject", message.subject)
                .put("preview", message.preview)
                .put("body", message.body)
                .put("htmlBody", message.htmlBody)
                .put("time", message.time)
                .put("account", message.account)
                .put("folder", message.folder.name)
                .put("unread", message.unread)
                .put("starred", message.starred)
                .put("hasAttachment", message.hasAttachment)
        )
    }
    val json = array.toString()
    logSync("saveMessages json messages=${messages.size} bytes=${json.length} took=${elapsedMs(jsonStartMs)}ms")
    val writeStartMs = SystemClock.elapsedRealtime()
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_MESSAGES, json).apply()
    logSync("saveMessages apply messages=${messages.size} took=${elapsedMs(writeStartMs)}ms total=${elapsedMs(totalStartMs)}ms")
}

private fun loadMessages(context: Context): List<MailMessage> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_MESSAGES, null) ?: return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            MailMessage(
                uid = item.optLong("uid", 0L),
                sender = item.optString("sender"),
                senderAddress = item.optString("senderAddress"),
                recipients = item.optString("recipients"),
                subject = item.optString("subject"),
                preview = item.optString("preview"),
                body = item.optString("body"),
                htmlBody = item.optString("htmlBody"),
                time = item.optString("time"),
                account = item.optString("account"),
                folder = runCatching { MailFolder.valueOf(item.optString("folder")) }.getOrDefault(MailFolder.Inbox),
                unread = item.optBoolean("unread"),
                starred = item.optBoolean("starred"),
                hasAttachment = item.optBoolean("hasAttachment")
            )
        }
    }.getOrDefault(emptyList())
}

private fun saveDomainPresets(context: Context, presets: List<DomainPreset>) {
    val array = JSONArray()
    presets.forEach { preset ->
        array.put(
            JSONObject()
                .put("domain", preset.domain)
                .put("pop3Host", preset.pop3Host)
                .put("pop3Port", preset.pop3Port)
                .put("imapHost", preset.imapHost)
                .put("imapPort", preset.imapPort)
                .put("smtpHost", preset.smtpHost)
                .put("smtpPort", preset.smtpPort)
                .put("pop3Enabled", preset.pop3Enabled)
                .put("imapEnabled", preset.imapEnabled)
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_DOMAIN_PRESETS, array.toString())
        .apply()
}

private fun loadDomainPresets(context: Context): List<DomainPreset> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_DOMAIN_PRESETS, null)
    if (raw.isNullOrBlank()) return defaultDomainPresets()
    return runCatching {
        val array = JSONArray(raw)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            DomainPreset(
                domain = item.getString("domain"),
                pop3Host = item.optString("pop3Host"),
                pop3Port = item.optString("pop3Port", "995"),
                imapHost = item.optString("imapHost"),
                imapPort = item.optString("imapPort", "993"),
                smtpHost = item.optString("smtpHost"),
                smtpPort = item.optString("smtpPort", "465"),
                pop3Enabled = item.optBoolean("pop3Enabled", false),
                imapEnabled = item.optBoolean("imapEnabled", true)
            )
        }
    }.getOrDefault(defaultDomainPresets())
}

private fun defaultDomainPresets(): List<DomainPreset> {
    return listOf("gmail.com", "outlook.com", "163.com", "126.com", "sina.com", "sohu.com")
        .map { providerSettings(it) }
}

private fun providerSettings(addressOrDomain: String): DomainPreset {
    val domain = addressOrDomain.substringAfter("@", addressOrDomain).lowercase()
    return when (domain) {
        "gmail.com" -> DomainPreset(domain, "pop.gmail.com", "995", "imap.gmail.com", "993", "smtp.gmail.com", "465", false, true)
        "outlook.com", "hotmail.com", "live.com" -> DomainPreset(domain, "outlook.office365.com", "995", "outlook.office365.com", "993", "smtp.office365.com", "587", false, true)
        "163.com" -> DomainPreset(domain, "pop.163.com", "995", "imap.163.com", "993", "smtp.163.com", "465", false, true)
        "126.com" -> DomainPreset(domain, "pop.126.com", "995", "imap.126.com", "993", "smtp.126.com", "465", false, true)
        "sina.com", "sina.cn" -> DomainPreset(domain, "pop.sina.com", "995", "imap.sina.com", "993", "smtp.sina.com", "465", false, true)
        "sohu.com" -> DomainPreset(domain, "pop3.sohu.com", "995", "imap.sohu.com", "993", "smtp.sohu.com", "465", false, true)
        else -> DomainPreset(domain, "pop.$domain", "995", "imap.$domain", "993", "smtp.$domain", "465", false, true)
    }
}

private fun detectProvider(address: String): String {
    val domain = address.substringAfter("@", "").lowercase()
    return when {
        domain == "gmail.com" -> "Gmail"
        domain == "outlook.com" || domain == "hotmail.com" || domain == "live.com" -> "Outlook"
        domain == "163.com" -> "163 Mail"
        domain == "126.com" -> "126 Mail"
        domain == "sina.com" || domain == "sina.cn" -> "Sina Mail"
        domain == "sohu.com" -> "Sohu Mail"
        domain.isBlank() -> "等待输入"
        else -> "自定义 IMAP"
    }
}

private fun providerColor(address: String): Color {
    return when (detectProvider(address)) {
        "Gmail" -> Color(0xFFDC2626)
        "Outlook" -> Color(0xFF2563EB)
        "163 Mail", "126 Mail" -> Color(0xFF059669)
        "Sina Mail" -> Color(0xFFE11D48)
        "Sohu Mail" -> Color(0xFF7C3AED)
        else -> Color(0xFF475569)
    }
}

@Preview(showBackground = true)
@Composable
private fun GengmailPreview() {
    GengmailTheme(dynamicColor = false) {
        GengmailApp()
    }
}
