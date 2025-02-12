package com.example.izieat

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Toast
import com.example.izieat.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException

private lateinit var binding: ActivityMainBinding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        // O binding substitui o ViewByID
        val view = binding.root
        setContentView(view)

        //armazena a autenticação do firebase dentro da variavel
        val mAuth = FirebaseAuth.getInstance()
        binding.entrar.setOnClickListener{
            val email = binding.email.text.toString()
            val senha = binding.senha.text.toString()

            //Verifica se os campos estão vazios
            if (checaCampos()){
                //deixa a barra de progresso visivel
                binding.loginProgressBar.visibility = View.VISIBLE
                //faz a requisição de login utilizando email e senha
                mAuth.signInWithEmailAndPassword(email,senha)
                    .addOnCompleteListener { task ->
                        if(task.isSuccessful){

                            abrirMenu()

                        } else {
                            val error = task.exception?.message
                            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                            binding.loginProgressBar.visibility = View.INVISIBLE
                        }
                    }
                    .addOnFailureListener { exception ->
                        val mensagemErro = when(exception) {
                            is FirebaseNetworkException -> "Sem conexão com a internet"
                            is FirebaseAuthInvalidCredentialsException -> "E-mail ou senha incorretos!"
                            else -> "Erro no login"
                        }
                        val snackbar = Snackbar.make(view,mensagemErro, Snackbar.LENGTH_SHORT)
                        snackbar.setBackgroundTint(Color.RED)
                        snackbar.show()

                    }
            }
        }
        binding.mostrarSenha.setOnCheckedChangeListener { _ , isChecked ->
            if(isChecked) {
                binding.senha.transformationMethod = HideReturnsTransformationMethod.getInstance()
            } else {
                binding.senha.transformationMethod = PasswordTransformationMethod.getInstance()
            }
        }
        binding.cadastrar.setOnClickListener {
            cadastrar()
        }

        binding.esqueciSenha.setOnClickListener {
            esqueciSenha()
        }
    }

    private fun abrirMenu(){
        val intent = Intent(this, Menu::class.java)
        startActivity(intent)
        finish()
    }

    private fun cadastrar() {
        val intent = Intent(this, Cadastro::class.java)
        startActivity(intent)
        finish()
    }

    private fun esqueciSenha(){
        val intent = Intent(this, EsqueciSenha::class.java)
        startActivity(intent)
        finish()
    }

    private fun checaCampos(): Boolean {

        // variaveis dos campos
        val email = binding.email.text.toString()
        val senha = binding.senha.text.toString()

        if(email.isEmpty()){
            binding.email.error = "Campo obrigatório!"
            return false
        } else if (senha.isEmpty()){
            binding.senha.error = "Campo obrigatório!"
            return false
        } else {
            return true
        }
    }

}