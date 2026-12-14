package com.example.i18n

data class AppStrings(
    val isSpanish: Boolean
) {
    val appTitle = "BLOX FRUITS STOCK"
    val navHome = if (isSpanish) "Inicio" else "Home"
    val navCurrentStock = if (isSpanish) "Stock actual" else "Current Stock"
    val navFruityBloxWeb = "FruityBlox Live"
    val navAllFruits = if (isSpanish) "Todas las frutas" else "All Fruits"
    val navTradingValues = if (isSpanish) "Valores de trading" else "Trading Values"
    val navCalculator = if (isSpanish) "Calculadora" else "Trade Calculator"
    val navCommunityTrades = if (isSpanish) "Trades y Chat" else "Trades & Chat"
    val navTradesShort = "Trades"
    val navBloxTools = if (isSpanish) "Herramientas Blox" else "Blox Tools"
    val navFavorites = if (isSpanish) "Favoritos" else "Favorites"
    val navHistory = if (isSpanish) "Historial" else "Stock History"
    val navSettings = if (isSpanish) "Configuración" else "Settings"

    val shareStock = if (isSpanish) "Compartir Stock" else "Share Stock"
    val swapSides = if (isSpanish) "Intercambiar" else "Swap Sides"
    val clearFilters = if (isSpanish) "Limpiar filtros" else "Clear filters"
    val allTypes = if (isSpanish) "Todos los tipos" else "All types"

    val tradesBoardTab = if (isSpanish) "Tablón Global" else "Global Board"
    val privateChatsTab = if (isSpanish) "Chats Privados" else "Private Chats"
    val publishTrade = if (isSpanish) "Publicar Trade" else "Post Trade"
    val publishForEveryone = if (isSpanish) "Publicar para todos" else "Publish to Everyone"
    val publishFromCalculator = if (isSpanish) "Publicar este trade en el tablón" else "Publish Trade to Global Board"
    val offeringLabel = if (isSpanish) "Ofrezco" else "Offering"
    val lookingForLabel = if (isSpanish) "Busco" else "Looking For"
    val tradeNoteHint = if (isSpanish) "Nota opcional (ej. Sea 2/3, añado adds...)" else "Optional note (e.g. Sea 2/3, can add...)"
    val chatPrivate = if (isSpanish) "Chatear por privado" else "Private Chat"
    val closeTrade = if (isSpanish) "Cerrar" else "Close"
    val deleteTrade = if (isSpanish) "Eliminar" else "Delete"
    val writeMessageHint = if (isSpanish) "Escribe un mensaje privado..." else "Write a private message..."
    val sendMessage = if (isSpanish) "Enviar" else "Send"
    val myTradesOnly = if (isSpanish) "Mis trades" else "My trades"
    val allTradesFilter = if (isSpanish) "Todos" else "All"
    val searchTradesHint = if (isSpanish) "Buscar por fruta o usuario..." else "Search by fruit or trader..."
    val noPublicTrades = if (isSpanish) "Aún no hay trades abiertos. ¡Publica el primero para toda la comunidad!" else "No open trades yet. Be the first to post one!"
    val noPrivateChats = if (isSpanish) "Todavía no tienes conversaciones privadas. Toca «Chatear por privado» en cualquier trade." else "No private chats yet. Tap \"Private Chat\" on any trade post."
    val startChatHint = if (isSpanish) "Envía el primer mensaje para acordar el intercambio en Roblox." else "Send the first message to arrange your trade in Roblox."

    val openFruityBloxLive = if (isSpanish) "Ver en FruityBlox" else "Open FruityBlox"
    val syncFromWeb = if (isSpanish) "Sincronizar" else "Sync Stock"
    val fruityBloxSyncedMsg = if (isSpanish) "Stock sincronizado desde FruityBlox" else "Stock synced from FruityBlox"
    val fruityBloxSyncEmptyMsg = if (isSpanish) "Aún no se detectaron frutas en la página. Espera a que cargue e inténtalo de nuevo." else "No fruits detected on page yet. Wait for it to load and try again."

    val dealerNormal = "Blox Fruit Dealer"
    val dealerMirage = "Advanced Fruit Dealer (Mirage)"
    val nextNormalUpdate = if (isSpanish) "Próx. Stock Normal" else "Next Normal Stock"
    val nextMirageUpdate = if (isSpanish) "Próx. Stock Avanzado" else "Next Advanced Stock"
    val nextEvent = if (isSpanish) "Próx. Evento" else "Next Event"

    val statusLive = if (isSpanish) "Conectado en vivo" else "Live Connected"
    val statusConnecting = if (isSpanish) "Conectando..." else "Connecting..."
    val statusRetrying = if (isSpanish) "Reintentando conexión..." else "Retrying..."
    val statusStale = if (isSpanish) "Datos desactualizados (último stock válido)" else "Outdated data (last valid stock)"
    val statusError = if (isSpanish) "Sin conexión con la API" else "API Connection Error"

    val lastUpdate = if (isSpanish) "Última actualización" else "Last update"
    val autoRefreshNote = if (isSpanish) "Auto-actualización cada 60s" else "Auto-refresh every 60s"
    val refreshNow = if (isSpanish) "Actualizar" else "Refresh"

    val inStock = if (isSpanish) "Disponible" else "In Stock"
    val outOfStock = if (isSpanish) "Agotada" else "Out of Stock"
    val searchPlaceholder = if (isSpanish) "Buscar fruta por nombre..." else "Search fruit by name..."
    val onlyAvailable = if (isSpanish) "Solo disponibles" else "Available only"
    val allRarities = if (isSpanish) "Todas" else "All"
    val sortByRarity = if (isSpanish) "Rareza" else "Rarity"
    val sortByPriceAsc = if (isSpanish) "Menor precio" else "Price ↑"
    val sortByPriceDesc = if (isSpanish) "Mayor precio" else "Price ↓"
    val sortByName = if (isSpanish) "Nombre" else "Name"
    val maxPriceFilter = if (isSpanish) "Precio máx. Beli" else "Max Beli Price"

    val playerOneOffer = if (isSpanish) "Oferta Jugador 1 (Tú)" else "Player 1 Offer (You)"
    val playerTwoOffer = if (isSpanish) "Oferta Jugador 2 (Otro)" else "Player 2 Offer (Them)"
    val addFruit = if (isSpanish) "+ Añadir fruta" else "+ Add fruit"
    val totalValue = if (isSpanish) "Valor Trading" else "Trade Value"
    val totalBeli = if (isSpanish) "Total Beli" else "Total Beli"
    val winnerYou = if (isSpanish) "¡Ganas valor en este intercambio!" else "You gain value in this trade!"
    val winnerThem = if (isSpanish) "El Jugador 2 obtiene mayor valor" else "Player 2 gets higher value"
    val winnerFair = if (isSpanish) "Intercambio equilibrado" else "Fair / Balanced Trade"
    val tradeDataNote = if (isSpanish) {
        "Los valores de trading no se inventan: proceden de la API o de tu fuente JSON / valores configurados."
    } else {
        "Trading values are never invented: sourced from the API or your configured JSON / custom values."
    }

    val compareMode = if (isSpanish) "Comparar frutas" else "Compare fruits"
    val selectToCompare = if (isSpanish) "Selecciona 2 o más frutas para comparar" else "Select 2 or more fruits to compare"
    val configureValues = if (isSpanish) "Configurar valores / URL" else "Configure values / URL"
    val notAvailable = if (isSpanish) "N/D (sin fuente)" else "N/A (no source)"

    val alarmBannerTitle = if (isSpanish) "¡FRUTA SELECCIONADA EN STOCK!" else "SELECTED FRUIT IN STOCK!"
    val stopAlarm = if (isSpanish) "Detener alarma" else "Stop Alarm"
    val sendEmailNow = if (isSpanish) "Enviar alerta por correo" else "Send Email Alert"

    val signInTitle = if (isSpanish) "Bienvenido a BLOX FRUITS STOCK" else "Welcome to BLOX FRUITS STOCK"
    val signInSubtitle = if (isSpanish) {
        "Rastrea el stock en vivo, programa alarmas con sonido y correo, y sincroniza tus favoritos y valores en la nube."
    } else {
        "Track live dealer stock, set sound & email alerts, and sync your favorites and values in the cloud."
    }
    val signInGoogle = if (isSpanish) "Iniciar sesión con Google" else "Sign in with Google"
    val signOut = if (isSpanish) "Cerrar sesión" else "Sign Out"
    val authProviderNote = if (isSpanish) {
        "Inicio de sesión seguro con Google. (Facebook requiere configuración manual adicional en Firebase Console)."
    } else {
        "Secure Google Sign-In enabled. (Facebook Login requires additional manual setup in Firebase Console)."
    }
}
