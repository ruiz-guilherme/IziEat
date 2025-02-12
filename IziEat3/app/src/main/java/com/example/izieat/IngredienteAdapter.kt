package com.example.izieat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.izieat.databinding.ItemIngredienteBinding

class IngredienteAdapter(private val isSelecionados: Boolean) : RecyclerView.Adapter<IngredienteAdapter.IngredienteViewHolder>() {
    private val ingredientesList = mutableListOf<Ingrediente>()
    private var onItemClickListener: ((Ingrediente) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngredienteViewHolder {
        val binding = ItemIngredienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return IngredienteViewHolder(binding)
    }

    override fun getItemCount() = ingredientesList.size

    override fun onBindViewHolder(holder: IngredienteViewHolder, position: Int) {
        val ingrediente = ingredientesList[position]
        holder.bind(ingrediente)
    }

    inner class IngredienteViewHolder(private val binding: ItemIngredienteBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.checkboxIngrediente.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val ingrediente = ingredientesList[position]
                    onItemClickListener?.invoke(ingrediente)
                }
            }
        }

        fun bind(ingrediente: Ingrediente) {
            binding.ingredienteNome.text = ingrediente.name
            binding.checkboxIngrediente.isChecked = ingrediente.isSelected
        }
    }

    fun submitList(ingredientes: List<Ingrediente>) {
        ingredientesList.clear()
        ingredientesList.addAll(ingredientes)
        ingredientesList.sortBy { it.id }
        notifyDataSetChanged()
    }

    fun setOnItemClickListener(listener: (Ingrediente) -> Unit) {
        onItemClickListener = listener
    }

    fun addIngrediente(ingrediente: Ingrediente) {
        ingredientesList.add(ingrediente)
        ingredientesList.sortBy { it.id }
        notifyDataSetChanged()
    }

    fun removeIngrediente(ingrediente: Ingrediente) {
        ingredientesList.remove(ingrediente)
        notifyDataSetChanged()
    }

    fun getIngredientes(): List<Ingrediente> {
        return ingredientesList
    }
}