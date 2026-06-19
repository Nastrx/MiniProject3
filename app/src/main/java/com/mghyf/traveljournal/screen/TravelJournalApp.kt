package com.mghyf.traveljournal.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mghyf.traveljournal.navigation.Screen
import com.mghyf.traveljournal.viewmodel.TravelViewModel
import com.mghyf.traveljournal.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelJournalApp(viewModel: TravelViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentBackStack by navController.currentBackStackEntryAsState()
    val route = currentBackStack?.destination?.route
    val context = LocalContext.current
    val googleSignInClient = remember(context) {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .build()
        GoogleSignIn.getClient(context, options)
    }
    val googleLoginLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
            viewModel.completeGoogleSignIn(account)
        } catch (error: ApiException) {
            viewModel.showLoginError("Login Google gagal (kode ${error.statusCode}). Periksa konfigurasi OAuth aplikasi.")
        }
    }
    val launchGoogleLogin = {
        googleSignInClient.signOut().addOnCompleteListener {
            googleLoginLauncher.launch(googleSignInClient.signInIntent)
        }
        Unit
    }

    LaunchedEffect(uiState.user) {
        if (uiState.user != null && route == Screen.Login.route) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                    title = { Text("Travel Journal") },
                    navigationIcon = {
                        if (route != Screen.Home.route) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                            }
                        }
                    },
                    actions = {
                        if (route == Screen.Home.route) {
                            IconButton(onClick = { viewModel.setUseGrid(false) }) {
                                Icon(Icons.AutoMirrored.Filled.ViewList, contentDescription = "Tampilan list")
                            }
                            IconButton(onClick = { viewModel.setUseGrid(true) }) {
                                Icon(Icons.Default.GridView, contentDescription = "Tampilan grid")
                            }
                        }
                        IconButton(onClick = {
                            if (uiState.user == null) {
                                launchGoogleLogin()
                            } else {
                                navController.navigate(Screen.Profile.route)
                            }
                        }) {
                            Icon(Icons.Default.Person, contentDescription = "Profil")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors()
                )
        },
        floatingActionButton = {
            if (route == Screen.Home.route) {
                FloatingActionButton(onClick = {
                    if (uiState.user == null) {
                        launchGoogleLogin()
                    } else {
                        navController.navigate(Screen.Form.createRoute())
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    isLoading = uiState.isLoading,
                    onSignIn = viewModel::signIn
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onEdit = { navController.navigate(Screen.Form.createRoute(it.id)) },
                    onDelete = viewModel::deleteJournal
                )
            }
            composable(
                route = Screen.Form.route,
                arguments = listOf(navArgument("journalId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { entry ->
                val journalId = entry.arguments?.getLong("journalId") ?: -1L
                val editingItem = uiState.journals.firstOrNull { it.id == journalId }
                JournalFormScreen(
                    editingItem = editingItem,
                    isLoading = uiState.isLoading,
                    onSave = { title, note, destination, imageUri ->
                        viewModel.saveJournal(editingItem, title, note, destination, imageUri)
                        navController.navigateUp()
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    user = uiState.user,
                    journalCount = uiState.journals.size,
                    onSignIn = { navController.navigate(Screen.Login.route) },
                    onSignOut = viewModel::signOut
                )
            }
        }
    }
}
