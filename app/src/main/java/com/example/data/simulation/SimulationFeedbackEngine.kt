package com.example.data.simulation

import com.example.data.model.FeedbackSeverity
import com.example.data.model.HoldingPosition
import com.example.data.model.ScenarioDayQuote
import com.example.data.model.SimulationFeedbackEvent
import com.example.data.model.TradeRecord
import java.util.UUID
import kotlin.math.roundToInt

object SimulationFeedbackEngine {

    private val defensiveOrIndexSymbols = setOf("SPY", "TLT", "KO", "TLV.RO", "H2O.RO", "SNP.RO")
    private val highVolatilitySymbols = setOf("TSLA", "NVDA", "ALFA")

    fun evaluateBuy(
        dayIndex: Int,
        days: List<ScenarioDayQuote>,
        symbol: String,
        buyValue: Double,
        cashAfterBuy: Double,
        totalPortfolioValue: Double,
        holdingsAfterBuy: Map<String, HoldingPosition>,
        tradeHistory: List<TradeRecord>
    ): SimulationFeedbackEvent? {
        val currentDay = days.getOrNull(dayIndex) ?: return null
        val prevDay = days.getOrNull(dayIndex - 1)
        val prev2Day = days.getOrNull(dayIndex - 2)
        val currentPrice = currentDay.pricesBySymbol[symbol] ?: return null
        val prevPrice = prevDay?.pricesBySymbol?.get(symbol)
        val prev2Price = prev2Day?.pricesBySymbol?.get(symbol)

        // 1. Capcana Schemelor Speculative / Sursă necredibilă (ALFA - inspirat din FNI/Caritas)
        if (symbol == "ALFA") {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Semnal roșu ignorat: Sursă necredibilă ($symbol)",
                explanation = "Ai investit într-o ofertă care promite +10–14% lunar constant fără audit public, cu sediu offshore și strategie 'secretă'. Exact așa atrăgeau încrederea Caritas și FNI: creșteri artificiale susținute de intrări noi, urmate de blocarea bruscă a retragerilor.",
                ruleLabel = "Anti-Fraudă: Verifică Sursa",
                disciplineDelta = -18
            )
        }

        // 2. Concentrare excesivă (> 55% într-o singură acțiune individuală, excluzând ETF-ul SPY sau TLT)
        val pos = holdingsAfterBuy[symbol]
        if (pos != null && totalPortfolioValue > 0.0 && symbol != "SPY" && symbol != "TLT") {
            val weight = (pos.shares * currentPrice) / totalPortfolioValue
            if (weight > 0.55) {
                val pct = (weight * 100).roundToInt()
                return SimulationFeedbackEvent(
                    id = UUID.randomUUID().toString(),
                    dayNumber = currentDay.dayNumber,
                    severity = FeedbackSeverity.MISTAKE,
                    title = "Greșeală: Concentrare excesivă pe $symbol ($pct%)",
                    explanation = "Ai alocat peste $pct% din întregul portofoliu într-o singură companie. Dacă $symbol publică un raport slab sau scade cu -10%, îți afectează grav capitalul. Păstrează acțiunile individuale sub 30–40% și echilibrează cu un ETF (SPY).",
                    ruleLabel = "Regula Diversificării",
                    disciplineDelta = -12
                )
            }
        }

        // 3. FOMO (Cumpărare masivă imediat după o creștere euforică >= +5%)
        if (prevPrice != null && prevPrice > 0.0) {
            val dailyJumpPct = ((currentPrice - prevPrice) / prevPrice) * 100.0
            if (dailyJumpPct >= 5.0 && buyValue >= totalPortfolioValue * 0.14) {
                return SimulationFeedbackEvent(
                    id = UUID.randomUUID().toString(),
                    dayNumber = currentDay.dayNumber,
                    severity = FeedbackSeverity.MISTAKE,
                    title = "Greșeală FOMO pe $symbol (+${"%.1f".format(dailyJumpPct)}% într-o zi!)",
                    explanation = "Ai intrat cu o sumă mare imediat după o explozie de preț de +${"%.1f".format(dailyJumpPct)}%. Teama de a nu rata trenul (FOMO) te face să cumperi exact când investitorii timpurii își marchează profitul, crescând riscul să prinzi corecția.",
                    ruleLabel = "Psihologie: Anti-FOMO",
                    disciplineDelta = -10
                )
            }
        }

        // 4. Prinderea cuțitului în cădere (Catching a Falling Knife)
        if (symbol in highVolatilitySymbols && prevPrice != null && prev2Price != null && prevPrice > 0.0 && prev2Price > 0.0) {
            val dropDay1 = ((prevPrice - prev2Price) / prev2Price) * 100.0
            val dropDay2 = ((currentPrice - prevPrice) / prevPrice) * 100.0
            if (dropDay1 <= -3.5 && dropDay2 <= -3.5 && buyValue >= totalPortfolioValue * 0.20) {
                return SimulationFeedbackEvent(
                    id = UUID.randomUUID().toString(),
                    dayNumber = currentDay.dayNumber,
                    severity = FeedbackSeverity.MISTAKE,
                    title = "Greșeală: Prinderea cuțitului în cădere ($symbol)",
                    explanation = "$symbol a scăzut două zile la rând cu peste -3.5% pe zi, iar tu ai cumpărat agresiv înainte de orice semn de stabilizare. Pe active foarte volatile, alocările mari în plin picaj multiplică pierderea; așteaptă stabilizarea sau folosește tranșe mici.",
                    ruleLabel = "Controlul Riscului: Falling Knife",
                    disciplineDelta = -9
                )
            }
        }

        // 5. Supra-expunere pe risc ridicat fără ancoră defensivă
        val investedRatio = if (totalPortfolioValue > 0.0) (totalPortfolioValue - cashAfterBuy) / totalPortfolioValue else 0.0
        val hasDefensiveAnchor = holdingsAfterBuy.keys.any { it in defensiveOrIndexSymbols }
        if (symbol in highVolatilitySymbols && investedRatio >= 0.50 && !hasDefensiveAnchor) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală: Portofoliu 100% agresiv fără ancoră defensivă",
                explanation = "Ai investit peste 50% din capital exclusiv în active cu volatilitate și P/E ridicat ($symbol), fără niciun ETF pe indice (SPY), obligațiuni (TLT) sau acțiune defensivă. Într-un șoc de piață, un astfel de portofoliu suferă scăderi abrupte.",
                ruleLabel = "Alocare Echilibrată (Core–Satellite)",
                disciplineDelta = -9
            )
        }

        // 6. Rezervă de cash aproape zero devreme în simulare
        if (totalPortfolioValue > 0.0 && (cashAfterBuy / totalPortfolioValue) < 0.06 && dayIndex < days.size - 2) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală: Rezervă de cash epuizată (<6%)",
                explanation = "Ai investit aproape toată lichiditatea devreme în scenariu. Fără o rezervă de 10–20% cash, nu mai poți cumpăra companii solide la preț redus dacă piața corectează în zilele următoare.",
                ruleLabel = "Managementul Lichidității",
                disciplineDelta = -8
            )
        }

        // 7. Micro-tranzacționare excesivă în aceeași zi (>= 3 cumpărări în aceeași zi pe același activ)
        val sameDayBuysOnSymbol = tradeHistory.count {
            it.isBuy && it.dayNumber == currentDay.dayNumber && it.symbol == symbol
        }
        if (sameDayBuysOnSymbol >= 3) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală: Tranzacționare fragmentată impulsivă ($symbol)",
                explanation = "Ai executat $sameDayBuysOnSymbol ordine de cumpărare pe același activ într-o singură zi. În piețele reale, fragmentarea excesivă din impuls adună comisioane inutile și arată lipsa unui plan clar de dimensionare a poziției.",
                ruleLabel = "Planificare & Costuri de Tranzacționare",
                disciplineDelta = -6
            )
        }

        // 8. Mișcare bună: Buy-the-Dip disciplinat pe active solide/ETF-uri
        if (prevPrice != null && prevPrice > 0.0 && symbol !in highVolatilitySymbols) {
            val dailyChangePct = ((currentPrice - prevPrice) / prevPrice) * 100.0
            if (dailyChangePct <= -2.8) {
                return SimulationFeedbackEvent(
                    id = UUID.randomUUID().toString(),
                    dayNumber = currentDay.dayNumber,
                    severity = FeedbackSeverity.GOOD_MOVE,
                    title = "Mișcare isteață: Cumpărare disciplinată pe corecție ($symbol)",
                    explanation = "Ai profitat cu calm de o scădere de ${"%.1f".format(dailyChangePct)}% pe un activ solid ($symbol), obținând un preț mai avantajos fără să intri în panică.",
                    ruleLabel = "Strategia Buy-the-Dip",
                    disciplineDelta = +6
                )
            }
        }

        // 9. Mișcare bună: Diversificare echilibrată pe 3+ active
        if (holdingsAfterBuy.size >= 3 && tradeHistory.count { it.isBuy } == 3) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.GOOD_MOVE,
                title = "Bravo! Portofoliu diversificat pe 3+ active",
                explanation = "Împărțind capitalul între mai multe companii și clase de active, ai redus semnificativ riscul ca o singură veste proastă să îți afecteze întregul portofoliu.",
                ruleLabel = "Diversificare Echilibrată",
                disciplineDelta = +8
            )
        }

        return null
    }

    fun evaluateSell(
        dayIndex: Int,
        days: List<ScenarioDayQuote>,
        symbol: String,
        sellPrice: Double,
        avgBuyPrice: Double,
        tradeHistory: List<TradeRecord>
    ): SimulationFeedbackEvent? {
        val currentDay = days.getOrNull(dayIndex) ?: return null
        val prevDay = days.getOrNull(dayIndex - 1)
        val prevPrice = prevDay?.pricesBySymbol?.get(symbol)
        val pnlPct = if (avgBuyPrice > 0.0) ((sellPrice - avgBuyPrice) / avgBuyPrice) * 100.0 else 0.0

        // 1. Panic Selling: vânzare în pierdere imediat după o scădere bruscă
        if (pnlPct < -2.0 && prevPrice != null && ((sellPrice - prevPrice) / prevPrice) * 100.0 <= -3.0 && symbol != "ALFA") {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală clasică: Panic Sell pe $symbol (${"%.1f".format(pnlPct)}%)",
                explanation = "Ai vândut în pierdere imediat după o zi roșie abruptă! Vânzarea din panică transformă o fluctuație temporară într-o pierdere definitivă și te scoate din piață fix înainte de revenire.",
                ruleLabel = "Psihologie: Anti-Panic Sell",
                disciplineDelta = -15
            )
        }

        // 2. Overtrading: cumpărare și vânzare pe același simbol în 0–1 zile
        val recentBuy = tradeHistory.lastOrNull { it.symbol == symbol && it.isBuy }
        if (recentBuy != null && (currentDay.dayNumber - recentBuy.dayNumber) <= 1 && pnlPct < 3.0) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală: Overtrading pe $symbol",
                explanation = "Ai cumpărat și vândut $symbol în mai puțin de 24h fără un motiv fundamental. Tranzacționarea impulsivă pe termen foarte scurt scade disciplina și adună comisioane în viața reală.",
                ruleLabel = "Răbdare & Disciplină",
                disciplineDelta = -8
            )
        }

        // 3. Efectul de dispoziție (Vânzarea prematură a unui activ solid la un câștig minuscul < +2.5%)
        if (symbol in defensiveOrIndexSymbols && pnlPct in 0.1..2.5 && dayIndex < days.size - 1) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală: Vânzare prematură pe $symbol (+${"%.1f".format(pnlPct)}%)",
                explanation = "Ai vândut un activ solid pe termen lung pentru un profit minuscul de +${"%.1f".format(pnlPct)}%. Acest tipar ('Efectul de Dispoziție') taie câștigurile compuse prea devreme din teama de a nu pierde un mic avantaj.",
                ruleLabel = "Efectul de Dispoziție",
                disciplineDelta = -7
            )
        }

        // 4. Mișcare bună: Ieșire rapidă din oferta opacă ALFA sau marcare disciplinată de profit >= +5%
        if (symbol == "ALFA") {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.GOOD_MOVE,
                title = "Decizie sănătoasă: Ai ieșit din $symbol înainte de blocaj",
                explanation = "Renunțarea rapidă la promisiunile opace și nereglementate îți salvează capitalul înainte ca retragerile să fie blocate.",
                ruleLabel = "Protecția Capitalului",
                disciplineDelta = +4
            )
        }

        if (pnlPct >= 5.0) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.GOOD_MOVE,
                title = "Marcare disciplinată de profit (+${"%.1f".format(pnlPct)}%)",
                explanation = "Ai securizat un câștig solid pe $symbol fără să lași lăcomia să dicteze decizia.",
                ruleLabel = "Profit Taking",
                disciplineDelta = +6
            )
        }

        return null
    }

    fun evaluateDayAdvance(
        dayIndex: Int,
        days: List<ScenarioDayQuote>,
        cash: Double,
        totalPortfolioValue: Double,
        holdings: Map<String, HoldingPosition>,
        alreadyTriggeredRules: Set<String>,
        tradeHistory: List<TradeRecord> = emptyList()
    ): SimulationFeedbackEvent? {
        val currentDay = days.getOrNull(dayIndex) ?: return null

        // 1. Paralizie de analiză / Cash 100% neinvestit după jumătatea scenariului
        val cashRatio = if (totalPortfolioValue > 0.0) cash / totalPortfolioValue else 1.0
        val paralysisRule = "Inacțiune & Eroziunea Inflației"
        if (dayIndex >= days.size / 2 && holdings.isEmpty() && cashRatio >= 0.98 && paralysisRule !in alreadyTriggeredRules) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Greșeală: Paralizie investițională (100% Cash)",
                explanation = "Ai trecut de jumătatea simulării fără nicio investiție activă. Teama excesivă de orice risc duce la 'costul de oportunitate' și la erodarea banilor prin inflație. Începe cu o tranșă mică într-un ETF diversificat (ex: SPY).",
                ruleLabel = paralysisRule,
                disciplineDelta = -6
            )
        }

        // 2. Păstrarea unei oferte prăbușite după colaps (ALFA după Ziua 5)
        val trappedRule = "Ignorarea Semnalelor de Fraudă"
        val alfaPos = holdings["ALFA"]
        val alfaPrice = currentDay.pricesBySymbol["ALFA"]
        if (alfaPos != null && alfaPrice != null && alfaPrice < 60.0 && trappedRule !in alreadyTriggeredRules) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.MISTAKE,
                title = "Avertisment critic: Menții expunerea pe ALFA în colaps",
                explanation = "După blocarea retragerilor și prăbușirea încrederii (exact ca la FNI în 2000 sau Caritas în 1994), speranța de revenire pe o schemă fără active reale duce doar la pierderi suplimentare.",
                ruleLabel = trappedRule,
                disciplineDelta = -8
            )
        }

        // 3. Recompensă dacă utilizatorul a recunoscut capcana și NU a cumpărat ALFA până la Ziua 5, alegând active reale
        val avoidedRule = "Spirit Critic Anti-Fraudă"
        val hasAlfaInScenario = currentDay.pricesBySymbol.containsKey("ALFA")
        val neverTouchedAlfa = tradeHistory.none { it.symbol == "ALFA" }
        if (hasAlfaInScenario && dayIndex >= 4 && neverTouchedAlfa && holdings.isNotEmpty() && avoidedRule !in alreadyTriggeredRules) {
            return SimulationFeedbackEvent(
                id = UUID.randomUUID().toString(),
                dayNumber = currentDay.dayNumber,
                severity = FeedbackSeverity.GOOD_MOVE,
                title = "Spirit critic excelent: Ai evitat capcana ALFA!",
                explanation = "Ai verificat indiciile (promisiune +12%/lună, lipsă audit și licență ASF, taxe la retragere) și ai ales active reale reglementate în locul mirajului. Exact așa recunoști în viața reală ofertele nesustenabile!",
                ruleLabel = avoidedRule,
                disciplineDelta = +10
            )
        }

        return null
    }

    fun buildFinalSummary(
        returnPercent: Double,
        disciplineScore: Int,
        mistakes: List<SimulationFeedbackEvent>,
        distinctAssetsBought: Int
    ): String {
        val uniqueRules = mistakes.map { it.ruleLabel }.distinct().joinToString(", ")
        return when {
            mistakes.isEmpty() && returnPercent > 0 && distinctAssetsBought >= 2 ->
                "Excelent! Ai obținut +${"%.1f".format(returnPercent)}% cu $disciplineScore/100 disciplină, diversificare bună și zero greșeli emoționale."
            mistakes.isNotEmpty() ->
                "Ai întâlnit ${mistakes.size} momente de atenționare ($uniqueRules). Analizează explicațiile de mai jos și aplică-le în următoarea simulare!"
            distinctAssetsBought == 0 ->
                "Ai păstrat 100% cash: ai evitat volatilitatea, dar ai ratat creșterea pieței și protecția contra inflației."
            distinctAssetsBought == 1 ->
                "Randament ${"%.1f".format(returnPercent)}%, însă data viitoare diversifică în cel puțin 2–3 active din sectoare diferite."
            else ->
                "Simulare încheiată cu ${"%.1f".format(returnPercent)}% randament și scor disciplină $disciplineScore/100."
        }
    }
}
