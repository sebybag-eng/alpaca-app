package com.example.alpacahelper

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class WebSocketActivity : AppCompatActivity() {

    private var wsManager: WebSocketManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val urlInput = findViewById<EditText>(R.id.serverUrlInput)
        val startButton = findViewById<Button>(R.id.startButton)

        startButton.setOnClickListener {
            val url = urlInput.text.toString().trim()

            if (url.isEmpty()) {
                Toast.makeText(this, "আগে URL পেস্ট করো", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            wsManager = WebSocketManager(url)
            wsManager?.connect()
            Toast.makeText(this, "Connecting...", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        wsManager?.disconnect()
    }
}
