package com.tooearly.alarm.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FuzzyTest {
    @Test fun distance() = assertEquals(3, levenshtein("kitten", "sitting"))
    @Test fun containsMatch() = assertTrue(speechMatches("hey there", "Hey"))
    @Test fun spacingAndCase() = assertTrue(speechMatches("Good Morning", "goodmorning"))
    @Test fun oneTypo() = assertTrue(speechMatches("redy", "Ready"))
    @Test fun mismatch() = assertFalse(speechMatches("rise", "Shine"))
}
