package com.example.adaptiveinfotainment

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.adaptiveinfotainment.databinding.ActivityMainBinding
import com.example.adaptiveinfotainment.databinding.DialogSpeedLimitBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: CarSignalRepository
    private lateinit var speedLimitPrefs: SpeedLimitPreferences

    private var lastOverspeedState = false
    private var toneGenerator: ToneGenerator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        speedLimitPrefs = SpeedLimitPreferences(applicationContext)
        toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 80)

        updateSpeedLimitCard()

        binding.btnSetLimit.setOnClickListener {
            showSetLimitDialog()
        }

        repo = CarSignalRepository(applicationContext) { signals ->
            runOnUiThread { render(signals) }
        }
        repo.connect()
    }

    // ---------- US1: Adaptive layout based on steering position ----------
    private fun applyAdaptiveLayout(driverSeatLeft: Boolean) {
        binding.rootContainer.layoutDirection =
            if (driverSeatLeft) View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL
    }

    // ---------- US2: Custom speed limit dialog ----------
    private fun showSetLimitDialog() {
        val dialogBinding = DialogSpeedLimitBinding.inflate(layoutInflater)
        dialogBinding.inputSpeedLimit.inputType = InputType.TYPE_CLASS_NUMBER

        if (speedLimitPrefs.hasCustomLimit()) {
            dialogBinding.inputSpeedLimit.setText(
                speedLimitPrefs.getActiveLimit().toInt().toString()
            )
        }

        AlertDialog.Builder(this)
            .setTitle("Custom Speed Limit")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val input = dialogBinding.inputSpeedLimit.text.toString()
                val value = SpeedLogic.validateSpeedLimitInput(input)
                if (value != null) {
                    speedLimitPrefs.setCustomLimit(value)
                    updateSpeedLimitCard()
                }
            }
            .setNeutralButton("Reset to Default") { _, _ ->
                speedLimitPrefs.clearCustomLimit()
                updateSpeedLimitCard()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateSpeedLimitCard() {
        val limit = speedLimitPrefs.getActiveLimit()
        binding.speedLimitValue.text = "${limit.toInt()} MPH"
        binding.speedLimitSource.text =
            if (speedLimitPrefs.hasCustomLimit()) "Custom" else "Default"
    }

    // ---------- US3 + US4: Speed monitoring & overspeed alert ----------
    private fun render(signals: CarSignals) {
        applyAdaptiveLayout(signals.driverSeatLeft)

        val roundedSpeed = Math.round(signals.speedMph)
        binding.currentSpeedValue.text = roundedSpeed.toString()

        val limit = speedLimitPrefs.getActiveLimit()
        val isOverspeeding = SpeedLogic.isOverspeeding(signals.speedMph, limit)

        if (isOverspeeding) {
            binding.overspeedBanner.visibility = View.VISIBLE
            binding.currentSpeedValue.setTextColor(
                resources.getColor(R.color.alert_red, theme)
            )
            if (!lastOverspeedState) {
                playAlertSound()
            }
        } else {
            binding.overspeedBanner.visibility = View.INVISIBLE
            binding.currentSpeedValue.setTextColor(
                resources.getColor(R.color.white, theme)
            )
        }
        lastOverspeedState = isOverspeeding
    }

    private fun playAlertSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
    }

    override fun onDestroy() {
        repo.disconnect()
        toneGenerator?.release()
        super.onDestroy()
    }
}