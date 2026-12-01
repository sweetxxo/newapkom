package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.WorkflowStage
import com.example.viewmodel.PrWorkspaceViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("KontenPR", appName)
  }

  private fun kotlinx.coroutines.test.TestScope.awaitLoaded(vm: PrWorkspaceViewModel) {
    val deadline = System.currentTimeMillis() + 5000
    while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
      advanceUntilIdle()
      Thread.sleep(10)
    }
    advanceUntilIdle()
  }

  @Test
  fun `workflow outline revision increments counter and returns to outline`() = runTest {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = PrWorkspaceViewModel(app)
    awaitLoaded(vm)

    val initialRevisions = vm.uiState.value.activeItem!!.outlineRevisionCount
    vm.chooseOutlineRevision()
    advanceUntilIdle()
    assertEquals(WorkflowStage.REVISI_OUTLINE, vm.uiState.value.activeItem!!.currentStage)

    vm.completeOutlineRevision("Perbaiki CTA di akhir")
    advanceUntilIdle()
    val updated = vm.uiState.value.activeItem!!
    assertEquals(WorkflowStage.OUTLINE_CONTENT, updated.currentStage)
    assertEquals(initialRevisions + 1, updated.outlineRevisionCount)
    assertTrue(updated.revisionHistory.any { it.note.contains("Perbaiki CTA") })
  }

  @Test
  fun `engagement poor loops back to production and continue creates new item at stage 1`() = runTest {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = PrWorkspaceViewModel(app)
    awaitLoaded(vm)

    vm.selectContentItem("pr_item_3")
    advanceUntilIdle()
    assertEquals(WorkflowStage.EVALUASI_ENGAGEMENT, vm.uiState.value.activeItem!!.currentStage)

    vm.chooseEngagementPoor()
    advanceUntilIdle()
    assertEquals(WorkflowStage.REVISI_KONTEN_ENGAGEMENT, vm.uiState.value.activeItem!!.currentStage)

    vm.completeEngagementRevision("Ubah thumbnail dan hook")
    advanceUntilIdle()
    assertEquals(WorkflowStage.PRODUKSI_KONTEN, vm.uiState.value.activeItem!!.currentStage)

    val countBefore = vm.uiState.value.items.size
    vm.chooseContinueCreateNext()
    advanceUntilIdle()
    assertEquals(countBefore + 1, vm.uiState.value.items.size)
    assertEquals(WorkflowStage.RISET_AUDIENS, vm.uiState.value.activeItem!!.currentStage)
  }
}
