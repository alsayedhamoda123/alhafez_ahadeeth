package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.local.content.ContentDatabase
import com.example.data.local.content.ContentDatabaseSeeder
import com.example.data.local.preferences.SettingsDataStore
import com.example.data.local.user.UserDatabase
import com.example.domain.engine.Sm2Scheduler
import com.example.domain.model.ReminderSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderConstants {
    const val CHANNEL_WARD_DAILY = "ward_daily"
    const val CHANNEL_REVIEW_DUE = "review_due"
    const val CHANNEL_INACTIVITY = "inactivity_nudge"
    const val CHANNEL_DAILY_HADITH = "daily_hadith"

    const val ACTION_SHOW_WARD = "com.example.action.SHOW_WARD"
    const val ACTION_SHOW_DAILY_HADITH = "com.example.action.SHOW_DAILY_HADITH"
    const val ACTION_SNOOZE_HOUR = "com.example.action.SNOOZE_HOUR"

    const val EXTRA_NAV_TARGET = "extra_nav_target"
    const val EXTRA_HADITH_ID = "extra_hadith_id"
    const val EXTRA_NOTIF_ID = "extra_notif_id"

    const val TARGET_WARD = "ward"
    const val TARGET_REVIEW = "review"
    const val TARGET_HADITH = "hadith"

    const val NOTIF_ID_WARD = 1001
    const val NOTIF_ID_REVIEW = 1002
    const val NOTIF_ID_INACTIVITY = 1003
    const val NOTIF_ID_DAILY_HADITH = 1004
    const val NOTIF_ID_TEST = 1099

    private const val WORK_SMART_CHECK = "alhafez_smart_reminder_check"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(
                CHANNEL_WARD_DAILY,
                context.getString(R.string.channel_ward_daily_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = context.getString(R.string.channel_ward_daily_desc) },
            NotificationChannel(
                CHANNEL_REVIEW_DUE,
                context.getString(R.string.channel_review_due_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.channel_review_due_desc) },
            NotificationChannel(
                CHANNEL_INACTIVITY,
                context.getString(R.string.channel_inactivity_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.channel_inactivity_desc) },
            NotificationChannel(
                CHANNEL_DAILY_HADITH,
                context.getString(R.string.channel_daily_hadith_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = context.getString(R.string.channel_daily_hadith_desc) }
        )
        channels.forEach { manager.createNotificationChannel(it) }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleAll(context: Context, settings: ReminderSettings) {
        ensureChannels(context)
        scheduleWardAlarm(context, settings)
        scheduleDailyHadithAlarm(context, settings)

        // Periodic WorkManager job every 6 hours for due-review & inactivity nudges
        if (settings.reviewDueEnabled || settings.inactivityEnabled) {
            val request = PeriodicWorkRequestBuilder<SmartReminderWorker>(6, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_SMART_CHECK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } else {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_SMART_CHECK)
        }
    }

    fun scheduleWardAlarm(context: Context, settings: ReminderSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_SHOW_WARD }
        val pi = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_WARD,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!settings.wardDailyEnabled || settings.wardWeekdays.isEmpty()) {
            alarmManager.cancel(pi)
            return
        }
        val triggerAt = nextWeekdayTimeMillis(settings.wardHour, settings.wardMinute, settings.wardWeekdays)
        setAlarmSafely(alarmManager, triggerAt, pi)
    }

    fun scheduleDailyHadithAlarm(context: Context, settings: ReminderSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_SHOW_DAILY_HADITH }
        val pi = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_DAILY_HADITH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!settings.dailyHadithEnabled) {
            alarmManager.cancel(pi)
            return
        }
        val triggerAt = nextWeekdayTimeMillis(settings.dailyHadithHour, settings.dailyHadithMinute, setOf(1, 2, 3, 4, 5, 6, 7))
        setAlarmSafely(alarmManager, triggerAt, pi)
    }

    fun snoozeOneHour(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_SHOW_WARD }
        val pi = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_WARD + 50,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarmSafely(alarmManager, System.currentTimeMillis() + 3_600_000L, pi)
    }

    private fun setAlarmSafely(alarmManager: AlarmManager, triggerAt: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    /**
     * Weekday mapping: 1=Saturday .. 7=Friday OR standard Calendar mapping.
     * We consistently store 1=Saturday, 2=Sunday, 3=Monday, 4=Tuesday, 5=Wednesday, 6=Thursday, 7=Friday.
     */
    private fun calendarDayToAppDay(calDay: Int): Int = when (calDay) {
        Calendar.SATURDAY -> 1
        Calendar.SUNDAY -> 2
        Calendar.MONDAY -> 3
        Calendar.TUESDAY -> 4
        Calendar.WEDNESDAY -> 5
        Calendar.THURSDAY -> 6
        Calendar.FRIDAY -> 7
        else -> 1
    }

    private fun nextWeekdayTimeMillis(hour: Int, minute: Int, weekdays: Set<Int>): Long {
        val now = Calendar.getInstance()
        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        for (offset in 0..7) {
            val check = (candidate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val appDay = calendarDayToAppDay(check.get(Calendar.DAY_OF_WEEK))
            if (appDay in weekdays && check.timeInMillis > now.timeInMillis + 5_000L) {
                return check.timeInMillis
            }
        }
        return now.timeInMillis + Sm2Scheduler.ONE_DAY_MILLIS
    }

    fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        navTarget: String,
        hadithId: Long? = null,
        includeQuickActions: Boolean = false
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TARGET, navTarget)
            if (hadithId != null) putExtra(EXTRA_HADITH_ID, hadithId)
        }
        val openPending = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(0xFF0E5A4C.toInt())
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .setPriority(
                if (channelId == CHANNEL_DAILY_HADITH) NotificationCompat.PRIORITY_LOW
                else NotificationCompat.PRIORITY_DEFAULT
            )

        if (includeQuickActions) {
            builder.addAction(0, "ابدأ الورد", openPending)
            val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_SNOOZE_HOUR
                putExtra(EXTRA_NOTIF_ID, notificationId)
            }
            val snoozePending = PendingIntent.getBroadcast(
                context,
                notificationId + 100,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "تأجيل ساعة", snoozePending)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settingsStore = SettingsDataStore(context)
                val settings = settingsStore.getSettings()
                when (intent.action) {
                    ReminderConstants.ACTION_SNOOZE_HOUR -> {
                        val oldId = intent.getIntExtra(ReminderConstants.EXTRA_NOTIF_ID, ReminderConstants.NOTIF_ID_WARD)
                        NotificationManagerCompat.from(context).cancel(oldId)
                        ReminderConstants.snoozeOneHour(context)
                    }
                    ReminderConstants.ACTION_SHOW_WARD -> {
                        if (settings.reminders.wardDailyEnabled) {
                            ReminderConstants.postNotification(
                                context = context,
                                channelId = ReminderConstants.CHANNEL_WARD_DAILY,
                                notificationId = ReminderConstants.NOTIF_ID_WARD,
                                title = "حان موعد وردك اليومي من السنة",
                                body = "دقائق قليلة من القراءة والتسميع تثبّت حفظك وتزيدك بركة.",
                                navTarget = ReminderConstants.TARGET_WARD,
                                includeQuickActions = true
                            )
                            ReminderConstants.scheduleWardAlarm(context, settings.reminders)
                        }
                    }
                    ReminderConstants.ACTION_SHOW_DAILY_HADITH -> {
                        if (settings.reminders.dailyHadithEnabled) {
                            val contentDb = ContentDatabase.getInstance(context)
                            ContentDatabaseSeeder.ensureSeeded(context, contentDb)
                            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                            val all = contentDb.readDao().getHadithsByBook(1L)
                            if (all.isNotEmpty()) {
                                val pick = all[(dayOfYear - 1).coerceAtLeast(0) % all.size]
                                ReminderConstants.postNotification(
                                    context = context,
                                    channelId = ReminderConstants.CHANNEL_DAILY_HADITH,
                                    notificationId = ReminderConstants.NOTIF_ID_DAILY_HADITH,
                                    title = "حديث اليوم • ${pick.title}",
                                    body = pick.shortExcerpt.ifBlank { pick.textDisplay.take(110) },
                                    navTarget = ReminderConstants.TARGET_HADITH,
                                    hadithId = pick.conceptId
                                )
                            }
                            ReminderConstants.scheduleDailyHadithAlarm(context, settings.reminders)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = SettingsDataStore(context).getSettings()
                    ReminderConstants.scheduleAll(context, settings.reminders)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

class SmartReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val settings = SettingsDataStore(ctx).getSettings()
        val now = System.currentTimeMillis()
        val userDb = UserDatabase.getInstance(ctx)

        // 1. Smart SM-2 due-review notification
        if (settings.reminders.reviewDueEnabled) {
            val dueCount = userDb.progressDao().getDueProgress(now).size
            if (dueCount > 0) {
                val label = if (dueCount == 1) "حديث واحد مستحق للمراجعة" else "$dueCount أحاديث مستحقة للمراجعة"
                ReminderConstants.postNotification(
                    context = ctx,
                    channelId = ReminderConstants.CHANNEL_REVIEW_DUE,
                    notificationId = ReminderConstants.NOTIF_ID_REVIEW,
                    title = "لديك $label",
                    body = "راجعها الآن قبل أن تتراجع في الذاكرة — دقائق قليلة تكفي لتثبيتها.",
                    navTarget = ReminderConstants.TARGET_REVIEW,
                    includeQuickActions = true
                )
            }
        }

        // 2. Encouraging inactivity nudge ("you haven't opened / memorized in a while")
        if (settings.reminders.inactivityEnabled) {
            val lastActive = maxOf(settings.lastAppOpenAt, settings.lastMemorizedAt)
            if (lastActive > 0L) {
                val thresholdMillis = settings.reminders.inactivityDaysThreshold * Sm2Scheduler.ONE_DAY_MILLIS
                if (now - lastActive >= thresholdMillis) {
                    val days = ((now - lastActive) / Sm2Scheduler.ONE_DAY_MILLIS).toInt()
                    ReminderConstants.postNotification(
                        context = ctx,
                        channelId = ReminderConstants.CHANNEL_INACTIVITY,
                        notificationId = ReminderConstants.NOTIF_ID_INACTIVITY,
                        title = "اشتقنا لعودتك إلى الحافظ",
                        body = "مضى $days أيام منذ آخر جلسة — ابدأ اليوم بحديث قصير ولو بدقيقة واحدة.",
                        navTarget = ReminderConstants.TARGET_WARD,
                        includeQuickActions = true
                    )
                }
            }
        }

        return Result.success()
    }
}
