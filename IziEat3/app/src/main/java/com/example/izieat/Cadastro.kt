package com.example.izieat

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.izieat.databinding.ActivityCadastroBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.database.FirebaseDatabase
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private lateinit var binding: ActivityCadastroBinding

class Cadastro : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBinding.inflate(layoutInflater)

        val view = binding.root
        setContentView(view)

        //armazena a autenticação do firebase dentro da variavel
        val mAuth = FirebaseAuth.getInstance()

        //Verificação do formato e-mail
        checaEmail()

        //Ações do botão cadastrar
        binding.botaoCadastrar.setOnClickListener {

            val email = binding.email.text.toString()
            val senha = binding.senha.text.toString()

            if (checaCampos()){
                binding.cadastroProgressBar.visibility = View.VISIBLE

                mAuth.createUserWithEmailAndPassword(email, senha)
                    .addOnCompleteListener{ task ->
                        if (task.isSuccessful){

                            //dados para a classe usuario
                            val user = mAuth.currentUser
                            val userId = user?.uid?: ""
                            val nome = binding.nome.text.toString()
                            val sobrenome = binding.sobrenome.text.toString()
                            val email = binding.email.text.toString()
                            val dataCadastro = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                            //Cria um objeto usuario com os dados
                            val usuario = Usuario(userId, nome, sobrenome, email, dataCadastro)

                            //salva os dados no banco
                            val database = FirebaseDatabase.getInstance().reference
                            database.child("usuarios").child(userId).setValue(usuario)

                            //Mensagem de sucessso
                            val mensagem = "Usuário cadastrado com sucesso"
                            Toast.makeText(this,mensagem, Toast.LENGTH_LONG).show()
                            abrirMenu()
                        }
                    }
                    .addOnFailureListener { exception ->
                        val mensagemErro = when(exception) {
                        is FirebaseAuthWeakPasswordException -> "Digite uma senha com no mínimo 6 caracteres!"
                        is FirebaseAuthInvalidCredentialsException -> "Digite um e-mail válido!"
                        is FirebaseAuthUserCollisionException -> "E-mail já cadastrado"
                        is FirebaseNetworkException -> "Sem conexão com a internet"
                        else -> "Erro ao cadastrar"
                        }
                        val snackbar = Snackbar.make(view,mensagemErro,Snackbar.LENGTH_SHORT)
                        snackbar.setBackgroundTint(Color.RED)
                        snackbar.show()
                    }
                    binding.cadastroProgressBar.visibility = View.INVISIBLE
                    }
            }
        }


    private fun checaEmail() {
        binding.email.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val email = s.toString().trim()
                if (emailValido(email)) {
                    binding.email.setTextColor(
                        ContextCompat.getColor(
                            this@Cadastro,
                            android.R.color.black
                        )
                    )
                    binding.botaoCadastrar.isEnabled = true
                } else {
                    binding.email.setTextColor(
                        ContextCompat.getColor(
                            this@Cadastro,
                            R.color.red_dark
                        )
                    )
                    binding.email.error = "Insira um e-mail válido"
                    binding.botaoCadastrar.isEnabled = false

                }
            }

        })
    }

    fun emailValido(email: String): Boolean{
        val pattern = Patterns.EMAIL_ADDRESS
        return pattern.matcher(email).matches()
    }

    private fun checaCampos(): Boolean {

        // variaveis dos campos
        val nome = binding.nome.text.toString()
        val sobrenome = binding.sobrenome.text.toString()
        val email = binding.email.text.toString()
        val senha = binding.senha.text.toString()
        val confirmaSenha = binding.senha2.text.toString()

        if(nome.isEmpty()){
            binding.nome.error = "Campo obrigatório!"
            return false
        } else if (sobrenome.isEmpty()){
            binding.sobrenome.error = "Campo obrigatório!"
            return false
        } else if (email.isEmpty()){
            binding.email.error = "Campo obrigatório!"
            return false
        } else if (senha.isEmpty()){
            binding.senha.error = "Campo obrigatório!"
            return false
        } else if (confirmaSenha.isEmpty()){
            binding.senha2.error = "Campo obrigatório!"
            return false
        } else if (!senha.equals(confirmaSenha)){
            binding.senha2.error = "Senhas diferentes!"
            return false
        } else {
            return true
        }
    }

    private fun abrirMenu() {
        val intent = Intent(this, Menu::class.java)
        startActivity(intent)
        finish()
    }
}