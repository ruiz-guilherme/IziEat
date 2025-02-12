package com.example.izieat

import android.content.Intent
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.izieat.databinding.ItemReceitaBinding


class ItemReceitaAdapter(
    private val receitas: ArrayList<Receita>, // Lista de receitas a serem exibidas
    private val ingredientesSelecionados: ArrayList<String>? // Lista de ingredientes selecionados para correspondência
) :
    RecyclerView.Adapter<ItemReceitaAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReceitaBinding) : RecyclerView.ViewHolder(binding.root)

    // Função para ordenar as receitas com base na correspondência dos ingredientes selecionados
    fun ordenarPorCorrespondencia() {
        receitas.sortByDescending { calcularPorcentagemCorrespondencia(it) } // Ordena as receitas pela correspondência
        notifyDataSetChanged() // Notifica a RecyclerView que os dados foram alterados
    }

    // Cria novos ViewHolders quando necessário
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReceitaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding) // Retorna o ViewHolder com o layout
    }

    // Vincula os dados da receita a cada elemento na RecyclerView
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val receita = receitas[position] // Recebe a receita na posição atual
        // Define os dados da receita nos elementos visuais do item
        holder.binding.receitaCategoria.text = receita.categoria
        holder.binding.receitaDificuldade.text = receita.dificuldade

        // Calcula a porcentagem de correspondência dos ingredientes selecionados com a receita atual
        val porcentagemCorrespondencia = calcularPorcentagemCorrespondencia(receita)
        holder.binding.porcentagem.text = "$porcentagemCorrespondencia%"

        val tagColor = 0xFFDB763E.toInt() // Cor laranja para a tag
        holder.binding.receitaNomeTag.text = "${receita.nome}  " // Define o nome da receita

        if (receita.tag != null) {
            // Se houver uma tag, aplica a cor laranja a ela
            val tagSpannable = SpannableString(receita.tag)
            tagSpannable.setSpan(
                ForegroundColorSpan(tagColor),
                0, receita.tag.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            holder.binding.receitaNomeTag.append(tagSpannable)
        }

        // Carrega a imagem da receita utilizando Glide
        Glide.with(holder.itemView)
            .load(receita.foto)
            .into(holder.binding.receitaFoto)

        // Define um clique no item para abrir a página da receita
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, PaginaReceita::class.java)
            intent.putExtra("receitaSelecionada", receita.nome)
            context.startActivity(intent)
        }
    }

    // Calcula a porcentagem de correspondência dos ingredientes selecionados com a receita
    private fun calcularPorcentagemCorrespondencia(receita: Receita): Int {
        val ingredientesReceita = receita.ingredientes?.map { it.nome } ?: emptyList()
        val totalIngredientesReceita = ingredientesReceita.size

        if (totalIngredientesReceita == 0) {
            return 0
        }

        val ingredientesCorrespondentes =
            ingredientesReceita.filter { it in ingredientesSelecionados ?: emptyList() }
        val totalIngredientesCorrespondentes = ingredientesCorrespondentes.size

        val porcentagem =
            (totalIngredientesCorrespondentes.toFloat() / totalIngredientesReceita.toFloat()) * 100
        return porcentagem.toInt()
    }

    // Retorna o número total de itens na RecyclerView
    override fun getItemCount(): Int {
        return receitas.size
    }
}
