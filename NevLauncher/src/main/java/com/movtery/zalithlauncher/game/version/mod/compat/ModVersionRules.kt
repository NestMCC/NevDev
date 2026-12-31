/*
 * Nev Launcher — aturan versi untuk pemeriksaan kecocokan mod.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.game.version.mod.compat

/**
 * Sengaja longgar: versi atau syarat yang tidak bisa dibaca dianggap COCOK, supaya pengguna tidak
 * diperingatkan tanpa alasan. Akhiran pra-rilis dan build ("-beta.1", "+mc1.21") diabaikan.
 */
object ModVersionRules {

    private fun parse(version: String): List<Int>? {
        val core = version.trim().substringBefore('+').substringBefore('-')
        if (core.isEmpty()) return null
        return core.split('.').map { it.toIntOrNull() ?: return null }
    }

    private fun compare(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    /** Syarat gaya Fabric/Quilt: daftar = ATAU, dipisah spasi = DAN */
    fun matchesFabric(version: String?, predicates: List<String>): Boolean {
        val actual = version?.let(::parse) ?: return true
        if (predicates.isEmpty()) return true
        return predicates.any { predicate ->
            predicate.trim().split(Regex("\\s+")).all { matchesTerm(actual, it) }
        }
    }

    private fun matchesTerm(actual: List<Int>, term: String): Boolean {
        if (term.isEmpty() || term == "*") return true
        val operator = listOf(">=", "<=", ">", "<", "=", "~", "^").firstOrNull { term.startsWith(it) } ?: ""
        val text = term.removePrefix(operator).substringBefore('+').substringBefore('-')

        //1.21.x atau 1.21.*
        val parts = text.split('.')
        val wildcard = parts.indexOfFirst { it == "x" || it == "X" || it == "*" }
        if (wildcard >= 0) {
            val prefix = parts.take(wildcard).map { it.toIntOrNull() ?: return true }
            return prefix.indices.all { actual.getOrElse(it) { 0 } == prefix[it] }
        }

        val wanted = parse(text) ?: return true
        val result = compare(actual, wanted)
        return when (operator) {
            ">=" -> result >= 0
            "<=" -> result <= 0
            ">" -> result > 0
            "<" -> result < 0
            "~" -> {
                val index = if (wanted.size > 1) 1 else 0
                result >= 0 && compare(actual, wanted.take(index) + (wanted[index] + 1)) < 0
            }
            "^" -> result >= 0 && actual.firstOrNull() == wanted.first()
            else -> result == 0
        }
    }

    private val MAVEN_RANGE = Regex("""([\[(])([^\[\]()]*)([\])])""")

    /** Rentang Maven milik Forge/NeoForge, mis. "[1.21,1.22)". Angka tanpa kurung = bebas. */
    fun matchesMaven(version: String?, range: String?): Boolean {
        val actual = version?.let(::parse) ?: return true
        val ranges = MAVEN_RANGE.findAll(range ?: return true).toList()
        if (ranges.isEmpty()) return true
        return ranges.any { match ->
            val (open, body, close) = match.destructured
            if (!body.contains(',')) {
                val exact = parse(body) ?: return@any true
                return@any compare(actual, exact) == 0
            }
            val low = parse(body.substringBefore(','))
            val high = parse(body.substringAfter(','))
            val lowOk = low == null || compare(actual, low).let { if (open == "[") it >= 0 else it > 0 }
            val highOk = high == null || compare(actual, high).let { if (close == "]") it <= 0 else it < 0 }
            lowOk && highOk
        }
    }

    /** Snapshot dan versi aneh tidak bisa dibandingkan: pemeriksaan versi Minecraft dilewati */
    fun isReleaseVersion(version: String): Boolean = version.matches(Regex("""\d+(\.\d+)+"""))
}
