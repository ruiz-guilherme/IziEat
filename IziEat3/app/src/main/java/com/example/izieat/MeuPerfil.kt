package com.example.izieat

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.concurrent.TimeUnit

class MeuPerfil(context: Context) : Dialog(context) {
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meu_perfil)

        val userId = auth.currentUser?.uid
        val nomeTextView = findViewById<TextView>(R.id.welcomeTextView)
        val emailTextView = findViewById<TextView>(R.id.emailTextView)
        val daysLoggedInTextView = findViewById<TextView>(R.id.daysLoggedInTextView)

        // Consulta no banco para pegar as informações
        val databaseRef = FirebaseDatabase.getInstance().getReference("usuarios/$userId")
        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nome = snapshot.child("nome").value.toString()
                val sobrenome = snapshot.child("sobrenome").value.toString()
                val email = snapshot.child("email").value.toString()
                val dataCadastro = snapshot.child("dataCadastro").value.toString()

                val nomeCompleto = "$nome $sobrenome"
                val nomeEmail = "Nome: $nomeCompleto"
                val emailText = "Email: $email"
                nomeTextView.text = nomeEmail
                emailTextView.text = emailText

                // Calcular quantos dias o usuário está logado
                val currentDate = Date()
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                val registrationDate = dateFormat.parse(dataCadastro)

                val dateFormatOutput = SimpleDateFormat("yyyy-MM-dd")
                val registrationDateFormatted = dateFormatOutput.format(registrationDate)

                val daysLoggedIn = TimeUnit.DAYS.convert(
                    currentDate.time - registrationDate.time,
                    TimeUnit.MILLISECONDS
                ).toInt()

                daysLoggedInTextView.text = "Você está cadastrado há $daysLoggedIn dias desde $registrationDateFormatted."
            }

            override fun onCancelled(error: DatabaseError) {
                // Tratar erro
            }
        })

        val changePasswordButton = findViewById<Button>(R.id.changePasswordButton)
        changePasswordButton.setOnClickListener {
            // Enviar um email para o usuário para redefinir a senha
            val user = auth.currentUser
            val emailAddress = user?.email

            if (!emailAddress.isNullOrEmpty()) {
                auth.sendPasswordResetEmail(emailAddress)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            // Envio de e-mail bem-sucedido
                            Toast.makeText(context, "Um email de redefinição de senha foi enviado para o seu endereço de email.", Toast.LENGTH_SHORT).show()
                        } else {
                            // Falha no envio de e-mail
                            Toast.makeText(context, "Falha ao enviar o email de redefinição de senha. Verifique seu endereço de email.", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                // O usuário não tem um endereço de email associado à conta
                Toast.makeText(context, "Sua conta não possui um endereço de email associado.", Toast.LENGTH_SHORT).show()
            }
        }

        val logoutButton = findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            auth.signOut()
            // Redirecionar o usuário para a tela de login
            val intent = Intent(context, MainActivity::class.java)
            context.startActivity(intent)
            dismiss()
    }
}}
