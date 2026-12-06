package com.example.holocron

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONObject
import kotlin.random.Random

object StarWarsAPI {

    private val client = OkHttpClient()

    suspend fun getCharacters(
        search: String = "",
        page: Int = 1
    ): Pair<List<Character>, Boolean> {

        return withContext(Dispatchers.IO) {

            val characters = mutableListOf<Character>()

            val url = "https://swapi.dev/api/people/"
                .toHttpUrl()
                .newBuilder()
                .addQueryParameter("page", page.toString())
                .addQueryParameter("search", search)
                .build()

            val request = Request.Builder()
                .url(url)
                .build()

            client.newCall(request).execute().use { response ->

                if (!response.isSuccessful) {
                    throw Exception("API error: ${response.code}")
                }

                val responseBody = response.body?.string()
                    ?: throw Exception("Empty response")

                val jsonObject = JSONObject(responseBody)
                val results = jsonObject.getJSONArray("results")

                for (i in 0 until results.length()) {

                    val item = results.getJSONObject(i)

                    val character = Character(
                        name = item.optString("name"),
                        height = item.optString("height"),
                        mass = item.optString("mass"),
                        hairColor = item.optString("hair_color"),
                        skinColor = item.optString("skin_color"),
                        eyeColor = item.optString("eye_color"),
                        birthYear = item.optString("birth_year"),
                        gender = item.optString("gender"),
                        homeworld = item.optString("homeworld"),
                        url = item.optString("url")
                    )

                    characters.add(character)
                }

                val hasNextPage = !jsonObject.isNull("next")

                Pair(characters, hasNextPage)
            }
        }
    }

    suspend fun getHomeworld(url: String): String {

        return withContext(Dispatchers.IO) {

            val request = Request.Builder()
                .url(url)
                .build()

            client.newCall(request).execute().use { response ->

                if (!response.isSuccessful) {
                    throw Exception("Unable to load home planet")
                }

                val responseBody = response.body?.string()
                    ?: throw Exception("Empty response")

                val jsonObject = JSONObject(responseBody)

                jsonObject.optString("name", "Unknown")
            }
        }
    }
    suspend fun getRandomCharacter(): Character {

        val page = Random.nextInt(1, 10)

        val result = getCharacters(page = page)

        val characters = result.first

        if (characters.isEmpty()) {
            throw Exception("No characters found.")
        }

        return characters.random()
    }
}