package com.rana_hoshyarsadeghi.myruns3

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.rana_hoshyarsadeghi.myruns3.ExerciseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DisplayEntryActivity : AppCompatActivity() {

    private lateinit var detailsText: TextView
    private lateinit var deleteButton: Button
    private var entryId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_display_entry)

        detailsText = findViewById(R.id.text_entry_details)
        deleteButton = findViewById(R.id.button_delete)

        entryId = intent.getLongExtra("ENTRY_ID", -1)

        if (entryId == -1L) {
            detailsText.text = "Error: Invalid entry."
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val repo = ExerciseRepository(AppDatabase.getInstance(this@DisplayEntryActivity))
            val entry = repo.getById(entryId)

            entry?.let {
                val dateFormat = SimpleDateFormat("EEE, MMM d yyyy h:mm a", Locale.getDefault())
                val readable = """
                    Activity: ${it.activityType}
                    Input: ${it.inputType}
                    Date: ${dateFormat.format(Date(it.dateTime))}
                    Duration: ${it.duration} sec
                    Distance: ${String.format("%.2f", it.distance)} meters
                    Calories: ${it.calorie}
                    Heart Rate: ${it.heartRate}
                    Comment: ${it.comment}
                """.trimIndent()

                launch(Dispatchers.Main) {
                    detailsText.text = readable
                }
            }
        }
        deleteButton.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                val repo = ExerciseRepository(AppDatabase.getInstance(this@DisplayEntryActivity))
                val entry = repo.getById(entryId)
                entry?.let { repo.delete(it) }

                launch(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}

