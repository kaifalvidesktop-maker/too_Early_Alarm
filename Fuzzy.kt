package com.tooearly.alarm.util

fun levenshtein(a: String, b: String): Int {
    val dp = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        var prev = dp[0]
        dp[0] = i
        for (j in 1..b.length) {
            val tmp = dp[j]
            dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
            prev = tmp
        }
    }
    return dp[b.length]
}

private fun norm(s: String) = s.lowercase().filter { it.isLetter() }

/** Case-insensitive, punctuation-free match allowing 1 typo; "hey" inside "hey there" also counts. */
fun speechMatches(heard: String, target: String): Boolean {
    val h = norm(heard); val t = norm(target)
    return t.isNotEmpty() && (h == t || h.contains(t) || levenshtein(h, t) <= 1)
}
