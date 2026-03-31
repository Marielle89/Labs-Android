package com.example.laba3

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment

class InputFragment : Fragment(R.layout.fragment_input) {

    interface OnDataSubmittedListener {
        fun onDataSubmitted(dep: String, arr: String, time: String)
    }

    private var listener: OnDataSubmittedListener? = null
    private var selectedTime: String = ""
    private lateinit var editTextDeparture: EditText
    private lateinit var editTextArrival: EditText
    private lateinit var radioGroupTime: RadioGroup

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnDataSubmittedListener) listener = context
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editTextDeparture = view.findViewById(R.id.editTextDeparture)
        editTextArrival = view.findViewById(R.id.editTextArrival)
        radioGroupTime = view.findViewById(R.id.radioGroupTime)
        val buttonOK = view.findViewById<Button>(R.id.buttonOK)
        val buttonOpen = view.findViewById<Button>(R.id.buttonOpenStorage)

        radioGroupTime.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) {
                val rb = view.findViewById<RadioButton>(checkedId)
                selectedTime = rb.text.toString()
            }
        }

        buttonOK.setOnClickListener {
            val dep = editTextDeparture.text.toString().trim()
            val arr = editTextArrival.text.toString().trim()

            if (dep.isNotEmpty() && arr.isNotEmpty() && selectedTime.isNotEmpty()) {
                listener?.onDataSubmitted(dep, arr, selectedTime)
            } else {
                Toast.makeText(requireContext(), "Заповніть усі поля", Toast.LENGTH_SHORT).show()
            }
        }

        buttonOpen.setOnClickListener {
            startActivity(Intent(requireContext(), StorageActivity::class.java))
        }
    }

    fun clearInputs() {
        editTextDeparture.text.clear()
        editTextArrival.text.clear()
        radioGroupTime.clearCheck()
        selectedTime = ""
    }
}