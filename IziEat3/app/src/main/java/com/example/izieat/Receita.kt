package com.example.izieat

data class Receita(
    val nome: String? = null,
    val categoria: String? = null,
    val dificuldade: String? = null,
    val foto: String? = null,
    val ingredientes: List<Ingrediente>? = emptyList(),
    val modoPreparo: String? = null,
    val tag: String? = null,
    val tempoPreparo: String? = null,
    val match: Float =0.0f
) {
    data class Ingrediente(
        val nome: String? = null,
        val quantidade: String? = null
    )
}