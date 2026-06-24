package com.pictionary.app.data

import android.content.Context
import com.pictionary.app.model.Difficulty
import org.json.JSONObject

class WordRepository(context: Context) {

    private val wordsByDifficulty: Map<Difficulty, List<String>>

    init {
        val json = context.assets.open("words.json").bufferedReader().use { it.readText() }
        val root = JSONObject(json)
        wordsByDifficulty = Difficulty.entries.associate { difficulty ->
            val array = root.getJSONArray(difficulty.displayName)
            val words = (0 until array.length()).map { array.getString(it) }
            difficulty to words
        }
    }

    fun getRandomWord(difficulties: Set<Difficulty>, exclude: Set<String>): String? {
        return getRandomWords(1, difficulties, exclude).firstOrNull()
    }

    fun getRandomWords(count: Int, difficulties: Set<Difficulty>, exclude: Set<String>): List<String> {
        if (count <= 0) return emptyList()
        val pool = difficulties
            .flatMap { wordsByDifficulty[it].orEmpty() }
            .filter { it !in exclude }
            .distinct()
        if (pool.isEmpty()) return emptyList()
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun hasWordsAvailable(difficulties: Set<Difficulty>, exclude: Set<String>): Boolean {
        return difficulties.any { difficulty ->
            wordsByDifficulty[difficulty].orEmpty().any { it !in exclude }
        }
    }
}
