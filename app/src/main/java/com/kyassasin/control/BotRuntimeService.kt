package com.kyassasin.control
import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import java.io.File
class BotRuntimeService : Service() {
    companion object { const val ACTION_START="com.kyassasin.control.START"; private const val CHANNEL="kcs_runtime"; private const val ID=4101; @Volatile private var started=false }
    external fun startNodeWithArguments(args: Array<String>): Int
    override fun onCreate() { super.onCreate(); createChannel() }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(ID,notification("Menyiapkan runtime"))
        if (!started) {
            started=true
            Thread {
                try {
                    System.loadLibrary("node"); System.loadLibrary("native-lib")
                    val bootstrap=File(filesDir,"kcs/bootstrap.js"); bootstrap.parentFile?.mkdirs()
                    if(!bootstrap.exists()) assets.open("bootstrap.js").use { input -> bootstrap.outputStream().use(input::copyTo) }
                    startNodeWithArguments(arrayOf("node",bootstrap.absolutePath,filesDir.absolutePath))
                } catch (_: Throwable) { started=false; stopSelf() }
            }.start()
        }
        return START_STICKY
    }
    private fun createChannel() { if(Build.VERSION.SDK_INT>=26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL,"KCS Bot Runtime",NotificationManager.IMPORTANCE_LOW)) }
    private fun notification(msg:String): Notification {
        val b=if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,CHANNEL) else Notification.Builder(this)
        return b.setContentTitle("Kyassasin Control System").setContentText(msg).setSmallIcon(android.R.drawable.stat_notify_sync).setOngoing(true).build()
    }
    override fun onBind(intent:Intent?): IBinder?=null
}
