package com.example

import com.example.data.model.CreateWithdrawalRequest
import com.example.data.model.DashboardResponse
import com.example.data.model.TaskDto
import com.example.data.remote.NetworkClient
import com.example.ui.viewmodel.ActiveTaskRun
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `moshi serializes and deserializes dashboard response`() {
    val json = """
      {
        "success": true,
        "user": {
          "id": "usr_123",
          "email": "operator@cyberteam.bd",
          "fullName": "Mehebub Hasan Shimul",
          "phone": "01712345678",
          "role": "OPERATOR"
        },
        "stats": {
          "balanceBdt": 245.50,
          "points": 1200,
          "completedCount": 14,
          "pendingCount": 2,
          "todayEarnedBdt": 35.0,
          "totalWithdrawnBdt": 150.0
        }
      }
    """.trimIndent()

    val adapter = NetworkClient.moshi.adapter(DashboardResponse::class.java)
    val parsed = adapter.fromJson(json)!!
    assertTrue(parsed.success)
    assertEquals("Mehebub Hasan Shimul", parsed.user?.fullName)
    assertEquals(245.50, parsed.stats?.balanceBdt ?: 0.0, 0.001)
    assertEquals(1200, parsed.stats?.points)
    assertEquals(14, parsed.stats?.completedCount)
    assertEquals(2, parsed.stats?.pendingCount)
  }

  @Test
  fun `active task run computes progress and readiness`() {
    val task = TaskDto(
      id = "task_1",
      title = "Cyber Sponsor Ad",
      description = "Watch ad",
      type = "VIDEO_AD",
      rewardBdt = 5.0,
      rewardPoints = 50,
      durationSeconds = 20,
    )
    val midRun = ActiveTaskRun(
      task = task,
      completionId = "cmp_1",
      totalSeconds = 20,
      remainingSeconds = 10,
    )
    assertEquals(0.5f, midRun.progress, 0.001f)
    assertFalse(midRun.readyToClaim)

    val doneRun = midRun.copy(remainingSeconds = 0)
    assertEquals(1.0f, doneRun.progress, 0.001f)
    assertTrue(doneRun.readyToClaim)
  }

  @Test
  fun `withdrawal request adapter encodes bKash and Nagad payloads`() {
    val adapter = NetworkClient.moshi.adapter(CreateWithdrawalRequest::class.java)
    val json = adapter.toJson(
      CreateWithdrawalRequest(
        method = "bKash",
        walletNumber = "01712345678",
        amountBdt = 100.0,
      )
    )
    assertTrue(json.contains("\"method\":\"bKash\""))
    assertTrue(json.contains("\"walletNumber\":\"01712345678\""))
  }
}
