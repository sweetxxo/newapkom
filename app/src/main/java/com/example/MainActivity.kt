package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ContentPipelineStrip
import com.example.ui.components.CreateContentDialog
import com.example.ui.components.ExportDataDialog
import com.example.ui.components.FlowchartMapView
import com.example.ui.components.HorizontalWorkflowStepper
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.components.RevisionHistoryDialog
import com.example.ui.components.StageEditorPanel
import com.example.ui.components.TeamCreditFooter
import com.example.ui.components.WorkspaceHeaderCard
import com.example.ui.components.WorkspaceSidebar
import com.example.ui.theme.KontenPrTheme
import com.example.viewmodel.PrWorkspaceViewModel
import com.example.viewmodel.WorkspaceViewMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      KontenPrTheme {
        PrWorkspaceApp()
      }
    }
  }
}

@Composable
fun PrWorkspaceApp(
  viewModel: PrWorkspaceViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showCreateDialog by remember { mutableStateOf(false) }
  var showExportDialog by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }
  var showHistoryDialog by remember { mutableStateOf(false) }

  // Back button from Flowchart view returns cleanly to Stage Editor view
  BackHandler(enabled = uiState.viewMode == WorkspaceViewMode.FLOWCHART_MAP) {
    viewModel.setViewMode(WorkspaceViewMode.STAGE_EDITOR)
  }

  LaunchedEffect(uiState.statusBannerMessage) {
    val msg = uiState.statusBannerMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearBannerMessage()
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    val activeItem = uiState.activeItem
    if (uiState.isLoading || activeItem == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
    } else {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        val isWideScreen = maxWidth >= 840.dp

        if (isWideScreen) {
          // Adaptive Tablet / Foldable Layout: Sidebar + Main Working Panel
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            WorkspaceSidebar(
              items = uiState.items,
              activeItem = activeItem,
              onSelectItem = viewModel::selectContentItem,
              onDeleteItem = viewModel::deleteContentItem,
              onSelectStage = { stage ->
                viewModel.navigateToStage(stage)
                viewModel.setViewMode(WorkspaceViewMode.STAGE_EDITOR)
              },
              modifier = Modifier.width(300.dp),
            )

            Column(
              modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              WorkspaceHeaderCard(
                activeItem = activeItem,
                viewMode = uiState.viewMode,
                onChangeViewMode = viewModel::setViewMode,
                onAddNewItem = { showCreateDialog = true },
                onOpenExport = { showExportDialog = true },
                onOpenReset = { showResetDialog = true },
                onOpenHistory = { showHistoryDialog = true },
              )

              AnimatedContent(
                targetState = uiState.viewMode,
                label = "wideWorkspaceView",
              ) { mode ->
                when (mode) {
                  WorkspaceViewMode.STAGE_EDITOR -> {
                    StageEditorPanel(
                      item = activeItem,
                      viewModel = viewModel,
                    )
                  }
                  WorkspaceViewMode.FLOWCHART_MAP -> {
                    FlowchartMapView(
                      item = activeItem,
                      onSelectStage = { stage ->
                        viewModel.navigateToStage(stage)
                        viewModel.setViewMode(WorkspaceViewMode.STAGE_EDITOR)
                      },
                    )
                  }
                }
              }

              TeamCreditFooter()
              Spacer(modifier = Modifier.height(12.dp))
            }
          }
        } else {
          // Mobile-First Vertical Scrollable Workspace
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              WorkspaceHeaderCard(
                activeItem = activeItem,
                viewMode = uiState.viewMode,
                onChangeViewMode = viewModel::setViewMode,
                onAddNewItem = { showCreateDialog = true },
                onOpenExport = { showExportDialog = true },
                onOpenReset = { showResetDialog = true },
                onOpenHistory = { showHistoryDialog = true },
              )

              ContentPipelineStrip(
                items = uiState.items,
                activeItemId = activeItem.id,
                onSelectItem = viewModel::selectContentItem,
                onDeleteItem = viewModel::deleteContentItem,
              )

              HorizontalWorkflowStepper(
                item = activeItem,
                onSelectStage = { stage ->
                  viewModel.navigateToStage(stage)
                  viewModel.setViewMode(WorkspaceViewMode.STAGE_EDITOR)
                },
              )

              AnimatedContent(
                targetState = uiState.viewMode,
                label = "compactWorkspaceView",
              ) { mode ->
                when (mode) {
                  WorkspaceViewMode.STAGE_EDITOR -> {
                    StageEditorPanel(
                      item = activeItem,
                      viewModel = viewModel,
                    )
                  }
                  WorkspaceViewMode.FLOWCHART_MAP -> {
                    FlowchartMapView(
                      item = activeItem,
                      onSelectStage = { stage ->
                        viewModel.navigateToStage(stage)
                        viewModel.setViewMode(WorkspaceViewMode.STAGE_EDITOR)
                      },
                    )
                  }
                }
              }

              TeamCreditFooter()
              Spacer(modifier = Modifier.height(16.dp))
            }
          }
        }
      }

      if (showCreateDialog) {
        CreateContentDialog(
          defaultCampaignName = activeItem.campaignName,
          onDismiss = { showCreateDialog = false },
          onCreate = { title, campaign, seed ->
            viewModel.createNewContentItem(title, campaign, seed)
            showCreateDialog = false
          },
        )
      }

      if (showExportDialog) {
        val jsonText = remember(uiState.items, uiState.activeItemId) {
          viewModel.exportWorkspaceJson()
        }
        ExportDataDialog(
          jsonText = jsonText,
          onDismiss = { showExportDialog = false },
          onCopy = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("KontenPR JSON", jsonText))
            showExportDialog = false
            scope.launch {
              snackbarHostState.showSnackbar("Data JSON berhasil disalin ke clipboard.")
            }
          },
          onShare = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, "Ekspor Program Kehumasan: Penjadwalan Konten Optimal")
              putExtra(Intent.EXTRA_TEXT, jsonText)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Data Workspace PR"))
          },
        )
      }

      if (showResetDialog) {
        ResetConfirmDialog(
          onDismiss = { showResetDialog = false },
          onConfirm = {
            viewModel.resetAllData()
            showResetDialog = false
          },
        )
      }

      if (showHistoryDialog) {
        RevisionHistoryDialog(
          item = activeItem,
          onDismiss = { showHistoryDialog = false },
        )
      }
    }
  }
}
