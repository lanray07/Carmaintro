package com.carmaintro.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class ReminderWorker(context:Context,params:WorkerParameters):CoroutineWorker(context,params) {
    override suspend fun doWork():Result {
        val prefs=applicationContext.getSharedPreferences("preferences",0)
        if(!prefs.getBoolean("reminders",false)) return Result.success()
        val language=prefs.getString("language","").orEmpty()
        val localized=if(language.isEmpty()) applicationContext else applicationContext.createConfigurationContext(android.content.res.Configuration(applicationContext.resources.configuration).apply {setLocale(java.util.Locale.forLanguageTag(language))})
        val dao=GarageDatabase.get(applicationContext).dao()
        val entries=dao.entries().first()
        val vehicles=dao.vehicles().first().filterNot {it.archived}
        val schedules=dao.schedules().first()
        val due=vehicles.any { vehicle ->
            val mileage=entries.filter {it.vehicleId==vehicle.id && it.odometer.isNotBlank()}.maxWithOrNull(compareBy<LogEntry> {it.date}.thenBy {it.createdAt})?.odometer?.toBigDecimalOrNull()
            schedules.filter {it.vehicleId==vehicle.id}.any {Calculations.due(it,LocalDate.now(),mileage)=="overdue"}
        }
        val manager=applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("maintenance",localized.getString(R.string.maintenance),NotificationManager.IMPORTANCE_DEFAULT).apply {lockscreenVisibility=android.app.Notification.VISIBILITY_PRIVATE})
        if(!due) {manager.cancel(100);return Result.success()}
        val permitted=Build.VERSION.SDK_INT<33 || ContextCompat.checkSelfPermission(applicationContext,Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED
        if(permitted && NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            val intent=android.app.PendingIntent.getActivity(applicationContext,0,android.content.Intent(applicationContext,MainActivity::class.java),android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)
            val notification=NotificationCompat.Builder(applicationContext,"maintenance").setSmallIcon(R.drawable.ic_monochrome).setContentTitle(localized.getString(R.string.app_name)).setContentText(localized.getString(R.string.reminder_generic)).setContentIntent(intent).setAutoCancel(true).setOnlyAlertOnce(true).setVisibility(NotificationCompat.VISIBILITY_PRIVATE).build()
            manager.notify(100,notification)
        }
        return Result.success()
    }
}
object Reminders {
    fun configure(context:Context,enabled:Boolean) {
        context.getSharedPreferences("preferences",0).edit().putBoolean("reminders",enabled).apply()
        val manager=WorkManager.getInstance(context)
        if(enabled) manager.enqueueUniquePeriodicWork("maintenance",ExistingPeriodicWorkPolicy.UPDATE,PeriodicWorkRequestBuilder<ReminderWorker>(24,TimeUnit.HOURS).build())
        else {manager.cancelUniqueWork("maintenance");context.getSystemService(NotificationManager::class.java).cancel(100)}
    }
}
