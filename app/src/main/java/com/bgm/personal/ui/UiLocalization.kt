package com.bgm.personal.ui

import android.content.Context
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import org.json.JSONObject

internal const val DEFAULT_APP_LANGUAGE = "en"
internal const val ITALIAN_LANGUAGE = "it"
internal const val ENGLISH_LANGUAGE = "en"
internal const val GERMAN_LANGUAGE = "de"
internal const val FRENCH_LANGUAGE = "fr"

internal val LocalUiLanguage = staticCompositionLocalOf { DEFAULT_APP_LANGUAGE }
internal val LocalUiTranslations = staticCompositionLocalOf<Map<String, String>> { emptyMap() }

internal fun loadUiTranslations(context: Context, language: String): Map<String, String> {
    val assetPath = when (language) {
        ITALIAN_LANGUAGE -> "locales/it.json"
        GERMAN_LANGUAGE -> "locales/de.json"
        FRENCH_LANGUAGE -> "locales/fr.json"
        else -> return emptyMap()
    }
    val translations = context.assets.open(assetPath).bufferedReader().use { reader ->
        val json = JSONObject(reader.readText())
        buildMap {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                put(key, json.getString(key))
            }
        }
    }
    return if (language == ITALIAN_LANGUAGE) {
        translations + androidItalianTranslations
    } else {
        translations
    }
}

private val androidItalianTranslations = mapOf(
    "Games" to "Giochi",
    "Options" to "Opzioni",
    "Language" to "Lingua",
    "Theme" to "Tema",
    "Home" to "Home",
    "Number of latest completed matches shown on the Home screen" to "Numero di partite concluse recenti mostrate nella Home",
    "Save settings" to "Salva impostazioni",
    "Light" to "Chiaro",
    "Dark" to "Scuro",
    "GameSpace" to "GameSpace",
    "GameSpaces" to "GameSpace",
    "Add Game" to "Aggiungi gioco",
    "Edit Game" to "Modifica gioco",
    "Delete game?" to "Eliminare il gioco?",
    "This cannot be undone." to "Questa operazione non può essere annullata.",
    "This game cannot be deleted because it is linked to a match." to "Il gioco è collegato a una partita e non può essere eliminato.",
    "Unable to delete game" to "Impossibile eliminare il gioco",
    "No games yet. Add a boardgame to start your collection." to "Non ci sono ancora giochi. Aggiungine uno per iniziare la raccolta.",
    "Your game night, organized" to "La tua serata di giochi, organizzata",
    "A personal collection and match history, stored on this device." to "Una raccolta personale e lo storico delle partite, salvati su questo dispositivo.",
    "Recent matches" to "Partite recenti",
    "No completed matches yet." to "Non ci sono ancora partite concluse.",
    "No games found." to "Nessun gioco trovato.",
    "No players to chart." to "Nessun giocatore da mostrare nel grafico.",
    "Pick your next game night" to "Scegli il prossimo gioco",
    "Draw next game" to "Estrai il prossimo gioco",
    "Draw another game" to "Estrai un altro gioco",
    "Next game" to "Prossimo gioco",
    "Create match" to "Crea partita",
    "Last 10 games played" to "Ultime 10 partite giocate",
    "No eligible games are available. Add a game or wait until a played game leaves the exclusion period." to "Non ci sono giochi disponibili. Aggiungi un gioco oppure attendi che termini il periodo di esclusione.",
    "Games played in the last" to "Giochi giocati negli ultimi",
    "days are skipped." to "giorni vengono esclusi.",
    "Skip games played in the recent period when drawing the next game." to "Escludi dall’estrazione i giochi giocati nel periodo recente.",
    "Select a birthdate using the calendar." to "Seleziona la data di nascita dal calendario.",
    "Male" to "Maschio",
    "Female" to "Femmina",
    "Non Applicable" to "Non applicabile",
    "Non applicable" to "Non applicabile",
    "Color" to "Colore",
    "Default" to "Predefinito",
    "MATCH STATUS" to "STATO PARTITA",
    "CLOSED" to "CONCLUSA",
    "IN PROGRESS" to "IN CORSO",
    "No matches found." to "Nessuna partita trovata.",
    "No match results yet." to "Non ci sono ancora risultati delle partite.",
    "Winner: 3 points · Podium: 3 for gold, 2 for silver, 1 for bronze" to "Vincitore: 3 punti · Podio: 3 per l’oro, 2 per l’argento, 1 per il bronzo",
    "A game night, organized" to "Una serata di giochi, organizzata",
    "Eligible for draw" to "Incluso nell’estrazione",
    "Excluded from draw" to "Escluso dall’estrazione",
    "Included in next game draw" to "Incluso nell’estrazione del prossimo gioco",
    "Include in next game draw" to "Includi nell’estrazione del prossimo gioco",
    "Excluded from next game draw" to "Escluso dall’estrazione del prossimo gioco",
    "Close" to "Chiudi",
    "Min players" to "Giocatori minimi",
    "Max players" to "Giocatori massimi",
    "No completed games yet." to "Non ci sono ancora partite concluse.",
    "Unable to delete GameSpace" to "Impossibile eliminare il GameSpace",
    "Organize your games and players in this space." to "Organizza i tuoi giochi e giocatori in questo spazio.",
    "Details" to "Dettagli",
    "No matches at this location." to "Nessuna partita in questo luogo.",
    "Filters" to "Filtri",
    "Podium" to "Podio",
    "Match points" to "Punti partita",
    "Configure points awarded for single winner and podium matches." to "Configura i punti assegnati per le partite a vincitore singolo e a podio.",
    "Single winner points" to "Punti vincitore singolo",
    "1st place" to "1° posto",
    "2nd place" to "2° posto",
    "3rd place" to "3° posto",
    "Match mode" to "Modalità partita",
    "Single player" to "Giocatore singolo",
    "Teams" to "Squadre",
    "TEAMS" to "SQUADRE",
    "Add team" to "Aggiungi squadra",
    "Remove" to "Rimuovi",
    "Winning team" to "Squadra vincitrice",
    "Define at least 2 teams with at least 1 player each." to "Definisci almeno 2 squadre con almeno 1 giocatore ciascuna.",
    "No description" to "Nessuna descrizione",
    "Unable to delete player" to "Impossibile eliminare il giocatore",
    "This player cannot be deleted because they are part of a match." to "Il giocatore non può essere eliminato perché partecipa a una partita.",
    "Select gender" to "Seleziona il genere",
    "Open navigation menu" to "Apri menu di navigazione",
    "No GameSpaces found." to "Nessun GameSpace trovato.",
    "Create a GameSpace before adding a player." to "Crea un GameSpace prima di aggiungere un giocatore.",
    "Choose a GameSpace with players." to "Scegli un GameSpace con giocatori.",
    "Edit players" to "Modifica giocatori",
    "Select game" to "Seleziona gioco",
    "Winner" to "Vincitore",
    "Single winner" to "Vincitore singolo",
    "Points by player" to "Punti per giocatore",
    "Point history" to "Storico punti",
    "Players:" to "Giocatori:",
    "Encrypted backup" to "Backup crittografato",
    "Choose the encrypted backup file on Google Drive, Dropbox, or device storage. The active database stays on this device, and the password is requested each time and never saved." to
        "Scegli il file di backup crittografato su Google Drive, Dropbox o sulla memoria del dispositivo. Il database attivo resta sul dispositivo e la password viene richiesta ogni volta senza essere mai salvata.",
    "Database backup file" to "File di backup del database",
    "No file selected" to "Nessun file selezionato",
    "Select existing file" to "Seleziona file esistente",
    "Create new file" to "Crea nuovo file",
    "Remove file location" to "Rimuovi posizione file",
    "Save backup" to "Salva backup",
    "Restore backup" to "Ripristina backup",
    "Create backup file" to "Crea file di backup",
    "Save encrypted backup" to "Salva backup crittografato",
    "Restore encrypted backup" to "Ripristina backup crittografato",
    "Choose location" to "Scegli posizione",
    "Restore data" to "Ripristina dati",
    "After confirming, choose where to save the file (Google Drive, Dropbox, or device storage)." to
        "Dopo la conferma, scegli dove salvare il file (Google Drive, Dropbox o memoria del dispositivo).",
    "This updates the selected backup file with the current encrypted database." to
        "Questo aggiorna il file di backup selezionato con il database crittografato attuale.",
    "Restoring replaces all data currently stored on this device." to
        "Il ripristino sostituisce tutti i dati attualmente salvati su questo dispositivo.",
    "Backup password (at least 8 characters)" to "Password del backup (almeno 8 caratteri)",
    "Confirm password" to "Conferma password",
    "Backup file selected." to "File di backup selezionato.",
    "Encrypted backup created." to "Backup crittografato creato.",
    "Encrypted backup saved." to "Backup crittografato salvato.",
    "Backup restored." to "Backup ripristinato.",
    "Access to the backup file expired. Select the file again." to
        "L’accesso al file di backup è scaduto. Seleziona di nuovo il file.",
    "Not synced yet — restore from this file or save current data." to
        "Non ancora sincronizzato — ripristina da questo file o salva i dati attuali.",
    "Up to date" to "Aggiornato",
    "Local changes not yet saved." to "Modifiche locali non ancora salvate.",
    "Backup file is newer than your last sync." to "Il file di backup è più recente dell’ultima sincronizzazione.",
    "Conflict: both local data and backup file changed." to
        "Conflitto: sia i dati locali sia il file di backup sono cambiati.",
    "Backup file cannot be accessed. Check permissions or select it again." to
        "Impossibile accedere al file di backup. Controlla i permessi o selezionalo di nuovo.",
    "The backup file is newer than your last sync. Saving will overwrite those changes." to
        "Il file di backup è più recente dell’ultima sincronizzazione. Salvando sovrascriverai quelle modifiche.",
    "You have unsaved local changes that will be overwritten." to
        "Hai modifiche locali non salvate che verranno sovrascritte.",
    "Sync conflict: both local data and the backup file changed." to
        "Conflitto di sincronizzazione: sia i dati locali sia il file di backup sono cambiati.",
    "A newer backup file is available." to "È disponibile un file di backup più recente.",
    "Backup file cannot be accessed. Check it in Options." to
        "Impossibile accedere al file di backup. Controllalo nelle Opzioni.",
    "Open Options" to "Apri Opzioni",
    "Dismiss" to "Ignora",
    "Check now" to "Controlla ora",
    "Checking…" to "Controllo…",
    "Compare & resolve conflict" to "Confronta e risolvi conflitto",
    "Compare local & backup file" to "Confronta dati locali e backup",
    "Enter the backup password to preview differences without changing any data." to
        "Inserisci la password del backup per vedere le differenze senza modificare alcun dato.",
    "Compare" to "Confronta",
    "Review both versions before deciding which one to keep. You can also export a safety copy of this device first." to
        "Controlla entrambe le versioni prima di decidere quale mantenere. Puoi anche esportare prima una copia di sicurezza di questo dispositivo.",
    "Data" to "Dato",
    "This device" to "Questo dispositivo",
    "Backup file" to "File backup",
    "Latest match" to "Ultima partita",
    "Only on this device" to "Solo su questo dispositivo",
    "Only in backup file" to "Solo nel file di backup",
    "Counts and match list appear identical." to
        "Conteggi ed elenco partite risultano identici.",
    "Export safety copy" to "Esporta copia di sicurezza",
    "Safety copy saved." to "Copia di sicurezza salvata.",
    "Keep this device" to "Mantieni questo dispositivo",
    "Keep backup file" to "Mantieni file di backup",
)

internal fun translateUiText(
    text: String,
    translations: Map<String, String>,
    language: String = ITALIAN_LANGUAGE,
): String {
    if (translations.isEmpty()) return text
    translations[text]?.let { return it }

    return when (language) {
        GERMAN_LANGUAGE -> translateDynamicGerman(text)
        FRENCH_LANGUAGE -> translateDynamicFrench(text)
        else -> translateDynamicItalian(text)
    }
}

private fun translateDynamicItalian(text: String): String {
    Regex("""^\+(\d+) more$""").matchEntire(text)?.let {
        return "+${it.groupValues[1]} altri"
    }
    Regex("""^Version (.+)$""").matchEntire(text)?.let {
        return "Versione ${it.groupValues[1]}"
    }
    Regex("""^Last sync: (.+)$""").matchEntire(text)?.let {
        return "Ultima sincronizzazione: ${it.groupValues[1]}"
    }
    Regex("""^File modified: (.+)$""").matchEntire(text)?.let {
        return "File modificato: ${it.groupValues[1]}"
    }
    Regex("""^(\d+) matches$""").matchEntire(text)?.let { return "${it.groupValues[1]} partite" }
    Regex("""^(\d+) days$""").matchEntire(text)?.let { return "${it.groupValues[1]} giorni" }
    Regex("""^(\d+) pts$""").matchEntire(text)?.let { return "${it.groupValues[1]} punti" }
    Regex("""^Choose from (\d+) to (\d+) matches\.$""").matchEntire(text)?.let {
        return "Scegli da ${it.groupValues[1]} a ${it.groupValues[2]} partite."
    }
    Regex("""^Choose from (\d+) to (\d+) days\.$""").matchEntire(text)?.let {
        return "Scegli da ${it.groupValues[1]} a ${it.groupValues[2]} giorni."
    }
    Regex("""^Choose from (\d+) to (\d+) points\.$""").matchEntire(text)?.let {
        return "Scegli da ${it.groupValues[1]} a ${it.groupValues[2]} punti."
    }
    Regex("""^Winner: (\d+) pts · Podium: (\d+) for gold, (\d+) for silver, (\d+) for bronze$""")
        .matchEntire(text)?.let {
            return "Vincitore: ${it.groupValues[1]} punti · Podio: ${it.groupValues[2]} per l’oro, ${it.groupValues[3]} per l’argento, ${it.groupValues[4]} per il bronzo"
        }
    Regex("""^Page (\d+) of (\d+)$""").matchEntire(text)?.let {
        return "Pagina ${it.groupValues[1]} di ${it.groupValues[2]}"
    }
    Regex("""^Games played in the last (\d+) days are skipped\.$""").matchEntire(text)?.let {
        return "I giochi giocati negli ultimi ${it.groupValues[1]} giorni vengono esclusi."
    }
    Regex("""^(.*) · Born (.*)$""").matchEntire(text)?.let {
        return "${it.groupValues[1]} · Nato il ${it.groupValues[2]}"
    }
    Regex("""^(.*) players · (.*)$""").matchEntire(text)?.let {
        return "${it.groupValues[1]} giocatori · ${it.groupValues[2]}"
    }
    Regex("""^Minimum age: (.*)$""").matchEntire(text)?.let {
        return "Età minima: ${it.groupValues[1]}"
    }
    Regex("""^Players: (.*)$""").matchEntire(text)?.let {
        return "Giocatori: ${it.groupValues[1]}"
    }
    Regex("""^Teams: (.*)$""").matchEntire(text)?.let {
        return "Squadre: ${it.groupValues[1]}"
    }
    return text
}

private fun translateDynamicGerman(text: String): String {
    Regex("""^\+(\d+) more$""").matchEntire(text)?.let {
        return "+${it.groupValues[1]} weitere"
    }
    Regex("""^Version (.+)$""").matchEntire(text)?.let {
        return "Version ${it.groupValues[1]}"
    }
    Regex("""^Last sync: (.+)$""").matchEntire(text)?.let {
        return "Letzte Synchronisierung: ${it.groupValues[1]}"
    }
    Regex("""^File modified: (.+)$""").matchEntire(text)?.let {
        return "Datei geändert: ${it.groupValues[1]}"
    }
    Regex("""^(\d+) matches$""").matchEntire(text)?.let { return "${it.groupValues[1]} Partien" }
    Regex("""^(\d+) days$""").matchEntire(text)?.let { return "${it.groupValues[1]} Tage" }
    Regex("""^(\d+) pts$""").matchEntire(text)?.let { return "${it.groupValues[1]} Pkt." }
    Regex("""^Choose from (\d+) to (\d+) matches\.$""").matchEntire(text)?.let {
        return "Wähle zwischen ${it.groupValues[1]} und ${it.groupValues[2]} Partien."
    }
    Regex("""^Choose from (\d+) to (\d+) days\.$""").matchEntire(text)?.let {
        return "Wähle zwischen ${it.groupValues[1]} und ${it.groupValues[2]} Tagen."
    }
    Regex("""^Choose from (\d+) to (\d+) points\.$""").matchEntire(text)?.let {
        return "Wähle zwischen ${it.groupValues[1]} und ${it.groupValues[2]} Punkten."
    }
    Regex("""^Winner: (\d+) pts · Podium: (\d+) for gold, (\d+) for silver, (\d+) for bronze$""")
        .matchEntire(text)?.let {
            return "Gewinner: ${it.groupValues[1]} Pkt. · Podium: ${it.groupValues[2]} für Gold, ${it.groupValues[3]} für Silber, ${it.groupValues[4]} für Bronze"
        }
    Regex("""^Page (\d+) of (\d+)$""").matchEntire(text)?.let {
        return "Seite ${it.groupValues[1]} von ${it.groupValues[2]}"
    }
    Regex("""^Games played in the last (\d+) days are skipped\.$""").matchEntire(text)?.let {
        return "Spiele aus den letzten ${it.groupValues[1]} Tagen werden übersprungen."
    }
    Regex("""^(.*) · Born (.*)$""").matchEntire(text)?.let {
        return "${it.groupValues[1]} · Geb. ${it.groupValues[2]}"
    }
    Regex("""^(.*) players · (.*)$""").matchEntire(text)?.let {
        return "${it.groupValues[1]} Spieler · ${it.groupValues[2]}"
    }
    Regex("""^Minimum age: (.*)$""").matchEntire(text)?.let {
        return "Mindestalter: ${it.groupValues[1]}"
    }
    Regex("""^Players: (.*)$""").matchEntire(text)?.let {
        return "Spieler: ${it.groupValues[1]}"
    }
    Regex("""^Teams: (.*)$""").matchEntire(text)?.let {
        return "Teams: ${it.groupValues[1]}"
    }
    return text
}

private fun translateDynamicFrench(text: String): String {
    Regex("""^\+(\d+) more$""").matchEntire(text)?.let {
        return "+${it.groupValues[1]} autres"
    }
    Regex("""^Version (.+)$""").matchEntire(text)?.let {
        return "Version ${it.groupValues[1]}"
    }
    Regex("""^Last sync: (.+)$""").matchEntire(text)?.let {
        return "Dernière synchronisation : ${it.groupValues[1]}"
    }
    Regex("""^File modified: (.+)$""").matchEntire(text)?.let {
        return "Fichier modifié : ${it.groupValues[1]}"
    }
    Regex("""^(\d+) matches$""").matchEntire(text)?.let { return "${it.groupValues[1]} parties" }
    Regex("""^(\d+) days$""").matchEntire(text)?.let { return "${it.groupValues[1]} jours" }
    Regex("""^(\d+) pts$""").matchEntire(text)?.let { return "${it.groupValues[1]} pts" }
    Regex("""^Choose from (\d+) to (\d+) matches\.$""").matchEntire(text)?.let {
        return "Choisissez entre ${it.groupValues[1]} et ${it.groupValues[2]} parties."
    }
    Regex("""^Choose from (\d+) to (\d+) days\.$""").matchEntire(text)?.let {
        return "Choisissez entre ${it.groupValues[1]} et ${it.groupValues[2]} jours."
    }
    Regex("""^Choose from (\d+) to (\d+) points\.$""").matchEntire(text)?.let {
        return "Choisissez entre ${it.groupValues[1]} et ${it.groupValues[2]} points."
    }
    Regex("""^Winner: (\d+) pts · Podium: (\d+) for gold, (\d+) for silver, (\d+) for bronze$""")
        .matchEntire(text)?.let {
            return "Vainqueur : ${it.groupValues[1]} pts · Podium : ${it.groupValues[2]} pour l’or, ${it.groupValues[3]} pour l’argent, ${it.groupValues[4]} pour le bronze"
        }
    Regex("""^Page (\d+) of (\d+)$""").matchEntire(text)?.let {
        return "Page ${it.groupValues[1]} sur ${it.groupValues[2]}"
    }
    Regex("""^Games played in the last (\d+) days are skipped\.$""").matchEntire(text)?.let {
        return "Les jeux joués au cours des ${it.groupValues[1]} derniers jours sont exclus."
    }
    Regex("""^(.*) · Born (.*)$""").matchEntire(text)?.let {
        return "${it.groupValues[1]} · Né(e) le ${it.groupValues[2]}"
    }
    Regex("""^(.*) players · (.*)$""").matchEntire(text)?.let {
        return "${it.groupValues[1]} joueurs · ${it.groupValues[2]}"
    }
    Regex("""^Minimum age: (.*)$""").matchEntire(text)?.let {
        return "Âge minimum : ${it.groupValues[1]}"
    }
    Regex("""^Players: (.*)$""").matchEntire(text)?.let {
        return "Joueurs : ${it.groupValues[1]}"
    }
    Regex("""^Teams: (.*)$""").matchEntire(text)?.let {
        return "Équipes : ${it.groupValues[1]}"
    }
    return text
}

@Composable
internal fun localizedUiText(text: String): String {
    val translations = LocalUiTranslations.current
    val language = LocalUiLanguage.current
    return remember(text, translations, language) { translateUiText(text, translations, language) }
}

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
) {
    val localized = localizedUiText(text)
    MaterialText(
        text = localized,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}
