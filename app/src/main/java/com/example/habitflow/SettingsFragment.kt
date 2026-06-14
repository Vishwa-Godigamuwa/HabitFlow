package com.example.habitflow

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.util.*

class SettingsFragment : Fragment() {

    private lateinit var prefs: android.content.SharedPreferences
    private lateinit var reminderSwitch: Switch
    private lateinit var reminderTimeText: TextView
    private lateinit var btnSetTime: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        prefs = requireContext().getSharedPreferences("HabitFlow", Context.MODE_PRIVATE)

        reminderSwitch = view.findViewById(R.id.switch_reminder)
        reminderTimeText = view.findViewById(R.id.text_reminder_time)
        btnSetTime = view.findViewById(R.id.btn_set_time)

        // Load saved settings
        val isEnabled = prefs.getBoolean("reminder_enabled", false)
        val hour = prefs.getInt("reminder_hour", 9)
        val minute = prefs.getInt("reminder_minute", 0)

        reminderSwitch.isChecked = isEnabled
        updateTimeText(hour, minute)

        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("reminder_enabled", isChecked).apply()

            if (isChecked) {
                scheduleReminder(hour, minute)
                Toast.makeText(context, "Hydration reminders enabled", Toast.LENGTH_SHORT).show()
            } else {
                cancelReminder()
                Toast.makeText(context, "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
            }
        }

        btnSetTime.setOnClickListener {
            showTimePicker(hour, minute)
        }

        val btnLogout = view.findViewById<Button>(R.id.btn_logout)

        btnLogout.setOnClickListener {
            // Clear logged in user
            prefs.edit().remove("logged_in_user").apply()

            // Go back to login
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }

    private fun showTimePicker(currentHour: Int, currentMinute: Int) {
        TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->
            prefs.edit()
                .putInt("reminder_hour", selectedHour)
                .putInt("reminder_minute", selectedMinute)
                .apply()

            updateTimeText(selectedHour, selectedMinute)

            if (reminderSwitch.isChecked) {
                scheduleReminder(selectedHour, selectedMinute)
                Toast.makeText(context, "Reminder time updated", Toast.LENGTH_SHORT).show()
            }
        }, currentHour, currentMinute, false).show()
    }

    private fun updateTimeText(hour: Int, minute: Int) {
        val timeString = String.format("%02d:%02d", hour, minute)
        reminderTimeText.text = "Reminder time: $timeString"
    }

    private fun scheduleReminder(hour: Int, minute: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)

            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        // Schedule repeating alarm
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_HOUR * 2, // Every 2 hours
            pendingIntent
        )
    }

    private fun cancelReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }
}
