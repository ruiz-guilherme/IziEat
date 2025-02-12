package com.example.izieat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Menu : AppCompatActivity(){
    private lateinit var recyclerViewTop3: RecyclerView
    private lateinit var databaseRef: DatabaseReference
    private lateinit var receitas: ArrayList<Receita>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        //Exbição do Top 3
        recyclerViewTop3 = findViewById(R.id.recyclerViewTop3)
        recyclerViewTop3.layoutManager = LinearLayoutManager(this)
        recyclerViewTop3.setHasFixedSize(true)

        receitas = arrayListOf<Receita>()

        getReceitasTop3()
    }

    public override fun onStart() {
        super.onStart();
        val currentUser = FirebaseAuth.getInstance().currentUser

        //Caso não esteja logado joga para a página de login
        if (currentUser == null){
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        //Pega o UID do usuário logado
        val userId = currentUser?.uid

        //Consulta no banco para pegar as informações
        val databaseRef = FirebaseDatabase.getInstance().getReference("usuarios/$userId")
        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nome = snapshot.child("nome").value.toString()
                val sobrenome = snapshot.child("sobrenome").value.toString()

                val nomeUsuario = "$nome $sobrenome"

                // Atualizar um elemento da interface do usuário com o nome do usuário
                val nomeTextView = findViewById<TextView>(R.id.nomeTextView)
                nomeTextView.text = "Olá, $nomeUsuario!"
            }

            override fun onCancelled(error: DatabaseError) {
                //não faz nada
            }
        })

    }

    private fun getReceitasTop3() {
        databaseRef = FirebaseDatabase.getInstance().getReference("receitas")

        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                receitas.clear()
                if (snapshot.exists()) {
                    for (receitaSnap in snapshot.children) {
                        val receitaData = receitaSnap.getValue(Receita::class.java)
                        receitas.add(receitaData!!)
                    }
                    Log.d("TagResultados", "Total de receitas: ${receitas.size}")

                    val receitasFiltradas = receitas.filter { receita ->
                        receita.tag == "#TOP3"
                    }

                    Log.d("TagResultados", "Receitas filtradas: ${receitasFiltradas.size}")
                    val rAdapter = Top3Adapter(receitasFiltradas as ArrayList<Receita>)
                    recyclerViewTop3.adapter = rAdapter
                }
            }

            override fun onCancelled(error: DatabaseError) {
                //nao faz nada
            }
        })
    }

    fun buscarReceitas(view: View) {
        val intent = Intent(this, ReceitasBusca::class.java)
        startActivity(intent)
    }

    fun buscarIngredientes(view: View) {
        val intent = Intent(this, IngredientesBusca::class.java)
        startActivity(intent)
    }

    fun perfil(view: View){
        val meuPerfilDialog = MeuPerfil(this)
        meuPerfilDialog.show()
    }
}