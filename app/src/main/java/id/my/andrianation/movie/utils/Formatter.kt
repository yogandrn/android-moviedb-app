package id.my.andrianation.movie.utils

import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

private val DATE_PATTERN = Regex("""\d{4}-\d{2}-\d{2}""")

fun formatRuntime(minutes: Int?): String {
    if (minutes == null || minutes <= 0) return ""
    val h = minutes / 60
    val m = minutes % 60
    return when { h == 0 -> "${m}m"; m == 0 -> "${h}h"; else -> "${h}h ${m}m" }
}

fun releaseYear(date: String): String = if (DATE_PATTERN.matches(date)) date.take(4) else ""

fun formatRating(value: Double): String = String.format(Locale.US, "%.1f", value)

fun formatUsd(amount: Long): String =
    if (amount <= 0) "" else NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }.format(amount)

/** Input "yyyy-MM-dd"; output in the device's date style, or "" if malformed. */
fun formatDate(date: String): String = runCatching {
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(date)!!
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(parsed)
}.getOrDefault("")