package com.example.laba3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(),
    InputFragment.OnDataSubmittedListener,
    ResultFragment.OnResultActionListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, InputFragment(), "INPUT")
                .commit()
        }
    }

    override fun onDataSubmitted(dep: String, arr: String, time: String) {
        val resFragment = ResultFragment.newInstance(dep, arr, time)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, resFragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onFinishResult(shouldClearInputs: Boolean) {
        supportFragmentManager.popBackStack()
        if (shouldClearInputs) {
            val inputFrag = supportFragmentManager.findFragmentByTag("INPUT") as? InputFragment
            inputFrag?.clearInputs()
        }
    }
}