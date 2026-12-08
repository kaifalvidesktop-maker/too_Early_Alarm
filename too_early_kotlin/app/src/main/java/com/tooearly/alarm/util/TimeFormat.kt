package com.tooearly.alarm.util

import java.util.Locale

fun clock12(h: Int, m: Int): String =
    "%d:%02d".format(Locale.US, if (h % 12 == 0) 12 else h % 12, m)

fun ampm(h: Int): String = if (h < 12) "AM" else "PM"
