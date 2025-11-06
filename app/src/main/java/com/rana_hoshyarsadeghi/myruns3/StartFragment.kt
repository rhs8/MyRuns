package com.rana_hoshyarsadeghi.myruns3

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.fragment.app.Fragment

class StartFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_start, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val inputSpinner: Spinner = view.findViewById(R.id.spinner_input_type)
        val activitySpinner: Spinner = view.findViewById(R.id.spinner_activity_type)
        val startButton: Button = view.findViewById(R.id.button_start)

        val inputAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.input_types,
            android.R.layout.simple_spinner_item
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        inputSpinner.adapter = inputAdapter

        val activityAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.activity_types,
            android.R.layout.simple_spinner_item
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        activitySpinner.adapter = activityAdapter

        startButton.setOnClickListener {
            val selectedInput = inputSpinner.selectedItem.toString()

            when (selectedInput) {
                "Manual Entry" -> {
                    val intent = Intent(requireContext(), ManualEntryActivity::class.java)
                    startActivity(intent)
                }
                "GPS", "Automatic" -> {
                    val intent = Intent(requireContext(), MapActivity::class.java)
                    startActivity(intent)
                }
            }
        }
    }
}


