package com.jurisgames.ciclo.desktop

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.jurisgames.ciclo.core.KtNode
import com.jurisgames.ciclo.ui.CicloApp
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** A lost computer: a fresh install restores the backup file from the first-launch screen. */
class DesktopRestoreTest {
    @get:Rule
    val rule = createComposeRule()

    private fun openIn(home: File, backup: ByteArray? = null): KtNode {
        System.setProperty("kt.home", home.path)
        System.setProperty("kt.relays", "ws://127.0.0.1:9") // no network
        System.setProperty("kt.p2p", "false")
        return openNode(backup)
    }

    @Test
    fun restoreFromAFile() {
        val old = openIn(Files.createTempDirectory("kt-old").toFile())
        old.setDisplayName("Alex")
        val diary = old.createList(null, "Diary")
        old.cycleSetNote(diary.id, "2026-11-20", "private note")
        val file = File(Files.createTempDirectory("kt-bk").toFile(), "tasks.ktbackup")
        old.writeBackup(file.path)
        old.close()

        // First launch on the new computer: the restore option is offered.
        val fresh = openIn(Files.createTempDirectory("kt-new").toFile())
        val node = mutableStateOf(fresh)
        rule.setContent { CicloApp(node.value, onRestore = { node.value = restoreNode(node.value, file.readBytes()).getOrThrow() }) }
        rule.waitUntil(5_000) { rule.onAllNodes(hasTestTag("restore")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("restore").performClick()
        rule.waitUntil(20_000) { node.value !== fresh && runCatching { node.value.lists().any { it.name == "Diary" } }.getOrDefault(false) } // Ciclo shows the cycle, not list tabs
        rule.waitForIdle()
        check(rule.onAllNodes(hasTestTag("restore")).fetchSemanticsNodes().isNotEmpty()) { "Restore stays once there are journals (APP-RULES 273)" }
        val n = node.value
        check(n.displayName() == "Alex")
        check(n.cycleDay(n.lists().first { it.name == "Diary" }.id, "2026-11-20").note == "private note")
        // The cycle CSV export through the bridge starts with its header (was a Sobres leftover).
        check(n.exportCsv(n.lists().first { it.name == "Diary" }.id, emptyMap()).startsWith("date,flow,")) // pinned: the CSV's first column names
    }

    @Test
    fun aLockedBackupAsksForItsPassword() {
        val old = openIn(Files.createTempDirectory("kt-old").toFile())
        val diary = old.createList(null, "Diary")
        old.cycleSetNote(diary.id, "2026-11-20", "private note")
        old.setBackupPassword("correct horse")
        val file = File(Files.createTempDirectory("kt-bk").toFile(), "tasks.ktbackup")
        old.writeBackup(file.path)
        old.close()
        check(com.jurisgames.ciclo.core.backupNeedsPassword(file.readBytes()))

        val fresh = openIn(Files.createTempDirectory("kt-new").toFile())
        val node = mutableStateOf(fresh)
        rule.setContent {
            CicloApp(node.value, onRestore = { com.jurisgames.ciclo.ui.PendingRestore.bytes = file.readBytes() }, onRestoreWith = { b, pw ->
                node.value = restoreNode(node.value, b, pw).getOrThrow()
            })
        }
        rule.waitUntil(5_000) { rule.onAllNodes(hasTestTag("restore")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("restore").performClick()
        rule.waitUntil(5_000) { rule.onAllNodes(hasTestTag("restorePw")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("restorePw").performTextInput("wrong horse")
        rule.onNodeWithTag("restorePwOk").performClick()
        rule.waitUntil(20_000) { rule.onAllNodes(hasTestTag("restorePwWrong")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("restorePw").performTextClearance()
        rule.onNodeWithTag("restorePw").performTextInput("correct horse")
        rule.onNodeWithTag("restorePwOk").performClick()
        rule.waitUntil(30_000) { node.value !== fresh && runCatching { node.value.lists().any { it.name == "Diary" } }.getOrDefault(false) } // Ciclo shows the cycle, not list tabs
        val n = node.value
        check(n.cycleDay(n.lists().first { it.name == "Diary" }.id, "2026-11-20").note == "private note") // pinned: a restore brings back what was backed up
        check(n.hasBackupPassword()) { "the new computer keeps the password for its own backups" }
    }

    /** APP-RULES 273/307 (Cada U-K2 sweep): a backup restored on a device in use adds its days; twice adds nothing. */
    @Test
    fun aBackupMergesIntoADeviceInUse() {
        val old = openIn(Files.createTempDirectory("kt-old").toFile())
        val a = old.createList(null, "Ciclo")
        old.cycleLogPeriod(a.id, "2026-10-01", 4)
        old.cycleSetNote(a.id, "2026-10-02", "tired")
        val file = File(Files.createTempDirectory("kt-bk").toFile(), "ciclo.ktbackup")
        old.writeBackup(file.path)
        old.close()

        val now = openIn(Files.createTempDirectory("kt-new").toFile())
        val b = now.createList(null, "ciclo")
        now.cycleSetFlow(b.id, "2026-11-01", 3)
        check(!now.isPristine())
        val r = now.mergeBackup(file.readBytes(), null)
        check(r.added == 4u && r.journals == 0u) { r.toString() } // pinned: the 4 period days join the journal here
        check(now.cycleDays(b.id).size == 5)
        check(now.cycleDay(b.id, "2026-10-02").note == "tired") // pinned: the note came along
        val again = now.mergeBackup(file.readBytes(), null)
        check(again.added == 0u && again.filled == 0u) { "the same file twice adds nothing: $again" }
        now.close()
    }
}
