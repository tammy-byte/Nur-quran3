package com.nurquran.app.download

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.nurquran.core.database.NurDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

@HiltWorker
class QuranAudioDownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val dao: NurDao
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val surahNumber = inputData.getInt(KEY_SURAH_NUMBER, -1)
        val juzNumber = inputData.getInt(KEY_JUZ_NUMBER, -1)
        val maxStorageMb = inputData.getLong(KEY_MAX_STORAGE_MB, 500L)

        val targetAyahs = when {
            surahNumber > 0 -> dao.observeAyahsBySurah(surahNumber).first()
            juzNumber > 0 -> dao.getAyahsByJuz(juzNumber)
            else -> return@withContext Result.failure()
        }

        if (targetAyahs.isEmpty()) return@withContext Result.failure()

        val audioRootDir = File(applicationContext.filesDir, "audio").apply { mkdirs() }
        pruneOldCacheIfNeeded(audioRootDir, maxStorageMb * 1024 * 1024)

        targetAyahs.forEachIndexed { index, ayah ->
            if (isStopped) return@withContext Result.retry()

            val surahDir = File(audioRootDir, ayah.surahNumber.toString()).apply { mkdirs() }
            val outFile = File(surahDir, "${ayah.ayahNumber}.mp3")

            if (!outFile.exists() || outFile.length() == 0L) {
                runCatching {
                    URL(ayah.audioUrl).openStream().use { input ->
                        outFile.outputStream().use { output -> input.copyTo(output) }
                    }
                }.onFailure {
                    outFile.delete()
                    return@withContext Result.retry()
                }
            } else {
                outFile.setLastModified(System.currentTimeMillis())
            }

            val progress = ((index + 1) * 100) / targetAyahs.size
            setProgress(workDataOf(KEY_PROGRESS_PERCENT to progress))
        }

        Result.success()
    }

    private fun pruneOldCacheIfNeeded(rootDir: File, maxBytes: Long) {
        val allFiles = rootDir.walkTopDown().filter { it.isFile }.toList()
        var totalSize = allFiles.sumOf { it.length() }
        if (totalSize <= maxBytes) return

        allFiles.sortedBy { it.lastModified() }.forEach { file ->
            if (totalSize <= maxBytes) return
            val len = file.length()
            if (file.delete()) totalSize -= len
        }
    }

    companion object {
        const val KEY_SURAH_NUMBER = "surah_number"
        const val KEY_JUZ_NUMBER = "juz_number"
        const val KEY_MAX_STORAGE_MB = "max_storage_mb"
        const val KEY_PROGRESS_PERCENT = "progress_percent"
    }
}