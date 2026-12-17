package com.example.pokedex

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection

class PokemonRepository(context: Context) {

    private val cache = context.getSharedPreferences(
        "pokemon_cache",
        Context.MODE_PRIVATE
    )

    fun obtenerCache(): List<Pokemon> {
        val datos = cache.getString("pokemon", null)
            ?: return emptyList()

        return try {
            convertirDatos(JSONArray(datos))
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun cacheVigente(): Boolean {
        val fecha = cache.getLong("fecha", 0)

        return System.currentTimeMillis() - fecha <
                24 * 60 * 60 * 1000L
    }

    private fun consultar(url: String): JSONObject {

        val conexion = URL(url).openConnection()
                as HttpURLConnection

        conexion.connectTimeout = 10000
        conexion.readTimeout = 10000

        return try {
            val respuesta = conexion.inputStream
                .bufferedReader().use { it.readText() }

            JSONObject(respuesta)
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun descargarPokemon(): List<Pokemon> =
        withContext(Dispatchers.IO) {

            val arreglo = JSONArray()

            for (id in 1..30) {
                val pokemon = consultar(
                    "https://pokeapi.co/api/v2/pokemon/$id"
                )

                arreglo.put(pokemon)
            }

            val resultado = convertirDatos(arreglo)

            cache.edit()
                .putString("pokemon", arreglo.toString())
                .putLong("fecha", System.currentTimeMillis())
                .apply()

            resultado
        }

    private fun convertirDatos(
        arreglo: JSONArray
    ): List<Pokemon> {

        val lista = mutableListOf<Pokemon>()

        for (i in 0 until arreglo.length()) {

            val objeto = arreglo.getJSONObject(i)
            val id = objeto.getInt("id")

            val tiposJSON = objeto.getJSONArray("types")
            val tipos = mutableListOf<String>()

            for (j in 0 until tiposJSON.length()) {

                val tipo = tiposJSON.getJSONObject(j)
                    .getJSONObject("type")
                    .getString("name")

                tipos.add(traducirTipo(tipo))
            }

            val habilidadesJSON =
                objeto.getJSONArray("abilities")

            val habilidades = mutableListOf<String>()

            for (j in 0 until habilidadesJSON.length()) {

                val habilidad = habilidadesJSON
                    .getJSONObject(j)
                    .getJSONObject("ability")
                    .getString("name")

                habilidades.add(
                    traducirHabilidad(habilidad)
                )
            }

            val stats = objeto.getJSONArray("stats")
            val estadisticas = mutableMapOf<String, Int>()

            for (j in 0 until stats.length()) {

                val dato = stats.getJSONObject(j)

                val nombre = dato
                    .getJSONObject("stat")
                    .getString("name")

                estadisticas[nombre] =
                    dato.getInt("base_stat")
            }

            lista.add(
                Pokemon(
                    id = id,

                    nombre = objeto.getString("name")
                        .replaceFirstChar { it.uppercase() },

                    tipos = tipos,

                    imagen = "https://raw.githubusercontent.com/" +
                            "PokeAPI/sprites/master/sprites/pokemon/" +
                            "other/official-artwork/$id.png",

                    altura = objeto.getInt("height") / 10.0,

                    peso = objeto.getInt("weight") / 10.0,

                    habilidades = habilidades,

                    hp = estadisticas["hp"] ?: 0,

                    ataque = estadisticas["attack"] ?: 0,

                    defensa = estadisticas["defense"] ?: 0,

                    ataqueEspecial =
                        estadisticas["special-attack"] ?: 0,

                    defensaEspecial =
                        estadisticas["special-defense"] ?: 0,

                    velocidad =
                        estadisticas["speed"] ?: 0
                )
            )
        }

        return lista
    }
}
