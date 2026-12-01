package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PrWorkspaceRepository
import com.example.data.PrWorkspaceSnapshot
import com.example.model.ContinueDecision
import com.example.model.EngagementDecision
import com.example.model.OutlineDecision
import com.example.model.PrContentItem
import com.example.model.ProductionDecision
import com.example.model.RevisionEntry
import com.example.model.WorkflowStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WorkspaceViewMode {
  STAGE_EDITOR,
  FLOWCHART_MAP,
}

data class PrWorkspaceUiState(
  val items: List<PrContentItem> = emptyList(),
  val activeItemId: String = "",
  val viewMode: WorkspaceViewMode = WorkspaceViewMode.STAGE_EDITOR,
  val isLoading: Boolean = true,
  val statusBannerMessage: String? = null,
) {
  val activeItem: PrContentItem?
    get() = items.firstOrNull { it.id == activeItemId } ?: items.firstOrNull()
}

class PrWorkspaceViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = PrWorkspaceRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(PrWorkspaceUiState())
  val uiState: StateFlow<PrWorkspaceUiState> = _uiState.asStateFlow()

  private val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

  init {
    viewModelScope.launch {
      val snapshot = repository.loadWorkspace()
      _uiState.update {
        it.copy(
          items = snapshot.items,
          activeItemId = snapshot.activeItemId,
          isLoading = false,
        )
      }
    }
  }

  private fun nowFormatted(): String = dateFormatter.format(Date())

  private fun persistCurrentState() {
    val state = _uiState.value
    if (state.items.isEmpty()) return
    val snapshot = PrWorkspaceSnapshot(
      items = state.items,
      activeItemId = state.activeItemId,
    )
    viewModelScope.launch {
      repository.saveWorkspace(snapshot)
    }
  }

  fun setViewMode(mode: WorkspaceViewMode) {
    _uiState.update { it.copy(viewMode = mode) }
  }

  fun selectContentItem(itemId: String) {
    _uiState.update { it.copy(activeItemId = itemId) }
    persistCurrentState()
  }

  fun createNewContentItem(
    title: String,
    campaignName: String,
    seedFromActive: Boolean = false,
  ) {
    val active = _uiState.value.activeItem
    val newId = "pr_${System.currentTimeMillis()}"
    val newItem = if (seedFromActive && active != null) {
      PrContentItem(
        id = newId,
        title = title.ifBlank { "Konten Lanjutan: ${active.campaignName}" },
        campaignName = campaignName.ifBlank { active.campaignName },
        currentStage = WorkflowStage.RISET_AUDIENS,
        updatedAt = nowFormatted(),
        audienceSegment = active.audienceSegment,
        demographics = active.demographics,
        selectedGoals = active.selectedGoals,
        keyMessages = active.keyMessages,
        targetPlatform = active.targetPlatform,
      )
    } else {
      PrContentItem(
        id = newId,
        title = title.ifBlank { "Konten Kehumasan Baru" },
        campaignName = campaignName.ifBlank { "Program Kehumasan 2026" },
        currentStage = WorkflowStage.RISET_AUDIENS,
        updatedAt = nowFormatted(),
      )
    }

    _uiState.update { state ->
      state.copy(
        items = listOf(newItem) + state.items,
        activeItemId = newItem.id,
        viewMode = WorkspaceViewMode.STAGE_EDITOR,
        statusBannerMessage = "Konten baru \"${newItem.title}\" dibuat pada Tahap 1.",
      )
    }
    persistCurrentState()
  }

  fun deleteContentItem(itemId: String) {
    val currentItems = _uiState.value.items
    if (currentItems.size <= 1) {
      _uiState.update {
        it.copy(statusBannerMessage = "Minimal harus ada 1 item konten di workspace.")
      }
      return
    }
    val remaining = currentItems.filterNot { it.id == itemId }
    val nextActiveId = if (_uiState.value.activeItemId == itemId) {
      remaining.first().id
    } else {
      _uiState.value.activeItemId
    }
    _uiState.update {
      it.copy(
        items = remaining,
        activeItemId = nextActiveId,
        statusBannerMessage = "Item konten dihapus dari pipeline.",
      )
    }
    persistCurrentState()
  }

  fun updateActiveItem(transform: (PrContentItem) -> PrContentItem) {
    val targetId = _uiState.value.activeItem?.id ?: return
    _uiState.update { state ->
      val updatedList = state.items.map { item ->
        if (item.id == targetId) {
          transform(item).copy(updatedAt = nowFormatted())
        } else {
          item
        }
      }
      state.copy(items = updatedList)
    }
    persistCurrentState()
  }

  fun navigateToStage(stage: WorkflowStage) {
    updateActiveItem { item ->
      item.copy(currentStage = stage)
    }
  }

  fun advanceFromSimpleStage(current: WorkflowStage, next: WorkflowStage) {
    updateActiveItem { item ->
      item.copy(
        currentStage = next,
        completedStages = item.completedStages + current,
      )
    }
  }

  // Stage 4 Decision: Apakah Perlu Revisi? (Ya / Tidak)
  fun chooseOutlineRevision() {
    updateActiveItem { item ->
      item.copy(
        outlineDecision = OutlineDecision.YA_REVISI,
        currentStage = WorkflowStage.REVISI_OUTLINE,
      )
    }
  }

  fun chooseOutlineApprove() {
    updateActiveItem { item ->
      item.copy(
        outlineDecision = OutlineDecision.TIDAK_LANJUT,
        completedStages = item.completedStages + WorkflowStage.OUTLINE_CONTENT,
        currentStage = WorkflowStage.JADWAL_TAKE,
      )
    }
  }

  fun completeOutlineRevision(revisionNote: String) {
    val cleanNote = revisionNote.ifBlank { "Penyesuaian hook, poin utama, atau CTA pada outline." }
    updateActiveItem { item ->
      val entry = RevisionEntry(
        id = "rev_${System.currentTimeMillis()}",
        stageLabel = "Revisi Outline",
        note = cleanNote,
        timestamp = nowFormatted(),
      )
      item.copy(
        outlineRevisionCount = item.outlineRevisionCount + 1,
        pendingOutlineRevisionNote = "",
        revisionHistory = listOf(entry) + item.revisionHistory,
        currentStage = WorkflowStage.OUTLINE_CONTENT,
      )
    }
    _uiState.update {
      it.copy(statusBannerMessage = "Revisi Outline dicatat. Kembali ke Tahap 4 (Outline Content).")
    }
  }

  // Stage 6 Decision: Hasil konten (Layak / Tidak Layak)
  fun chooseProductionNotFeasible() {
    updateActiveItem { item ->
      item.copy(
        productionDecision = ProductionDecision.TIDAK_LAYAK,
        currentStage = WorkflowStage.REVISI_PRODUKSI,
      )
    }
  }

  fun chooseProductionFeasible() {
    updateActiveItem { item ->
      item.copy(
        productionDecision = ProductionDecision.LAYAK,
        productionStatus = "Final Disetujui",
        completedStages = item.completedStages + WorkflowStage.PRODUKSI_KONTEN,
        currentStage = WorkflowStage.PUBLIKASI_KONTEN,
      )
    }
  }

  fun completeProductionRevision(revisionNote: String) {
    val cleanNote = revisionNote.ifBlank { "Perbaikan kualitas visual, audio, atau kesesuaian brief PR." }
    updateActiveItem { item ->
      val entry = RevisionEntry(
        id = "rev_${System.currentTimeMillis()}",
        stageLabel = "Revisi Produksi",
        note = cleanNote,
        timestamp = nowFormatted(),
      )
      item.copy(
        productionRevisionCount = item.productionRevisionCount + 1,
        pendingProductionRevisionNote = "",
        productionStatus = "Dalam Proses",
        revisionHistory = listOf(entry) + item.revisionHistory,
        currentStage = WorkflowStage.PRODUKSI_KONTEN,
      )
    }
    _uiState.update {
      it.copy(statusBannerMessage = "Revisi Produksi tersimpan. Kembali ke Tahap 6 (Produksi Konten).")
    }
  }

  // Stage 7: Publikasi Konten
  fun markPublishedAndProceed() {
    updateActiveItem { item ->
      item.copy(
        isPublished = true,
        completedStages = item.completedStages + WorkflowStage.PUBLIKASI_KONTEN,
        currentStage = WorkflowStage.EVALUASI_ENGAGEMENT,
      )
    }
  }

  // Stage 8 Decision: Respon publik (engagement) bagus? (Ya / Tidak)
  fun chooseEngagementPoor() {
    updateActiveItem { item ->
      item.copy(
        engagementDecision = EngagementDecision.TIDAK_BAGUS,
        currentStage = WorkflowStage.REVISI_KONTEN_ENGAGEMENT,
      )
    }
  }

  fun chooseEngagementGood() {
    updateActiveItem { item ->
      item.copy(
        engagementDecision = EngagementDecision.YA_BAGUS,
        completedStages = item.completedStages + WorkflowStage.EVALUASI_ENGAGEMENT,
        currentStage = WorkflowStage.EVALUASI_LAPORAN,
      )
    }
  }

  fun completeEngagementRevision(optimizationNote: String) {
    val cleanNote = optimizationNote.ifBlank { "Optimasi ulang hook pembuka, visual, atau format konten." }
    updateActiveItem { item ->
      val entry = RevisionEntry(
        id = "rev_${System.currentTimeMillis()}",
        stageLabel = "Revisi Optimasi (Respon Publik)",
        note = cleanNote,
        timestamp = nowFormatted(),
      )
      item.copy(
        engagementRevisionCount = item.engagementRevisionCount + 1,
        pendingEngagementRevisionNote = "",
        productionStatus = "Dalam Proses",
        revisionHistory = listOf(entry) + item.revisionHistory,
        currentStage = WorkflowStage.PRODUKSI_KONTEN,
      )
    }
    _uiState.update {
      it.copy(statusBannerMessage = "Catatan optimasi dicatat. Alur kembali ke Tahap 6 (Produksi Konten).")
    }
  }

  // Stage 9 Decision: Lanjut bikin konten lain? (Ya / Tidak)
  fun chooseContinueCreateNext() {
    val current = _uiState.value.activeItem ?: return
    val completedCurrent = current.copy(
      continueDecision = ContinueDecision.YA_LANJUT,
      completedStages = current.completedStages + WorkflowStage.EVALUASI_LAPORAN,
      updatedAt = nowFormatted(),
    )
    val nextSequence = _uiState.value.items.size + 1
    val nextItem = PrContentItem(
      id = "pr_${System.currentTimeMillis()}",
      title = "Konten Seri #$nextSequence — ${current.campaignName}",
      campaignName = current.campaignName,
      currentStage = WorkflowStage.RISET_AUDIENS,
      updatedAt = nowFormatted(),
      audienceSegment = current.audienceSegment,
      demographics = current.demographics,
      painPoints = current.painPoints,
      selectedGoals = current.selectedGoals,
      keyMessages = current.keyMessages,
      targetPlatform = current.targetPlatform,
    )

    _uiState.update { state ->
      val updatedExisting = state.items.map { if (it.id == current.id) completedCurrent else it }
      state.copy(
        items = listOf(nextItem) + updatedExisting,
        activeItemId = nextItem.id,
        viewMode = WorkspaceViewMode.STAGE_EDITOR,
        statusBannerMessage = "Konten baru dibuat dengan konteks kampanye yang sama & diarahkan ke Tahap 1.",
      )
    }
    persistCurrentState()
  }

  fun chooseFinishWorkflow() {
    updateActiveItem { item ->
      item.copy(
        continueDecision = ContinueDecision.TIDAK_SELESAI,
        completedStages = item.completedStages + WorkflowStage.EVALUASI_LAPORAN + WorkflowStage.SELESAI,
        currentStage = WorkflowStage.SELESAI,
      )
    }
    _uiState.update {
      it.copy(statusBannerMessage = "Alur kerja konten ditandai Selesai.")
    }
  }

  fun toggleGoal(goal: String) {
    updateActiveItem { item ->
      val nextGoals = if (goal in item.selectedGoals) {
        item.selectedGoals - goal
      } else {
        item.selectedGoals + goal
      }
      item.copy(selectedGoals = nextGoals)
    }
  }

  fun toggleChecklistItem(checklistId: String) {
    updateActiveItem { item ->
      item.copy(
        productionChecklist = item.productionChecklist.map { chk ->
          if (chk.id == checklistId) chk.copy(isChecked = !chk.isChecked) else chk
        }
      )
    }
  }

  fun exportWorkspaceJson(): String {
    val state = _uiState.value
    return repository.serializeWorkspaceToJson(
      PrWorkspaceSnapshot(
        items = state.items,
        activeItemId = state.activeItemId,
      )
    )
  }

  fun resetAllData() {
    viewModelScope.launch {
      val snapshot = repository.resetToDefault()
      _uiState.update {
        it.copy(
          items = snapshot.items,
          activeItemId = snapshot.activeItemId,
          viewMode = WorkspaceViewMode.STAGE_EDITOR,
          statusBannerMessage = "Data workspace dikembalikan ke contoh kampanye awal.",
        )
      }
    }
  }

  fun clearBannerMessage() {
    _uiState.update { it.copy(statusBannerMessage = null) }
  }
}
