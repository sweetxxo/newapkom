package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PrContentItem
import com.example.model.WorkflowStage
import com.example.ui.theme.WorkflowColors
import com.example.viewmodel.WorkspaceViewMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkspaceHeaderCard(
  activeItem: PrContentItem,
  viewMode: WorkspaceViewMode,
  onChangeViewMode: (WorkspaceViewMode) -> Unit,
  onAddNewItem: () -> Unit,
  onOpenExport: () -> Unit,
  onOpenReset: () -> Unit,
  onOpenHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Decorative Editorial Banner Header
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(104.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_pr_workspace_banner),
          contentDescription = "Ilustrasi ruang kerja perencanaan konten kehumasan",
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color(0xD90F172A),
                  Color(0xEB1E3A8A),
                ),
              ),
            ),
        )
        Column(
          modifier = Modifier
            .matchParentSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.16f),
            ) {
              Text(
                text = "PROGRAM KEHUMASAN",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                  .size(40.dp)
                  .testTag("open_revision_history_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = "Riwayat Revisi",
                  tint = Color.White,
                )
              }
              IconButton(
                onClick = onOpenExport,
                modifier = Modifier
                  .size(40.dp)
                  .testTag("open_export_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.IosShare,
                  contentDescription = "Ekspor Data JSON",
                  tint = Color.White,
                )
              }
              IconButton(
                onClick = onOpenReset,
                modifier = Modifier
                  .size(40.dp)
                  .testTag("open_reset_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = "Reset Data Contoh",
                  tint = Color.White,
                )
              }
            }
          }

          Column {
            Text(
              text = stringResource(R.string.header_title),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.header_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Status Badges + Add Content CTA
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatusBadge(
            text = activeItem.activeBranchBadge,
            color = when {
              activeItem.currentStage.isRevisionNode -> WorkflowColors.RevisionAmber
              activeItem.currentStage == WorkflowStage.SELESAI -> WorkflowColors.SuccessGreen
              else -> MaterialTheme.colorScheme.primary
            },
          )
          StatusBadge(
            text = "Total Revisi: ${activeItem.totalRevisionCount}x",
            color = if (activeItem.totalRevisionCount > 0) WorkflowColors.RevisionAmber else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          StatusBadge(
            text = "Diperbarui: ${activeItem.updatedAt}",
            color = MaterialTheme.colorScheme.secondary,
          )
        }

        // Toggle Area Kerja vs Flowchart + Tambah Konten
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SingleChoiceSegmentedButtonRow(
            modifier = Modifier.weight(1f),
          ) {
            SegmentedButton(
              selected = viewMode == WorkspaceViewMode.STAGE_EDITOR,
              onClick = { onChangeViewMode(WorkspaceViewMode.STAGE_EDITOR) },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
              icon = {
                Icon(
                  imageVector = Icons.Rounded.EditNote,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              },
              modifier = Modifier.testTag("toggle_stage_editor"),
            ) {
              Text("Tahapan", maxLines = 1)
            }
            SegmentedButton(
              selected = viewMode == WorkspaceViewMode.FLOWCHART_MAP,
              onClick = { onChangeViewMode(WorkspaceViewMode.FLOWCHART_MAP) },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
              icon = {
                Icon(
                  imageVector = Icons.Rounded.AccountTree,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              },
              modifier = Modifier.testTag("toggle_flowchart_map"),
            ) {
              Text("Flowchart", maxLines = 1)
            }
          }

          FilledTonalButton(
            onClick = onAddNewItem,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("add_content_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Konten Baru")
          }
        }
      }
    }
  }
}

@Composable
fun StatusBadge(
  text: String,
  color: Color,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = color,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun ContentPipelineStrip(
  items: List<PrContentItem>,
  activeItemId: String,
  onSelectItem: (String) -> Unit,
  onDeleteItem: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Pipeline Konten Kehumasan (${items.size})",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Tersimpan otomatis",
        style = MaterialTheme.typography.labelSmall,
        color = WorkflowColors.SuccessGreen,
      )
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(items, key = { it.id }) { item ->
        val selected = item.id == activeItemId
        ContentItemCard(
          item = item,
          selected = selected,
          canDelete = items.size > 1,
          onSelect = { onSelectItem(item.id) },
          onDelete = { onDeleteItem(item.id) },
          modifier = Modifier.width(268.dp),
        )
      }
    }
  }
}

@Composable
fun ContentItemCard(
  item: PrContentItem,
  selected: Boolean,
  canDelete: Boolean,
  onSelect: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(MaterialTheme.shapes.medium)
      .clickable(onClick = onSelect)
      .testTag("content_item_card_${item.id}"),
    shape = MaterialTheme.shapes.medium,
    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (selected) 2.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = item.campaignName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (canDelete) {
          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Hapus konten ${item.title}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.activeBranchBadge,
          style = MaterialTheme.typography.labelMedium,
          color = when {
            item.currentStage.isRevisionNode -> WorkflowColors.RevisionAmber
            item.currentStage == WorkflowStage.SELESAI -> WorkflowColors.SuccessGreen
            else -> MaterialTheme.colorScheme.primary
          },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (item.totalRevisionCount > 0) {
          Surface(
            shape = RoundedCornerShape(50),
            color = WorkflowColors.RevisionBg,
          ) {
            Text(
              text = "${item.totalRevisionCount} rev",
              style = MaterialTheme.typography.labelSmall,
              color = WorkflowColors.RevisionAmber,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun HorizontalWorkflowStepper(
  item: PrContentItem,
  onSelectStage: (WorkflowStage) -> Unit,
  modifier: Modifier = Modifier,
) {
  val stages = WorkflowStage.primaryStages
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(stages, key = { it.name }) { stage ->
          val isCurrent = item.currentStage == stage
          val isDone = stage in item.completedStages && !isCurrent
          val isBranchParent = (item.currentStage == WorkflowStage.REVISI_OUTLINE && stage == WorkflowStage.OUTLINE_CONTENT) ||
            (item.currentStage == WorkflowStage.REVISI_PRODUKSI && stage == WorkflowStage.PRODUKSI_KONTEN) ||
            (item.currentStage == WorkflowStage.REVISI_KONTEN_ENGAGEMENT && stage == WorkflowStage.EVALUASI_ENGAGEMENT)

          Surface(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50))
              .clickable { onSelectStage(stage) }
              .testTag("stepper_${stage.name.lowercase()}"),
            shape = RoundedCornerShape(50),
            color = when {
              isCurrent -> MaterialTheme.colorScheme.primary
              isBranchParent -> WorkflowColors.RevisionBg
              isDone -> WorkflowColors.SuccessBg
              else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            },
            border = BorderStroke(
              1.dp,
              when {
                isCurrent -> MaterialTheme.colorScheme.primary
                isBranchParent -> WorkflowColors.RevisionAmber
                isDone -> WorkflowColors.SuccessGreen.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.outlineVariant
              },
            ),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (isDone) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = WorkflowColors.SuccessGreen,
                  modifier = Modifier.size(15.dp),
                )
              } else {
                Text(
                  text = stage.stepNumber,
                  style = MaterialTheme.typography.labelSmall,
                  color = when {
                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                    isBranchParent -> WorkflowColors.RevisionAmber
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }
              Text(
                text = stage.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                color = when {
                  isCurrent -> MaterialTheme.colorScheme.onPrimary
                  isBranchParent -> WorkflowColors.RevisionAmber
                  isDone -> WorkflowColors.SuccessGreen
                  else -> MaterialTheme.colorScheme.onSurface
                },
                fontWeight = if (isCurrent || isBranchParent) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun WorkspaceSidebar(
  items: List<PrContentItem>,
  activeItem: PrContentItem,
  onSelectItem: (String) -> Unit,
  onDeleteItem: (String) -> Unit,
  onSelectStage: (WorkflowStage) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Daftar Konten (${items.size})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        items.forEach { item ->
          ContentItemCard(
            item = item,
            selected = item.id == activeItem.id,
            canDelete = items.size > 1,
            onSelect = { onSelectItem(item.id) },
            onDelete = { onDeleteItem(item.id) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "Tahap Alur Kerja",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        WorkflowStage.primaryStages.forEach { stage ->
          val isCurrent = activeItem.currentStage == stage
          val isDone = stage in activeItem.completedStages && !isCurrent
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(MaterialTheme.shapes.small)
              .background(
                when {
                  isCurrent -> MaterialTheme.colorScheme.primaryContainer
                  isDone -> WorkflowColors.SuccessBg.copy(alpha = 0.6f)
                  else -> Color.Transparent
                },
              )
              .clickable { onSelectStage(stage) }
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                  when {
                    isCurrent -> MaterialTheme.colorScheme.primary
                    isDone -> WorkflowColors.SuccessGreen
                    else -> MaterialTheme.colorScheme.surfaceVariant
                  },
                ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stage.stepNumber,
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrent || isDone) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = stage.title,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamCreditFooter(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Groups,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.team_credit_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        MemberPill(stringResource(R.string.team_member_1))
        MemberPill(stringResource(R.string.team_member_2))
        MemberPill(stringResource(R.string.team_member_3))
      }
    }
  }
}

@Composable
private fun MemberPill(text: String) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

@Composable
fun CreateContentDialog(
  defaultCampaignName: String,
  onDismiss: () -> Unit,
  onCreate: (title: String, campaignName: String, seedFromActive: Boolean) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var campaignName by remember { mutableStateOf(defaultCampaignName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Buat Konten Kehumasan Baru") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Mulai item konten baru dari Tahap 1 (Riset & Analisis Audiens).",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Judul Ide Konten") },
          placeholder = { Text("Contoh: Video Edukasi Layanan Informasi") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("new_content_title_input"),
        )
        OutlinedTextField(
          value = campaignName,
          onValueChange = { campaignName = it },
          label = { Text("Nama Kampanye PR") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onCreate(title, campaignName, false) },
        modifier = Modifier.testTag("confirm_create_content"),
      ) {
        Text("Buat & Mulai")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal")
      }
    },
  )
}

@Composable
fun ExportDataDialog(
  jsonText: String,
  onDismiss: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Ekspor Data Workspace (JSON)") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Salin atau bagikan data seluruh pipeline konten & log revisi.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 220.dp),
        ) {
          Text(
            text = jsonText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
              .verticalScroll(rememberScrollState())
              .padding(10.dp),
          )
        }
      }
    },
    confirmButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onCopy) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Salin")
        }
        Button(onClick = onShare) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Bagikan")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Tutup")
      }
    },
  )
}

@Composable
fun ResetConfirmDialog(
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Reset Data Workspace?") },
    text = {
      Text(
        "Semua perubahan akan dikembalikan ke 3 contoh konten kampanye PR bawaan. Lanjutkan?",
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
      ) {
        Text("Reset Data")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal")
      }
    },
  )
}

@Composable
fun RevisionHistoryDialog(
  item: PrContentItem,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Riwayat Revisi (${item.totalRevisionCount}x)") },
    text = {
      if (item.revisionHistory.isEmpty()) {
        Text(
          text = "Belum ada catatan revisi untuk konten ini.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 300.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item.revisionHistory.forEach { entry ->
            Surface(
              shape = MaterialTheme.shapes.small,
              color = WorkflowColors.RevisionBg,
              border = BorderStroke(1.dp, WorkflowColors.RevisionAmber.copy(alpha = 0.35f)),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = entry.stageLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkflowColors.RevisionAmber,
                  )
                  Text(
                    text = entry.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = entry.note,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF451A03),
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Tutup")
      }
    },
  )
}
