package com.example.laba1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class MainActivity : AppCompatActivity() {
    private lateinit var editTextDeparture: EditText
    private lateinit var editTextArrival: EditText
    private lateinit var radioGroupTime: RadioGroup
    private lateinit var buttonOK: Button
    private lateinit var textViewResult: TextView
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main))
        { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top,
                systemBars.right, systemBars.bottom)
            insets
        }

        editTextDeparture = findViewById(R.id.editTextDeparture)
        editTextArrival = findViewById(R.id.editTextArrival)
        radioGroupTime = findViewById(R.id.radioGroupTime)
        buttonOK = findViewById(R.id.buttonOK)
        textViewResult = findViewById(R .id.textViewResult)

        radioGroupTime.setOnCheckedChangeListener {group, checkedId
            ->
            val selectedRadioButton =
                findViewById<RadioButton>(checkedId)
            selectedTime = selectedRadioButton.text.toString()
        }

        buttonOK.setOnClickListener {
            val departure = editTextDeparture.text.toString().trim()
            val arrival = editTextArrival.text.toString().trim()
            if (departure.isEmpty() || arrival.isEmpty()) {
                Toast.makeText(this, "Заповніть обидва поля",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Оберіть час відправлення",
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val result = " Місце відправлення: $departure\n" + "Місце прибуття: $arrival\n" + "Час відправлення: $selectedTime"
            textViewResult.text = result
        }
    }
}
