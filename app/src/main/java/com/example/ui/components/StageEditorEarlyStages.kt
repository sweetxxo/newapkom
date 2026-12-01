package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PrContentItem
import com.example.model.PrReferenceOptions
import com.example.model.WorkflowStage
import com.example.ui.theme.WorkflowColors
import com.example.viewmodel.PrWorkspaceViewModel

@Composable
fun Stage1RisetAudiens(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OutlinedTextField(
      value = item.audienceSegment,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(audienceSegment = value) } },
      label = { Text("Segmen Audiens Target") },
      placeholder = { Text("Contoh: Mahasiswa baru, media lokal, masyarakat umum") },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_audience_segment"),
    )
    OutlinedTextField(
      value = item.demographics,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(demographics = value) } },
      label = { Text("Demografi & Perilaku Media") },
      placeholder = { Text("Usia, domisili, jam aktif kanal digital") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.painPoints,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(painPoints = value) } },
      label = { Text("Pain Points / Kebutuhan Informasi") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.audienceInsights,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(audienceInsights = value) } },
      label = { Text("Wawasan Utama (Audience Insights)") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )

    StageNavFooter(
      backLabel = null,
      onBack = null,
      nextLabel = "Lanjut ke Tujuan Kampanye",
      onNext = {
        viewModel.advanceFromSimpleStage(
          WorkflowStage.RISET_AUDIENS,
          WorkflowStage.TUJUAN_KAMPANYE,
        )
      },
      nextTestTag = "btn_next_to_stage_2",
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage2TujuanKampanye(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      text = "Pilih Tujuan Program Kehumasan",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PrReferenceOptions.campaignGoalOptions.forEach { goal ->
        val selected = goal in item.selectedGoals
        FilterChip(
          selected = selected,
          onClick = { viewModel.toggleGoal(goal) },
          label = { Text(goal) },
          modifier = Modifier.testTag("goal_chip_${goal.lowercase().replace(" ", "_")}"),
        )
      }
    }

    OutlinedTextField(
      value = item.keyMessages,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(keyMessages = value) } },
      label = { Text("Pesan Kunci Kehumasan (Key Messages)") },
      placeholder = { Text("Inti pesan resmi lembaga yang wajib tersampaikan") },
      minLines = 3,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_key_messages"),
    )

    StageNavFooter(
      backLabel = "Riset Audiens",
      onBack = { viewModel.navigateToStage(WorkflowStage.RISET_AUDIENS) },
      nextLabel = "Lanjut ke Analisis Content",
      onNext = {
        viewModel.advanceFromSimpleStage(
          WorkflowStage.TUJUAN_KAMPANYE,
          WorkflowStage.ANALISIS_CONTENT,
        )
      },
      nextTestTag = "btn_next_to_stage_3",
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage3AnalisisContent(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OutlinedTextField(
      value = item.contentAngle,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(contentAngle = value) } },
      label = { Text("Sudut Pandang Konten (Content Angle)") },
      placeholder = { Text("Contoh: Storytelling di balik layar atau edukasi cepat 45 detik") },
      minLines = 2,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_content_angle"),
    )

    Text(
      text = "Format Konten",
      style = MaterialTheme.typography.titleSmall,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      PrReferenceOptions.contentFormatOptions.forEach { fmt ->
        FilterChip(
          selected = item.contentFormat == fmt,
          onClick = { viewModel.updateActiveItem { it.copy(contentFormat = fmt) } },
          label = { Text(fmt) },
        )
      }
    }

    Text(
      text = "Platform Target",
      style = MaterialTheme.typography.titleSmall,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      PrReferenceOptions.platformOptions.forEach { platform ->
        FilterChip(
          selected = item.targetPlatform == platform,
          onClick = { viewModel.updateActiveItem { it.copy(targetPlatform = platform) } },
          label = { Text(platform) },
        )
      }
    }

    OutlinedTextField(
      value = item.competitorTrendNotes,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(competitorTrendNotes = value) } },
      label = { Text("Catatan Tren & Referensi Kompetitor") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )

    StageNavFooter(
      backLabel = "Tujuan Kampanye",
      onBack = { viewModel.navigateToStage(WorkflowStage.TUJUAN_KAMPANYE) },
      nextLabel = "Lanjut ke Outline Content",
      onNext = {
        viewModel.advanceFromSimpleStage(
          WorkflowStage.ANALISIS_CONTENT,
          WorkflowStage.OUTLINE_CONTENT,
        )
      },
      nextTestTag = "btn_next_to_stage_4",
    )
  }
}

@Composable
fun Stage4OutlineContent(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (item.outlineRevisionCount > 0) {
      RevisionCounterBanner(
        count = item.outlineRevisionCount,
        label = "Outline telah direvisi sebanyak ${item.outlineRevisionCount} kali.",
      )
    }

    OutlinedTextField(
      value = item.outlineHook,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(outlineHook = value) } },
      label = { Text("Hook Pembuka (3 Detik Pertama / Lead)") },
      minLines = 2,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_outline_hook"),
    )
    OutlinedTextField(
      value = item.outlineKeyPoints,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(outlineKeyPoints = value) } },
      label = { Text("Poin Utama Konten") },
      minLines = 3,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.outlineCta,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(outlineCta = value) } },
      label = { Text("Call to Action (CTA)") },
      modifier = Modifier.fillMaxWidth(),
    )

    DecisionBranchCard(
      question = "Keputusan Tahap 4: Apakah Perlu Revisi?",
      description = "Pilih \"Ya\" untuk masuk ke cabang Revisi Outline (menambah hitungan revisi), atau \"Tidak\" untuk melanjutkan ke penentuan jadwal take konten.",
      positiveLabel = "Tidak — Lanjut Jadwal Take",
      negativeLabel = "Ya — Perlu Revisi Outline",
      positiveIsTeal = true,
      negativeIsAmber = true,
      onPositive = { viewModel.chooseOutlineApprove() },
      onNegative = { viewModel.chooseOutlineRevision() },
      positiveTestTag = "decision_outline_approve",
      negativeTestTag = "decision_outline_revise",
    )

    OutlinedButton(
      onClick = { viewModel.navigateToStage(WorkflowStage.ANALISIS_CONTENT) },
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(6.dp))
      Text("Kembali ke Analisis Content")
    }
  }
}

@Composable
fun Stage4BranchRevisiOutline(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  var note by remember(item.id, item.outlineRevisionCount) {
    mutableStateOf(item.pendingOutlineRevisionNote)
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    RevisionCounterBanner(
      count = item.outlineRevisionCount,
      label = "Cabang Revisi Outline aktif • Revisi tercatat saat ini: ${item.outlineRevisionCount}x",
    )

    OutlinedTextField(
      value = note,
      onValueChange = {
        note = it
        viewModel.updateActiveItem { curr -> curr.copy(pendingOutlineRevisionNote = it) }
      },
      label = { Text("Catatan Revisi Outline") },
      placeholder = { Text("Tuliskan bagian hook, narasi, atau CTA yang perlu diperbaiki...") },
      minLines = 3,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_revisi_outline_note"),
    )

    Button(
      onClick = { viewModel.completeOutlineRevision(note) },
      colors = ButtonDefaults.buttonColors(containerColor = WorkflowColors.RevisionAmber),
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("btn_submit_outline_revision"),
    ) {
      Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("Simpan Revisi (+1) & Kembali ke Outline Content")
    }
  }
}

@Composable
fun Stage5JadwalTake(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OutlinedTextField(
      value = item.shootDateTime,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(shootDateTime = value) } },
      label = { Text("Tanggal & Waktu Take Konten") },
      placeholder = { Text("Contoh: 05 Des 2026, 09:30 WIB") },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_shoot_datetime"),
    )
    OutlinedTextField(
      value = item.shootLocation,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(shootLocation = value) } },
      label = { Text("Lokasi Pengambilan Konten") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.shootPic,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(shootPic = value) } },
      label = { Text("PIC / Penanggung Jawab Produksi") },
      modifier = Modifier.fillMaxWidth(),
    )

    Text(
      text = "Checklist Kesiapan Produksi",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(6.dp)) {
        item.productionChecklist.forEach { chk ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(MaterialTheme.shapes.small)
              .clickable { viewModel.toggleChecklistItem(chk.id) }
              .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = chk.isChecked,
              onCheckedChange = { viewModel.toggleChecklistItem(chk.id) },
            )
            Text(
              text = chk.label,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    StageNavFooter(
      backLabel = "Outline Content",
      onBack = { viewModel.navigateToStage(WorkflowStage.OUTLINE_CONTENT) },
      nextLabel = "Lanjut ke Produksi Konten",
      onNext = {
        viewModel.advanceFromSimpleStage(
          WorkflowStage.JADWAL_TAKE,
          WorkflowStage.PRODUKSI_KONTEN,
        )
      },
      nextTestTag = "btn_next_to_stage_6",
    )
  }
}

@Composable
fun StageNavFooter(
  backLabel: String?,
  onBack: (() -> Unit)?,
  nextLabel: String,
  onNext: () -> Unit,
  nextTestTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (backLabel != null && onBack != null) {
      OutlinedButton(
        onClick = onBack,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(backLabel, maxLines = 1)
      }
    }
    Button(
      onClick = onNext,
      modifier = Modifier
        .weight(1f)
        .minimumInteractiveComponentSize()
        .testTag(nextTestTag),
    ) {
      Text(nextLabel, maxLines = 1)
      Spacer(Modifier.width(6.dp))
      Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
    }
  }
}

@Composable
fun RevisionCounterBanner(
  count: Int,
  label: String,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = WorkflowColors.RevisionBg,
    border = BorderStroke(1.dp, WorkflowColors.RevisionAmber.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Edit,
        contentDescription = null,
        tint = WorkflowColors.RevisionAmber,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = Color(0xFF78350F),
        modifier = Modifier.weight(1f),
      )
      Surface(
        shape = MaterialTheme.shapes.small,
        color = WorkflowColors.RevisionAmber,
      ) {
        Text(
          text = "${count}x",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
  }
}

@Composable
fun DecisionBranchCard(
  question: String,
  description: String,
  positiveLabel: String,
  negativeLabel: String,
  positiveIsTeal: Boolean = true,
  negativeIsAmber: Boolean = false,
  onPositive: () -> Unit,
  onNegative: () -> Unit,
  positiveTestTag: String,
  negativeTestTag: String,
) {
  val negativeColor = if (negativeIsAmber) WorkflowColors.RevisionAmber else WorkflowColors.DangerRose
  val positiveColor = if (positiveIsTeal) WorkflowColors.SuccessGreen else MaterialTheme.colorScheme.primary

  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = question,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onPositive,
          colors = ButtonDefaults.buttonColors(containerColor = positiveColor),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(positiveTestTag),
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(positiveLabel)
        }
        OutlinedButton(
          onClick = onNegative,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = negativeColor),
          border = BorderStroke(1.dp, negativeColor),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(negativeTestTag),
        ) {
          Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(negativeLabel)
        }
      }
    }
  }
}
