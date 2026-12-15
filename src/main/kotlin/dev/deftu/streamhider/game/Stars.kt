package dev.deftu.streamhider.game

/** Masked fields are measured several times a frame, so the star strings are made once per length. */
object Stars {
    private val cache = arrayOfNulls<String>(257)

    @JvmStatic
    fun of(length: Int): String {
        if (length >= cache.size) return "*".repeat(length)
        return cache[length] ?: "*".repeat(length).also { cache[length] = it }
    }
}
