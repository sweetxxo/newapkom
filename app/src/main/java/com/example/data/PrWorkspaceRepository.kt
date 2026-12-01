package com.example.data

import android.content.Context
import com.example.model.ContinueDecision
import com.example.model.EngagementDecision
import com.example.model.OutlineDecision
import com.example.model.PrContentItem
import com.example.model.ProductionChecklistItem
import com.example.model.ProductionDecision
import com.example.model.RevisionEntry
import com.example.model.SamplePrData
import com.example.model.WorkflowStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class PrWorkspaceSnapshot(
  val items: List<PrContentItem>,
  val activeItemId: String,
)

class PrWorkspaceRepository(private val context: Context) {

  private val fileMutex = Mutex()

  private val storageFile: File
    get() = File(context.filesDir, "pr_workspace_data.json")

  suspend fun loadWorkspace(): PrWorkspaceSnapshot = fileMutex.withLock {
    withContext(Dispatchers.IO) {
      if (!storageFile.exists()) {
        val defaults = SamplePrData.createDefaultItems()
        val snapshot = PrWorkspaceSnapshot(defaults, defaults.first().id)
        saveWorkspaceInternal(snapshot)
        return@withContext snapshot
      }

      runCatching {
        val raw = storageFile.readText()
        val root = JSONObject(raw)
        val activeId = root.optString("activeItemId", "")
        val itemsJson = root.optJSONArray("items") ?: JSONArray()
        val items = buildList {
          for (i in 0 until itemsJson.length()) {
            add(parseItem(itemsJson.getJSONObject(i)))
          }
        }
        if (items.isEmpty()) {
          val defaults = SamplePrData.createDefaultItems()
          PrWorkspaceSnapshot(defaults, defaults.first().id)
        } else {
          val resolvedActiveId = if (items.any { it.id == activeId }) activeId else items.first().id
          PrWorkspaceSnapshot(items, resolvedActiveId)
        }
      }.getOrElse {
        val defaults = SamplePrData.createDefaultItems()
        val snapshot = PrWorkspaceSnapshot(defaults, defaults.first().id)
        saveWorkspaceInternal(snapshot)
        snapshot
      }
    }
  }

  suspend fun saveWorkspace(snapshot: PrWorkspaceSnapshot) = fileMutex.withLock {
    withContext(Dispatchers.IO) {
      saveWorkspaceInternal(snapshot)
    }
  }

  suspend fun resetToDefault(): PrWorkspaceSnapshot = fileMutex.withLock {
    withContext(Dispatchers.IO) {
      val defaults = SamplePrData.createDefaultItems()
      val snapshot = PrWorkspaceSnapshot(defaults, defaults.first().id)
      saveWorkspaceInternal(snapshot)
      snapshot
    }
  }

  fun serializeWorkspaceToJson(snapshot: PrWorkspaceSnapshot): String {
    val root = JSONObject()
    root.put("program", "Program Kehumasan: Penjadwalan Konten Optimal")
    root.put("activeItemId", snapshot.activeItemId)
    val array = JSONArray()
    snapshot.items.forEach { item ->
      array.put(itemToJson(item))
    }
    root.put("items", array)
    return root.toString(2)
  }

  private fun saveWorkspaceInternal(snapshot: PrWorkspaceSnapshot) {
    storageFile.writeText(serializeWorkspaceToJson(snapshot))
  }

  private fun itemToJson(item: PrContentItem): JSONObject {
    return JSONObject().apply {
      put("id", item.id)
      put("title", item.title)
      put("campaignName", item.campaignName)
      put("currentStage", item.currentStage.name)
      put("completedStages", JSONArray(item.completedStages.map { it.name }))
      put("updatedAt", item.updatedAt)

      put("audienceSegment", item.audienceSegment)
      put("demographics", item.demographics)
      put("painPoints", item.painPoints)
      put("audienceInsights", item.audienceInsights)

      put("selectedGoals", JSONArray(item.selectedGoals))
      put("keyMessages", item.keyMessages)

      put("contentAngle", item.contentAngle)
      put("contentFormat", item.contentFormat)
      put("targetPlatform", item.targetPlatform)
      put("competitorTrendNotes", item.competitorTrendNotes)

      put("outlineHook", item.outlineHook)
      put("outlineKeyPoints", item.outlineKeyPoints)
      put("outlineCta", item.outlineCta)
      put("outlineDecision", item.outlineDecision.name)
      put("pendingOutlineRevisionNote", item.pendingOutlineRevisionNote)
      put("outlineRevisionCount", item.outlineRevisionCount)

      put("shootDateTime", item.shootDateTime)
      put("shootLocation", item.shootLocation)
      put("shootPic", item.shootPic)
      put(
        "productionChecklist",
        JSONArray(
          item.productionChecklist.map { chk ->
            JSONObject().apply {
              put("id", chk.id)
              put("label", chk.label)
              put("isChecked", chk.isChecked)
            }
          }
        ),
      )

      put("productionStatus", item.productionStatus)
      put("draftLink", item.draftLink)
      put("productionNotes", item.productionNotes)
      put("productionDecision", item.productionDecision.name)
      put("pendingProductionRevisionNote", item.pendingProductionRevisionNote)
      put("productionRevisionCount", item.productionRevisionCount)

      put("publishDateTime", item.publishDateTime)
      put("publishChannel", item.publishChannel)
      put("publishCaption", item.publishCaption)
      put("isPublished", item.isPublished)

      put("metricReach", item.metricReach)
      put("metricInteractions", item.metricInteractions)
      put("metricSavesCtr", item.metricSavesCtr)
      put("engagementSummary", item.engagementSummary)
      put("engagementDecision", item.engagementDecision.name)
      put("pendingEngagementRevisionNote", item.pendingEngagementRevisionNote)
      put("engagementRevisionCount", item.engagementRevisionCount)

      put("keyLearnings", item.keyLearnings)
      put("performanceTakeaway", item.performanceTakeaway)
      put("reportNotes", item.reportNotes)
      put("continueDecision", item.continueDecision.name)

      put(
        "revisionHistory",
        JSONArray(
          item.revisionHistory.map { rev ->
            JSONObject().apply {
              put("id", rev.id)
              put("stageLabel", rev.stageLabel)
              put("note", rev.note)
              put("timestamp", rev.timestamp)
            }
          }
        ),
      )
    }
  }

  private fun parseItem(obj: JSONObject): PrContentItem {
    val stage = runCatching {
      WorkflowStage.valueOf(obj.optString("currentStage", WorkflowStage.RISET_AUDIENS.name))
    }.getOrDefault(WorkflowStage.RISET_AUDIENS)

    val completedArray = obj.optJSONArray("completedStages") ?: JSONArray()
    val completedStages = buildSet {
      for (i in 0 until completedArray.length()) {
        runCatching { WorkflowStage.valueOf(completedArray.getString(i)) }.getOrNull()?.let { add(it) }
      }
    }

    val goalsArray = obj.optJSONArray("selectedGoals") ?: JSONArray()
    val goals = buildList {
      for (i in 0 until goalsArray.length()) {
        add(goalsArray.getString(i))
      }
    }

    val checklistArray = obj.optJSONArray("productionChecklist")
    val checklist = if (checklistArray != null) {
      buildList {
        for (i in 0 until checklistArray.length()) {
          val chkObj = checklistArray.getJSONObject(i)
          add(
            ProductionChecklistItem(
              id = chkObj.optString("id", "chk_$i"),
              label = chkObj.optString("label", ""),
              isChecked = chkObj.optBoolean("isChecked", false),
            )
          )
        }
      }
    } else {
      com.example.model.defaultChecklist()
    }

    val revArray = obj.optJSONArray("revisionHistory") ?: JSONArray()
    val revisions = buildList {
      for (i in 0 until revArray.length()) {
        val revObj = revArray.getJSONObject(i)
        add(
          RevisionEntry(
            id = revObj.optString("id", "rev_$i"),
            stageLabel = revObj.optString("stageLabel", "Revisi"),
            note = revObj.optString("note", ""),
            timestamp = revObj.optString("timestamp", ""),
          )
        )
      }
    }

    return PrContentItem(
      id = obj.optString("id", "pr_${System.currentTimeMillis()}"),
      title = obj.optString("title", "Konten Baru"),
      campaignName = obj.optString("campaignName", "Kampanye Kehumasan"),
      currentStage = stage,
      completedStages = completedStages,
      updatedAt = obj.optString("updatedAt", "Hari ini"),
      audienceSegment = obj.optString("audienceSegment", ""),
      demographics = obj.optString("demographics", ""),
      painPoints = obj.optString("painPoints", ""),
      audienceInsights = obj.optString("audienceInsights", ""),
      selectedGoals = goals,
      keyMessages = obj.optString("keyMessages", ""),
      contentAngle = obj.optString("contentAngle", ""),
      contentFormat = obj.optString("contentFormat", "Short Video (Reels/TikTok)"),
      targetPlatform = obj.optString("targetPlatform", "Instagram & TikTok"),
      competitorTrendNotes = obj.optString("competitorTrendNotes", ""),
      outlineHook = obj.optString("outlineHook", ""),
      outlineKeyPoints = obj.optString("outlineKeyPoints", ""),
      outlineCta = obj.optString("outlineCta", ""),
      outlineDecision = enumOrDefault(obj.optString("outlineDecision"), OutlineDecision.BELUM_DIPUTUSKAN),
      pendingOutlineRevisionNote = obj.optString("pendingOutlineRevisionNote", ""),
      outlineRevisionCount = obj.optInt("outlineRevisionCount", 0),
      shootDateTime = obj.optString("shootDateTime", ""),
      shootLocation = obj.optString("shootLocation", ""),
      shootPic = obj.optString("shootPic", ""),
      productionChecklist = checklist,
      productionStatus = obj.optString("productionStatus", "Dalam Proses"),
      draftLink = obj.optString("draftLink", ""),
      productionNotes = obj.optString("productionNotes", ""),
      productionDecision = enumOrDefault(obj.optString("productionDecision"), ProductionDecision.BELUM_DIPUTUSKAN),
      pendingProductionRevisionNote = obj.optString("pendingProductionRevisionNote", ""),
      productionRevisionCount = obj.optInt("productionRevisionCount", 0),
      publishDateTime = obj.optString("publishDateTime", ""),
      publishChannel = obj.optString("publishChannel", ""),
      publishCaption = obj.optString("publishCaption", ""),
      isPublished = obj.optBoolean("isPublished", false),
      metricReach = obj.optString("metricReach", ""),
      metricInteractions = obj.optString("metricInteractions", ""),
      metricSavesCtr = obj.optString("metricSavesCtr", ""),
      engagementSummary = obj.optString("engagementSummary", ""),
      engagementDecision = enumOrDefault(obj.optString("engagementDecision"), EngagementDecision.BELUM_DIPUTUSKAN),
      pendingEngagementRevisionNote = obj.optString("pendingEngagementRevisionNote", ""),
      engagementRevisionCount = obj.optInt("engagementRevisionCount", 0),
      keyLearnings = obj.optString("keyLearnings", ""),
      performanceTakeaway = obj.optString("performanceTakeaway", ""),
      reportNotes = obj.optString("reportNotes", ""),
      continueDecision = enumOrDefault(obj.optString("continueDecision"), ContinueDecision.BELUM_DIPUTUSKAN),
      revisionHistory = revisions,
    )
  }

  private inline fun <reified T : Enum<T>> enumOrDefault(value: String, fallback: T): T {
    return runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
  }
}
