package com.example.izieat

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.izieat.databinding.ActivityIngredientesResultadosBinding
import com.google.firebase.database.*

class IngredientesResultados : AppCompatActivity() {
    private lateinit var recyclerViewResultados: RecyclerView // RecyclerView para exibir as receitas
    private lateinit var receitas: ArrayList<Receita> // Lista de receitas
    private lateinit var adapter: ItemReceitaAdapter // Adaptador para a RecyclerView
    private lateinit var databaseRef: DatabaseReference // Referência ao banco de dados Firebase
    private var ingredientesSelecionados: ArrayList<String>? = null // Lista de ingredientes selecionados

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityIngredientesResultadosBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        recyclerViewResultados = binding.recyclerViewResultados
        recyclerViewResultados.layoutManager = LinearLayoutManager(this)
        recyclerViewResultados.setHasFixedSize(true)

        receitas = arrayListOf() // Inicializa a lista de receitas vazia

        // Recebe os ingredientes selecionados
        ingredientesSelecionados = intent.getStringArrayListExtra("ingredientesSelecionados")

        getReceitasData() // Obtém os dados das receitas do banco de dados Firebase

        binding.perfil4.setOnClickListener {
            perfil()
        }

        binding.home4.setOnClickListener {
            home()
        }
    }

    // Obtém os dados das receitas do banco de dados Firebase
    private fun getReceitasData() {
        databaseRef = FirebaseDatabase.getInstance().getReference("receitas")

        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                receitas.clear()
                if (snapshot.exists()) {
                    for (receitaSnap in snapshot.children) {
                        val receitaData = receitaSnap.getValue(Receita::class.java)
                        receitas.add(receitaData!!)
                    }

                    // Filtra as receitas com base nos ingredientes selecionados
                    val receitasFiltradas = receitas.filter { receita ->
                        val ingredientesReceita = receita.ingredientes?.map { it.nome }?.toSet() ?: emptySet()
                        ingredientesSelecionados?.any { it in ingredientesReceita } ?: false
                    }

                    // Cria um adaptador com as receitas filtradas e os ingredientes selecionados
                    adapter = ItemReceitaAdapter(receitasFiltradas as ArrayList<Receita>, ingredientesSelecionados)
                    recyclerViewResultados.adapter = adapter // Define o adaptador na RecyclerView

                    // Chama a função para ordenar as receitas com base na correspondência
                    adapter.ordenarPorCorrespondencia()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Exibe uma mensagem de erro se houver problemas ao acessar o banco de dados
                Toast.makeText(
                    this@IngredientesResultados,
                    "Erro ao acessar o banco de dados: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    fun perfil() {
        val meuPerfilDialog = MeuPerfil(this)
        meuPerfilDialog.show()
    }

    fun home(){
        val intent = Intent(this, Menu::class.java)
        startActivity(intent)
        finish()
    }
}
