package com.example.qrmaster

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.example.qrmaster.data.local.AppDatabase
import com.example.qrmaster.data.repository.QrRepository
import com.example.qrmaster.ui.screens.*
import com.example.qrmaster.ui.viewmodel.MainViewModel
import com.example.qrmaster.util.BiometricHelper
import com.example.qrmaster.data.remote.ApiClient

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(applicationContext)
        val repository = QrRepository(ApiClient.api)
        val viewModel = ViewModelProvider(
            this,
            MainViewModel.Factory(repository)
        )[MainViewModel::class.java]

        setContent {
            MaterialTheme {
                val user by viewModel.currentUser.collectAsState()
                val history by viewModel.history.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                val isUnlocked by viewModel.isUnlocked.collectAsState()

                if (!isUnlocked && user?.isBiometricEnabled == true) {
                    LockScreen(
                        onUnlockClick = {
                            BiometricHelper.authenticate(
                                activity = this,
                                onSuccess = { viewModel.unlockApp() },
                                onError = {}
                            )
                        }
                    )
                } else {
                    MainScaffold(
                        viewModel = viewModel,
                        user = user,
                        history = history,
                        searchQuery = searchQuery
                    )
                }
            }
        }
    }
}

@Composable
private fun LockScreen(onUnlockClick: () -> Unit) {
    LaunchedEffect(Unit) { onUnlockClick() }
    Surface(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text("Додаток захищено", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onUnlockClick) { Text("Розблокувати") }
        }
    }
}

@Composable
private fun MainScaffold(
    viewModel: MainViewModel,
    user: com.example.qrmaster.data.local.UserEntity?,
    history: List<com.example.qrmaster.data.local.QrCodeEntity>,
    searchQuery: String
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.QrCodeScanner, null) },
                    label = { Text("Сканер") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.QrCode2, null) },
                    label = { Text("Створити") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.History, null) },
                    label = { Text("Історія") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Профіль") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> ScannerScreen(onQrScanned = { viewModel.saveScannedQr(it) })
                1 -> GeneratorScreen(onQrGenerated = { content, protected ->
                    viewModel.saveGeneratedQr(content, protected)
                })
                2 -> HistoryScreen(
                    items = history,
                    searchQuery = searchQuery,
                    onSearchChange = { viewModel.updateSearchQuery(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onDelete = { viewModel.deleteQr(it) },
                    onClearAll = { viewModel.clearHistory() }
                )
                3 -> ProfileScreen(
                    user = user,
                    totalCodesCount = history.size,
                    onSaveProfile = { name, email, bio ->
                        viewModel.updateUserProfile(name, email, bio)
                    }
                )
            }
        }
    }
}