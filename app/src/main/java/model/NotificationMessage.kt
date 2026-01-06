package model

data class NotificationMessage(
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
