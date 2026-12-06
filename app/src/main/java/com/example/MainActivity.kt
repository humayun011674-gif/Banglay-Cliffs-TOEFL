package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.FirestoreRepository
import com.example.data.NeuralWebAiService
import com.example.data.configureAppCheck
import com.example.ui.screens.GenerateScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NoteReaderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RevisionScreen
import com.example.ui.theme.NeuralWebTheme
import com.example.viewmodel.GeneratorViewModel
import com.example.viewmodel.StudyHubViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import java.io.File
import kotlinx.coroutines.launch

private enum class StudyTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    LIBRARY("Library", Icons.AutoMirrored.Outlined.MenuBook, "nav_tab_library"),
    GENERATE("Generate", Icons.Outlined.AutoAwesome, "nav_tab_generate"),
    REVISION("Revision", Icons.Outlined.HistoryEdu, "nav_tab_revision"),
    PROFILE("Profile", Icons.Outlined.PersonOutline, "nav_tab_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check FIRST before any Firebase SDK or ViewModel call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            NeuralWebTheme {
                NeuralWebAppRoot()
            }
        }
    }
}

@Composable
private fun NeuralWebAppRoot() {
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val savedPortraitPath = remember {
        val file = File(context.applicationContext.filesDir, StudyHubViewModel.AUTHOR_PORTRAIT_FILENAME)
        if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            customPhotoPath = savedPortraitPath,
            photoVersion = 0L
        )
    } else {
        key(user.uid) {
            AuthenticatedStudyShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedStudyShell(user: FirebaseUser) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val repository = remember(user.uid) { FirestoreRepository(appContext) }
    val aiService = remember(user.uid) { NeuralWebAiService() }

    val hubViewModel: StudyHubViewModel = viewModel(
        key = "hub_${user.uid}",
        factory = viewModelFactory {
            initializer { StudyHubViewModel(user.uid, repository, appContext) }
        }
    )

    val generatorViewModel: GeneratorViewModel = viewModel(
        key = "gen_${user.uid}",
        factory = viewModelFactory {
            initializer { GeneratorViewModel(aiService, repository, appContext) }
        }
    )

    val profileState by hubViewModel.profileState.collectAsStateWithLifecycle()
    val notesState by hubViewModel.notesState.collectAsStateWithLifecycle()
    val errorLogsState by hubViewModel.errorLogsState.collectAsStateWithLifecycle()
    val mnemonicsState by hubViewModel.mnemonicsState.collectAsStateWithLifecycle()
    val authorPhotoPath by hubViewModel.authorPhotoPath.collectAsStateWithLifecycle()
    val authorPhotoVersion by hubViewModel.authorPhotoVersion.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val mnemonics = (mnemonicsState as? UiState.Success)?.data.orEmpty()

    var selectedTabName by rememberSaveable { mutableStateOf(StudyTab.LIBRARY.name) }
    val selectedTab = StudyTab.valueOf(selectedTabName)
    var openedNoteId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(hubViewModel) {
        hubViewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val openedNote = remember(openedNoteId, notes) {
        openedNoteId?.let { id -> notes.firstOrNull { it.id == id } }
    }

    if (openedNote != null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            NoteReaderScreen(
                note = openedNote,
                customPhotoPath = authorPhotoPath,
                photoVersion = authorPhotoVersion,
                onBack = { openedNoteId = null },
                onCompleteReview = { hubViewModel.completeNoteReview(it) },
                onAddErrorLog = { hubViewModel.addErrorLog(it) },
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        StudyTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTabName = tab.name },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        StudyTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTabName = tab.name },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        StudyTab.LIBRARY -> LibraryScreen(
                            notesState = notesState,
                            profile = profile,
                            customPhotoPath = authorPhotoPath,
                            photoVersion = authorPhotoVersion,
                            onOpenNote = { note -> openedNoteId = note.id },
                            onDeleteNote = { id -> hubViewModel.deleteNote(id) },
                            onGoToGenerate = { selectedTabName = StudyTab.GENERATE.name }
                        )

                        StudyTab.GENERATE -> GenerateScreen(
                            viewModel = generatorViewModel,
                            profile = profile,
                            existingMnemonics = mnemonics,
                            customPhotoPath = authorPhotoPath,
                            photoVersion = authorPhotoVersion,
                            onNoteGenerated = { newNoteId ->
                                selectedTabName = StudyTab.LIBRARY.name
                                openedNoteId = newNoteId
                            }
                        )

                        StudyTab.REVISION -> RevisionScreen(
                            notesState = notesState,
                            errorLogsState = errorLogsState,
                            mnemonicsState = mnemonicsState,
                            profile = profile,
                            customPhotoPath = authorPhotoPath,
                            photoVersion = authorPhotoVersion,
                            onOpenNote = { note -> openedNoteId = note.id },
                            onCompleteReview = { hubViewModel.completeNoteReview(it) },
                            onMasteryStep = { hubViewModel.markErrorMasteryStep(it) },
                            onDeleteErrorLog = { hubViewModel.deleteErrorLog(it) },
                            onDeleteMnemonic = { hubViewModel.deleteMnemonic(it) }
                        )

                        StudyTab.PROFILE -> ProfileScreen(
                            userEmail = user.email,
                            userDisplayName = user.displayName,
                            profile = profile,
                            customPhotoPath = authorPhotoPath,
                            photoVersion = authorPhotoVersion,
                            onSaveProfile = { hubViewModel.saveProfile(it) },
                            onUpdateAuthorPhoto = { uri -> hubViewModel.updateAuthorPortraitFromUri(uri) },
                            onResetAuthorPhoto = { hubViewModel.resetAuthorPortraitToDefault() },
                            onSignOut = {
                                scope.launch {
                                    signOutUser(context)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
