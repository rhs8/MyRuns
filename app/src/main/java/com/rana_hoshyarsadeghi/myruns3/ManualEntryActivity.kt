package com.rana_hoshyarsadeghi.myruns3

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.rana_hoshyarsadeghi.myruns3.ExerciseEntry
import com.rana_hoshyarsadeghi.myruns3.ExerciseRepository
import com.rana_hoshyarsadeghi.myruns3.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ManualEntryActivity : AppCompatActivity() {

    private lateinit var dateText: TextView
    private lateinit var timeText: TextView
    private lateinit var durationText: TextView
    private lateinit var distanceText: TextView
    private lateinit var caloriesText: TextView
    private lateinit var heartRateText: TextView
    private lateinit var commentText: TextView
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_entry)

        dateText = findViewById(R.id.text_date)
        timeText = findViewById(R.id.text_time)
        durationText = findViewById(R.id.text_duration)
        distanceText = findViewById(R.id.text_distance)
        caloriesText = findViewById(R.id.text_calories)
        heartRateText = findViewById(R.id.text_heart_rate)
        commentText = findViewById(R.id.text_comment)
        saveButton = findViewById(R.id.button_save)
        cancelButton = findViewById(R.id.button_cancel)

        listOf(
            dateText, timeText, durationText, distanceText,
            caloriesText, heartRateText, commentText
        ).forEach { view ->
            view.isClickable = true
            view.isFocusable = true
            view.setOnClickListener { onTextClicked(view.id) }
        }

        saveButton.setOnClickListener {
            saveToDatabase()
        }
        cancelButton.setOnClickListener {
            finish()
        }
    }
    private fun saveToDatabase() {
        val repo = ExerciseRepository(AppDatabase.getInstance(this))

        val entry = ExerciseEntry(
            inputType = 0, // Manual
            activityType = 0, // default (e.g., Running)
            dateTime = calendar.timeInMillis,
            duration = durationText.text.toString().toDoubleOrNull() ?: 0.0,
            distance = distanceText.text.toString().toDoubleOrNull() ?: 0.0,
            avgPace = 0.0,
            avgSpeed = 0.0,
            calorie = caloriesText.text.toString().toDoubleOrNull() ?: 0.0,
            climb = 0.0,
            heartRate = heartRateText.text.toString().toDoubleOrNull() ?: 0.0,
            comment = commentText.text.toString()
        )

        lifecycleScope.launch(Dispatchers.IO) {
            repo.insert(entry)
        }

        runOnUiThread {
            android.widget.Toast.makeText(
                this,
                "Entry saved!",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }

    private fun onTextClicked(id: Int) {
        when (id) {
            R.id.text_date -> showDatePicker()
            R.id.text_time -> showTimePicker()
            R.id.text_duration -> showInputDialog("Duration", durationText)
            R.id.text_distance -> showInputDialog("Distance", distanceText)
            R.id.text_calories -> showInputDialog("Calories", caloriesText)
            R.id.text_heart_rate -> showInputDialog("Heart Rate", heartRateText)
            R.id.text_comment -> showInputDialog("Comment", commentText)
        }
    }

    private fun showDatePicker() {
        val listener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(year, month, day)
            val format = SimpleDateFormat("EEE, MMM d yyyy", Locale.getDefault())
            dateText.text = format.format(calendar.time)
        }

        DatePickerDialog(
            this, listener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val listener = TimePickerDialog.OnTimeSetListener { _, hour, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            val format = SimpleDateFormat("h:mm a", Locale.getDefault())
            timeText.text = format.format(calendar.time)
        }

        TimePickerDialog(
            this, listener,
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun showInputDialog(title: String, target: TextView) {
        val input = EditText(this)
        input.hint = "Enter $title"

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                target.text = input.text.toString()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}




