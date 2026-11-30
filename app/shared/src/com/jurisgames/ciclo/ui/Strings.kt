package com.jurisgames.ciclo.ui

import java.util.Locale

/**
 * The app's words in the device's language: English, or Spanish (Latin American, "vos") when the device is set to
 * Spanish. Each English text is its own key; anything not in [ES] stays English. Placeholders are `{name}`.
 * The choice is made once at start; `-Dkt.lang=es|en` overrides it (tests).
 */
object Lang {
    @Volatile var spanish: Boolean = pick()

    fun pick(): Boolean = (System.getProperty("kt.lang")?.takeIf { it.isNotEmpty() } ?: Locale.getDefault().language) == "es"

    /** For day and month names. */
    val locale: Locale get() = if (spanish) Locale.forLanguageTag("es-419") else Locale.ENGLISH
}

fun tr(en: String): String = if (Lang.spanish) ES[en] ?: ES_CYCLE[en] ?: en else en

fun tr(en: String, vararg args: Pair<String, Any?>): String {
    var s = tr(en)
    for ((k, v) in args) s = s.replace("{$k}", v.toString())
    return s
}

/**
 * What an error says to the person: the engine's own words only when they are a known, worded message (a key of
 * [ES]), else [fallback], which says what to do next. Raw engine text never reaches the screen (cold UX review U-T10).
 */
fun userError(e: Throwable?, fallback: String): String {
    // The engine's own text (the generated exception's `message` is "msg=…", which matched no key before).
    val m = ((e as? com.jurisgames.ciclo.core.KtException.Failed)?.msg ?: e?.message)?.trim()
    // U-S10: an engine message is never shown as is (English showed the raw text).
    CORE_WORDS[m]?.let { return tr(it) }
    // Not kept for Diagnostics: its export promises no user content, and a raw error may quote some.
    return fallback
}

/** The engine's messages that reach people, in the app's own words (the keys are the engine's text). */
val CORE_WORDS: Map<String?, String> = mapOf(
    "not a backup file" to "This isn't a Ciclo backup file.",
    "This isn't a Ciclo backup file." to "This isn't a Ciclo backup file.",
    "wrong backup password" to "Wrong backup password.",
    "password too short" to "The password is too short.",
    "no link code found for these words: check them, or it may have expired" to "No link code has these words. Check them; a code also stops working after a while.",
    "this is an invite, not a device link: use \"Join with code\"" to INVITE_NOT_LINK,
    "this is an invite, not a device link code: use \"Join with code\"" to INVITE_NOT_LINK,
    INVITE_NOT_LINK to INVITE_NOT_LINK,
    "This is a device link code, not an invite. Open ☰ › Enter a link code." to "This is a device link code, not an invite. Open ☰ › Enter a link code.",
    "this is a device link, not an invite: use it to link this device to your account" to LINK_NOT_INVITE,
    "this is a device link code, not an invite: use it to link this device to your account" to LINK_NOT_INVITE,
)

const val INVITE_NOT_LINK = "This is a partner's invite, not a device link. Open it with ☰ › Open a partner's invite."
const val LINK_NOT_INVITE = "This is a code to link your own devices, not a partner's invite. Use it in ☰ › Enter a link code."

/** Day and month names without the trailing dot some languages put on short forms ("vie." -> "vie"). */
fun shortName(s: String): String = s.replace(".", "")

/** The other device's account summary ("Ana's phone · 2 lists (Groceries, Chores)") is made in its language. */
fun trSummary(s: String): String = s // U-C7: Ciclo has journals and summaries, not lists: only their names are shown
    .replace("no lists yet", tr("nothing yet")).replace("no journals yet", tr("nothing yet")) // APP-RULES 275: older engines say lists
    .replace(Regex("""\b\d+ (?:lists?|journals?) \(([^)]*)\)"""), "$1")
    .replace("a device", tr("a device"))

val ES: Map<String, String> = mapOf(
    "Wrong backup password." to "La contraseña de la copia no es correcta.", // built: a CORE_WORDS value (engine message), APP-RULES 304
    "The password is too short." to "La contraseña es demasiado corta.", // built: a CORE_WORDS value (engine message), APP-RULES 304
    "No link code has these words. Check them; a code also stops working after a while." to "Ningún código de vínculo tiene estas palabras. Revisalas; un código también deja de funcionar después de un tiempo.", // built: a CORE_WORDS value (engine message), APP-RULES 304
    "Your name (so your partner knows whose it is)" to "Tu nombre (para que tu pareja sepa de quién es)",
    "Someone" to "Alguien",
    "This isn't a Ciclo backup file." to "No es un archivo de copia de Ciclo.",
    "{who} joined {list}, let in by {by}'s invite" to "{who} se unió a {list}, con la invitación de {by}",
    "{who} joined {list}" to "{who} se unió a {list}",
    "A new device" to "Un dispositivo nuevo",
    "OK" to "OK",
    "Deleted {name} for everyone in it" to "Borraste {name} para todos los que la usan",
    "Light or dark" to "Claro u oscuro",
    "Same as the system" to "Igual que el sistema",
    "Light" to "Claro",
    "Dark" to "Oscuro",
    "Advanced" to "Avanzado",
    "Lets this device pass along encrypted updates for other Ciclo users. It can't read them. Uses some data and battery." to "Deja que este dispositivo pase actualizaciones cifradas de otras personas que usan Ciclo. No las puede leer. Usa algo de datos y batería.",
    "When on, other Ciclo users whose devices can't reach each other directly can connect through this computer. Everything stays encrypted." to "Si está activado, otras personas que usan Ciclo y cuyos dispositivos no se alcanzan directamente pueden conectarse a través de esta computadora. Todo sigue cifrado.",
    "This is a device link code, not an invite. Open ☰ › Enter a link code." to "Esto es un código para vincular un dispositivo, no una invitación. Abrí ☰ › Escribir un código para vincular.",
    "Undo recent changes" to "Deshacer cambios recientes",
    "Last hour" to "Última hora",
    "Last day" to "Último día",
    "Last 3 days" to "Últimos 3 días",
    "Last 30 days" to "Últimos 30 días",
    "Free and open source. No ads, no account." to "Gratis y de código abierto. Sin anuncios, sin cuenta.",
    "Source code" to "Código fuente",
    "Privacy" to "Privacidad",
    "Couldn't save. Try again." to "No se pudo guardar. Probá de nuevo.",
    "Backup password" to "Contraseña de la copia",
    "Change backup password" to "Cambiar la contraseña de la copia",
    "Backups will need this password to open, also on a new phone. If you forget it, they can't be opened." to "Las copias van a pedir esta contraseña para abrirse, también en un teléfono nuevo. Si la olvidás, no se pueden abrir.",
    "Password" to "Contraseña",
    "Repeat it" to "Repetila",
    "At least {n} characters" to "Al menos {n} caracteres",
    "The passwords don't match" to "Las contraseñas no coinciden",
    "Remove password" to "Quitar la contraseña",
    "Your backup has a password" to "Tu copia tiene contraseña",
    "That password doesn't open this backup." to "Esa contraseña no abre esta copia.",
    "wrong backup password" to "Contraseña de la copia incorrecta",
    "password too short" to "La contraseña es muy corta",
    "Restore" to "Restaurar",
    "Change it" to "Cambiarla",
    "Set one" to "Poner una",
    // lists and tasks
    "Lists" to "Listas",
    "Upcoming" to "Próximas",
    "Clear" to "Limpiar", // not "Borrar": that is Delete (U-T24)
    "Starred" to "Destacadas",
    "Star" to "Destacar",
    "Assign to" to "Asignar a",
    "My Day" to "Mi día",
    "Earlier" to "Antes",
    "Menu" to "Menú",
    "More" to "Más",
    "Add a task" to "Agregar una tarea",
    "Add" to "Agregar",
    "Completed" to "Completadas",
    "Done" to "Listo",
    "Delete" to "Borrar",
    "Undo" to "Deshacer",
    "Close" to "Cerrar",
    "Cancel" to "Cancelar",
    "Save" to "Guardar",
    "Create" to "Crear",
    "Name" to "Nombre",
    "Next" to "Siguiente",
    "Set" to "Listo",
    "Remove" to "Quitar",
    "Deleted {name}" to "Se borró {name}",
    "Couldn't share" to "No se pudo compartir",
    "Rename" to "Cambiar nombre",
    "Color and icon" to "Color e ícono",
    "Date" to "Fecha",
    "Starred recently" to "Destacadas hace poco",
    "Export" to "Exportar",
    "Print" to "Imprimir",
    "(untitled)" to "(sin título)",
    "Invite" to "Invitar",
    "Share" to "Compartir",
    "Today" to "Hoy",
    "Tomorrow" to "Mañana",
    "Yesterday" to "Ayer",

    // details
    "Repeat" to "Repetir",
    "Notes" to "Notas",
    "Every day" to "Todos los días",
    "Every {n} days" to "Cada {n} días",
    "Every {n} weeks" to "Cada {n} semanas",
    "Every {n} months" to "Cada {n} meses",
    "Every {n} years" to "Cada {n} años",

    // appearance and settings
    "{name} (you)" to "{name} (vos)",
    "More colors…" to "Más colores…",
    "Grey" to "Gris", "Red" to "Rojo", "Orange" to "Naranja", "Yellow" to "Amarillo", "Green" to "Verde",
    "Teal" to "Verde azulado", "Blue" to "Azul", "Purple" to "Violeta", "Pink" to "Rosa",
    "Soft" to "Suave",
    "Normal" to "Normal",
    "Vivid" to "Intenso",
    "None" to "Ninguno",
    "Settings" to "Ajustes",
    "Sync in the background" to "Sincronizar en segundo plano",
    "Notify me when others change a list" to "Avisarme cuando otros cambian una lista",
    "Help others sync" to "Ayudar a otros a sincronizar",
    "On Wi-Fi while charging (and on Wi-Fi while open)" to "Con Wi-Fi mientras carga (y con Wi-Fi con la app abierta)",
    "On Wi-Fi while the app is open" to "Con Wi-Fi con la app abierta",
    "On" to "Siempre",
    "Off" to "Nunca",
    "Relay connections for others" to "Pasar conexiones de otros",
    "Start with computer" to "Abrir al iniciar la computadora",
    "Appearance" to "Apariencia",
    "Use wallpaper colors" to "Usar los colores del fondo de pantalla",
    "Default" to "Predeterminado",
    "Forest" to "Bosque",
    "Ocean" to "Océano",
    "Sunset" to "Atardecer",
    "Paper" to "Papel",
    "Thanks! Your message was sent." to "¡Gracias! Tu mensaje se envió.",
    "Version {v}" to "Versión {v}",
    "Diagnostics" to "Diagnóstico",
    "Export log" to "Exportar registro",
    "Copied" to "Copiado",

    // feedback
    "Send feedback" to "Enviar comentarios",
    "See what's sent" to "Ver qué se envía",
    "Hide what's sent" to "Ocultar qué se envía",
    "Something isn't working" to "Algo no funciona",
    "An idea" to "Una idea",
    "Something else" to "Otra cosa",
    "Too many reports from this network today. Please try again tomorrow, or write to hello@jurisgames.com." to
        "Demasiados mensajes desde esta red hoy. Probá de nuevo mañana o escribí a hello@jurisgames.com.",
    "That email doesn't look right." to "Ese email no parece correcto.",
    "The technical details are too big. Untick them and send again." to "Los detalles técnicos son demasiado grandes. Destildalos y enviá de nuevo.",
    "It couldn't be sent. Check your connection and try again, or write to hello@jurisgames.com." to
        "No se pudo enviar. Revisá la conexión y probá de nuevo, o escribí a hello@jurisgames.com.",
    "Write a few words first." to "Escribí algunas palabras primero.",
    "Sending…" to "Enviando…",
    "Send" to "Enviar",
    "It goes to the person who makes this app. Thanks for helping!" to "Le llega a quien hace esta app. ¡Gracias por ayudar!",
    "What happened, or what would make it better?" to "¿Qué pasó, o qué la haría mejor?",
    "Your email, if you'd like an answer (optional)" to "Tu email, si querés una respuesta (opcional)",
    "Include technical details" to "Incluir detalles técnicos",
    "Sync state, relays, storage sizes, app version and system. Never your budget, entries or names." to
        "Estado de la sincronización, relays, tamaños guardados, versión de la app y sistema. Nunca tu presupuesto, movimientos ni nombres.",

    // sharing, joining, linking devices
    "Join a shared list" to "Unirme a una lista compartida",
    "Join" to "Unirme",
    "Enter the code" to "Escribí el código",
    "Paste" to "Pegar",
    "or scan a QR code" to "o escaneá un código QR",
    "This can take a minute, keep the app open" to "Puede tardar un minuto, dejá la app abierta",
    "Not found yet. You can close this: the app keeps looking and tells you when you're in." to
        "Todavía no apareció. Podés cerrar esto: la app sigue buscando y te avisa cuando entres.",
    "You're in: {group}" to "Entraste: {group}",
    "Asked to join {group} (from {who}). You're let in as soon as they're online." to
        "Pediste entrar a {group} (de {who}). Entrás apenas esa persona esté conectada.",
    "That code didn't work. Check it with the person who sent it." to "Ese código no funcionó. Revisalo con quien te lo mandó.",
    "Anyone with this link or code can open this budget and join, until it expires. Share it only with the people you invite." to
        "Cualquiera con este enlace o código puede abrir este presupuesto y unirse, hasta que venza. Compartilo solo con quienes invitás.",
    "Your name" to "Tu nombre",
    "Linking: this device joins your other one as soon as it's online" to "Vinculando: este dispositivo se une al otro apenas esté conectado",
    "Add a device" to "Agregar un dispositivo",
    "Update" to "Actualizar",
    "A newer version is available to use certain features" to "Hay una versión nueva para usar algunas funciones",
    "Version {v} is available" to "Ya está la versión {v}",
    "New device linked: {name}" to "Nuevo dispositivo vinculado: {name}",
    "a device" to "un dispositivo",
    "Remove it" to "Quitarlo",
    "Keep it" to "Dejarlo",
    "Link copied" to "Enlace copiado",
    "Copy link" to "Copiar enlace",
    "Or send them this code" to "O mandales este código",
    "Code copied" to "Código copiado",
    "Copy code" to "Copiar código",
    "Hide QR code" to "Ocultar código QR",
    "Show QR code" to "Mostrar código QR",
    "Works until {date}" to "Sirve hasta el {date}",
    "Looking…" to "Buscando…",
    "Linking gives that device everything: all the budgets on this device, and a place in every budget you share. Only go on if you made this code yourself on your other device." to
        "Vincular le da todo a ese dispositivo: todos los presupuestos de este dispositivo y un lugar en cada presupuesto que compartís. Seguí solo si hiciste este código vos en tu otro dispositivo.",
    "It calls itself “{name}” ({summary})" to "Se llama a sí mismo “{name}” ({summary})",
    "For safety, a device is linked only with the code shown on your other device: type it or scan it here." to
        "Por seguridad, un dispositivo se vincula solo con el código que muestra tu otro dispositivo: escribilo o escanealo acá.",
    ". The {n} lists on this device are added to them." to ". Las {n} listas de este dispositivo se suman a ellas.",
    "That code didn't work. Check it on your other device." to "Ese código no funcionó. Revisalo en tu otro dispositivo.",
    "Linking: this device joins as soon as your other one is online" to "Vinculando: este dispositivo se une apenas el otro esté conectado",
    "Couldn't link. Try again." to "No se pudo vincular. Probá de nuevo.",
    "Link" to "Vincular",
    "Code or link from your other device" to "Código o enlace de tu otro dispositivo",
    "Scan QR code" to "Escanear código QR",
    // messages from the core
    "no link code found for these words: check them, or it may have expired" to "No hay un código de vínculo con esas palabras: revisalas, o puede haber vencido",
    "this is an invite, not a device link: use \"Join with code\"" to "Esto es una invitación, no un vínculo de dispositivo: usá ☰ › Unirme a una lista compartida",
    "this is an invite, not a device link code: use \"Join with code\"" to "Esto es una invitación, no un vínculo de dispositivo: usá ☰ › Unirme a una lista compartida",
    "this is a device link, not an invite: use it to link this device to your account" to "Esto es un vínculo de dispositivo, no una invitación: usalo en ☰ › Escribir un código para vincular",
    "this is a device link code, not an invite: use it to link this device to your account" to "Esto es un vínculo de dispositivo, no una invitación: usalo en ☰ › Escribir un código para vincular",

    // undo someone's changes
    "Undo someone's changes" to "Deshacer los cambios de alguien",
    "Whose changes?" to "¿Cambios de quién?",
    "Made in…" to "Hechos en…",
    "hour" to "la última hora",
    "day" to "el último día",
    "3 days" to "los últimos 3 días",
    "30 days" to "los últimos 30 días",
    "Nothing to undo" to "No hay nada para deshacer",
    "Put back {n} change" to "Se deshizo {n} cambio",
    "Put back {n} changes" to "Se deshicieron {n} cambios",
    "Couldn't undo" to "No se pudo deshacer",

    // phone and computer
    "Changes by others" to "Cambios de otros",
    "Joining" to "Uniéndote",
    "Couldn't find that invite" to "No se encontró esa invitación",
    "Check the code with the person who sent it, or ask for a new one." to "Revisá el código con quien te lo mandó, o pedí uno nuevo.",
    "added" to "agregó",
    "completed" to "completó",
    "joined" to "se unió",
    " and " to " y ",
    "Couldn't read that image" to "No se pudo leer esa imagen",
    "Imported {name}" to "Se importó {name}",
    "Restore failed" to "No se pudo restaurar",
    "Share invite" to "Compartir invitación",
    "Export {name}" to "Exportar {name}",
    "Updates only while the app is open" to "Solo se actualiza con la app abierta",
    "This phone is stopping Tasks from syncing in the background, so shared lists only update while the app is open. To fix it, allow background activity for Tasks in its battery settings." to
        "Este teléfono no deja que Tasks se sincronice en segundo plano, así que las listas compartidas solo se actualizan con la app abierta. Para arreglarlo, permití la actividad en segundo plano de Tasks en sus ajustes de batería.",
    "Battery settings" to "Ajustes de batería",
    "Not now" to "Ahora no",
    "Allow Tasks to set alarms so reminders ring exactly when you asked. Without it they still come, maybe a few minutes late." to
        "Permití que Tasks ponga alarmas para que los recordatorios suenen justo a la hora pedida. Sin eso igual llegan, quizás unos minutos tarde.",
    "Allow" to "Permitir",
    "Reminders" to "Recordatorios",
    "Sync now" to "Sincronizar ahora",
    "Quit" to "Salir",
    "Add an image" to "Agregar una imagen",
    // words the shared core and Ciclo both use (the budget app's own words were removed, UX review U-C21)
    "Export CSV" to "Exportar CSV",
    "Note" to "Nota",
    "Open Ciclo" to "Abrir Ciclo",
    "Couldn't save the password. Try again." to "No se pudo guardar la contraseña. Probá de nuevo.",
    "Restore from a backup file" to "Restaurar desde un archivo de copia",
    "Nothing new in that backup: its days are already here" to "Nada nuevo en esa copia: sus días ya están acá",
    "Added 1 day from the backup" to "Se agregó 1 día desde la copia",
    "Added {n} days from the backup" to "Se agregaron {n} días desde la copia",
    "Added {n} days from the backup ({j} new journals)" to "Se agregaron {n} días desde la copia ({j} diarios nuevos)",
    "Show a link code" to "Mostrar un código para vincular",
    "Enter a link code" to "Escribir un código para vincular",
    "On your other device, open Ciclo and tap Enter a link code (on its first screen or in its menu), then type this code or scan it." to "En tu otro dispositivo, abrí Ciclo y tocá Escribir un código para vincular (en su primera pantalla o en su menú), y escribí este código o escanealo.",
    "Your devices ({n})" to "Tus dispositivos ({n})",
    "Your devices" to "Tus dispositivos",
    "These devices have your journal and get every change." to "Estos dispositivos tienen tu diario y reciben cada cambio.",
    "{name} (this device)" to "{name} (este dispositivo)",
    "This device" to "Este dispositivo",
    "Another device" to "Otro dispositivo",
    "that device" to "ese dispositivo",
    "Remove {name}?" to "¿Quitar {name}?",
    "It stops getting new changes. What it already has stays on it until it is reset or Ciclo is uninstalled there." to "Deja de recibir cambios nuevos. Lo que ya tiene queda ahí hasta que se restablezca o se desinstale Ciclo en ese dispositivo.",
    "Removed {name}" to "Se quitó {name}",
    "Couldn't remove it. Try again." to "No se pudo quitar. Probá de nuevo.",
)
