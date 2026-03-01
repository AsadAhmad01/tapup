package com.asad.tapup.gesturebridge

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity

class ProxyLauncherActivity : AppCompatActivity() {

    private lateinit var gestureDetector: GestureDetector
    private lateinit var delegationController: DelegationController
    private val handler = Handler(Looper.getMainLooper())
    
    // We wait briefly for a double tap. If it doesn't happen, we delegate.
    private val DELEGATION_TIMEOUT_MS = 500L 
    private var delegationRunnable: Runnable? = null
    
    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        delegationController = DelegationController(this)
        
        // Setup Gesture Detector
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean {
                // Must return true to receive subsequent gesture events like double tap
                // Also cancel delegation so the timeout doesn't kill the activity mid-tap
                cancelDelegation()
                return true
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                cancelDelegation()
                Toast.makeText(this@ProxyLauncherActivity, "GestureBridge: Double Tap Detected!", Toast.LENGTH_SHORT).show()
                lockScreen()
                finish() // Exit immediately after locking
                return true
            }

            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                // If they just tapped once, immediately delegate
                delegateNow()
                return super.onSingleTapConfirmed(e)
            }
            
            override fun onLongPress(e: MotionEvent) {
                delegateNow()
                super.onLongPress(e)
            }
            
            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                // Any swipe/scroll -> immediately delegate
                delegateNow()
                return super.onScroll(e1, e2, distanceX, distanceY)
            }
        })
        
        // We must have a View that is capable of receiving touch events.
        // A transparent view added to the activity content will ensure touches
        // are trapped here and routed to our GestureDetector rather than 
        // falling through to nothing (if the system thinks we have no UI).
        val interceptView = View(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.TRANSPARENT)
            
            setOnTouchListener { _, event ->
                gestureDetector.onTouchEvent(event)
                // Consume the touch to enable double-tap chain tracking
                true
            }
        }
        setContentView(interceptView)
        
        // Schedule auto-delegation if no touch occurs within the timeout
        scheduleDelegation()
    }

    override fun onResume() {
        super.onResume()
        // If the user presses home while already on the proxy, reset the timer
        scheduleDelegation()
    }

    private fun scheduleDelegation() {
        cancelDelegation()
        delegationRunnable = Runnable { delegateNow() }
        handler.postDelayed(delegationRunnable!!, DELEGATION_TIMEOUT_MS)
    }

    private fun cancelDelegation() {
        delegationRunnable?.let { handler.removeCallbacks(it) }
        delegationRunnable = null
    }

    private fun delegateNow() {
        cancelDelegation()
        // Toast.makeText(this, "GestureBridge: Delegating to Real Launcher", Toast.LENGTH_SHORT).show()
        val success = delegationController.delegateToRealLauncher()
        if (!success) {
            Toast.makeText(this, "GestureBridge Error: Could not find your Real Launcher. Please use Onboarding App to reset settings.", Toast.LENGTH_LONG).show()
        }
        finish()
    }

    private fun lockScreen() {
        val intent = Intent(this, LockScreenAccessibilityService::class.java)
        intent.action = LockScreenAccessibilityService.ACTION_LOCK_SCREEN
        startService(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelDelegation()
    }
}
