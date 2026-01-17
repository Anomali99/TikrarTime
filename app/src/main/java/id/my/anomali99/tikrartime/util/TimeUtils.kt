package id.my.anomali99.tikrartime.util

object TimeUtils {
    fun formatTime(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }
}