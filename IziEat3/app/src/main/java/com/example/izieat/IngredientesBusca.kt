package com.example.izieat

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.izieat.databinding.ActivityIngredientesBuscaBinding
import java.util.Locale

class IngredientesBusca : AppCompatActivity() {
    private lateinit var binding: ActivityIngredientesBuscaBinding
    private val ingredientesAdapter = IngredienteAdapter(false)
    private val selecionadosAdapter = IngredienteAdapter(true)
    private val listaOriginal = mutableListOf<Ingrediente>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIngredientesBuscaBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        // armazenar a lista original de ingredientes
        listaOriginal.addAll(IngredienteData.ingredientesLista)

        // configura o adaptador de ingredientes com a lista original
        ingredientesAdapter.submitList(listaOriginal)

        // Configurar RecyclerView de Ingredientes
        val recyclerViewIngredientes = binding.recyclerViewIngredientes
        recyclerViewIngredientes.layoutManager = LinearLayoutManager(this)
        recyclerViewIngredientes.adapter = ingredientesAdapter

        //TextWatcher para o filtro
        binding.filtroIngredientes.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val filtro = s.toString().trim().toLowerCase(Locale.getDefault())
                val ingredientesFiltrados = listaOriginal.filter { it.name.toLowerCase(Locale.getDefault()).contains(filtro) }
                ingredientesAdapter.submitList(ingredientesFiltrados)
            }
        })

        // cnfigura RecyclerView de Selecionados
        val recyclerViewSelecionados = binding.recyclerViewSelecionados
        recyclerViewSelecionados.layoutManager = LinearLayoutManager(this)
        recyclerViewSelecionados.adapter = selecionadosAdapter

        // configura os ingredientes iniciais nas RecyclerViews
        ingredientesAdapter.submitList(IngredienteData.ingredientesLista)
        selecionadosAdapter.submitList(emptyList())

        // seleção/deseleção do ingrediente
        ingredientesAdapter.setOnItemClickListener { ingrediente ->
            ingrediente.isSelected = true
            ingredientesAdapter.removeIngrediente(ingrediente)
            selecionadosAdapter.addIngrediente(ingrediente)
            listaOriginal.remove(ingrediente)
        }

        //seleção/deseleção do ingrediente
        selecionadosAdapter.setOnItemClickListener { ingrediente ->
            ingrediente.isSelected = false
            selecionadosAdapter.removeIngrediente(ingrediente)
            ingredientesAdapter.addIngrediente(ingrediente)

            // Adiciona o ingrediente novamente à lista original somente se já nao tiver
            if (!listaOriginal.contains(ingrediente)) {
                listaOriginal.add(ingrediente)
            }
        }

        // ação do botão Match
        binding.matchIngredientes.setOnClickListener {

            val ingredientesSelecionados = getIngredientesSelecionados()

            val intent = Intent(this, IngredientesResultados::class.java)
            intent.putStringArrayListExtra("ingredientesSelecionados", ingredientesSelecionados)
            startActivity(intent)
        }

        binding.perfil5.setOnClickListener {
            perfil()
        }

        binding.home5.setOnClickListener {
            home()
        }
    }

    fun getIngredientesSelecionados(): ArrayList<String> {
        val selecionados = ArrayList<String>()
        for (ingrediente in selecionadosAdapter.getIngredientes()) {
            selecionados.add(ingrediente.name)
        }
        return selecionados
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