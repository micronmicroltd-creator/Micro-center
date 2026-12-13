package com.micron.emc.domain

import com.micron.emc.data.local.entity.TaskEntity
import com.micron.emc.data.local.entity.EvidenceEntity
import com.micron.emc.data.local.entity.TestResultEntity

/**
 * WorkGate: ประตูตรวจสอบก่อนอนุญาตให้เปลี่ยนสถานะงานเป็น COMPLETED
 * ยึดหลัก Evidence First และ No-Shortcut ตาม EMC Control Blueprint
 */
object WorkGate {

    /**
     * ตรวจสอบเงื่อนไขทั้งหมดก่อนปิดงาน
     * @return WorkGateResult ซึ่งบอกว่าผ่านหรือไม่ และติดอะไร
     */
    fun canComplete(
        task: TaskEntity,
        pendingSubTasks: List<TaskEntity>,
        attachedEvidence: List<EvidenceEntity>,
        latestTestResult: TestResultEntity?
    ): WorkGateResult {

        // เงื่อนไขที่ 1: ต้องไม่มีงานย่อยที่ยังค้างอยู่
        if (pendingSubTasks.isNotEmpty()) {
            val pendingIds = pendingSubTasks.joinToString(", ") { it.taskId }
            return WorkGateResult.Blocked(
                reason = "มีงานย่อยที่ยังไม่เสร็จสิ้น: $pendingIds"
            )
        }

        // เงื่อนไขที่ 2: ต้องมีหลักฐาน (Evidence) แนบมาอย่างน้อย 1 ชิ้น
        if (attachedEvidence.isEmpty()) {
            return WorkGateResult.Blocked(
                reason = "ไม่พบหลักฐานประกอบ (Evidence) จำเป็นต้องแนบหลักฐานก่อนปิดงาน"
            )
        }

        // เงื่อนไขที่ 3: ต้องผ่านการทดสอบ
        if (latestTestResult == null) {
            return WorkGateResult.Blocked(
                reason = "ยังไม่มีการบันทึกผลการทดสอบ (Test Result)"
            )
        }

        if (latestTestResult.status != "PASS") {
            return WorkGateResult.Blocked(
                reason = "ผลการทดสอบล่าสุดไม่ผ่าน (สถานะ: ${latestTestResult.status})"
            )
        }

        return WorkGateResult.Allowed
    }
}

/**
 * ผลลัพธ์จากการตรวจสอบ WorkGate
 */
sealed class WorkGateResult {
    object Allowed : WorkGateResult()
    data class Blocked(val reason: String) : WorkGateResult()
}
