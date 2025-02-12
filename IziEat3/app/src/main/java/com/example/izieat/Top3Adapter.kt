package com.example.izieat

import android.content.Intent
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.izieat.databinding.ItemTop3Binding

class Top3Adapter (private val receitas: ArrayList<Receita>) :
    RecyclerView.Adapter<Top3Adapter.ViewHolder>() {

    class ViewHolder (val binding: ItemTop3Binding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTop3Binding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val receita = receitas[position]
        holder.binding.receitaCategoria.text = receita.categoria
        holder.binding.receitaDificuldade.text = receita.dificuldade

        val tagColor = 0xFFDB763E.toInt() // Cor DB763E (laranja) em formato hexadecimal
        holder.binding.receitaNome.text = "${receita.nome}  "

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