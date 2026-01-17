package id.my.anomali99.tikrartime.data.model

data class SessionData(
    val date: String,
    val durationSeconds: Long,
    val tikrarCount: Int,
    val note: String,
    val timestamp: Long = 0L
) {
    fun getPoints(): Int = (durationSeconds / 10).toInt() + (tikrarCount * 5)
}