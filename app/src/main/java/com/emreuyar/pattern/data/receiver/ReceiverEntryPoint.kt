package com.emreuyar.pattern.data.receiver

import android.app.Application
import android.content.Context
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import com.emreuyar.pattern.domain.usecase.RescheduleRemindersUseCase
import com.emreuyar.pattern.notifications.NotificationHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/** What the broadcast receivers use, from Hilt. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface ReceiverEntryPoint {
    fun habitRepository(): HabitRepository
    fun reminderScheduler(): ReminderScheduler
    fun notificationHelper(): NotificationHelper
    fun rescheduleReminders(): RescheduleRemindersUseCase
}

/**
 * The receivers' dependencies, or null while Android backs up or restores the app's data: it then
 * runs the app as a plain [Application], without Hilt. A receiver with @AndroidEntryPoint would crash
 * there before its own code runs, and the crash would stop the restore. Null means there is nothing
 * to do: after a restore, RemindersOnThisDevice sets the reminders at the next launch.
 */
internal fun Context.receiverEntryPoint(): ReceiverEntryPoint? {
    val application = applicationContext
    if (application.javaClass == Application::class.java) return null
    return EntryPointAccessors.fromApplication(application, ReceiverEntryPoint::class.java)
}
