package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.ExecutiveVoiceSpeaker
import com.example.ai.GeminiStoryEngine
import com.example.ai.configureAppCheck
import com.example.data.CareerRepository
import com.example.data.signOutUser
import com.example.simulation.PresidencyViewModel
import com.example.ui.AuthScreen
import com.example.ui.ExecutiveDeskScreen
import com.example.ui.InaugurationScreen
import com.example.ui.theme.StatecraftTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            StatecraftTheme {
                StatecraftAppRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
fun StatecraftAppRoot() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedStatecraftShell(
                currentUserId = uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedStatecraftShell(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager by remember(context) { lazy { CredentialManager.create(context) } }

    val viewModel: PresidencyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PresidencyViewModel(
                    repository = CareerRepository(db),
                    currentUserId = currentUserId,
                    storyEngine = GeminiStoryEngine(),
                    voiceSpeaker = ExecutiveVoiceSpeaker(app)
                )
            }
        }
    )

    val simState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedCareersState by viewModel.savedCareers.collectAsStateWithLifecycle()
    val legacyRecordsState by viewModel.legacyRecords.collectAsStateWithLifecycle()
    val isAssistantSpeaking by viewModel.isAssistantSpeaking.collectAsStateWithLifecycle()
    val isVoiceEnabled by viewModel.isVoiceEnabled.collectAsStateWithLifecycle()

    val handleSignOut: () -> Unit = {
        signOutUser(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    if (!simState.initialized) {
        InaugurationScreen(
            userEmail = userEmail,
            savedCareersState = savedCareersState,
            legacyRecordsState = legacyRecordsState,
            onStartAdministration = viewModel::startNewAdministration,
            onResumeCareer = viewModel::resumeCareer,
            onDeleteCareer = viewModel::deleteSavedCareer,
            onSignOut = handleSignOut
        )
    } else {
        ExecutiveDeskScreen(
            state = simState,
            savedCareersState = savedCareersState,
            legacyRecordsState = legacyRecordsState,
            userEmail = userEmail,
            isAssistantSpeaking = isAssistantSpeaking,
            isVoiceEnabled = isVoiceEnabled,
            onSetSpeed = viewModel::setSpeed,
            onOpenOverlay = viewModel::openOverlay,
            onCloseOverlay = viewModel::closeOverlay,
            onStampBill = viewModel::stampCurrentBill,
            onDraftBill = viewModel::draftBillToDesk,
            onResolveCrisis = viewModel::resolveCrisis,
            onConsultIntercomOnCrisis = viewModel::consultIntercomOnCrisis,
            onSubmitStoryDirective = viewModel::submitRoleplayDirective,
            onRequestNewBriefing = { viewModel.requestStoryBriefing() },
            onRetryStoryBriefing = viewModel::retryLastStoryBriefing,
            onToggleVoice = viewModel::toggleVoiceEnabled,
            onReplayVoice = viewModel::replayCurrentBriefing,
            onStopVoice = viewModel::stopSpeaking,
            onUpdateBudget = viewModel::updateBudget,
            onSelectRegion = viewModel::selectRegion,
            onRunCampaign = viewModel::runCampaignAction,
            onAnswerDebate = viewModel::answerDebateRound,
            onFinalizeElection = viewModel::finalizeElectionOutcome,
            onManualSave = viewModel::manualCloudSave,
            onResumeCareer = viewModel::resumeCareer,
            onDeleteCareer = viewModel::deleteSavedCareer,
            onDeleteLegacy = viewModel::deleteLegacyRecord,
            onNewAdministration = viewModel::returnToInauguration,
            onClearNotices = viewModel::clearNotices,
            onSignOut = handleSignOut
        )
    }
}
