package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PrContentItem
import com.example.model.PrReferenceOptions
import com.example.model.WorkflowStage
import com.example.ui.theme.WorkflowColors
import com.example.viewmodel.PrWorkspaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage6ProduksiKonten(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (item.productionRevisionCount > 0 || item.engagementRevisionCount > 0) {
      val totalProdRevs = item.productionRevisionCount + item.engagementRevisionCount
      RevisionCounterBanner(
        count = totalProdRevs,
        label = "Catatan revisi produksi / optimasi tercatat: ${totalProdRevs}x",
      )
    }

    Text(
      text = "Status Produksi",
      style = MaterialTheme.typography.titleSmall,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      PrReferenceOptions.productionStatusOptions.forEach { status ->
        FilterChip(
          selected = item.productionStatus == status,
          onClick = { viewModel.updateActiveItem { it.copy(productionStatus = status) } },
          label = { Text(status) },
        )
      }
    }

    OutlinedTextField(
      value = item.draftLink,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(draftLink = value) } },
      label = { Text("Tautan Draf / File Produksi") },
      placeholder = { Text("https://drive.humas.id/...") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_draft_link"),
    )
    OutlinedTextField(
      value = item.productionNotes,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(productionNotes = value) } },
      label = { Text("Catatan Kurasi & Penyuntingan") },
      minLines = 3,
      modifier = Modifier.fillMaxWidth(),
    )

    DecisionBranchCard(
      question = "Keputusan Tahap 6: Hasil Konten?",
      description = "Evaluasi kualitas visual, akurasi informasi humas, dan kesesuaian brief sebelum publikasi.",
      positiveLabel = "Layak — Lanjut ke Publikasi Konten",
      negativeLabel = "Tidak Layak — Revisi Produksi",
      positiveIsTeal = true,
      negativeIsAmber = false,
      onPositive = { viewModel.chooseProductionFeasible() },
      onNegative = { viewModel.chooseProductionNotFeasible() },
      positiveTestTag = "decision_production_feasible",
      negativeTestTag = "decision_production_not_feasible",
    )

    OutlinedButton(
      onClick = { viewModel.navigateToStage(WorkflowStage.JADWAL_TAKE) },
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(6.dp))
      Text("Kembali ke Jadwal Take")
    }
  }
}

@Composable
fun Stage6BranchRevisiProduksi(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  var note by remember(item.id, item.productionRevisionCount) {
    mutableStateOf(item.pendingProductionRevisionNote)
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    RevisionCounterBanner(
      count = item.productionRevisionCount,
      label = "Cabang Revisi Produksi aktif • Revisi produksi: ${item.productionRevisionCount}x",
    )

    OutlinedTextField(
      value = note,
      onValueChange = {
        note = it
        viewModel.updateActiveItem { curr -> curr.copy(pendingProductionRevisionNote = it) }
      },
      label = { Text("Catatan Perbaikan Produksi") },
      placeholder = { Text("Jelaskan koreksi audio, visual, subtitle, atau akurasi data...") },
      minLines = 3,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_revisi_produksi_note"),
    )

    Button(
      onClick = { viewModel.completeProductionRevision(note) },
      colors = ButtonDefaults.buttonColors(containerColor = WorkflowColors.DangerRose),
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("btn_submit_production_revision"),
    ) {
      Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("Simpan Revisi (+1) & Kembali ke Produksi Konten")
    }
  }
}

@Composable
fun Stage7PublikasiKonten(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (item.isPublished) {
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = WorkflowColors.SuccessBg,
        border = BorderStroke(1.dp, WorkflowColors.SuccessGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Rounded.Verified, contentDescription = null, tint = WorkflowColors.SuccessGreen)
          Text(
            text = "Status: Sudah Dipublikasikan (${item.publishDateTime.ifBlank { "Terjadwal" }})",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF065F46),
          )
        }
      }
    }

    OutlinedTextField(
      value = item.publishDateTime,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(publishDateTime = value) } },
      label = { Text("Jadwal Tanggal & Jam Publikasi") },
      placeholder = { Text("Contoh: 06 Des 2026, 11:30 WIB") },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_publish_datetime"),
    )
    OutlinedTextField(
      value = item.publishChannel,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(publishChannel = value) } },
      label = { Text("Kanal Publikasi Resmi") },
      placeholder = { Text("Instagram, TikTok, Portal Humas, LinkedIn") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.publishCaption,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(publishCaption = value) } },
      label = { Text("Caption & Tagar Publikasi") },
      minLines = 3,
      modifier = Modifier.fillMaxWidth(),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = { viewModel.navigateToStage(WorkflowStage.PRODUKSI_KONTEN) },
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Produksi")
      }
      Button(
        onClick = { viewModel.markPublishedAndProceed() },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("btn_mark_published"),
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Tandai Terbit & Evaluasi Respon")
      }
    }
  }
}

@Composable
fun Stage8EvaluasiEngagement(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OutlinedTextField(
      value = item.metricReach,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(metricReach = value) } },
      label = { Text("Jangkauan / Impresi (Reach)") },
      placeholder = { Text("Contoh: 25.400 impresi") },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_metric_reach"),
    )
    OutlinedTextField(
      value = item.metricInteractions,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(metricInteractions = value) } },
      label = { Text("Likes / Komentar / Bagikan") },
      placeholder = { Text("Contoh: 1.820 likes • 145 komentar • 310 share") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.metricSavesCtr,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(metricSavesCtr = value) } },
      label = { Text("Simpan (Saves) / CTR") },
      placeholder = { Text("Contoh: 640 simpan • CTR 4,2%") },
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.engagementSummary,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(engagementSummary = value) } },
      label = { Text("Analisis Sentimen & Komentar Publik") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )

    DecisionBranchCard(
      question = "Keputusan Tahap 8: Respon publik (engagement) bagus?",
      description = "Jika \"Ya\", lanjutkan ke Evaluasi & Laporan Hasil. Jika \"Tidak\", catat optimasi dan kembalikan ke Tahap 6 (Produksi Konten).",
      positiveLabel = "Ya — Lanjut ke Evaluasi & Laporan",
      negativeLabel = "Tidak — Revisi ke Produksi Konten",
      positiveIsTeal = true,
      negativeIsAmber = false,
      onPositive = { viewModel.chooseEngagementGood() },
      onNegative = { viewModel.chooseEngagementPoor() },
      positiveTestTag = "decision_engagement_good",
      negativeTestTag = "decision_engagement_poor",
    )

    OutlinedButton(
      onClick = { viewModel.navigateToStage(WorkflowStage.PUBLIKASI_KONTEN) },
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(6.dp))
      Text("Kembali ke Publikasi")
    }
  }
}

@Composable
fun Stage8BranchRevisiEngagement(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  var note by remember(item.id, item.engagementRevisionCount) {
    mutableStateOf(item.pendingEngagementRevisionNote)
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    RevisionCounterBanner(
      count = item.engagementRevisionCount,
      label = "Cabang Optimasi Respon Publik • Revisi optimasi: ${item.engagementRevisionCount}x",
    )

    OutlinedTextField(
      value = note,
      onValueChange = {
        note = it
        viewModel.updateActiveItem { curr -> curr.copy(pendingEngagementRevisionNote = it) }
      },
      label = { Text("Catatan Optimasi / Pengemasan Ulang Konten") },
      placeholder = { Text("Misal: Ubah thumbnail, potong durasi intro, atau perjelas CTA komentar...") },
      minLines = 3,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_revisi_engagement_note"),
    )

    Button(
      onClick = { viewModel.completeEngagementRevision(note) },
      colors = ButtonDefaults.buttonColors(containerColor = WorkflowColors.DangerRose),
      modifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("btn_submit_engagement_revision"),
    ) {
      Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("Simpan Optimasi (+1) & Kembali ke Produksi Konten")
    }
  }
}

@Composable
fun Stage9EvaluasiLaporan(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OutlinedTextField(
      value = item.keyLearnings,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(keyLearnings = value) } },
      label = { Text("Pembelajaran Utama (Key Learnings)") },
      minLines = 2,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_key_learnings"),
    )
    OutlinedTextField(
      value = item.performanceTakeaway,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(performanceTakeaway = value) } },
      label = { Text("Ringkasan Capaian Performa & KPI") },
      minLines = 2,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
      value = item.reportNotes,
      onValueChange = { value -> viewModel.updateActiveItem { it.copy(reportNotes = value) } },
      label = { Text("Catatan Laporan Akhir Program Kehumasan") },
      minLines = 3,
      modifier = Modifier.fillMaxWidth(),
    )

    DecisionBranchCard(
      question = "Keputusan Tahap 9: Lanjut bikin konten lain?",
      description = "Pilih \"Ya\" untuk otomatis membuat konten baru dengan konteks kampanye ini dan kembali ke Riset Audiens, atau \"Tidak\" untuk menyelesaikan alur kerja.",
      positiveLabel = "Ya — Buat Konten Lain (ke Riset Audiens)",
      negativeLabel = "Tidak — Tandai Alur Selesai",
      positiveIsTeal = false,
      negativeIsAmber = true,
      onPositive = { viewModel.chooseContinueCreateNext() },
      onNegative = { viewModel.chooseFinishWorkflow() },
      positiveTestTag = "decision_continue_yes",
      negativeTestTag = "decision_continue_finish",
    )
  }
}

@Composable
fun StageSelesaiSummary(
  item: PrContentItem,
  viewModel: PrWorkspaceViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Surface(
      shape = MaterialTheme.shapes.large,
      color = WorkflowColors.SuccessBg,
      border = BorderStroke(1.5.dp, WorkflowColors.SuccessGreen),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = WorkflowColors.SuccessGreen,
            modifier = Modifier.size(28.dp),
          )
          Column {
            Text(
              text = "Alur Konten Kehumasan Selesai",
              style = MaterialTheme.typography.titleLarge,
              color = Color(0xFF065F46),
            )
            Text(
              text = item.campaignName,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF047857),
            )
          }
        }

        HorizontalDivider(color = WorkflowColors.SuccessGreen.copy(alpha = 0.25f))

        SummaryRow("Judul Konten", item.title)
        SummaryRow("Format & Kanal", "${item.contentFormat} • ${item.targetPlatform}")
        SummaryRow("Jadwal Publikasi", item.publishDateTime.ifBlank { "-" })
        SummaryRow("Capaian Engagement", item.metricReach.ifBlank { item.performanceTakeaway.ifBlank { "Tercatat" } })
        SummaryRow("Total Siklus Revisi", "${item.totalRevisionCount}x revisi")
        if (item.keyLearnings.isNotBlank()) {
          SummaryRow("Pembelajaran Utama", item.keyLearnings)
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = { viewModel.navigateToStage(WorkflowStage.EVALUASI_LAPORAN) },
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text("Tinjau Laporan")
      }
      Button(
        onClick = { viewModel.chooseContinueCreateNext() },
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("btn_start_next_from_summary"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Buat Konten Kampanye Berikutnya")
      }
    }
  }
}

@Composable
private fun SummaryRow(label: String, value: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = Color(0xFF047857),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = Color(0xFF064E3B),
      fontWeight = FontWeight.Medium,
    )
  }
}
