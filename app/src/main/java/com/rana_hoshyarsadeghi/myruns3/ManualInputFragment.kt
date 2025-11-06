package com.rana_hoshyarsadeghi.myruns3

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class ManualInputActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_input)

        val listView: ListView = findViewById(R.id.list_manual_input)
        val items = listOf(
            "Date",
            "Time",
            "Duration",
            "Distance",
            "Calories",
            "Heart Rate",
            "Comment"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items
        )
        listView.adapter = adapter

        val saveButton: Button = findViewById(R.id.button_save)
        val cancelButton: Button = findViewById(R.id.button_cancel)

        saveButton.setOnClickListener { finish() }
        cancelButton.setOnClickListener { finish() }
    }
}

