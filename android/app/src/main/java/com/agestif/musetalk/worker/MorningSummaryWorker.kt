package com.agestif.musetalk.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.agestif.musetalk.data.BridgeRepository
import com.agestif.musetalk.data.SettingsStore
import com.agestif.musetalk.data.SummaryBuilder
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Ringkasan pagi jam 07.00 (daily-briefing + push-notification-strategist).
 * - Bangun teks ringkasan dari dokumen (komentar menunggu, jadwal hari ini,
 *   aktivitas ruangan) sesuai section yang dipilih user di Pengaturan.
 * - Tampilkan sebagai notifikasi (satu notif, bukan spam).
 * - Posting juga ke ruangan sebagai pesan chat "[Ringkasan pagi] …" supaya
 *   muncul di web + bridge.sh juga (kind "chat" agar terlihat di semua client).
 * - Jadwal ulang sendiri untuk 07.00 besok (WorkManager one-time + delay).
 *
 * Frekuensi: SEKALI sehari jam 07.00. Bukan tiap jam. Notifikasi pagi
 * adalah satu-satunya notif terjadwal; notif lain hanya dari pesan baru
 * (tidak dibuat worker ini).
 */
class MorningSummaryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val WORK_NAME = "morning-summary"
        const val CHANNEL_ID = "morning_summary"
        const val NOTIFICATION_ID = 700

        /** Jadwalkan eksekusi berikutnya jam 07.00 (zona waktu perangkat). */
        fun schedule(context: Context) {
            val now = LocalDateTime.now()
            var next = now.withHour(7).withMinute(0).withSecond(0).withNano(0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val delayMs = java.time.Duration.between(now, next).toMillis()
            val req = OneTimeWorkRequestBuilder<MorningSummaryWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .addTag(WORK_NAME)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME, ExistingWorkPolicy.REPLACE, req
            )
        }
    }

    override suspend fun doWork(): Result {
        // Jadwalkan besok dulu, supaya satu kegagalan tidak mematikan rantai.
        schedule(applicationContext)
        return try {
            val store = SettingsStore(applicationContext)
            val settings = store.settings.first()
            if (!settings.isConfigured || !settings.morningSummaryEnabled) {
                return Result.success()
            }
            val repo = BridgeRepository()
            val doc = repo.fetchDoc(settings).getOrNull() ?: return Result.success()
            val summarySettings = SummaryBuilder.SummarySettings(
                enabledSections = settings.morningSummarySections
            )
            val text = SummaryBuilder.build(doc, summarySettings, LocalDateTime.now().toLocalDate())
            showNotification(text)
            // Posting ke ruangan (kind chat supaya terlihat di web + bridge.sh).
            repo.postMessage(settings, "[Ringkasan pagi]\n$text", "semua")
            Result.success()
        } catch (_: Exception) {
            // Gagal sekali = coba lagi besok (sudah dijadwalkan di atas).
            Result.success()
        }
    }

    private fun showNotification(text: String) {
        val ctx = applicationContext
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Ringkasan pagi",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Ringkasan pagi Muse Talk jam 07.00" }
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
        val preview = text.lines().take(3).joinToString("\n")
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Ringkasan pagi Muse Talk")
            .setContentText(preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(NOTIFICATION_ID, notif)
        } catch (_: SecurityException) {
            // Izin notifikasi belum diberikan; diam saja.
        }
    }
}
