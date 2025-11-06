package com.rana_hoshyarsadeghi.myruns3

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val entries = mutableListOf<ExerciseEntry>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_history, container, false)
        listView = view.findViewById(R.id.history_list)
        adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, mutableListOf())
        listView.adapter = adapter
        loadHistory()

        listView.setOnItemClickListener { _, _, position, _ ->
            val entry = entries.getOrNull(position) ?: return@setOnItemClickListener
            val intent = Intent(requireContext(), DisplayEntryActivity::class.java)
            intent.putExtra("ENTRY_ID", entry.id)
            startActivity(intent)
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        // Reload whenever user comes back from Settings
        loadHistory()
    }

    private fun loadHistory() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getInstance(requireContext())
                val repo = ExerciseRepository(db)
                val data = repo.getAll()

                entries.clear()
                entries.addAll(data)

                // ✅ Correctly read "unit_preference" and normalize the value
                val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
                val rawPref = prefs.getString("unit_preference", "Kilometers") ?: "Kilometers"
                val isMiles = rawPref.lowercase(Locale.getDefault()).contains("mile")
                val unitLabel = if (isMiles) "mi" else "km"

                val dateFormat = SimpleDateFormat("EEE, MMM d yyyy h:mm a", Locale.getDefault())
                val entryStrings = data.map { e ->
                    val inputType = when (e.inputType) {
                        0 -> "Manual"
                        1 -> "GPS"
                        2 -> "Automatic"
                        else -> "Unknown"
                    }
                    val activityType = when (e.activityType) {
                        0 -> "Running"
                        1 -> "Cycling"
                        2 -> "Walking"
                        else -> "Other"
                    }

                    val date = dateFormat.format(Date(e.dateTime))
                    val distanceConverted = if (isMiles) {
                        // Convert meters to miles
                        e.distance * 0.000621371
                    } else {
                        // Convert meters to km
                        e.distance / 1000.0
                    }

                    val durationMin = e.duration / 60.0

                    "$inputType • $activityType on $date\n" +
                            "${"%.2f".format(distanceConverted)} $unitLabel, " +
                            "${"%.1f".format(durationMin)} mins"
                }

                withContext(Dispatchers.Main) {
                    adapter.clear()
                    adapter.addAll(entryStrings)
                }

            } catch (e: Exception) {
                Log.e("HistoryFragment", "Failed to load history", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error loading history", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}




