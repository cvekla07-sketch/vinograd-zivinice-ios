package com.vinograd.zivinice.podaci

/**
 * Opis sorte podijeljen na tekst i link na video (1:1 OpisVideo.java).
 *
 * U adminu se link piše kao zadnji red opisa ("Video prezentacija sorte: https://...").
 * Taj red se ovdje izbaci iz teksta, a ekran detalja umjesto njega pokaže dugme.
 * Opis bez linka ostaje potpuno isti.
 */
data class OpisVideo(
    /** Tekst za prikaz, bez reda s linkom; "" ako opisa nema. */
    val tekst: String,
    /** Link na video, ili null ako ga sorta nema. */
    val link: String?,
) {
    companion object {
        private val LINK = Regex("https?://\\S+", RegexOption.IGNORE_CASE)

        fun iz(opis: String?): OpisVideo {
            if (opis == null) return OpisVideo("", null)
            var link: String? = null
            val ostalo = mutableListOf<String>()
            for (red in opis.lines()) {
                val m = if (link == null) LINK.find(red) else null
                if (m != null) link = m.value.trimEnd('.', ',', ';', ')') else ostalo.add(red)
            }
            if (link == null) return OpisVideo(opis, null)
            return OpisVideo(ostalo.joinToString("\n").replace(Regex("\n{3,}"), "\n\n").trim(), link)
        }
    }
}
