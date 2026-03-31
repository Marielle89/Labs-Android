package com.example.laba3

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class StorageActivity : AppCompatActivity() {
    private lateinit var jsonHelper: JsonHelper
    private lateinit var container: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_storage)

        jsonHelper = JsonHelper(this)
        container = findViewById(R.id.containerTickets)
        findViewById<Button>(R.id.buttonBack).setOnClickListener { finish() }

        refreshList()
    }

    private fun refreshList() {
        container.removeAllViews()
        val tickets = jsonHelper.getAllTickets()

        if (tickets.isEmpty()) {
            val tv = TextView(this)
            tv.text = "Сховище порожнє"
            tv.setPadding(20, 20, 20, 20)
            container.addView(tv)
            return
        }

        tickets.forEach { ticket ->
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 32)
                setBackgroundColor(android.graphics.Color.WHITE)
            }
            val tvInfo = TextView(this).apply {
                text = "Квиток №${ticket.id}\nВідправлення: ${ticket.departure}\nПрибуття: ${ticket.arrival}\nЧас: ${ticket.time}"
                textSize = 16f
                setPadding(10, 10, 10, 10)
            }

            val btnLayout = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

            val editBtn = Button(this).apply {
                text = "Змінити"
                setOnClickListener { showEditDialog(ticket) }
            }

            val deleteBtn = Button(this).apply {
                text = "Видалити"
                setOnClickListener {
                    jsonHelper.deleteTicket(ticket.id)
                    refreshList()
                }
            }

            btnLayout.addView(editBtn)
            btnLayout.addView(deleteBtn)
            itemLayout.addView(tvInfo)
            itemLayout.addView(btnLayout)
            container.addView(itemLayout)
        }
    }

    private fun showEditDialog(ticket: Ticket) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        val editDep = EditText(this).apply { setText(ticket.departure) }
        val editArr = EditText(this).apply { setText(ticket.arrival) }

        val radioGroupTime = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, 10, 0, 10)
        }

        val timeOptions = listOf("08:00", "12:00", "15:00", "22:00")

        var idToSelect = -1

        timeOptions.forEach { timeStr ->
            val rb = RadioButton(this).apply {
                text = timeStr
                id = View.generateViewId()
            }
            radioGroupTime.addView(rb)
            if (ticket.time == timeStr) {
                idToSelect = rb.id
            }
        }

        if (idToSelect != -1) {
            radioGroupTime.check(idToSelect)
        }

        root.addView(TextView(this).apply { text = "Пункт відправлення:" })
        root.addView(editDep)
        root.addView(TextView(this).apply { text = "Пункт прибуття:" })
        root.addView(editArr)
        root.addView(TextView(this).apply {
            text = "Оберіть новий час:"
            setPadding(0, 20, 0, 10)
        })
        root.addView(radioGroupTime)

        AlertDialog.Builder(this)
            .setTitle("Редагування квитка №${ticket.id}")
            .setView(root)
            .setPositiveButton("Зберегти") { _, _ ->
                val checkedId = radioGroupTime.checkedRadioButtonId
                if (checkedId != -1) {
                    val selectedRb = radioGroupTime.findViewById<RadioButton>(checkedId)
                    ticket.time = selectedRb.text.toString()
                }

                ticket.departure = editDep.text.toString()
                ticket.arrival = editArr.text.toString()

                jsonHelper.updateTicket(ticket)
                refreshList()
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }
}
