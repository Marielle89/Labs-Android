package com.example.laba2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), InputFragment.OnDataSubmittedListener, ResultFragment.OnCancelListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, InputFragment(), "INPUT_FRAGMENT")
                .commit()
        }
    }

    override fun onDataSubmitted(result: String) {
        val resultFragment = ResultFragment.newInstance(result)
        val inputFragment = supportFragmentManager.findFragmentByTag("INPUT_FRAGMENT")

        val transaction = supportFragmentManager.beginTransaction()
        if (inputFragment != null) {
            transaction.hide(inputFragment)
        }
        transaction.add(R.id.fragment_container, resultFragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onCancel() {
        supportFragmentManager.popBackStackImmediate()
        val inputFragment = supportFragmentManager.findFragmentByTag("INPUT_FRAGMENT") as? InputFragment
        inputFragment?.clearInputs()
    }
}