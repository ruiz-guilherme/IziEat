package com.example.izieat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.izieat.databinding.IngredienteReceitaBinding
import com.example.izieat.databinding.ItemComentarioBinding
import com.example.izieat.databinding.TelaReceitaBinding

class ReceitaAdapter (private val receitas: ArrayList<Receita>):
    RecyclerView.Adapter<ReceitaAdapter.ViewHolder>() {

    class ViewHolder(val binding: TelaReceitaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = TelaReceitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val receita = receitas[position]

        //Vincula as receitas a visualização
        holder.binding.receitaCategoria.text = receita.categoria
        holder.binding.receitaNome.text = receita.nome
        holder.binding.receitaTag.text = receita.tag
        holder.binding.receitaPreparo.text = receita.modoPreparo
        holder.binding.receitaDificuldade.text = receita.dificuldade
        holder.binding.tempoPreparo.text = receita.tempoPreparo

        val ingredienteAdapter = receita.ingredientes?.let { IngredienteAdapter(it) }
        holder.binding.recyclerViewIngredientes.adapter = ingredienteAdapter
        holder.binding.recyclerViewIngredientes.layoutManager = LinearLayoutManager(holder.itemView.context)

        //Carrega a imagem no programa
        Glide.with(holder.itemView)
            .load(receita.foto)
            .into(holder.binding.receitaFoto)
    }

    override fun getItemCount(): Int {
        return receitas.size
    }

    class IngredienteAdapter(private val ingredientes: List<Receita.Ingrediente>) :
        RecyclerView.Adapter<IngredienteAdapter.ViewHolder>() {

        class ViewHolder(val binding: IngredienteReceitaBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = IngredienteReceitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val ingrediente = ingredientes[position]
            holder.binding.nomeIngrediente.text = ingrediente.nome
            holder.binding.quantidadeIngrediente.text = ingrediente.quantidade
        }

        override fun getItemCount(): Int {
            return ingredientes.size
        }
    }

    class ComentariosAdapter(private val comentarios: ArrayList<Comentario>) :
        RecyclerView.Adapter<ComentariosAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemComentarioBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemComentarioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ComentariosAdapter.ViewHolder, position: Int) {
            val comentario = comentarios[position]

            //Vincula as receitas a visualização
            holder.binding.comentario.text = comentario.comentario
            holder.binding.usuario.text = comentario.nomeUsuario
            holder.binding.data.text = comentario.data
        }

        override fun getItemCount(): Int {
            return comentarios.size
        }

    }
}

