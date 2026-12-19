package dev.deftu.streamhider.game

/** Returns the index where a field's text starts showing as stars, or -1 to show all of it. */
fun interface FieldMask {
    fun hiddenFrom(text: String): Int
}

interface MaskedField {
    fun `streamhider$setMask`(mask: FieldMask): Unit = throw AssertionError()
}
