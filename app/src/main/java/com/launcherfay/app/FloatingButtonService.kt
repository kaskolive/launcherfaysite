package com.launcherfay.app

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import androidx.core.app.NotificationCompat

class FloatingButtonService : Service() {

    companion object {
        const val PREFS_NAME = "launcherfay_prefs"
        const val KEY_FLOATING_BUTTON_ENABLED = "floating_button_enabled"
        const val NOTIFICATION_ID = 1002
        const val CHANNEL_ID = "launcherfay_floating_channel"
    }

    private var windowManager: WindowManager? = null
    private var floatingButton: View? = null
    private var buttonParams: WindowManager.LayoutParams? = null
    private var isVisible = false

    // Dragging state
    private var initialX = 0f
    private var initialY = 0f
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun isFloatingButtonEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_FLOATING_BUTTON_ENABLED, false)
    }

    private fun getActiveSpaceId(context: Context): Long? {
        val prefs = getPrefs(context)
        val id = prefs.getLong("active_space_id", -1L)
        return if (id == -1L) null else id
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val context = applicationContext

            if (!isFloatingButtonEnabled(context)) {
                stopSelf()
                return START_NOT_STICKY
            }

            val spaceId = getActiveSpaceId(context)
            if (spaceId == null) {
                stopSelf()
                return START_NOT_STICKY
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForeground(NOTIFICATION_ID, createNotification(context))
            }

            showFloatingButton(context, spaceId)
        } catch (e: Exception) {
            stopSelf()
        }

        return START_STICKY
    }

    override fun onDestroy() {
        hideFloatingButton()
        super.onDestroy()
    }

    private fun createNotification(context: Context): android.app.Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                CHANNEL_ID,
                context.getString(com.launcherfay.app.R.string.app_name),
                android.app.NotificationManager.IMPORTANCE_LOW
            )
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(com.launcherfay.app.R.string.app_name))
            .setContentText("Плавающая кнопка активна")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun showFloatingButton(context: Context, spaceId: Long) {
        if (isVisible || floatingButton != null) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!android.provider.Settings.canDrawOverlays(context)) {
                stopSelf()
                return
            }
        }

        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val button = Button(context)
        button.text = "Launcherfay"
        button.setTextColor(android.graphics.Color.WHITE)
        button.setBackground(createOvalBackground())
        button.setPadding(24, 12, 24, 12)
        button.textSize = 14f
        button.alpha = 0.25f

        button.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = buttonParams!!.x.toFloat()
                    initialY = buttonParams!!.y.toFloat()
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    button.alpha = 0.6f
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - initialTouchX
                    val dy = event.rawY - initialTouchY
                    val dist = kotlin.math.sqrt((dx * dx + dy * dy).toDouble())
                    if (dist > 20.0) {
                        buttonParams!!.x = (initialX + dx).toInt()
                        buttonParams!!.y = (initialY + dy).toInt()
                        windowManager?.updateViewLayout(button, buttonParams)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    button.alpha = 0.25f
                    val dx = event.rawX - initialTouchX
                    val dy = event.rawY - initialTouchY
                    val dist = kotlin.math.sqrt((dx * dx + dy * dy).toDouble())
                    if (dist < 20.0) {
                        // Это клик — возвращаем на исходную позицию
                        buttonParams!!.x = initialX.toInt()
                        buttonParams!!.y = initialY.toInt()
                        windowManager?.updateViewLayout(button, buttonParams)
                        val intent = Intent(context, MainActivity::class.java).apply {
                            action = Intent.ACTION_MAIN
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra("space_id", spaceId)
                        }
                        context.startActivity(intent)
                    }
                    // Сохраняем новую позицию после перетаскивания
                    if (dist >= 20.0) {
                        initialX = buttonParams!!.x.toFloat()
                        initialY = buttonParams!!.y.toFloat()
                    }
                    true
                }
                else -> false
            }
        }

        val params = WindowManager.LayoutParams().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                type = WindowManager.LayoutParams.TYPE_PHONE
            }
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            width = WindowManager.LayoutParams.WRAP_CONTENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            x = 24
            y = 0
        }

        try {
            windowManager?.addView(button, params)
            floatingButton = button
            buttonParams = params
            isVisible = true
        } catch (e: Exception) {
            stopSelf()
        }
    }

    private fun createOvalBackground(): android.graphics.drawable.Drawable {
        val drawable = GradientDrawable()
        drawable.shape = GradientDrawable.OVAL
        drawable.setColor(android.graphics.Color.parseColor("#6200EE"))
        drawable.setSize(120, 60)
        return drawable
    }

    private fun hideFloatingButton() {
        isVisible = false
        floatingButton?.let { btn ->
            try {
                windowManager?.removeViewImmediate(btn)
            } catch (e: Exception) {
            }
            floatingButton = null
        }
        buttonParams = null
    }
}
