package com.example.izieat

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.izieat.databinding.ItemReceitaReceitasBinding

class ReceitasSelecaoAdapter(private val receitas: ArrayList<Receita>) :
    RecyclerView.Adapter<ReceitasSelecaoAdapter.ViewHolder>() {

    class ViewHolder (val binding: ItemReceitaReceitasBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReceitaReceitasBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val receita = receitas[position]
        holder.binding.receitaNome.text = receita.nome
        holder.binding.receitaCategoria.text = receita.categoria
        holder.binding.receitaTag.text = receita.tag

        //Carrega a imagem no programa
        Glide.with(holder.itemView)
            .load(receita.foto)
            .into(holder.binding.receitaFoto)

        //Clique da receita
        holder.itemView.setOnClickListener{
            val context = holder.itemView.context
            val intent = Intent(context, PaginaReceita::class.java)
            intent.putExtra("receitaSelecionada", receita.nome)
            context.startActivity(intent)

        }
    }

    override fun getItemCount(): Int {
        return receitas.size
    }
}