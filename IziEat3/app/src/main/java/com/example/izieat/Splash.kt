package com.example.izieat

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler


class Splash : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val splashTimeOut: Long = 5000 // Tempo de exibição do splash em milissegundos (5 segundos)

        // Após o tempo definido, iniciar a próxima Activity e fechar a tela de splash
        Handler().postDelayed({
            val intent = Intent(this@Splash, Menu::class.java)
            startActivity(intent)
            finish()
        }, splashTimeOut)
    }

}