package com.example.izieat

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.izieat.databinding.ActivityReceitasBuscaBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ReceitasBusca : AppCompatActivity() {
    private lateinit var binding: ActivityReceitasBuscaBinding
    private lateinit var recyclerViewResultados: RecyclerView
    private lateinit var receitas: ArrayList<Receita>
    private lateinit var databaseRef: DatabaseReference
    private var userInput: String? = null
    private lateinit var rAdapter: ReceitasSelecaoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceitasBuscaBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        recyclerViewResultados = binding.recyclerViewResultados
        recyclerViewResultados.layoutManager = LinearLayoutManager(this)
        recyclerViewResultados.setHasFixedSize(true)

        receitas = arrayListOf()
        rAdapter = ReceitasSelecaoAdapter(receitas)
        recyclerViewResultados.adapter = rAdapter

        loadAllRecipes()

        binding.edtReceita.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                userInput = s.toString()
                filterRecipes()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        binding.perfil2.setOnClickListener {
            perfil()
        }

        binding.home2.setOnClickListener {
            home()
        }
    }

    private fun loadAllRecipes() {
        databaseRef = FirebaseDatabase.getInstance().getReference("receitas")

        databaseRef.orderByChild("nome").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val allReceitas = mutableListOf<Receita>()

                for (receitaSnap in snapshot.children) {
                    val receitaData = receitaSnap.getValue(Receita::class.java)
                    receitaData?.let {
                        allReceitas.add(receitaData)
                    }
                }

                receitas.clear()
                receitas.addAll(allReceitas)
                rAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Lida com erros
            }
        })
    }

    private fun filterRecipes() {
        val updatedReceitas = mutableListOf<Receita>()

        for (receitaData in receitas) {
            if (receitaData.nome!!.contains(userInput!!, ignoreCase = true)) {
                updatedReceitas.add(receitaData)
            }
        }

        receitas.clear()
        receitas.addAll(updatedReceitas)
        rAdapter.notifyDataSetChanged()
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
