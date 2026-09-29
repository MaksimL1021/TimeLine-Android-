package com.pixelplanner.ui

/** Emoji icon palettes offered when creating workspaces and topics. */
object PixelIcons {
    val workspace = listOf("🎓", "🏠", "💼", "📚", "🎮", "🌸", "✨", "🎨", "🏃", "🍰")
    val topic = listOf("📚", "📝", "💡", "🎯", "🧪", "🎧", "💰", "❤️", "🌱", "⭐")

    fun defaultWorkspace() = workspace.first()
    fun defaultTopic() = topic.first()
}
