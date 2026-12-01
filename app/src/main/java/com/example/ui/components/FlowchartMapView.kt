package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PrContentItem
import com.example.model.WorkflowStage
import com.example.ui.theme.WorkflowColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowchartMapView(
  item: PrContentItem,
  onSelectStage: (WorkflowStage) -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Peta Alur Kerja (Flowchart)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Ketuk node mana saja untuk meninjau atau langsung bekerja pada tahap tersebut.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Legend
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        LegendChip(label = "Aktif", color = MaterialTheme.colorScheme.primary)
        LegendChip(label = "Selesai", color = WorkflowColors.SuccessGreen)
        LegendChip(label = "Keputusan Ya / Layak", color = WorkflowColors.SuccessGreen)
        LegendChip(label = "Cabang Revisi", color = WorkflowColors.RevisionAmber)
        LegendChip(label = "Tidak / Tidak Layak", color = WorkflowColors.DangerRose)
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Start Marker
      FlowStartBadge(label = "Mulai: ${item.title}")

      FlowArrowDown(color = MaterialTheme.colorScheme.outline)

      // 1. Riset & Analisis Audiens
      FlowStageNode(
        stage = WorkflowStage.RISET_AUDIENS,
        item = item,
        subtitle = item.audienceSegment.ifBlank { "Segmen & wawasan audiens" },
        onClick = { onSelectStage(WorkflowStage.RISET_AUDIENS) },
      )
      FlowArrowDown(color = MaterialTheme.colorScheme.outline)

      // 2. Tujuan Kampanye
      FlowStageNode(
        stage = WorkflowStage.TUJUAN_KAMPANYE,
        item = item,
        subtitle = item.selectedGoals.joinToString(", ").ifBlank { "Tujuan & pesan kunci" },
        onClick = { onSelectStage(WorkflowStage.TUJUAN_KAMPANYE) },
      )
      FlowArrowDown(color = MaterialTheme.colorScheme.outline)

      // 3. Analisis Content
      FlowStageNode(
        stage = WorkflowStage.ANALISIS_CONTENT,
        item = item,
        subtitle = "${item.contentFormat} • ${item.targetPlatform}",
        onClick = { onSelectStage(WorkflowStage.ANALISIS_CONTENT) },
      )
      FlowArrowDown(color = MaterialTheme.colorScheme.outline)

      // 4. Outline Content + Decision Branch: Apakah Perlu Revisi?
      FlowStageNode(
        stage = WorkflowStage.OUTLINE_CONTENT,
        item = item,
        subtitle = item.outlineHook.ifBlank { "Hook, poin utama, CTA" },
        onClick = { onSelectStage(WorkflowStage.OUTLINE_CONTENT) },
      )

      FlowDecisionWithSideBranch(
        question = "Apakah Perlu Revisi?",
        forwardLabel = "Tidak",
        branchLabel = "Ya",
        branchStage = WorkflowStage.REVISI_OUTLINE,
        branchCount = item.outlineRevisionCount,
        loopTargetLabel = "Kembali ke Outline Content",
        item = item,
        onSelectBranch = { onSelectStage(WorkflowStage.REVISI_OUTLINE) },
      )

      // 5. Penentuan Jadwal Take Konten
      FlowStageNode(
        stage = WorkflowStage.JADWAL_TAKE,
        item = item,
        subtitle = item.shootDateTime.ifBlank { "Tanggal, lokasi & PIC take" },
        onClick = { onSelectStage(WorkflowStage.JADWAL_TAKE) },
      )
      FlowArrowDown(color = MaterialTheme.colorScheme.outline)

      // 6. Produksi Konten + Decision Branch: Hasil konten (Layak / Tidak Layak)
      FlowStageNode(
        stage = WorkflowStage.PRODUKSI_KONTEN,
        item = item,
        subtitle = "Status: ${item.productionStatus}",
        onClick = { onSelectStage(WorkflowStage.PRODUKSI_KONTEN) },
      )

      FlowDecisionWithSideBranch(
        question = "Hasil konten: Layak / Tidak Layak?",
        forwardLabel = "Layak",
        branchLabel = "Tidak Layak",
        branchStage = WorkflowStage.REVISI_PRODUKSI,
        branchCount = item.productionRevisionCount,
        loopTargetLabel = "Kembali ke Produksi Konten",
        item = item,
        onSelectBranch = { onSelectStage(WorkflowStage.REVISI_PRODUKSI) },
        isNegativeBranchRose = true,
      )

      // 7. Publikasi Konten
      FlowStageNode(
        stage = WorkflowStage.PUBLIKASI_KONTEN,
        item = item,
        subtitle = if (item.isPublished) "Sudah Dipublikasikan • ${item.publishDateTime}" else "Jadwal & kanal publikasi",
        onClick = { onSelectStage(WorkflowStage.PUBLIKASI_KONTEN) },
      )
      FlowArrowDown(color = MaterialTheme.colorScheme.outline)

      // 8. Respon publik (engagement) bagus? + Branch to Revisi -> Produksi Konten
      FlowStageNode(
        stage = WorkflowStage.EVALUASI_ENGAGEMENT,
        item = item,
        subtitle = item.metricReach.ifBlank { "Metrik jangkauan, interaksi & CTR" },
        onClick = { onSelectStage(WorkflowStage.EVALUASI_ENGAGEMENT) },
      )

      FlowDecisionWithSideBranch(
        question = "Respon publik (engagement) bagus?",
        forwardLabel = "Ya",
        branchLabel = "Tidak",
        branchStage = WorkflowStage.REVISI_KONTEN_ENGAGEMENT,
        branchCount = item.engagementRevisionCount,
        loopTargetLabel = "Loop ke Tahap 6: Produksi Konten",
        item = item,
        onSelectBranch = { onSelectStage(WorkflowStage.REVISI_KONTEN_ENGAGEMENT) },
        isNegativeBranchRose = true,
      )

      // 9. Evaluasi & Laporan Hasil
      FlowStageNode(
        stage = WorkflowStage.EVALUASI_LAPORAN,
        item = item,
        subtitle = item.performanceTakeaway.ifBlank { "Ringkasan pembelajaran & laporan" },
        onClick = { onSelectStage(WorkflowStage.EVALUASI_LAPORAN) },
      )

      FlowEndDecisionSection(
        item = item,
        onSelectRiset = { onSelectStage(WorkflowStage.RISET_AUDIENS) },
        onSelectSelesai = { onSelectStage(WorkflowStage.SELESAI) },
      )
    }
  }
}

@Composable
private fun LegendChip(label: String, color: Color) {
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(color.copy(alpha = 0.1f))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = color,
    )
  }
}

@Composable
private fun FlowStartBadge(label: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(50))
      .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
      .padding(horizontal = 14.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.PlayArrow,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun FlowStageNode(
  stage: WorkflowStage,
  item: PrContentItem,
  subtitle: String,
  onClick: () -> Unit,
) {
  val isActive = item.currentStage == stage
  val isCompleted = stage in item.completedStages && !isActive

  val containerColor by animateColorAsState(
    targetValue = when {
      isActive -> MaterialTheme.colorScheme.primaryContainer
      isCompleted -> WorkflowColors.SuccessBg
      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    },
    label = "nodeColor",
  )

  val borderColor = when {
    isActive -> MaterialTheme.colorScheme.primary
    isCompleted -> WorkflowColors.SuccessGreen.copy(alpha = 0.6f)
    else -> MaterialTheme.colorScheme.outlineVariant
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .minimumInteractiveComponentSize()
      .clip(MaterialTheme.shapes.medium)
      .clickable(onClick = onClick)
      .testTag("flowchart_node_${stage.name.lowercase()}"),
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(
            when {
              isActive -> MaterialTheme.colorScheme.primary
              isCompleted -> WorkflowColors.SuccessGreen
              else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            },
          ),
        contentAlignment = Alignment.Center,
      ) {
        if (isCompleted) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Tahap selesai",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        } else {
          Text(
            text = stage.stepNumber,
            style = MaterialTheme.typography.labelLarge,
            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stage.title,
          style = MaterialTheme.typography.titleMedium,
          color = if (isCompleted) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = if (isCompleted) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (isActive) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = "AKTIF",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun FlowDecisionWithSideBranch(
  question: String,
  forwardLabel: String,
  branchLabel: String,
  branchStage: WorkflowStage,
  branchCount: Int,
  loopTargetLabel: String,
  item: PrContentItem,
  onSelectBranch: () -> Unit,
  isNegativeBranchRose: Boolean = false,
) {
  val isBranchActive = item.currentStage == branchStage
  val branchAccent = if (isNegativeBranchRose) WorkflowColors.DangerRose else WorkflowColors.RevisionAmber
  val branchBg = if (isBranchActive) {
    branchAccent.copy(alpha = 0.18f)
  } else {
    branchAccent.copy(alpha = 0.08f)
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    FlowArrowDown(color = MaterialTheme.colorScheme.outline, heightDp = 16)

    // Decision Diamond-styled Pill
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.CallSplit,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = question,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Two paths: Forward (left) & Revision Loop (right)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Forward Path Indicator
      Column(
        modifier = Modifier.weight(0.9f),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = WorkflowColors.SuccessBg,
          border = BorderStroke(1.dp, WorkflowColors.SuccessGreen.copy(alpha = 0.4f)),
        ) {
          Text(
            text = "↓ $forwardLabel",
            style = MaterialTheme.typography.labelMedium,
            color = WorkflowColors.SuccessGreen,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        FlowArrowDown(color = WorkflowColors.SuccessGreen, heightDp = 18)
      }

      // Revision Side Branch Card
      Surface(
        modifier = Modifier
          .weight(1.3f)
          .minimumInteractiveComponentSize()
          .clip(MaterialTheme.shapes.medium)
          .clickable(onClick = onSelectBranch)
          .testTag("flowchart_branch_${branchStage.name.lowercase()}"),
        shape = MaterialTheme.shapes.medium,
        color = branchBg,
        border = BorderStroke(if (isBranchActive) 2.dp else 1.dp, branchAccent.copy(alpha = if (isBranchActive) 1f else 0.55f)),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "$branchLabel → ${branchStage.title}",
              style = MaterialTheme.typography.labelLarge,
              color = branchAccent,
              modifier = Modifier.weight(1f),
            )
            if (branchCount > 0) {
              Surface(
                shape = RoundedCornerShape(50),
                color = branchAccent,
              ) {
                Text(
                  text = "${branchCount}x",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Replay,
              contentDescription = null,
              tint = branchAccent,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = loopTargetLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FlowEndDecisionSection(
  item: PrContentItem,
  onSelectRiset: () -> Unit,
  onSelectSelesai: () -> Unit,
) {
  val isDone = item.currentStage == WorkflowStage.SELESAI

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    FlowArrowDown(color = MaterialTheme.colorScheme.outline, heightDp = 16)

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.CallSplit,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Lanjut bikin konten lain?",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .clip(MaterialTheme.shapes.medium)
          .clickable(onClick = onSelectRiset),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Autorenew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Column {
            Text(
              text = "Ya — Konten Baru",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Ke Riset Audiens",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Surface(
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .clip(MaterialTheme.shapes.medium)
          .clickable(onClick = onSelectSelesai)
          .testTag("flowchart_node_selesai"),
        shape = MaterialTheme.shapes.medium,
        color = if (isDone) WorkflowColors.SuccessBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
          if (isDone) 2.dp else 1.dp,
          if (isDone) WorkflowColors.SuccessGreen else MaterialTheme.colorScheme.outlineVariant,
        ),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Flag,
            contentDescription = null,
            tint = WorkflowColors.SuccessGreen,
            modifier = Modifier.size(18.dp),
          )
          Column {
            Text(
              text = "Tidak — Selesai",
              style = MaterialTheme.typography.labelLarge,
              color = WorkflowColors.SuccessGreen,
            )
            Text(
              text = if (isDone) "Status Aktif" else "Tutup alur",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FlowArrowDown(
  color: Color,
  heightDp: Int = 20,
  dashed: Boolean = false,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(heightDp.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(
      modifier = Modifier
        .width(20.dp)
        .height(heightDp.dp),
    ) {
      val cx = size.width / 2f
      val startY = 0f
      val endY = size.height - 4f
      drawLine(
        color = color,
        start = Offset(cx, startY),
        end = Offset(cx, endY),
        strokeWidth = 3f,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 4f)) else null,
      )
      val headPath = Path().apply {
        moveTo(cx, size.height)
        lineTo(cx - 6f, endY - 5f)
        lineTo(cx + 6f, endY - 5f)
        close()
      }
      drawPath(path = headPath, color = color)
    }
  }
}
