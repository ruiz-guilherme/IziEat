package com.example.izieat

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.izieat.databinding.ActivityEsqueciSenhaBinding
import com.example.izieat.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

private lateinit var binding: ActivityEsqueciSenhaBinding

class EsqueciSenha : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEsqueciSenhaBinding.inflate(layoutInflater)
        // O binding substitui o ViewByID
        val view = binding.root
        setContentView(view)

        val changePasswordButton = binding.enviar
        changePasswordButton.setOnClickListener {
            // Enviar um email para o usuário para redefinir a senha
            val emailAddress = binding.email.text.toString()

            if (!emailAddress.isNullOrEmpty()) {
                auth.sendPasswordResetEmail(emailAddress)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            // Envio de e-mail bem-sucedido
                            Toast.makeText(
                                this,
                                "Um email de redefinição de senha foi enviado para o seu endereço de email.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            // Falha no envio de e-mail
                            Toast.makeText(
                                this,
                                "Falha ao enviar o email de redefinição de senha. Verifique seu endereço de email.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        voltarLogin()
                    }
            } else {
                // O usuário não tem um endereço de email associado à conta
                Toast.makeText(
                    this,
                    "Sua conta não possui um endereço de email associado.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun voltarLogin(){
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }
}