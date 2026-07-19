package com.safenest.child.core.enforcement

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppBlockerOverlay @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var currentOverlay: View? = null
    private val handler = Handler(Looper.getMainLooper())

    fun show(message: String, dismissible: Boolean = false) {
        if (!Settings.canDrawOverlays(context)) {
            Log.w(TAG, "Cannot draw overlays - permission not granted")
            return
        }

        handler.post {
            try {
                dismiss()

                val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.CENTER
                }

                val inflater = LayoutInflater.from(context)
                val view = inflater.inflate(R.layout.overlay_blocker, null)

                view.findViewById<TextView>(R.id.tvBlockMessage).text = message

                val btnOk = view.findViewById<Button>(R.id.btnOk)
                if (dismissible) {
                    btnOk.visibility = View.VISIBLE
                    btnOk.setOnClickListener {
                        dismiss()
                    }
                } else {
                    btnOk.visibility = View.GONE
                }

                view.setOnKeyListener { _, keyCode, event ->
                    if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                        true
                    } else {
                        false
                    }
                }

                wm.addView(view, params)
                currentOverlay = view
                Log.d(TAG, "Overlay shown: $message")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to show overlay", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    fun dismiss() {
        handler.post {
            try {
                currentOverlay?.let { view ->
                    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                    wm.removeViewImmediate(view)
                    currentOverlay = null
                    Log.d(TAG, "Overlay dismissed")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to dismiss overlay", e)
                currentOverlay = null
            }
        }
    }

    fun isShowing(): Boolean = currentOverlay != null

    companion object {
        private const val TAG = "AppBlockerOverlay"
    }
}
