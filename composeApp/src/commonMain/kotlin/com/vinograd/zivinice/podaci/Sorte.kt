package com.vinograd.zivinice.podaci

import com.vinograd.zivinice.opisSorte
import com.vinograd.zivinice.ui.BojaBobice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.JsonObject

/** Jedna sorta — kao Sorte.Sorta na Androidu. */
data class Sorta(
    val naziv: String,
    val kljuc: String,
    val boja: BojaBobice,
    val kismis: Boolean,
    /** Iz Firebasea; null → opis iz composeResources/files/opisi. */
    val opis: String? = null,
    /** Iz Firebasea; null → slika iz composeResources/drawable. */
    val slikaUrl: String? = null,
) {
    val tipPrikaz: String get() = if (kismis) "Kišmiš" else "Stolna"
}

/**
 * Centralni registar sorti (1:1 Sorte.java).
 *  1) UGRAĐENA lista (128 sorti, prepisana iz baze 30.12.2026) — radi odmah i bez interneta.
 *  2) Firebase "sorte/{kljuc}" — kad stigne, ZAMJENJUJE ugrađenu listu.
 */
object Sorte {
    private val ugradjene = mutableListOf<Sorta>()

    private val _sve = MutableStateFlow<List<Sorta>>(emptyList())
    /** Sve aktivne sorte, abecedno (ugrađene dok Firebase ne stigne). */
    val sve: StateFlow<List<Sorta>> = _sve

    private val _izFirebase = MutableStateFlow(false)
    val izFirebase: StateFlow<Boolean> = _izFirebase

    private var poNazivu: Map<String, Sorta> = emptyMap()
    private var poKljucu: Map<String, Sorta> = emptyMap()

    private fun s(naziv: String, boja: BojaBobice) = s(naziv, kljucOd(naziv), boja)
    private fun s(naziv: String, kljuc: String, boja: BojaBobice, kismis: Boolean = kismisIzNaziva(naziv)) {
        ugradjene.add(Sorta(naziv, kljuc, boja, kismis))
    }

    init {
        s("Alinka", BojaBobice.BIJELA)
        s("Almira", BojaBobice.BIJELA)
        s("Alvika", BojaBobice.CRNA)
        s("Arkadia", BojaBobice.BIJELA)
        s("Aromatika", BojaBobice.BIJELA)
        s("Autograf Kalugina", "avtografkalugina", BojaBobice.ROZA)   // preimenovana, ključ ostaje stari
        s("Bajkonur", BojaBobice.CRNA)
        s("Bananas", BojaBobice.BIJELA)
        s("Batja", BojaBobice.CRNA)
        s("Bijela lejdi", BojaBobice.BIJELA)
        s("Bila Nadija", BojaBobice.BIJELA)
        s("Bogatjanovski", BojaBobice.BIJELA)
        s("Brit", BojaBobice.ROZA)
        s("Bronislav", BojaBobice.BIJELA)
        s("Bruno", BojaBobice.CRNA)
        s("Buba", BojaBobice.BIJELA)
        s("Crni kristal", BojaBobice.CRNA)
        s("Damaska krasunja", "damskakrasunja", BojaBobice.ROZA)   // preimenovana, ključ ostaje stari
        s("Damski ugodnik", BojaBobice.BIJELA)
        s("Dikson", BojaBobice.ROZA)
        s("Dinjka", BojaBobice.ROZA)
        s("Dnjeprovski suvenir", BojaBobice.CRNA)
        s("Džoker", BojaBobice.ROZA)
        s("Eldorado Višniveckog", BojaBobice.BIJELA)
        s("Elina", BojaBobice.BIJELA)
        s("Emir", BojaBobice.CRNA)
        s("Energodar", BojaBobice.CRNA)
        s("Etjud", BojaBobice.CRNA)
        s("Everest", BojaBobice.ROZA)
        s("Galahad", BojaBobice.BIJELA)
        s("Gelios", BojaBobice.ROZA)
        s("Gerold", BojaBobice.BIJELA)
        s("Glamur", BojaBobice.ROZA)
        s("Grafinija", BojaBobice.CRNA)
        s("Halloween", "halloween", BojaBobice.ROZA, true)   // kišmiš, a naziv to ne kaže
        s("Halloween 2", BojaBobice.ROZA)
        s("Halloween bijeli", BojaBobice.BIJELA)
        s("Hilton", BojaBobice.BIJELA)
        s("Hrustjašči", BojaBobice.BIJELA)
        s("Ilona", BojaBobice.ROZA)
        s("Imperatrica", "imperatricja", BojaBobice.ROZA)   // preimenovana, ključ ostaje stari
        s("Itum 10", "itum10", BojaBobice.ROZA, true)   // kišmiš, a naziv to ne kaže
        s("Itum 9", "itum9", BojaBobice.ROZA, true)   // kišmiš, a naziv to ne kaže
        s("Jubilej Novočerkaska", BojaBobice.ROZA)
        s("Julian", BojaBobice.ROZA)
        s("Kameleon", BojaBobice.BIJELA)
        s("Karolina Kalugina", BojaBobice.ROZA)
        s("Kataleja", BojaBobice.ROZA)
        s("Katalonija", "katalonia", BojaBobice.CRNA)   // preimenovana, ključ ostaje stari
        s("Kazanova", BojaBobice.ROZA)
        s("Kazimir", BojaBobice.BIJELA)
        s("Kišmiš Ararat", BojaBobice.BIJELA)
        s("Kišmiš Avatar", BojaBobice.CRNA)
        s("Kišmiš Brat Vavilona", BojaBobice.ROZA)
        s("Kišmiš Cimus", BojaBobice.BIJELA)
        s("Kišmiš Compassion", BojaBobice.BIJELA)
        s("Kišmiš Geliodor", BojaBobice.BIJELA)
        s("Kišmiš Jumbo", BojaBobice.BIJELA)
        s("Kišmiš Lamborghini", BojaBobice.BIJELA)
        s("Kišmiš Land Kruzer", BojaBobice.BIJELA)
        s("Kišmiš Lučistij", BojaBobice.ROZA)
        s("Kišmiš Marmeladnij", BojaBobice.ROZA)
        s("Kišmiš Maula", BojaBobice.CRNA)
        s("Kišmiš Mystic Dream", BojaBobice.CRNA)
        s("Kišmiš Pandora", BojaBobice.CRNA)
        s("Kišmiš Ratatuj", BojaBobice.BIJELA)
        s("Kišmiš Samuraj", BojaBobice.CRNA)
        s("Kišmiš Solomija", BojaBobice.BIJELA)
        s("Kišmiš Stoletie", "stoletie", BojaBobice.BIJELA)   // preimenovana, ključ ostaje stari
        s("Kišmiš Sunny Pop", BojaBobice.BIJELA)
        s("Kišmiš Veles", BojaBobice.ROZA)
        s("Kišmiš Čornobaivka", BojaBobice.CRNA)
        s("Kišmiš Šarlota", BojaBobice.ROZA)
        s("Kišmiš Šćelkunčik", "scelkuncik", BojaBobice.ROZA)   // preimenovana, ključ ostaje stari
        s("Kodrianka", BojaBobice.CRNA)
        s("Krasava", BojaBobice.CRNA)
        s("Ksenija", BojaBobice.ROZA)
        s("Kumir", BojaBobice.CRNA)
        s("Kvartet", BojaBobice.CRNA)
        s("Landiš", BojaBobice.BIJELA)
        s("Maljčik s paljčik", BojaBobice.BIJELA)
        s("Marmeladka", BojaBobice.CRNA)
        s("Maša", BojaBobice.ROZA)
        s("Moldavija", "moldavia", BojaBobice.CRNA)   // preimenovana, ključ ostaje stari
        s("Mon Blan", BojaBobice.BIJELA)
        s("Mustang", BojaBobice.CRNA)
        s("Nadežda AZOS", BojaBobice.CRNA)
        s("Nasoloda", BojaBobice.ROZA)
        s("Peljustka trojandi", BojaBobice.ROZA)
        s("Pervenec rani", BojaBobice.CRNA)
        s("Podarok nesvetaja", BojaBobice.CRNA)
        s("Polonez 50", BojaBobice.ROZA)
        s("Poltavski landiš", BojaBobice.BIJELA)
        s("Poltavski zemljanični", BojaBobice.ROZA)
        s("Pompei", BojaBobice.CRNA)
        s("Poslanik", BojaBobice.CRNA)
        s("Premium", BojaBobice.ROZA)
        s("Preobraženje", BojaBobice.ROZA)
        s("Rafinad", BojaBobice.BIJELA)
        s("Rambo", BojaBobice.CRNA)
        s("Red King", BojaBobice.ROZA)
        s("Romansa", BojaBobice.ROZA)
        s("Rombik", BojaBobice.CRNA)
        s("Rubinov Jubilej", BojaBobice.ROZA)
        s("Rumejka", BojaBobice.ROZA)
        s("Rusko rano", BojaBobice.BIJELA)
        s("Sfinks", BojaBobice.CRNA)
        s("Sjećanje na Bronislava", "pamjatibronislava", BojaBobice.CRNA)   // preimenovana, ključ ostaje stari
        s("Sjećanje na učitelja", BojaBobice.ROZA)
        s("Slava Ukrajine", BojaBobice.BIJELA)
        s("Standart", BojaBobice.BIJELA)
        s("Striž", BojaBobice.CRNA)
        s("Sugra 48", "sugra48", BojaBobice.CRNA, true)   // kišmiš, a naziv to ne kaže
        s("Sugra 53", "sugra53", BojaBobice.ROZA, true)   // kišmiš, a naziv to ne kaže
        s("Sweet Celebration", "sweetcelebration", BojaBobice.ROZA, true)   // kišmiš, a naziv to ne kaže
        s("Tabu KS", BojaBobice.BIJELA)
        s("Tajson", BojaBobice.CRNA)
        s("Taldun", BojaBobice.ROZA)
        s("Timoša", BojaBobice.ROZA)
        s("Urum", BojaBobice.ROZA)
        s("Vatra", BojaBobice.ROZA)
        s("Vavilon", BojaBobice.CRNA)
        s("Veljur", BojaBobice.ROZA)
        s("Velora", BojaBobice.CRNA)
        s("Vzljot", BojaBobice.BIJELA)
        s("Zolotij telec", BojaBobice.BIJELA)
        s("Čorna trojanda", BojaBobice.CRNA)
        s("Šarada", BojaBobice.CRNA)
        postaviListu(ugradjene)
    }

    private fun postaviListu(nova: List<Sorta>) {
        poNazivu = nova.associateBy { it.naziv }
        poKljucu = nova.associateBy { it.kljuc }
        _sve.value = nova.toList()
    }

    /** Čita "sorte/" iz baze (kao pokreniSync). Prazna baza / bez interneta → ostaje zadnja lista. */
    suspend fun osvjezi() {
        val snap = Baza.citaj("sorte") as? JsonObject ?: return
        val lista = mutableListOf<Sorta>()
        for ((kljuc, v) in snap) {
            val d = v as? JsonObject ?: continue
            val naziv = d.tekst("naziv")
            if (naziv.isNullOrBlank()) continue
            if (d.istina("aktivna") == false) continue
            lista.add(
                Sorta(
                    naziv = naziv.trim(),
                    kljuc = kljuc,
                    boja = bojaIz(d.tekst("boja")),
                    kismis = d.istina("kismis") ?: kismisIzNaziva(naziv),
                    opis = d.tekst("opis")?.trim()?.ifEmpty { null },
                    slikaUrl = d.tekst("slikaUrl")?.trim()?.ifEmpty { null },
                )
            )
        }
        if (lista.isEmpty()) return
        lista.sortWith { a, b -> a.naziv.compareTo(b.naziv, ignoreCase = true) }
        postaviListu(lista)
        _izFirebase.value = true
    }

    fun broj(): Int = _sve.value.size
    fun poNazivu(naziv: String?): Sorta? = naziv?.let { poNazivu[it] }
    fun poKljucu(kljuc: String?): Sorta? = kljuc?.let { poKljucu[it] }

    /** Ključ za sortu po nazivu. Radi i za stari naziv preimenovane sorte (npr. iz korpe). */
    fun kljucZa(naziv: String): String = poNazivu(naziv)?.kljuc
        // Jedina preimenovana sorta čiji se ključ ne može izvesti iz starog naziva
        ?: if (naziv == "KM Samuraj") "kismissamuraj" else kljucOd(naziv)

    /** Sadašnji naziv sorte; za nepoznatu sortu vraća naziv kakav jeste. */
    fun sadasnjiNaziv(naziv: String): String = poKljucu(kljucZa(naziv))?.naziv ?: naziv

    /**
     * Sorte više nema u ponudi (obrisana je u adminu).
     * Zna se tek kad spisak stigne iz baze; bez interneta vraća false.
     */
    fun obrisana(naziv: String): Boolean = _izFirebase.value && poKljucu(kljucZa(naziv)) == null

    /** Opis: iz Firebasea ako postoji, inače iz ugrađenog fajla; null ako nema. */
    suspend fun opis(s: Sorta): String? = s.opis ?: opisSorte(s.kljuc)

    /** Ista logika kao Sorte.kljucOd() na Androidu (ključevi kompatibilni sa cjenovnikom). */
    fun kljucOd(naziv: String): String = naziv.lowercase()
        .replace("š", "s")
        .replace("č", "c")
        .replace("ć", "c")
        .replace("ž", "z")
        .replace("đ", "dj")
        .replace(" ", "")
        .replace("-", "")

    private fun kismisIzNaziva(naziv: String): Boolean {
        val n = naziv.lowercase()
        return n.startsWith("kišmiš") || n.startsWith("km ") || n.contains("kišmiš")
    }

    private fun bojaIz(s: String?): BojaBobice = when (s?.lowercase()) {
        "roza", "crvena" -> BojaBobice.ROZA
        "crna", "plava" -> BojaBobice.CRNA
        else -> BojaBobice.BIJELA
    }
}
