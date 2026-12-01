package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.PrContentItem
import com.example.model.WorkflowStage
import com.example.ui.theme.WorkflowColors
import com.example.viewmodel.PrWorkspaceViewModel

@Composable
fun StageEditorPanel(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Editable Campaign & Content Metadata Header
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = item.title,
          onValueChange = { title -> viewModel.updateActiveItem { it.copy(title = title) } },
          label = { Text("Judul Konten") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_item_title"),
        )
        OutlinedTextField(
          value = item.campaignName,
          onValueChange = { camp -> viewModel.updateActiveItem { it.copy(campaignName = camp) } },
          label = { Text("Konteks Kampanye Kehumasan") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("input_item_campaign"),
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Active Stage Header
      val stage = item.currentStage
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
              when {
                stage.isRevisionNode -> WorkflowColors.RevisionAmber
                stage == WorkflowStage.SELESAI -> WorkflowColors.SuccessGreen
                else -> MaterialTheme.colorScheme.primary
              },
            ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stage.stepNumber,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stage.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stage.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      AnimatedContent(
        targetState = Pair(item.id, item.currentStage),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "stageTransition",
      ) { (_, currentStage) ->
        when (currentStage) {
          WorkflowStage.RISET_AUDIENS -> Stage1RisetAudiens(item, viewModel)
          WorkflowStage.TUJUAN_KAMPANYE -> Stage2TujuanKampanye(item, viewModel)
          WorkflowStage.ANALISIS_CONTENT -> Stage3AnalisisContent(item, viewModel)
          WorkflowStage.OUTLINE_CONTENT -> Stage4OutlineContent(item, viewModel)
          WorkflowStage.REVISI_OUTLINE -> Stage4BranchRevisiOutline(item, viewModel)
          WorkflowStage.JADWAL_TAKE -> Stage5JadwalTake(item, viewModel)
          WorkflowStage.PRODUKSI_KONTEN -> Stage6ProduksiKonten(item, viewModel)
          WorkflowStage.REVISI_PRODUKSI -> Stage6BranchRevisiProduksi(item, viewModel)
          WorkflowStage.PUBLIKASI_KONTEN -> Stage7PublikasiKonten(item, viewModel)
          WorkflowStage.EVALUASI_ENGAGEMENT -> Stage8EvaluasiEngagement(item, viewModel)
          WorkflowStage.REVISI_KONTEN_ENGAGEMENT -> Stage8BranchRevisiEngagement(item, viewModel)
          WorkflowStage.EVALUASI_LAPORAN -> Stage9EvaluasiLaporan(item, viewModel)
          WorkflowStage.SELESAI -> StageSelesaiSummary(item, viewModel)
        }
      }
    }
  }
}
