/*
 * SPDX-FileCopyrightText: 2022-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.basicsync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.text.DateTimePatternGenerator
import android.icu.util.ULocale
import android.os.Build
import android.text.format.DateFormat
import androidx.annotation.StringRes
import com.chiller3.basicsync.extension.toSingleLineString
import com.chiller3.basicsync.settings.ConflictsActivity
import com.chiller3.basicsync.settings.SettingsActivity
import com.chiller3.basicsync.settings.WebUiActivity
import com.chiller3.basicsync.syncthing.BlockedReason
import com.chiller3.basicsync.syncthing.ScheduleEvent
import com.chiller3.basicsync.syncthing.SyncthingService
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder

class Notifications(private val context: Context) {
    companion object {
        private const val CHANNEL_ID_PERSISTENT_STARTED = "persistent"
        private const val CHANNEL_ID_PERSISTENT_STOPPED = "persistent_stopped"
        private const val CHANNEL_ID_FAILURE = "failure"
        private const val CHANNEL_ID_CONFLICTS = "conflicts"
        private const val CHANNEL_ID_ALERTS = "alerts"

        private val LEGACY_CHANNEL_IDS = arrayOf<String>()

        const val ID_PERSISTENT_STARTED = -1
        const val ID_PERSISTENT_STOPPED = -2
        private const val ID_FAILURE = -3
        private const val ID_CONFLICTS = -4
        private const val ID_ALERTS = -5
    }

    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    private fun createPersistentStartedChannel() = NotificationChannel(
        CHANNEL_ID_PERSISTENT_STARTED,
        context.getString(R.string.notification_channel_persistent_name_started),
        NotificationManager.IMPORTANCE_LOW,
    ).apply {
        setShowBadge(false)
    }

    private fun createPersistentStoppedChannel() = NotificationChannel(
        CHANNEL_ID_PERSISTENT_STOPPED,
        context.getString(R.string.notification_channel_persistent_name_stopped),
        NotificationManager.IMPORTANCE_LOW,
    ).apply {
        setShowBadge(false)
    }

    private fun createFailureAlertsChannel() = NotificationChannel(
        CHANNEL_ID_FAILURE,
        context.getString(R.string.notification_channel_failure_name),
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = context.getString(R.string.notification_channel_failure_desc)
    }

    private fun createConflictsAlertsChannel() = NotificationChannel(
        CHANNEL_ID_CONFLICTS,
        context.getString(R.string.notification_channel_conflicts_name),
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = context.getString(R.string.notification_channel_conflicts_desc)
    }

    private fun createSyncthingAlertsChannel() = NotificationChannel(
        CHANNEL_ID_ALERTS,
        context.getString(R.string.notification_channel_alerts_name),
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = context.getString(R.string.notification_channel_alerts_desc)
    }

    /**
     * Ensure notification channels are up-to-date.
     *
     * Legacy notification channels are deleted without migrating settings.
     */
    fun updateChannels() {
        notificationManager.createNotificationChannels(listOf(
            createPersistentStartedChannel(),
            createPersistentStoppedChannel(),
            createFailureAlertsChannel(),
            createConflictsAlertsChannel(),
            createSyncthingAlertsChannel(),
        ))
        LEGACY_CHANNEL_IDS.forEach { notificationManager.deleteNotificationChannel(it) }
    }

    private fun getTimeFormatter(): DateTimeFormatter {
        val uLocale = ULocale.forLocale(context.resources.configuration.locales[0])
        val generator = DateTimePatternGenerator.getInstance(uLocale)
        val pattern = if (DateFormat.is24HourFormat(context)) {
            generator.getBestPattern("Hms")
        } else {
            generator.getBestPattern("hms")
        }

        return DateTimeFormatterBuilder()
            .appendPattern(pattern)
            .toFormatter()
    }

    private fun formatTransition(
        transition: ScheduleEvent,
        @StringRes startResId: Int,
        @StringRes stopResId: Int,
    ): String {
        val instant = Instant.ofEpochMilli(transition.timeMs)
        val dateTime = instant.atZone(ZoneId.systemDefault())
        val timeFormatter = getTimeFormatter()

        return when (transition) {
            is ScheduleEvent.WindowStart ->
                context.getString(startResId, timeFormatter.format(dateTime))
            is ScheduleEvent.WindowEnd, is ScheduleEvent.IdleEnd ->
                context.getString(stopResId, timeFormatter.format(dateTime))
        }
    }

    fun createPersistentNotification(state: SyncthingService.ServiceState): Pair<Int, Notification> {
        val runState = state.runState
        val titleResId = when (runState) {
            SyncthingService.RunState.RUNNING -> R.string.notification_persistent_running_title
            SyncthingService.RunState.NOT_RUNNING -> R.string.notification_persistent_not_running_title
            SyncthingService.RunState.PAUSED -> R.string.notification_persistent_paused_title
            SyncthingService.RunState.STARTING -> R.string.notification_persistent_starting_title
            SyncthingService.RunState.STOPPING -> R.string.notification_persistent_stopping_title
            SyncthingService.RunState.IMPORTING -> R.string.notification_persistent_importing_title
            SyncthingService.RunState.EXPORTING -> R.string.notification_persistent_exporting_title
        }

        val [id, channel] = if (runState.showAsRunning) {
            ID_PERSISTENT_STARTED to CHANNEL_ID_PERSISTENT_STARTED
        } else {
            ID_PERSISTENT_STOPPED to CHANNEL_ID_PERSISTENT_STOPPED
        }

        val notification = Notification.Builder(context, channel).run {
            setContentTitle(context.getString(titleResId))
            setSmallIcon(R.drawable.ic_notifications)
            setOngoing(true)
            setOnlyAlertOnce(true)

            val text = buildString {
                var nonScheduleBlockedReasons = false

                if (runState.showBlockedReasons) {
                    for ([i, reason] in state.blockedReasons.withIndex()) {
                        if (i > 0) {
                            append('\n')
                        }
                        append(reason.toString(context.resources))

                        if (reason != BlockedReason.TIME_SCHEDULE) {
                            nonScheduleBlockedReasons = true
                        }
                    }
                }

                if (state.showDetails) {
                    if (runState.showFolderStates) {
                        if (isNotEmpty()) {
                            append('\n')
                        }

                        append(context.resources.getQuantityString(
                            R.plurals.device_state_connected,
                            state.deviceStates.connected,
                            state.deviceStates.connected,
                        ))

                        for ([resId, count] in arrayOf(
                            R.plurals.device_state_syncing to state.deviceStates.syncing,
                            R.plurals.device_state_pending to state.deviceStates.pending,
                            R.plurals.folder_state_idle to state.folderStates.idle,
                            R.plurals.folder_state_scanning to state.folderStates.scanning,
                            R.plurals.folder_state_syncing to state.folderStates.syncing,
                            R.plurals.folder_state_cleaning to state.folderStates.cleaning,
                            R.plurals.folder_state_errored to state.folderStates.errored,
                            R.plurals.folder_state_starting to state.folderStates.starting,
                        )) {
                            if (count > 0) {
                                append('\n')
                                append(context.resources.getQuantityString(resId, count, count))
                            }
                        }
                    }

                    if (state.lastTransition != null) {
                        if (isNotEmpty()) {
                            append('\n')
                        }

                        append(formatTransition(
                            state.lastTransition,
                            R.string.timestamp_started_at,
                            R.string.timestamp_stopped_at,
                        ))
                    }

                    // Don't show a misleading line about when the next run will be if there are
                    // other reasons that Syncthing cannot run.
                    if (state.nextTransition != null && !nonScheduleBlockedReasons) {
                        if (isNotEmpty()) {
                            append('\n')
                        }

                        append(formatTransition(
                            state.nextTransition,
                            R.string.timestamp_starting_at,
                            R.string.timestamp_stopping_at,
                        ))
                    }
                }
            }

            if (text.isNotEmpty()) {
                setContentText(text)
                style = Notification.BigTextStyle()
            }

            for (action in state.actions) {
                val actionTextResId = when (action) {
                    SyncthingService.ACTION_AUTO_MODE -> R.string.notification_action_auto_mode
                    SyncthingService.ACTION_MANUAL_MODE -> R.string.notification_action_manual_mode
                    SyncthingService.ACTION_START -> R.string.notification_action_start
                    SyncthingService.ACTION_STOP -> R.string.notification_action_stop
                    SyncthingService.ACTION_EXIT -> R.string.notification_action_exit
                    else -> throw IllegalArgumentException("Invalid action: $action")
                }

                val actionPendingIntent = PendingIntent.getService(
                    context,
                    0,
                    SyncthingService.createIntent(context, action),
                    PendingIntent.FLAG_IMMUTABLE or
                            PendingIntent.FLAG_UPDATE_CURRENT or
                            PendingIntent.FLAG_ONE_SHOT,
                )

                addAction(Notification.Action.Builder(
                    null,
                    context.getString(actionTextResId),
                    actionPendingIntent,
                ).build())
            }

            val primaryIntent = if (state.runState.webUiAvailable) {
                Intent(context, WebUiActivity::class.java)
            } else {
                Intent(context, SettingsActivity::class.java)
            }
            primaryIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)

            val primaryPendingIntent = PendingIntent.getActivity(
                context,
                0,
                primaryIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            setContentIntent(primaryPendingIntent)

            val onDismissIntent = SyncthingService.createIntent(
                context,
                SyncthingService.ACTION_RENOTIFY,
            )
            val onDismissPendingIntent = PendingIntent.getService(
                context,
                0,
                onDismissIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            setDeleteIntent(onDismissPendingIntent)

            // Inhibit 10-second delay when showing persistent notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
            }

            build()
        }

        return id to notification
    }

    fun cancelOppositePersistentNotification(id: Int) {
        val cancelId = when (id) {
            ID_PERSISTENT_STARTED -> ID_PERSISTENT_STOPPED
            ID_PERSISTENT_STOPPED -> ID_PERSISTENT_STARTED
            else -> throw IllegalArgumentException("Cancelling invalid notification: $id")
        }

        notificationManager.cancel(cancelId)
    }

    fun sendFailureNotification(exception: Exception) {
        val notification = Notification.Builder(context, CHANNEL_ID_FAILURE).run {
            val text = buildString {
                append(context.getString(R.string.notification_failure_run_message))

                val errorMsg = exception.toSingleLineString().trim()
                if (errorMsg.isNotEmpty()) {
                    append("\n\n")
                    append(errorMsg)
                }
            }

            setContentTitle(context.getString(R.string.notification_failure_run_title))
            if (text.isNotBlank()) {
                setContentText(text)
                style = Notification.BigTextStyle()
            }
            setSmallIcon(R.drawable.ic_notifications)

            build()
        }

        notificationManager.notify(ID_FAILURE, notification)
    }

    fun sendOrClearConflictsNotification(conflictsInfo: SyncthingService.ConflictsInfo) {
        val conflicts = conflictsInfo.items(context)
        if (conflicts.isEmpty()) {
            notificationManager.cancel(ID_CONFLICTS)
            return
        }

        val notification = Notification.Builder(context, CHANNEL_ID_CONFLICTS).run {
            val text = buildString {
                for ([i, conflict] in conflicts.withIndex()) {
                    if (i > 0) {
                        append("\n")
                    }
                    if (i == 3) {
                        append('…')
                        break
                    } else {
                        append(conflict.displayName)
                    }
                }
            }

            setContentTitle(context.resources.getQuantityString(
                R.plurals.notification_conflicts_title,
                conflicts.size,
                conflicts.size,
            ))
            setContentText(text)
            style = Notification.BigTextStyle()
            setSmallIcon(R.drawable.ic_notifications)

            val intent = Intent(context, ConflictsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            setContentIntent(pendingIntent)

            build()
        }

        notificationManager.notify(ID_CONFLICTS, notification)
    }

    fun sendOrClearAlertsNotification(alertCount: Int) {
        if (alertCount == 0) {
            notificationManager.cancel(ID_ALERTS)
            return
        }

        val notification = Notification.Builder(context, CHANNEL_ID_ALERTS).run {
            setContentTitle(context.resources.getQuantityString(
                R.plurals.notification_syncthing_alerts_title,
                alertCount,
                alertCount,
            ))
            setSmallIcon(R.drawable.ic_notifications)
            setOnlyAlertOnce(true)

            val intent = Intent(context, WebUiActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            setContentIntent(pendingIntent)

            build()
        }

        notificationManager.notify(ID_ALERTS, notification)
    }
}
