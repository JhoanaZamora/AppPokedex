package com.example.pokedex

data class Pokemon(
    val id: Int,
    val nombre: String,
    val tipos: List<String>,
    val imagen: String,
    val altura: Double,
    val peso: Double,
    val habilidades: List<String>,
    val hp: Int,
    val ataque: Int,
    val defensa: Int,
    val ataqueEspecial: Int,
    val defensaEspecial: Int,
    val velocidad: Int
)

fun traducirTipo(tipo: String): String {
    return when (tipo) {
        "grass" -> "Planta"
        "fire" -> "Fuego"
        "water" -> "Agua"
        "electric" -> "Eléctrico"
        "poison" -> "Veneno"
        "flying" -> "Volador"
        "normal" -> "Normal"
        "bug" -> "Bicho"
        "ground" -> "Tierra"
        "fairy" -> "Hada"
        "fighting" -> "Lucha"
        "psychic" -> "Psíquico"
        "rock" -> "Roca"
        "ghost" -> "Fantasma"
        "ice" -> "Hielo"
        "dragon" -> "Dragón"
        "dark" -> "Siniestro"
        "steel" -> "Acero"
        else -> tipo
    }
}

fun traducirHabilidad(habilidad: String): String {
    return when (habilidad) {
        "overgrow" -> "Espesura"
        "chlorophyll" -> "Clorofila"
        "blaze" -> "Mar Llamas"
        "solar-power" -> "Poder Solar"
        "torrent" -> "Torrente"
        "rain-dish" -> "Cura Lluvia"
        "static" -> "Electricidad Estática"
        "lightning-rod" -> "Pararrayos"
        "shield-dust" -> "Polvo Escudo"
        "run-away" -> "Fuga"
        "keen-eye" -> "Vista Lince"
        "tangled-feet" -> "Tumbos"
        "swarm" -> "Enjambre"
        "sniper" -> "Francotirador"
        else -> habilidad.replace("-", " ")
            .replaceFirstChar { it.uppercase() }
    }
}