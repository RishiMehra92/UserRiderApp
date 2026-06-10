import java.util.TimeZone
import java.text.SimpleDateFormat
import java.util.Locale

fun main() {
    val dateStr = "2026-06-10T13:41:24.430Z"
    val utc = TimeZone.getTimeZone("UTC")
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH).apply { timeZone = utc }
    val acceptMs = sdf.parse(dateStr)?.time ?: 0L
    
    // Simulate current time: 08:11:24 UTC
    val currentTimeStr = "2026-06-10T08:11:24.000Z"
    val currentTime = sdf.parse(currentTimeStr)?.time ?: 0L
    
    var correctedAcceptMs = acceptMs

    if (correctedAcceptMs > currentTime + 60_000L) {
        val rawOffset = correctedAcceptMs - currentTime
        // Simulate IST device offset: 19,800,000 ms
        val deviceOffset = 19800000L 
        
        println("rawOffset: $rawOffset, deviceOffset: $deviceOffset")
        
        if (Math.abs(rawOffset - deviceOffset) < 3600_000L) {
            correctedAcceptMs -= deviceOffset
            println("Applied deviceOffset correction")
        } else if (Math.abs(rawOffset - 19800000L) < 3600_000L) {
            correctedAcceptMs -= 19800000L
            println("Applied IST fallback correction")
        } else if (Math.abs(rawOffset - 10800000L) < 3600_000L) {
            correctedAcceptMs -= 10800000L
            println("Applied AST fallback correction")
        }
    }
    
    val thresholdMinutes = 3
    val deadlineMillis = correctedAcceptMs + (thresholdMinutes * 60_000L)
    
    val diff = deadlineMillis - currentTime
    val secs = (diff / 1000).toInt()
    println("Timer text: String.format(\"%02d:%02d\", secs / 60, secs % 60) -> ${String.format("%02d:%02d", secs / 60, secs % 60)}")
}
