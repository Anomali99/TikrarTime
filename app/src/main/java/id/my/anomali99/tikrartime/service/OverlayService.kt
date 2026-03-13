package id.my.anomali99.tikrartime.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.service.quicksettings.TileService
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import id.my.anomali99.tikrartime.R
import id.my.anomali99.tikrartime.data.repository.MemorizationRepository
import id.my.anomali99.tikrartime.ui.overlay.OverlayScreen
import id.my.anomali99.tikrartime.ui.overlay.OverlayViewModel

class OverlayService : LifecycleService(), SavedStateRegistryOwner, ViewModelStoreOwner {

    companion object {
        var isRunning = false
            private set
    }

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: ComposeView
    private lateinit var viewModel: OverlayViewModel
    private lateinit var windowLayoutParams: WindowManager.LayoutParams

    private val toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)

    private val savedStateRegistryController = SavedStateRegistryController.Companion.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val store = ViewModelStore()
    override val viewModelStore: ViewModelStore get() = store

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        updateQuickSettingsTile()
        savedStateRegistryController.performRestore(null)

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val repository = MemorizationRepository(applicationContext)
        viewModel = OverlayViewModel(repository)

        windowLayoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 300
        }

        overlayView = ComposeView(this).apply {
            val serviceOwner = this@OverlayService
            this.setViewTreeLifecycleOwner(serviceOwner)
            this.setViewTreeViewModelStoreOwner(serviceOwner)
            this.setViewTreeSavedStateRegistryOwner(serviceOwner)

            val currentView = this

            setContent {
                if (viewModel.playAlarmTrigger) {
                    playAlarm()
                    viewModel.onAlarmPlayed()
                }

                OverlayScreen(
                    viewModel = viewModel,
                    onClose = { stopSelf() },
                    onDrag = { dragX, dragY ->
                        windowLayoutParams.x += dragX.toInt()
                        windowLayoutParams.y += dragY.toInt()
                        windowManager.updateViewLayout(currentView, windowLayoutParams)
                    },
                    onDragEnd = { snapToEdge() },
                    onToggleInputMode = { enableInput ->
                        updateInputMode(enableInput)
                    }
                )
            }
        }

        windowManager.addView(overlayView, windowLayoutParams)
        startForegroundServiceNotification()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)

        if (::viewModel.isInitialized) {
            viewModel.saveSession("Auto-save (App Closed)")
        }

        stopSelf()
    }

    private fun updateInputMode(enableInput: Boolean) {
        if (enableInput) {
            windowLayoutParams.flags = windowLayoutParams.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
        } else {
            windowLayoutParams.flags = windowLayoutParams.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        windowManager.updateViewLayout(overlayView, windowLayoutParams)
    }

    private fun playAlarm() {
        try {
            toneGenerator.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 1000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun snapToEdge() {
        val screenWidth = resources.displayMetrics.widthPixels
        val viewWidth = overlayView.width
        val margin = 0

        val middle = screenWidth / 2
        val currentCenterX = windowLayoutParams.x + (viewWidth / 2)
        val isRight = currentCenterX >= middle

        viewModel.updateSide(isRight)

        val targetX = if (!isRight) margin else screenWidth - viewWidth - margin
        windowLayoutParams.x = targetX
        windowManager.updateViewLayout(overlayView, windowLayoutParams)
    }

    private fun startForegroundServiceNotification() {
        val channelId = "tikrar_service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "TikrarTime Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("TikrarTime Aktif")
            .setContentText("Ketuk bola untuk membuka menu.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                1,
                notification,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                else
                    0
            )
        } else {
            startForeground(1, notification)
        }
    }

    private fun updateQuickSettingsTile() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            TileService.requestListeningState(
                this,
                ComponentName(this, TikrarTileService::class.java)
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        updateQuickSettingsTile()
        toneGenerator.release()
        if (::overlayView.isInitialized) windowManager.removeView(overlayView)
    }
}