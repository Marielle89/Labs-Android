package com.example.laba3

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class ResultFragment : Fragment(R.layout.fragment_result) {

    interface OnResultActionListener {
        fun onFinishResult(shouldClearInputs: Boolean)
    }

    private var listener: OnResultActionListener? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnResultActionListener) listener = context
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val textViewResult = view.findViewById<TextView>(R.id.textViewResult)
        val btnOk = view.findViewById<Button>(R.id.buttonResultOk)
        val btnCancel = view.findViewById<Button>(R.id.buttonCancel)

        val dep = arguments?.getString("dep") ?: ""
        val arr = arguments?.getString("arr") ?: ""
        val time = arguments?.getString("time") ?: ""

        textViewResult.text = "Місце відправлення: $dep\nМісце прибуття: $arr\nЧас відправлення: $time"

        btnOk.setOnClickListener {
            val id = JsonHelper(requireContext()).saveNewTicket(dep, arr, time)
            Toast.makeText(requireContext(), "Квиток №$id успішно збережено", Toast.LENGTH_SHORT).show()
            listener?.onFinishResult(true)
        }

        btnCancel.setOnClickListener {
            listener?.onFinishResult(false)
        }
    }

    companion object {
        fun newInstance(dep: String, arr: String, time: String): ResultFragment {
            return ResultFragment().apply {
                arguments = Bundle().apply {
                    putString("dep", dep)
                    putString("arr", arr)
                    putString("time", time)
                }
            }
        }
    }
}