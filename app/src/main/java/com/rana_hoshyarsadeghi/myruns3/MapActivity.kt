package com.rana_hoshyarsadeghi.myruns3

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        val saveButton: Button = findViewById(R.id.button_save)
        val cancelButton: Button = findViewById(R.id.button_cancel)

        saveButton.setOnClickListener { finish() }
        cancelButton.setOnClickListener { finish() }
    }
}
