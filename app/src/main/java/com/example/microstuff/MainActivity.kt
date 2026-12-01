package com.example.microstuff

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.btnEnter).setOnClickListener {
//            Toast.makeText(this, "Masuk ke Toko", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ProductListActivity::class.java))
        }

        findViewById<View>(R.id.login).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}