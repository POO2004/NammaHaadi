package com.example.nammahaadi

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val openMapButton = findViewById<Button>(R.id.openMapButton)

        openMapButton.setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }
    }
}