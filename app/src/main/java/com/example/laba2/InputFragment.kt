package com.example.laba2

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment

class InputFragment : Fragment(R.layout.fragment_input) {

    interface OnDataSubmittedListener {
        fun onDataSubmitted(result: String)
    }

    private var listener: OnDataSubmittedListener? = null
    private var selectedTime: String = ""

    private lateinit var editTextDeparture: EditText
    private lateinit var editTextArrival: EditText
    private lateinit var radioGroupTime: RadioGroup

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnDataSubmittedListener) {
            listener = context
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editTextDeparture = view.findViewById(R.id.editTextDeparture)
        editTextArrival = view.findViewById(R.id.editTextArrival)
        radioGroupTime = view.findViewById(R.id.radioGroupTime)
        val buttonOK = view.findViewById<Button>(R.id.buttonOK)

        radioGroupTime.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) {
                val selectedRadioButton = view.findViewById<RadioButton>(checkedId)
                selectedTime = selectedRadioButton.text.toString()
            } else {
                selectedTime = ""
            }
        }

        buttonOK.setOnClickListener {
            val departure = editTextDeparture.text.toString().trim()
            val arrival = editTextArrival.text.toString().trim()

            if (departure.isEmpty() || arrival.isEmpty()) {
                Toast.makeText(requireContext(), "Заповніть обидва поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedTime.isEmpty()) {
                Toast.makeText(requireContext(), "Оберіть час відправлення", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = "Місце відправлення: $departure\nМісце прибуття: $arrival\nЧас відправлення: $selectedTime"
            listener?.onDataSubmitted(result)
        }
    }

    fun clearInputs() {
        editTextDeparture.text.clear()
        editTextArrival.text.clear()
        radioGroupTime.clearCheck()
        selectedTime = ""
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}