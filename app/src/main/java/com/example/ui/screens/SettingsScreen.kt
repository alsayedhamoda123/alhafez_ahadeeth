package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppSettings
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.HadithLineSpacing
import com.example.domain.model.HadithTextSize
import com.example.domain.model.ReminderSettings
import com.example.domain.model.ThemeMode
import com.example.notifications.ReminderConstants
import com.example.ui.components.PaperCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.formatHourMinuteAr
import com.example.ui.components.toArabicDigits
import com.example.ui.theme.UthmanicFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetTextSize: (HadithTextSize) -> Unit,
    onSetFontWeight: (HadithFontWeight) -> Unit,
    onSetLineSpacing: (HadithLineSpacing) -> Unit,
    onSetShowDiacritics: (Boolean) -> Unit,
    onSetDailyTarget: (Int) -> Unit,
    onUpdateReminders: (ReminderSettings) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var showPermissionRationale by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderConstants.scheduleAll(context, settings.reminders)
            onShowMessage("تم تفعيل الإشعارات المحلية بنجاح")
        } else {
            onShowMessage("لم تُمنح صلاحية الإشعارات — يمكنك تفعيلها من إعدادات النظام لاحقًا")
        }
    }

    fun ensurePermissionThen(action: () -> Unit) {
        if (ReminderConstants.hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            showPermissionRationale = true
        } else {
            action()
        }
    }

    val rem = settings.reminders
    val dayNames = listOf(1 to "س", 2 to "ح", 3 to "ن", 4 to "ث", 5 to "ر", 6 to "خ", 7 to "ج")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("الإعدادات", style = MaterialTheme.typography.displaySmall, color = cs.primary)
            Text(
                text = "المظهر، خطوط القراءة، التذكيرات الذكية، والنسخ الاحتياطي",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
        }

        // Reading & Typography
        item {
            PaperCard {
                Text("القراءة والخط العثماني (Scheherazade New)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
                    fontFamily = UthmanicFontFamily,
                    fontWeight = FontWeight(settings.fontWeight.weightInt),
                    fontSize = settings.textSize.sp.sp,
                    lineHeight = (settings.textSize.sp * settings.textSize.lineMultiplier * settings.lineSpacing.extraMultiplier).sp,
                    color = cs.primary
                )
                Spacer(Modifier.height(12.dp))
                Text("وزن الخط العثماني", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HadithFontWeight.entries.forEach { fw ->
                        FilterChip(
                            selected = settings.fontWeight == fw,
                            onClick = { onSetFontWeight(fw) },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            label = { Text(fw.labelAr) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("حجم الخط", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HadithTextSize.entries.forEach { sz ->
                        FilterChip(
                            selected = settings.textSize == sz,
                            onClick = { onSetTextSize(sz) },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            label = { Text("${sz.labelAr} (${toArabicDigits(sz.sp)})") }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("تباعد الأسطر", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HadithLineSpacing.entries.forEach { sp ->
                        FilterChip(
                            selected = settings.lineSpacing == sp,
                            onClick = { onSetLineSpacing(sp) },
                            label = { Text(sp.labelAr) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("إظهار التشكيل", style = MaterialTheme.typography.bodyLarge)
                        Text("إخفاء التشكيل للعرض فقط مع ثبات التظليلات والملاحظات", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Switch(checked = settings.showDiacritics, onCheckedChange = onSetShowDiacritics)
                }
            }
        }

        // Theme & Daily target
        item {
            PaperCard {
                Text("المظهر والهدف اليومي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { m ->
                        FilterChip(
                            selected = settings.themeMode == m,
                            onClick = { onSetThemeMode(m) },
                            label = { Text(m.labelAr) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "الهدف اليومي: ${toArabicDigits(settings.dailyTarget)} أحاديث",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.primary
                )
                Slider(
                    value = settings.dailyTarget.toFloat(),
                    onValueChange = { onSetDailyTarget(it.toInt()) },
                    valueRange = 1f..20f,
                    steps = 18
                )
            }
        }

        // Smart Local Notifications (All 4 selected types!)
        item {
            PaperCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = cs.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("التنبيهات والإشعارات المحلية", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(10.dp))

                // 1. Daily Ward Reminder
                ReminderSwitchRow(
                    title = "تذكير الورد اليومي",
                    subtitle = "الوقت: ${formatHourMinuteAr(rem.wardHour, rem.wardMinute)}",
                    checked = rem.wardDailyEnabled,
                    onCheckedChange = { enabled ->
                        ensurePermissionThen {
                            val updated = rem.copy(wardDailyEnabled = enabled)
                            onUpdateReminders(updated)
                        }
                    }
                )
                if (rem.wardDailyEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(6 to 0, 7 to 30, 16 to 0, 21 to 0).forEach { (h, m) ->
                            FilterChip(
                                selected = rem.wardHour == h && rem.wardMinute == m,
                                onClick = { onUpdateReminders(rem.copy(wardHour = h, wardMinute = m)) },
                                label = { Text(formatHourMinuteAr(h, m), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayNames.forEach { (id, label) ->
                            FilterChip(
                                selected = id in rem.wardWeekdays,
                                onClick = {
                                    val next = if (id in rem.wardWeekdays && rem.wardWeekdays.size > 1) rem.wardWeekdays - id else rem.wardWeekdays + id
                                    onUpdateReminders(rem.copy(wardWeekdays = next))
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = cs.outline)

                // 2. Smart SM-2 Due Review Reminder
                ReminderSwitchRow(
                    title = "تذكير المراجعات المستحقة (SM-2)",
                    subtitle = "إشعار ذكي فقط عندما تحين مراجعة حديث محفوظ",
                    checked = rem.reviewDueEnabled,
                    onCheckedChange = { enabled ->
                        ensurePermissionThen { onUpdateReminders(rem.copy(reviewDueEnabled = enabled)) }
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = cs.outline)

                // 3. Inactivity Nudge
                ReminderSwitchRow(
                    title = "إشعار التشجيع عند الغياب",
                    subtitle = "تذكير لطيف إذا لم تفتح التطبيق أو تحفظ منذ ${toArabicDigits(rem.inactivityDaysThreshold)} أيام",
                    checked = rem.inactivityEnabled,
                    onCheckedChange = { enabled ->
                        ensurePermissionThen { onUpdateReminders(rem.copy(inactivityEnabled = enabled)) }
                    }
                )
                if (rem.inactivityEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 5, 7).forEach { days ->
                            FilterChip(
                                selected = rem.inactivityDaysThreshold == days,
                                onClick = { onUpdateReminders(rem.copy(inactivityDaysThreshold = days)) },
                                label = { Text("${toArabicDigits(days)} أيام") }
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = cs.outline)

                // 4. Optional Daily Hadith Notification
                ReminderSwitchRow(
                    title = "إشعار حديث اليوم",
                    subtitle = "يفتح القارئ مباشرةً على الحديث المختار (${formatHourMinuteAr(rem.dailyHadithHour, rem.dailyHadithMinute)})",
                    checked = rem.dailyHadithEnabled,
                    onCheckedChange = { enabled ->
                        ensurePermissionThen { onUpdateReminders(rem.copy(dailyHadithEnabled = enabled)) }
                    }
                )

                Spacer(Modifier.height(10.dp))
                SecondaryActionButton(
                    text = "إرسال إشعار تجريبي الآن",
                    onClick = {
                        ensurePermissionThen {
                            ReminderConstants.postNotification(
                                context = context,
                                channelId = ReminderConstants.CHANNEL_WARD_DAILY,
                                notificationId = ReminderConstants.NOTIF_ID_TEST,
                                title = "تذكير الحافظ جاهز للعمل",
                                body = "ستصلك تذكيرات الورد والمراجعات المستحقة والتشجيع وحديث اليوم حسب اختيارك.",
                                navTarget = ReminderConstants.TARGET_WARD,
                                includeQuickActions = true
                            )
                            onShowMessage("تم إرسال الإشعار التجريبي")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Local Backup & Restore (SAF, zero storage permissions!)
        item {
            PaperCard {
                Text("النسخ الاحتياطي والاستعادة", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "جميع ملاحظاتك وتظليلاتك ومفرداتك وخططك وتقدمك محفوظة محليًا على جهازك. يمكنك تصدير نسخة احتياطية JSON واستعادتها في أي وقت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PrimaryActionButton(
                        text = "تصدير نسخة",
                        icon = Icons.Rounded.Backup,
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryActionButton(
                        text = "استعادة",
                        icon = Icons.Rounded.Restore,
                        onClick = onRestoreBackup,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // About & Source Transparency
        item {
            PaperCard(
                containerColor = cs.surfaceVariant.copy(alpha = 0.55f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("حول التطبيق ومصادر المحتوى", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "الحافظ في الأحاديث — الإصدار ١.٠\nيعمل دون اتصال ودون اشتراط إنشاء حساب أو جمع بيانات شخصية.\nالمصدر المدمج: الأربعون النووية (٤٢ حديثًا) من fawazahmed0/hadith-api (ara-nawawi.json).",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text("السماح بالإشعارات") },
            text = {
                Text("نستخدم الإشعارات المحلية فقط لتذكيرك بوردك اليومي والمراجعات المستحقة وتنبيه التشجيع عند الغياب وحديث اليوم — دون إنترنت ودون خوادم خارجية.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) { Text("السماح") }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) { Text("لاحقًا") }
            }
        )
    }
}

@Composable
private fun ReminderSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
