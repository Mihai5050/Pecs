package com.example.data.simulation

import com.example.data.model.AppMode
import com.example.data.model.BadgeDefinition
import com.example.data.model.DailyChallengeDefinition
import com.example.data.model.DueDiligenceCase
import com.example.data.model.LessonSection
import com.example.data.model.MarketScenario
import com.example.data.model.ScenarioDayQuote
import com.example.data.model.StockAsset
import com.example.data.model.VideoCaption
import com.example.data.model.VideoLesson
import com.example.data.model.VideoQuiz
import com.example.data.model.VideoSceneType

object MarketCatalog {

    val defaultAssets: List<StockAsset> = listOf(
        StockAsset(
            symbol = "SPY",
            name = "SPDR S&P 500 ETF",
            sector = "Indice Bursier (500 companii)",
            currency = "USD",
            peRatio = 25.4,
            riskLabel = "Scăzut–Mediu",
            shortFact = "Urmărește cele mai mari 500 de companii din SUA într-un singur instrument lichid.",
            currentPrice = 594.20,
            changePercent = 0.85,
            priceHistory = listOf(568.0, 571.4, 569.2, 574.8, 578.1, 576.5, 581.0, 584.6, 582.9, 588.3, 590.1, 594.2),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "AAPL",
            name = "Apple Inc.",
            sector = "Tehnologie & Consumer",
            currency = "USD",
            peRatio = 33.1,
            riskLabel = "Mediu",
            shortFact = "Venituri recurente din servicii și ecosistem iOS de peste 2 miliarde de dispozitive.",
            currentPrice = 234.80,
            changePercent = 1.24,
            priceHistory = listOf(222.5, 224.0, 221.8, 225.4, 227.9, 226.1, 229.0, 230.8, 228.5, 231.2, 231.9, 234.8),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "NVDA",
            name = "NVIDIA Corp.",
            sector = "Semiconductori & AI",
            currency = "USD",
            peRatio = 51.8,
            riskLabel = "Ridicat",
            shortFact = "Lider global în GPU-uri pentru centre de date și inteligență artificială, cu volatilitate ridicată.",
            currentPrice = 138.60,
            changePercent = -1.75,
            priceHistory = listOf(124.0, 129.5, 134.2, 131.0, 136.8, 142.4, 146.1, 141.9, 137.5, 140.2, 141.1, 138.6),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "MSFT",
            name = "Microsoft Corp.",
            sector = "Cloud & Software",
            currency = "USD",
            peRatio = 34.9,
            riskLabel = "Mediu",
            shortFact = "Creștere solidă prin Azure Cloud și abonamente enterprise Microsoft 365.",
            currentPrice = 423.40,
            changePercent = 0.62,
            priceHistory = listOf(408.2, 410.5, 409.0, 412.8, 415.1, 414.0, 417.6, 419.4, 418.2, 420.1, 420.8, 423.4),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "TSLA",
            name = "Tesla Inc.",
            sector = "Vehicule Electrice & Energie",
            currency = "USD",
            peRatio = 86.2,
            riskLabel = "Foarte Ridicat",
            shortFact = "Acțiune cu oscilații zilnice puternice, sensibilă la livrări, dobânzi și sentimentul din piață.",
            currentPrice = 332.10,
            changePercent = 3.45,
            priceHistory = listOf(298.0, 305.4, 294.2, 311.0, 326.5, 318.0, 309.4, 321.8, 328.9, 319.5, 321.0, 332.1),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "TLV.RO",
            name = "Banca Transilvania (BVB)",
            sector = "Bancar România (BVB)",
            currency = "RON",
            peRatio = 8.7,
            riskLabel = "Scăzut–Mediu",
            shortFact = "Cea mai mare bancă din România listată la BVB, profitabilitate constantă și dividende regulate.",
            currentPrice = 28.45,
            changePercent = 0.53,
            priceHistory = listOf(26.9, 27.1, 27.0, 27.3, 27.5, 27.4, 27.8, 28.0, 27.9, 28.2, 28.3, 28.45),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "H2O.RO",
            name = "Hidroelectrica (BVB)",
            sector = "Energie Verde România (BVB)",
            currency = "RON",
            peRatio = 12.4,
            riskLabel = "Scăzut–Mediu",
            shortFact = "Cel mai mare producător de energie regenerabilă din România, cunoscut pentru dividende consistente.",
            currentPrice = 124.20,
            changePercent = 0.40,
            priceHistory = listOf(120.0, 120.8, 121.2, 120.5, 121.9, 122.4, 123.0, 122.8, 123.5, 123.9, 123.7, 124.2),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "SNP.RO",
            name = "OMV Petrom (BVB)",
            sector = "Energie & Gaze (BVB)",
            currency = "RON",
            peRatio = 9.3,
            riskLabel = "Mediu",
            shortFact = "Companie integrată de energie din Europa de Sud-Est cu proiectul Neptun Deep și randament atractiv al dividendelor.",
            currentPrice = 0.74,
            changePercent = 0.68,
            priceHistory = listOf(0.69, 0.70, 0.70, 0.71, 0.71, 0.72, 0.72, 0.73, 0.73, 0.73, 0.735, 0.74),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "KO",
            name = "The Coca-Cola Company",
            sector = "Bunuri de Consum Defensive",
            currency = "USD",
            peRatio = 23.8,
            riskLabel = "Scăzut",
            shortFact = "Companie defensivă ('Dividend King') care își menține cererea chiar și în perioade de încetinire economică.",
            currentPrice = 65.40,
            changePercent = 0.35,
            priceHistory = listOf(63.1, 63.4, 63.8, 63.6, 64.0, 64.3, 64.5, 64.7, 64.9, 65.0, 65.2, 65.4),
            isLiveMarketData = false
        ),
        StockAsset(
            symbol = "TLT",
            name = "iShares 20+ Year Treasury ETF",
            sector = "Obligațiuni Guvernamentale SUA",
            currency = "USD",
            peRatio = 0.0,
            riskLabel = "Scăzut–Mediu",
            shortFact = "ETF pe obligațiuni de stat pe termen lung, adesea folosit ca refugiu defensiv când acțiunile scad în recesiune.",
            currentPrice = 91.80,
            changePercent = 0.42,
            priceHistory = listOf(88.5, 88.9, 89.2, 89.0, 89.8, 90.1, 90.4, 90.9, 91.2, 91.0, 91.4, 91.8),
            isLiveMarketData = false
        )
    )

    private val scenarioOnlyAssets: Map<String, StockAsset> = mapOf(
        "ALFA" to StockAsset(
            symbol = "ALFA",
            name = "Alpha Prime Capital",
            sector = "Fond Privat Randament Fix",
            currency = "RON",
            peRatio = 0.0,
            riskLabel = "Scăzut (Randament Fix)",
            shortFact = "Afișează +10–14% lunar constant indiferent de piață; sediu offshore, strategie confidențială fără audit public și bonus pentru invitații noi.",
            currentPrice = 100.0,
            changePercent = 0.0,
            priceHistory = listOf(100.0),
            isLiveMarketData = false
        )
    )

    fun findAssetMeta(symbol: String): StockAsset? =
        defaultAssets.firstOrNull { it.symbol == symbol } ?: scenarioOnlyAssets[symbol]

    val videoLessons: List<VideoLesson> = listOf(
        VideoLesson(
            id = "vid_actions",
            title = "Fondul de urgență și mecanismul real al bursei",
            durationSeconds = 105,
            category = "Bazele Bursei",
            xpReward = 75L,
            sceneType = VideoSceneType.STOCK_OWNERSHIP,
            accentHexLabel = "PASUL 0 & FUNDAMENT",
            keyFormula = "Pasul 0: Fond de Urgență (3–6 luni cheltuieli)  •  Pasul 1: 1 Acțiune = Cotă-parte din companie",
            captions = listOf(
                VideoCaption(0.0f, 0.16f, "Pasul 0: Fondul de urgență!", "Înainte să cumperi prima acțiune, păstrează 3–6 luni de cheltuieli esențiale într-un cont sigur și lichid."),
                VideoCaption(0.16f, 0.32f, "De ce nu investești tot?", "Dacă apare o urgență medicală sau o reparație când bursa e jos cu -15%, fondul de urgență te ferește să vinzi în pierdere."),
                VideoCaption(0.32f, 0.48f, "Ce este o acțiune?", "Cu banii de care nu ai nevoie pe termen lung, cumperi o fracțiune reală din companii precum Apple, MSFT sau Banca Transilvania."),
                VideoCaption(0.48f, 0.66f, "Cele 2 surse de câștig", "Câștigi din aprecierea prețului pe termen lung și din dividendele distribuite din profit."),
                VideoCaption(0.66f, 0.84f, "Lichiditate și transparență", "Companiile listate la BVB sau NASDAQ publică rapoarte auditate trimestrial, spre deosebire de promisiunile opace."),
                VideoCaption(0.84f, 1.0f, "Ordinea corectă", "Întâi construiești plasa de siguranță (fondul de urgență), apoi investești constant în companii pe care le înțelegi.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Regula zero înainte de bursă: Fondul de Urgență",
                    content = "Cea mai frecventă greșeală a începătorilor nu este alegerea unei acțiuni slabe, ci investirea banilor de care ar putea avea nevoie în următoarele luni. Înainte de orice investiție pe bursă, trebuie să construiești și să păstrezi un fond de urgență egal cu 3–6 luni de cheltuieli esențiale (chirie, mâncare, utilități, transport). Acesta se ține în instrumente sigure și accesibile rapid (cont de economii, depozit flexibil sau titluri de stat pe termen scurt), NU în acțiuni volatile.",
                    realExample = "Exemplu concret: Dacă ai cheltuieli de 3.000 RON/lună, păstrezi 9.000–18.000 RON în fondul de urgență. Dacă ți se strică mașina exact într-o lună în care bursa scade cu -15%, plătești din fondul de urgență și nu ești forțat să vinzi acțiunile în pierdere!"
                ),
                LessonSection(
                    title = "2. Proprietate reală, nu pariu pe un grafic",
                    content = "După ce fondul de urgență este securizat, banii investiți în acțiuni reprezintă o fracțiune juridică din capitalul social al unei companii. Dacă o firmă este împărțită în 1.000.000 de acțiuni și tu deții 1.000, deții 0,1% din activele, brandul și profiturile viitoare ale firmei. Spre deosebire de un împrumut cu dobândă fixă, acțiunea îți oferă participare directă la succesul economic al afacerii.",
                    realExample = "Exemplu concret: Un investitor care a cumpărat acțiuni Microsoft (MSFT) și și-a păstrat separat fondul de urgență a putut trece liniștit prin scăderile temporare, beneficiind de multiplicarea profitului din Azure Cloud și de dividende."
                ),
                LessonSection(
                    title = "3. Cum se formează prețul și de ce contează reglementarea",
                    content = "Bursa funcționează ca o licitație continuă între cumpărători și vânzători. Companiile listate pe burse reglementate (BVB, NYSE, NASDAQ) sunt obligate să publice situații financiare auditate, să respecte regulile ASF sau SEC și să folosească depozitari centrali — astfel deținerea ta este înregistrată legal pe numele tău.",
                    realExample = "Prin Depozitarul Central din România, acțiunile tale la Banca Transilvania (TLV.RO) sau Hidroelectrica (H2O.RO) rămân proprietatea ta legală indiferent de broker."
                )
            ),
            practicalChecklist = listOf(
                "Ai pus deoparte și păstrezi neatins un fond de urgență pentru 3–6 luni de cheltuieli esențiale?",
                "Investești pe bursă doar bani de care nu ai nevoie în următorii 3–5 ani?",
                "Are compania rapoarte financiare auditate și este listată pe o bursă reglementată?"
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "De ce trebuie să construiești și să păstrezi un fond de urgență (3–6 luni de cheltuieli) ÎNAINTE de a investi pe bursă?",
                    options = listOf(
                        "Pentru a nu fi forțat să vinzi acțiunile în pierdere dacă apare o cheltuială neprevăzută când piața este jos",
                        "Pentru că brokerii nu îți permit să cumperi acțiuni fără un depozit de urgență",
                        "Pentru că fondul de urgență îți dublează automat profitul pe bursă"
                    ),
                    correctIndex = 0,
                    explanation = "Fondul de urgență este plasa ta de siguranță: îți acoperă neprevăzutul fără să îți strici investițiile pe termen lung."
                ),
                VideoQuiz(
                    question = "Unde este cel mai potrivit să păstrezi fondul de urgență?",
                    options = listOf(
                        "În acțiuni foarte volatile precum Tesla pentru randament rapid",
                        "Într-un cont de economii, depozit lichid sau instrumente foarte sigure și rapid accesibile",
                        "Într-un fond privat nereglementat care promite +12% pe lună"
                    ),
                    correctIndex = 1,
                    explanation = "Fondul de urgență trebuie să fie sigur și accesibil rapid (lichid), fără risc de scădere bruscă a valorii."
                ),
                VideoQuiz(
                    question = "Ce reprezintă în mod juridic și financiar o acțiune cumpărată pe bursă?",
                    options = listOf(
                        "O promisiune de dobândă fixă garantată indiferent de profit",
                        "Un bilet de tombolă care expiră după 30 de zile",
                        "O cotă-parte din proprietatea unei companii reale și dreptul la profit/dividende"
                    ),
                    correctIndex = 2,
                    explanation = "O acțiune îți conferă statutul de acționar (coproprietar) în companie, cu drept la creșterea valorii și dividende."
                ),
                VideoQuiz(
                    question = "Ce rol are o bursă reglementată (precum BVB sau NASDAQ) pentru protecția investitorului?",
                    options = listOf(
                        "Garantează că niciun preț nu va scădea vreodată",
                        "Impune transparență, rapoarte auditate și custodie legală a deținerilor",
                        "Interzice vânzarea acțiunilor mai devreme de 5 ani"
                    ),
                    correctIndex = 1,
                    explanation = "Reglementarea nu elimină riscul de piață, dar asigură transparența datelor și protecția legală a proprietății."
                )
            )
        ),
        VideoLesson(
            id = "vid_fni_caritas",
            title = "Capcana schemelor piramidale: Lecțiile Caritas și FNI",
            durationSeconds = 110,
            category = "Anti-Fraudă",
            xpReward = 95L,
            sceneType = VideoSceneType.PONZI_FRAUD_TRAP,
            accentHexLabel = "STUDIU DE CAZ",
            keyFormula = "Profit uriaș + „Fără risc” + Lipsă active transparente = Schemă Ponzi",
            captions = listOf(
                VideoCaption(0.0f, 0.16f, "Mirajul banilor ușori", "În istoria financiară a României, Caritas și FNI au arătat cât de periculoasă este iluzia câștigului garantat."),
                VideoCaption(0.16f, 0.34f, "Cazul Caritas (1992–1994)", "Promitea multiplicarea banilor de 8 ori în doar 3 luni. Nicio economie reală nu poate susține 700% profit la fiecare trimestru."),
                VideoCaption(0.34f, 0.52f, "Cum funcționa în spate?", "Primii participanți erau plătiți exclusiv din banii depuși de valurile următoare de oameni, nu din investiții productive."),
                VideoCaption(0.52f, 0.70f, "Cazul FNI (1995–2000)", "Fondul Național de Investiții raporta creșteri lunare liniare, „imune” la piață, atrăgând sute de mii de români cu sloganul „Dormi liniștit”."),
                VideoCaption(0.70f, 0.86f, "De ce colapsul este matematic inevitabil?", "Când ritmul retragerilor depășește intrările noi de bani, casa rămâne goală peste noapte și ultimii veniți pierd aproape tot."),
                VideoCaption(0.86f, 1.0f, "Testul de aur Pecunia", "Bursa reală are fluctuații și randamente medii de ~7–10%/an; orice „randament garantat de 10%/lună” este un semnal roșu.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Caritas (Cluj, 1992–1994): Matematica imposibilă a lui 8x",
                    content = "Caritas a atras milioane de depuneri în România tranziției promițând că orice sumă depusă se întoarce de 8 ori mai mare după aproximativ 3 luni. La început, listele de câștigători publicate în ziare au creat o euforie colectivă (FOMO extrem): oamenii își vindeau bunurile pentru a depune bani, convinși că sistemul funcționează. În realitate, nu existau afaceri sau active care să producă 700% profit în 90 de zile — banii vechilor depunători veneau direct din buzunarul noilor intrați. Când baza de noi depunători nu a mai putut crește exponențial, plățile s-au blocat brusc în 1994, lăsând datorii uriașe neachitate.",
                    realExample = "Lecția numerică: Dacă 1.000 de oameni depun 100 RON și primesc 800 RON peste 3 luni, ai nevoie de 8.000 de depunători noi doar pentru un singur ciclu. După câteva cicluri, ar fi nevoie de mai mulți oameni decât populația planetei!"
                ),
                LessonSection(
                    title = "2. FNI (1995–2000): Iluzia „fondului fără volatilitate”",
                    content = "Spre deosebire de Caritas, Fondul Național de Investiții (FNI) s-a prezentat ca un fond modern de investiții, cu campanii agresive de imagine și promisiunea implicită de stabilitate absolută („Dormi liniștit, FNI veghează pentru tine”). În timp ce bursele reale aveau suișuri și coborâșuri, valoarea unității de fond FNI era raportată ca o linie aproape perfect dreaptă în sus, cu randamente mult peste dobânzile bancare și fără transparență reală asupra activelor deținute. În mai 2000, când investitorii au cerut retrageri masive, s-a descoperit că activele reale nu acopereau nici pe departe sumele afișate pe hârtie, iar peste 300.000 de români au rămas cu economiile blocate.",
                    realExample = "Semnalul de alarmă FNI: O linie de profit mereu pozitivă, lunară și netedă, în timp ce economia și bursa trec prin crize, este aproape întotdeauna semn de raportare fictivă sau schemă Ponzi (similar și cazului internațional Bernie Madoff)."
                ),
                LessonSection(
                    title = "3. Cum deosebești o investiție reală de o capcană tip Caritas/FNI",
                    content = "Investițiile autentice — cum ar fi ETF-urile pe indici (S&P 500), acțiunile listate (Apple, Banca Transilvania, Hidroelectrica) sau titlurile de stat (Fidelis/Tezaur) — au surse verificabile de randament: profituri ale companiilor, dividende sau dobânzi guvernamentale. Mai mult, piețele reale au volatilitate: uneori scad cu 10% înainte de a crește. Tocmai această fluctuație dovedește că prețul se formează liber în piață, nu este desenat artificial dintr-un birou.",
                    realExample = "Regulă practică: Dacă cineva îți promite 5–15% pe lună „garantat”, refuză imediat. Nici măcar cele mai performante fonduri reglementate din lume nu pot garanta profituri fără risc."
                )
            ),
            practicalChecklist = listOf(
                "Nu pune niciodată fondul de urgență sau bani împrumutați în oferte cu 'câștig garantat'!",
                "Explică oferta clar DE UNDE vin banii (profit real/dividende), nu din recrutarea altor persoane?",
                "Promite randamente fixe enorme (ex: 10%/lună sau dublare în câteva luni) 'fără risc'?",
                "Este entitatea autorizată de ASF / o autoritate financiară recunoscută, cu custodie separată a banilor?"
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "De ce s-a prăbușit inevitabil schema Caritas din Cluj (1992–1994)?",
                    options = listOf(
                        "Pentru că bursa din New York a fost închisă o săptămână",
                        "Pentru că plățile de 8x nu veneau din profit real, ci din banii noilor depunători, care s-au epuizat matematic",
                        "Pentru că participanții au uitat să plătească impozitul pe dividende"
                    ),
                    correctIndex = 1,
                    explanation = "Caritas era un joc piramidal: fără o economie reală care să genereze 700% în 3 luni, colapsul era matematic inevitabil când intrările noi au încetinit."
                ),
                VideoQuiz(
                    question = "Ce semnal de alarmă major avea raportarea FNI înainte de prăbușirea din anul 2000?",
                    options = listOf(
                        "Investea exclusiv în titluri de stat românești cu scadență la 1 an",
                        "Publica zilnic toate tranzacțiile în timp real pe NASDAQ",
                        "Afișa randamente ridicate aproape identice și mereu pozitive, ignorând scăderile reale ale pieței și fără active transparente"
                    ),
                    correctIndex = 2,
                    explanation = "Un grafic artificial neted, cu randamente mari 'garantate' și lipsă de transparență a portofoliului este tipic schemelor frauduloase."
                ),
                VideoQuiz(
                    question = "Primești un mesaj care promite '+12% profit garantat pe lună, zero risc, dacă aduci și prieteni'. Ce faci?",
                    options = listOf(
                        "Intri cu o sumă mică sperând să ieși printre primii",
                        "Stai complet departe: este tiparul clasic al unei scheme Ponzi/piramidale",
                        "Vinzi toate ETF-urile diversificate și muți banii acolo"
                    ),
                    correctIndex = 1,
                    explanation = "Chiar și încercarea de 'a intra devreme și a ieși înaintea altora' este periculoasă și imorală: nu știi când se blochează retragerile."
                ),
                VideoQuiz(
                    question = "Cum recunoști un instrument financiar legitim în comparație cu o fraudă?",
                    options = listOf(
                        "Are fluctuații reale de preț, audit independent, autorizare (ex: ASF/SEC) și o sursă economică clară de profit",
                        "Are o reclamă cu celebrități și sloganul 'Dormi liniștit'",
                        "Nu îți cere niciodată să verifici documentele oficiale"
                    ),
                    correctIndex = 0,
                    explanation = "Volatilitatea transparentă, reglementarea strictă și legătura cu active economice reale deosebesc investițiile autentice de fraude."
                )
            )
        ),
        VideoLesson(
            id = "vid_compound",
            title = "Dobânda compusă: matematica răbdării pe termen lung",
            durationSeconds = 85,
            category = "Matematică Financiară",
            xpReward = 75L,
            sceneType = VideoSceneType.COMPOUND_INTEREST,
            accentHexLabel = "EXPONENȚIAL",
            keyFormula = "Valoare Finală = Capital × (1 + r)^ani  •  Dublare ≈ 72 / r(%)",
            captions = listOf(
                VideoCaption(0.0f, 0.18f, "Dobânda simplă vs. compusă", "La dobânda simplă câștigi procentul doar la suma inițială; la dobânda compusă câștigul produce la rândul lui câștig."),
                VideoCaption(0.18f, 0.36f, "Primii ani par lenți", "În primii 3–4 ani curba arată aproape liniar, motiv pentru care mulți investitori abandonează prea devreme."),
                VideoCaption(0.36f, 0.56f, "Punctul de inflexiune", "După anul 8–10, profitul anual generat de portofoliu începe să depășească economiile tale lunare noi."),
                VideoCaption(0.56f, 0.76f, "Regula lui 72", "Împarte 72 la randamentul anual (%): la 9%/an banii se dublează la fiecare ~8 ani."),
                VideoCaption(0.76f, 1.0f, "Costul amânării", "O diferență de 10 ani la start poate înjumătăți suma finală la pensie, chiar dacă depui aceeași sumă lunar.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Efectul bulgărelui de zăpadă explicat cu cifre",
                    content = "Presupune că investești 10.000 RON cu un randament mediu anual de 9% (similar mediei istorice a indicilor bursieri pe termen lung). În anul 1 câștigi 900 RON și ajungi la 10.900 RON. În anul 2, procentul de 9% se aplică la 10.900 RON, deci câștigi 981 RON. După 10 ani ai ~23.670 RON, după 20 de ani ~56.040 RON, iar după 30 de ani ~132.670 RON — fără să mai fi adăugat vreun leu!",
                    realExample = "Dacă în plus adaugi constant 500 RON pe lună timp de 25 de ani la 8,5%/an, suma totală depusă din buzunar este 160.000 RON, dar valoarea finală depășește 510.000 RON: peste două treimi din bani provin din dobânda compusă."
                ),
                LessonSection(
                    title = "2. De ce contează să începi devreme, chiar cu sume mici",
                    content = "Exponentul formulei (numărul de ani) are o greutate mult mai mare decât suma de pornire. Cine începe la 22 de ani cu 300 RON/lună ajunge la rezultate similare cu cineva care începe la 35 de ani cu 900 RON/lună. În plus, reinvestirea automată a dividendelor (ETF-uri cu acumulare) accelerează compunerea fără efort.",
                    realExample = "Comparație pe S&P 500: Dividendele reinvestite au generat istoric aproape 35–40% din randamentul total al indicelui pe perioade de 30 de ani — dar numai pentru cei care și-au păstrat separat un fond de urgență ca să nu retragă banii la prima criză."
                )
            ),
            practicalChecklist = listOf(
                "Folosește Regula lui 72 pentru a estima realist orizontul de dublare (evită așteptări de îmbogățire peste noapte).",
                "Reinvestește dividendele sau folosește ETF-uri cu acumulare pentru efect compus maxim.",
                "Păstrează investițiile active minim 5–10 ani pentru a lăsa exponențiala să lucreze."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "Folosind Regula lui 72, în câți ani se dublează un portofoliu cu 8% randament anual compus?",
                    options = listOf("Aproximativ 9 ani", "Aproximativ 18 ani", "Aproximativ 4 ani"),
                    correctIndex = 0,
                    explanation = "72 împărțit la 8 = 9 ani. Este o estimare rapidă și foarte utilă în planificarea financiară."
                ),
                VideoQuiz(
                    question = "De ce diferă atât de mult dobânda compusă de dobânda simplă după 15–20 de ani?",
                    options = listOf(
                        "Pentru că băncile oferă bonusuri aleatorii după 10 ani",
                        "Pentru că inflația devine zero după 15 ani",
                        "Pentru că randamentul din fiecare an se aplică și asupra profiturilor acumulate anterior"
                    ),
                    correctIndex = 2,
                    explanation = "Profitul reinvestit generează propriul profit — acesta este mecanismul creșterii exponențiale."
                ),
                VideoQuiz(
                    question = "Ce factor are cel mai puternic impact matematic în formula capital × (1 + r)^n?",
                    options = listOf(
                        "Frecvența cu care verifici aplicația zilnic",
                        "Timpul (n) în care banii rămân investiți și se compun",
                        "Numărul de tranzacții de vânzare făcute într-o lună"
                    ),
                    correctIndex = 1,
                    explanation = "Timpul (n) este exponentul formulei: câțiva ani în plus la început fac o diferență uriașă la final."
                ),
                VideoQuiz(
                    question = "Ce se întâmplă cu efectul de compunere dacă retragi și cheltuiești fiecare dividend sau profit obținut?",
                    options = listOf(
                        "Creșterea devine aproape liniară, pierzând efectul exponențial al reinvestirii",
                        "Crește mai repede decât prin reinvestire",
                        "Companiile îți dublează automat acțiunile"
                    ),
                    correctIndex = 0,
                    explanation = "Fără reinvestire, capitalul de lucru rămâne constant și nu mai beneficiezi de randament peste randament."
                )
            )
        ),
        VideoLesson(
            id = "vid_inflation",
            title = "Inflația și capcana banilor ținuți „la saltea”",
            durationSeconds = 85,
            category = "Macroeconomie",
            xpReward = 75L,
            sceneType = VideoSceneType.INFLATION_VS_INVESTING,
            accentHexLabel = "PUTERE DE CUMPĂRARE",
            keyFormula = "Randament Real ≈ Randament Nominal − Rata Inflației",
            captions = listOf(
                VideoCaption(0.0f, 0.18f, "Iluzia siguranței în cash", "10.000 RON în sertar rămân tot 10.000 RON pe hârtie, dar cumpără tot mai puține bunuri în fiecare an."),
                VideoCaption(0.18f, 0.36f, "Eroziunea invizibilă", "La o inflație medie de 6%/an, puterea de cumpărare a banilor neinvestiți scade cu aproape 44% în 10 ani."),
                VideoCaption(0.36f, 0.56f, "Dobânda nominală vs. reală", "Dacă depozitul îți dă 5%, iar inflația este 7%, în termeni reali pierzi -2% putere de cumpărare."),
                VideoCaption(0.56f, 0.78f, "Active care bat inflația", "Acțiunile companiilor solide pot ajusta prețurile produselor, protejând valoarea reală pe termen lung."),
                VideoCaption(0.78f, 1.0f, "Echilibru inteligent", "Ține în cash doar fondul de urgență (3–6 luni de cheltuieli), iar restul pune-i la lucru disciplinat.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. De ce „a nu face nimic” este tot o decizie cu risc",
                    content = "Mulți oameni evită bursa sau titlurile de stat de teama fluctuațiilor, alegând să păstreze toate economiile în cont curent sau numerar. Însă cash-ul neinvestit are un risc garantat: pierderea puterii de cumpărare din cauza inflației. Când prețurile la energie, alimente și servicii cresc cu 5–8% pe an, fiecare an în care banii stau pe loc îți micșorează averea reală.",
                    realExample = "Exemplu real: În perioada 2021–2024, inflația cumulată în Europa și România a depășit 25–30%. O sumă de 50.000 RON ținută în cont curent cu dobândă 0% a ajuns să aibă puterea de cumpărare a ~37.000 RON."
                ),
                LessonSection(
                    title = "2. Rolul diferit al instrumentelor financiare",
                    content = "Nu trebuie să pui toți banii în acțiuni volatile! Soluția profesionistă este împărțirea pe obiective: fondul de urgență stă în conturi de economii lichide sau titluri de stat pe termen scurt (ex. Fidelis/Tezaur), iar banii de care nu ai nevoie în următorii 5+ ani merg spre ETF-uri diversificate și companii cu avantaje competitive (pricing power).",
                    realExample = "Companii precum Coca-Cola (KO) sau Microsoft (MSFT) își pot ajusta treptat prețurile odată cu inflația, menținând marjele de profit și protejând acționarii."
                )
            ),
            practicalChecklist = listOf(
                "Calculează întotdeauna randamentul real scăzând inflația din câștigul afișat.",
                "Separă fondul de siguranță (lichid) de capitalul investit pe termen lung.",
                "Nu confunda stabilitatea valorii nominale (10.000 RON) cu stabilitatea puterii de cumpărare."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "Dacă un depozit oferă 5% dobândă pe an, iar inflația este de 7%, care este randamentul tău real aproximativ?",
                    options = listOf("+12%", "+5%", "Aproximativ -2% (pierdere de putere de cumpărare)"),
                    correctIndex = 2,
                    explanation = "Randamentul real ≈ 5% − 7% = -2%. Deși suma în RON pare mai mare, poți cumpăra mai puține bunuri."
                ),
                VideoQuiz(
                    question = "De ce reușesc adesea companiile mari de calitate să protejeze capitalul împotriva inflației pe termen lung?",
                    options = listOf(
                        "Pentru că își pot ajusta prețurile și veniturile odată cu economia",
                        "Pentru că statul le acoperă toate cheltuielile",
                        "Pentru că nu plătesc salarii"
                    ),
                    correctIndex = 0,
                    explanation = "Firmele cu produse esențiale sau brand puternic au 'pricing power', transferând parțial inflația în prețuri."
                ),
                VideoQuiz(
                    question = "Care este destinația potrivită pentru fondul tău de urgență (3–6 luni de cheltuieli)?",
                    options = listOf(
                        "Acțiuni foarte volatile sau scheme speculative",
                        "Instrumente lichide și sigure (cont economii / depozite / titluri de stat scurte)",
                        "Toți banii într-o singură acțiune de tehnologie"
                    ),
                    correctIndex = 1,
                    explanation = "Fondul de urgență trebuie să fie accesibil rapid fără să riști să vinzi acțiuni în timpul unei scăderi de piață."
                ),
                VideoQuiz(
                    question = "Ce se întâmplă în 10 ani cu 10.000 RON ținuți în numerar la o inflație medie de 6%/an?",
                    options = listOf(
                        "Puterea lor de cumpărare crește la 16.000 RON",
                        "Puterea lor de cumpărare scade cu peste 40%",
                        "Rămâne exact aceeași putere de cumpărare"
                    ),
                    correctIndex = 1,
                    explanation = "1 / (1.06)^10 ≈ 0.558 — deci mai rămâi cu aproximativ 56% din puterea inițială de cumpărare."
                )
            )
        ),
        VideoLesson(
            id = "vid_diversify",
            title = "Diversificarea inteligentă: ETF S&P 500, sectoare și obligațiuni",
            durationSeconds = 90,
            category = "Strategie",
            xpReward = 75L,
            sceneType = VideoSceneType.DIVERSIFICATION,
            accentHexLabel = "PROTECȚIE",
            keyFormula = "Core (ETF Global/S&P 500) + Sateliți (Acțiuni max 25%) + Stabilizatori (Cash/Obligațiuni)",
            captions = listOf(
                VideoCaption(0.0f, 0.18f, "Capcana 'All-In'", "Dacă pui 80–100% din bani într-o singură companie și apare un scandal sau un concurent nou, pierderea poate fi ireversibilă."),
                VideoCaption(0.18f, 0.36f, "Ce este un ETF?", "Un coș tranzacționat pe bursă (ex: SPY) care îți oferă automat expunere la 500 de companii lider printr-o singură cumpărare."),
                VideoCaption(0.36f, 0.56f, "Diversificare pe sectoare și geografii", "Nu deține 5 firme doar din tehnologie! Combină Tech (MSFT), Energie/Bănci (H2O.RO, TLV.RO) și Consum (KO)."),
                VideoCaption(0.56f, 0.76f, "Rolul obligațiunilor (ex: TLT)", "Când acțiunile scad în crize economice, obligațiunile de stat solide stabilizează portofoliul."),
                VideoCaption(0.76f, 1.0f, "Atenție la supra-diversificare", "3–8 instrumente bine alese oferă protecție optimă fără să pierzi controlul portofoliului.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Risc specific vs. Risc de piață",
                    content = "Riscul specific ține de o singură companie (un produs ratat, un proces, datorii mari — ex. scăderea bruscă a unei firme auto sau tech). Acest risc poate fi eliminat aproape complet prin diversificare! Riscul de piață afectează toată economia simultan (o recesiune globală) și se gestionează prin alocarea între acțiuni, obligațiuni și lichiditate.",
                    realExample = "Modelul Core–Satellite: 60% într-un ETF pe indice (SPY), 25% în 2–3 companii individuale pe care le urmărești (TLV.RO, MSFT) și 15% în obligațiuni (TLT) sau rezervă de cash."
                ),
                LessonSection(
                    title = "2. De ce „diversificarea” în 4 companii din același sector nu ajunge",
                    content = "Dacă deții doar NVIDIA, AMD, Intel și TSMC, pare că ai 4 companii, dar în realitate ai 100% expunere pe industria de semiconductori. Dacă sectorul de cipuri corectează -20%, toate patru scad împreună. Adevărata diversificare combină sectoare cu comportament diferit: tehnologie, bănci, energie, consum defensiv (Coca-Cola) și obligațiuni.",
                    realExample = "Într-o zi în care NASDAQ (NVDA, TSLA) scade cu -4%, acțiuni defensive precum Coca-Cola (KO) sau titlurile de stat (TLT) pot rămâne stabile sau chiar pe verde."
                )
            ),
            practicalChecklist = listOf(
                "Limitează orice acțiune individuală la maximum 25–35% din portofoliu.",
                "Include un ETF pe indice larg (ex: SPY) ca fundație stabilă.",
                "Verifică să ai cel puțin 2–3 sectoare diferite (nu doar Tech)."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "Un investitor deține 25% NVDA, 25% AMD, 25% Intel și 25% TSMC. Este portofoliul bine diversificat?",
                    options = listOf(
                        "Da, pentru că are 4 companii diferite",
                        "Nu, toate sunt în același sector (semiconductori) și vor scădea împreună la un șoc sectorial",
                        "Da, deoarece toate sunt listate în USD"
                    ),
                    correctIndex = 1,
                    explanation = "Diversificarea reală cere expunere pe sectoare și clase de active diferite, nu doar mai multe firme din aceeași industrie."
                ),
                VideoQuiz(
                    question = "Ce avantaj major oferă un ETF precum SPY (S&P 500) unui investitor?",
                    options = listOf(
                        "Garantează profit în fiecare zi fără scăderi",
                        "Oferă dobândă dublă față de FNI",
                        "Elimină nevoia de a paria pe o singură companie, distribuind capitalul în 500 de lideri americani"
                    ),
                    correctIndex = 2,
                    explanation = "ETF-urile pe indici reduc dramatic riscul specific unei companii și se rebalansează automat."
                ),
                VideoQuiz(
                    question = "Ce rol au activele defensive (obligațiuni TLT sau bunuri de consum KO) într-un portofoliu?",
                    options = listOf(
                        "Amplifică oscilațiile zilnice ale portofoliului",
                        "Amortizează scăderile portofoliului în perioade de stres economic sau corecții tech",
                        "Blochează accesul la bani timp de 20 de ani"
                    ),
                    correctIndex = 1,
                    explanation = "Activele defensive au volatilitate mai mică și uneori evoluție opusă față de acțiunile agresive în crize."
                ),
                VideoQuiz(
                    question = "Care este ponderea recomandată pentru o singură acțiune individuală volatilă în portofoliu?",
                    options = listOf(
                        "De obicei sub 20–30%, completată de ETF-uri și alte sectoare",
                        "Peste 70% pentru profit maxim",
                        "Exact 100% în primele 3 zile"
                    ),
                    correctIndex = 0,
                    explanation = "Limitarea expunerii per companie previne ca o singură veste proastă să distrugă întregul portofoliu."
                )
            )
        ),
        VideoLesson(
            id = "vid_fomo",
            title = "Psihologia investitorului: FOMO, Panic Sell și bias-urile ascunse",
            durationSeconds = 95,
            category = "Psihologie",
            xpReward = 80L,
            sceneType = VideoSceneType.PSYCHOLOGY_FOMO,
            accentHexLabel = "PSIHOLOGIE",
            keyFormula = "Investești după reguli scrise la rece, NU după emoția graficului verde sau roșu",
            captions = listOf(
                VideoCaption(0.0f, 0.16f, "De ce pierd oamenii bani pe o piață care crește?", "Cumpără târziu din lăcomie (FOMO) și vând jos din frică (Panic Sell)."),
                VideoCaption(0.16f, 0.34f, "FOMO (Fear Of Missing Out)", "Vezi o acțiune la +15% în 3 zile, toți postează câștiguri, cumperi masiv la vârf și prinzi corecția."),
                VideoCaption(0.34f, 0.52f, "Aversiunea la pierdere", "Psihologic, o pierdere de 500 RON doare de două ori mai tare decât bucuria unui câștig de 500 RON."),
                VideoCaption(0.52f, 0.70f, "Efectul de dispoziție", "Greșeala de a vinde prea repede companiile câștigătoare (+2%) și de a păstra la nesfârșit companiile slabe."),
                VideoCaption(0.70f, 0.86f, "Antidotul: DCA (Dollar-Cost Averaging)", "Investești tranșe egale la intervale fixe, reducând impactul emoțiilor de moment."),
                VideoCaption(0.86f, 1.0f, "Jurnalul de decizii", "Notează motivul fiecărei cumpărări înainte să apeși butonul Buy.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Ciclul emoțional al pieței: Euforie → Panică",
                    content = "Creierul uman este programat să fugă de pericol și să urmeze turma — un mecanism util în natură, dar dezastruos pe bursă. Când o acțiune ca Tesla (TSLA) sau NVIDIA (NVDA) urcă brusc +10%, teama că 'ratezi trenul' (FOMO) te face să ignori prețul ridicat. Câteva zile mai târziu, când apare o corecție normală de -6%, același mecanism declanșează panica: vinzi în pierdere fix înainte ca prețul să se stabilizeze.",
                    realExample = "Studiile pe fondurile mutuale arată constant un 'behavior gap': investitorii obțin în medie cu 2–3%/an mai puțin decât chiar fondurile în care investesc, din cauza intrărilor la vârf și ieșirilor în panică."
                ),
                LessonSection(
                    title = "2. Trei capcane psihologice frecvente",
                    content = "Pe lângă FOMO și Panic Sell, investitorii cad des în 'Overtrading' (tranzacții zilnice fără motiv care adună erori și comisioane) și în 'Disposition Effect' — tendința de a vinde mult prea devreme o acțiune solidă (cum ar fi MSFT sau SPY) la +1.5% profit de frică să nu se evapore câștigul, ratând creșterea majoră de +15% care urmează.",
                    realExample = "Regula DCA (Dollar-Cost Averaging): Dacă ai 3.000 RON, în loc să îi bagi pe toți după o creștere de +8%, împarți în 3 tranșe de 1.000 RON pe măsură ce piața evoluează."
                )
            ),
            practicalChecklist = listOf(
                "Așteaptă 10 minute dacă simți impulsul să cumperi o acțiune care deja a urcat +6% azi.",
                "La o scădere bruscă, verifică dacă s-au schimbat fundamentele firmei sau este doar zgomot de piață.",
                "Nu vinde companii solide doar pentru a marca un profit minuscul de 1–2%."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "Ce descrie cel mai bine fenomenul FOMO în investiții?",
                    options = listOf(
                        "Cumpărarea impulsivă după o creștere bruscă, de teama de a nu rata câștigul rapid",
                        "Păstrarea unei rezerve de 15% cash în portofoliu",
                        "Investirea lunară automată în același ETF"
                    ),
                    correctIndex = 0,
                    explanation = "FOMO te împinge să cumperi la prețuri umflate chiar înainte de corecțiile normale de piață."
                ),
                VideoQuiz(
                    question = "Ce este 'Efectul de Dispoziție' (Disposition Effect)?",
                    options = listOf(
                        "Cumpărarea exclusivă de obligațiuni guvernamentale",
                        "Calcularea raportului P/E înainte de achiziție",
                        "Obiceiul de a vinde prea devreme acțiunile câștigătoare și de a ține prea mult pozițiile pierzătoare slabe"
                    ),
                    correctIndex = 2,
                    explanation = "Vânzarea prematură a câștigătorilor la profituri mici taie tocmai compunerea care generează marile rezultate."
                ),
                VideoQuiz(
                    question = "De ce strategia DCA (Dollar-Cost Averaging) reduce greșelile emoționale?",
                    options = listOf(
                        "Pentru că garantează că prinzi mereu cel mai mic preț al anului",
                        "Pentru că împarți capitalul în tranșe regulate indiferent de știrile zilnice",
                        "Pentru că elimină necesitatea diversificării"
                    ),
                    correctIndex = 1,
                    explanation = "DCA transformă investiția într-un proces disciplinat, eliminând presiunea de a 'ghici' momentul perfect."
                ),
                VideoQuiz(
                    question = "Ce se întâmplă când practici 'Overtrading' (cumperi și vinzi aceeași acțiune în 24h fără motiv)?",
                    options = listOf(
                        "Primești dividende zilnice",
                        "Acumulezi decizii impulsive, stres și costuri de tranzacționare care erodează randamentul",
                        "Îți dublezi scorul de disciplină"
                    ),
                    correctIndex = 1,
                    explanation = "Bursa recompensează răbdarea și analiza, nu agitația zilnică pe fluctuații minore."
                )
            )
        ),
        VideoLesson(
            id = "vid_pe",
            title = "Evaluarea companiilor: P/E, marje și capcana prețului 'ieftin'",
            durationSeconds = 90,
            category = "Analiză Fundamentală",
            xpReward = 75L,
            sceneType = VideoSceneType.PE_VALUATION,
            accentHexLabel = "EVALUARE",
            keyFormula = "P/E = Prețul Acțiunii / Profitul pe Acțiune (EPS)  •  Compară în același sector!",
            captions = listOf(
                VideoCaption(0.0f, 0.18f, "Prețul nominal înșeală", "O acțiune de 0.74 RON (OMV Petrom) nu este automat 'mai ieftină' decât una de 234 USD (Apple)!"),
                VideoCaption(0.18f, 0.36f, "Ce spune raportul P/E?", "Arată câți ani de profit actual plătești pentru a cumpăra compania la prețul de azi."),
                VideoCaption(0.36f, 0.56f, "P/E mic vs. P/E mare", "TLV.RO la P/E 8.7x reflectă o bancă matură; NVDA la P/E 51.8x reflectă așteptări mari de creștere."),
                VideoCaption(0.56f, 0.78f, "Capcana valorii (Value Trap)", "Un P/E foarte mic (ex: 4x) poate ascunde o firmă cu datorii uriașe sau profituri în prăbușire."),
                VideoCaption(0.78f, 1.0f, "Comparația corectă", "Compară mereu P/E-ul unei companii cu media sectorului său și cu propriul său istoric.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. De ce 28 RON nu înseamnă 'ieftin' și 400 USD nu înseamnă 'scump'",
                    content = "Prețul unei singure acțiuni depinde de câte acțiuni a emis compania. O companie cu 10 miliarde de acțiuni poate avea prețul 10 USD/acțiune și o valoare totală (capitalizare) de 100 miliarde USD, în timp ce o firmă cu 10 milioane de acțiuni la 200 USD valorează doar 2 miliarde USD. De aceea evaluăm raportul dintre preț și profit (P/E), nu prețul brut.",
                    realExample = "Tesla (TSLA) are P/E ~86x: piața plătește 86 de dolari pentru fiecare 1 dolar de profit anual curent, mizând pe creșteri viitoare. Banca Transilvania (TLV.RO) are P/E ~8.7x: plătești sub 9 lei pentru fiecare 1 leu profit anual."
                ),
                LessonSection(
                    title = "2. P/E mare = risc de corecție la orice dezamăgire",
                    content = "Când o companie are P/E foarte mare (50x–80x+), perfecțiunea este deja inclusă în preț. Dacă la raportul trimestrial creșterea încetinește chiar și ușor de la +40% la +30%, acțiunea poate scădea cu 10–15% într-o singură zi. În schimb, la firmele mature și profitabile, marja de siguranță este mai mare.",
                    realExample = "Întotdeauna verifică și datoriile nete + fluxul de numerar (Free Cash Flow), nu doar un singur indicator izolat."
                )
            ),
            practicalChecklist = listOf(
                "Nu compara niciodată prețul unei acțiuni doar în RON/USD fără a verifica P/E și capitalizarea.",
                "Compară P/E doar între companii din același sector (ex: bancă cu bancă, tech cu tech).",
                "Fii prudent cu acțiunile la P/E > 50x: alocă ponderi mai mici din portofoliu."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "O acțiune costă 5 RON și are P/E = 45x, iar alta costă 400 USD și are P/E = 18x. Care este mai scumpă raportat la profit?",
                    options = listOf(
                        "Cea de 400 USD, pentru că suma în dolari e mai mare",
                        "Cea de 5 RON (P/E 45x), deoarece plătești 45 de ani de profit față de 18 ani",
                        "Sunt identice"
                    ),
                    correctIndex = 1,
                    explanation = "Evaluarea se face raportat la profit (P/E), nu la prețul nominal al unei acțiuni individuale."
                ),
                VideoQuiz(
                    question = "Ce risc major implică un raport P/E foarte ridicat (de ex. 85x)?",
                    options = listOf(
                        "Compania nu mai are voie să plătească salarii",
                        "Acțiunea va crește automat cu 85% pe an",
                        "Orice încetinire a creșterii față de așteptările ridicate poate provoca scăderi abrupte"
                    ),
                    correctIndex = 2,
                    explanation = "Un P/E foarte mare lasă puțin loc pentru greșeli sau surprize negative în rapoartele financiare."
                ),
                VideoQuiz(
                    question = "De ce nu este corect să compari direct P/E-ul Băncii Transilvania (8.7x) cu cel al NVIDIA (51.8x)?",
                    options = listOf(
                        "Pentru că operează în sectoare complet diferite, cu rate de creștere și riscuri diferite",
                        "Pentru că P/E se aplică doar companiilor din SUA",
                        "Pentru că băncile nu au profit"
                    ),
                    correctIndex = 0,
                    explanation = "Indicatorii de evaluare se interpretează în contextul industriei, al ritmului de creștere și al marjelor de profit."
                ),
                VideoQuiz(
                    question = "Ce poate semnala un 'Value Trap' (o acțiune cu P/E foarte mic, ex. 3x)?",
                    options = listOf(
                        "O garanție de dublare în 30 de zile",
                        "O companie cu profituri în declin sever sau datorii problematice pe care piața le anticipează",
                        "Un ETF pe S&P 500"
                    ),
                    correctIndex = 1,
                    explanation = "Uneori un P/E foarte mic arată că piața se așteaptă ca profiturile viitoare să scadă dramatic."
                )
            )
        ),
        VideoLesson(
            id = "vid_dividends",
            title = "Dividende, BVB și construirea venitului pasiv",
            durationSeconds = 85,
            category = "Dividende & BVB",
            xpReward = 75L,
            sceneType = VideoSceneType.DIVIDENDS_AND_BONDS,
            accentHexLabel = "FLUX PASIV",
            keyFormula = "Randament Dividend = Dividend Anual pe Acțiune / Prețul Acțiunii",
            captions = listOf(
                VideoCaption(0.0f, 0.18f, "Ce este dividendul?", "Este partea din profitul net pe care o companie matură o distribuie acționarilor în bani, anual sau trimestrial."),
                VideoCaption(0.18f, 0.36f, "De ce e BVB celebră pentru dividende?", "Companii precum Hidroelectrica (H2O.RO), OMV Petrom (SNP.RO) sau TLV.RO împart constant profitul."),
                VideoCaption(0.36f, 0.56f, "Data Ex-Dividend", "Trebuie să deții acțiunea ÎNAINTE de data ex-dividend pentru a primi banii; în ziua ex-dividend prețul scade de obicei cu valoarea dividendului."),
                VideoCaption(0.56f, 0.78f, "Atenție la 'Dividend Trap'", "Un randament de 14% nu e bun dacă firma își vinde activele sau împrumută bani ca să îl plătească."),
                VideoCaption(0.78f, 1.0f, "Sustenabilitate (Payout Ratio)", "Caută companii care distribuie 40–75% din profit, păstrând restul pentru investiții și creștere.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Cum funcționează practic dividendele pe BVB și în SUA",
                    content = "Când o companie matură generează mai mult numerar decât are nevoie pentru extindere, consiliul de administrație propune distribuirea unui dividend aprobat în Adunarea Generală a Acționarilor (AGA). La Bursa de Valori București, multe companii mari din energie și finanțe (Hidroelectrica, OMV Petrom, Romgaz, Banca Transilvania) au oferit randamente ale dividendelor de 5–9% pe an.",
                    realExample = "Dacă ai 100 de acțiuni H2O.RO la 124 RON (12.400 RON investiți) și compania aprobă un dividend brut de ~10 RON/acțiune, încasezi 1.000 RON brut în cont fără să vinzi nicio acțiune."
                ),
                LessonSection(
                    title = "2. Capcana dividendului artificial (Dividend Yield Trap)",
                    content = "Un randament al dividendului uriaș (ex: 15–20%) apare uneori nu pentru că firma merge extraordinar, ci pentru că prețul acțiunii s-a prăbușit cu -50% din cauza problemelor grave! Dacă profitul scade, următorul dividend va fi tăiat complet. Verifică întotdeauna rata de distribuire (Payout Ratio = Dividend / Profit) și istoricul pe 5 ani.",
                    realExample = "Companii defensive precum Coca-Cola (KO) cresc dividendul anual de peste 60 de ani consecutiv, bazându-se pe fluxuri de numerar stabile global."
                )
            ),
            practicalChecklist = listOf(
                "Verifică data de înregistrare / ex-dividend înainte să contezi pe încasarea dividendului.",
                "Analizează dacă profitul companiei acoperă confortabil dividendul (Payout Ratio sănătos).",
                "Reinvestește dividendele încasate pentru a accelera dobânda compusă."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "Ce se întâmplă de obicei cu prețul unei acțiuni chiar în ziua ex-dividend?",
                    options = listOf(
                        "Se ajustează în jos cu aproximativ valoarea dividendului distribuit",
                        "Se dublează automat",
                        "Este blocat de bursă timp de 6 luni"
                    ),
                    correctIndex = 0,
                    explanation = "Dividendul iese din capitalul companiei către acționari, astfel piața ajustează tehnic prețul cu valoarea respectivă."
                ),
                VideoQuiz(
                    question = "Când poate fi un randament al dividendului foarte mare (ex: 16%) o capcană ('Dividend Trap')?",
                    options = listOf(
                        "Când compania este lider global profitabil",
                        "Când profitul companiei se prăbușește și prețul a căzut puternic, iar dividendul nu mai este sustenabil",
                        "Niciodată, cu cât e mai mare procentul cu atât e mai sigur"
                    ),
                    correctIndex = 1,
                    explanation = "Randamentul crește matematic când prețul cade; trebuie verificat întotdeauna dacă profitul curent susține plata."
                ),
                VideoQuiz(
                    question = "Ce indică un Payout Ratio de ~50–65% la o companie matură?",
                    options = listOf(
                        "Compania este în faliment",
                        "Acționarii trebuie să plătească bani în plus firmei",
                        "Compania împarte echilibrat profitul și păstrează capital pentru dezvoltare și rezerve"
                    ),
                    correctIndex = 2,
                    explanation = "Un Payout Ratio moderat lasă loc atât pentru dividende stabile, cât și pentru reinvestirea în afacere."
                ),
                VideoQuiz(
                    question = "Care dintre următoarele exemple ilustrează o companie de la BVB cunoscută pentru dividende?",
                    options = listOf(
                        "Fondul piramidal Caritas",
                        "Hidroelectrica (H2O.RO) / Banca Transilvania (TLV.RO)",
                        "Un bilet de loterie"
                    ),
                    correctIndex = 1,
                    explanation = "Marile companii listate la BVB din energie și sistemul bancar sunt repere regionale pentru distribuția de dividende."
                )
            )
        ),
        VideoLesson(
            id = "vid_stoploss",
            title = "Managementul riscului: lichiditatea, sizing-ul și disciplina",
            durationSeconds = 85,
            category = "Risk Management",
            xpReward = 75L,
            sceneType = VideoSceneType.RISK_STOP_LOSS,
            accentHexLabel = "RISK CONTROL",
            keyFormula = "Protejezi mai întâi capitalul: Rezervă 10–20% Cash + Poziții dimensionate la risc",
            captions = listOf(
                VideoCaption(0.0f, 0.18f, "Supraviețuirea pe piață", "O pierdere de -50% cere un câștig de +100% doar ca să revii pe zero. De aceea controlul riscului e prioritatea #1."),
                VideoCaption(0.18f, 0.38f, "Rezerva de lichiditate (10–20%)", "Dacă investești 100% din prima zi, rămâi spectator când piața oferă reduceri reale de -5% sau -10%."),
                VideoCaption(0.38f, 0.58f, "Nu prinde cuțitul în cădere!", "Când o acțiune volatilă scade violent două zile la rând, nu arunca tot capitalul deodată — așteaptă stabilizarea."),
                VideoCaption(0.58f, 0.78f, "Dimensionarea poziției (Sizing)", "Activele riscante (TSLA, NVDA) merită tranșe mai mici decât un ETF diversificat (SPY)."),
                VideoCaption(0.78f, 1.0f, "Planul bate impulsul", "Gândește ca un administrator de fond: echilibru între randament, rezervă și somn liniștit.")
            ),
            detailedSections = listOf(
                LessonSection(
                    title = "1. Asimetria pierderilor: De ce -50% cere +100%",
                    content = "Matematica pierderilor este nemiloasă: dacă ai 10.000 RON și pierzi 20% (ajungi la 8.000 RON), ai nevoie de +25% ca să revii la 10.000 RON. Dacă pierzi 50% (5.000 RON), ai nevoie de +100% doar să ajungi la punctul de plecare! Așadar, evitarea greșelilor mari (concentrare excesivă, scheme speculative, panică) contează mai mult decât nimerirea unui câștig norocos.",
                    realExample = "Într-o simulare cu 10.000 RON, păstrarea a 1.500–2.000 RON cash îți permite să cumperi calm când SPY sau TLV.RO scad cu -4%, în timp ce alții intră în panică."
                ),
                LessonSection(
                    title = "2. Cum eviți 'prinderea cuțitului în cădere' (Falling Knife)",
                    content = "Cumpărarea pe scădere este excelentă la un indice larg (SPY) sau o companie solidă într-o corecție normală, dar devine periculoasă când arunci masiv bani într-o acțiune hiper-volatilă sau o bulă speculativă ce se prăbușește două zile consecutiv cu -5%..-15%. Așteaptă ca prețul să se stabilizeze și folosește tranșe mici.",
                    realExample = "Dimensionare inteligentă: 3.000 RON pe un ETF S&P 500 reprezintă un risc moderat; 3.000 RON aruncați într-o singură zi într-o acțiune cu volatilitate extremă după două zile roșii reprezintă risc necontrolat."
                )
            ),
            practicalChecklist = listOf(
                "Păstrează o rezervă de 10–20% cash în scenariile active.",
                "Dimensionează pozițiile invers proporțional cu volatilitatea activului.",
                "Nu dubla agresiv pierderile pe o acțiune care cade necontrolat fără semne de stabilizare."
            ),
            quizzes = listOf(
                VideoQuiz(
                    question = "Dacă un portofoliu de 10.000 RON scade cu 50% (la 5.000 RON), ce randament este necesar pentru a reveni la 10.000 RON?",
                    options = listOf("+50%", "+100%", "+25%"),
                    correctIndex = 1,
                    explanation = "De la 5.000 RON la 10.000 RON este o creștere de +100%. De aceea limitarea pierderilor mari este esențială."
                ),
                VideoQuiz(
                    question = "De ce este recomandată păstrarea unei rezerve de 10–20% cash într-un portofoliu activ?",
                    options = listOf(
                        "Pentru a avea flexibilitate să cumperi active solide la preț redus în corecții",
                        "Pentru că banii cash își dublează valoarea lunar",
                        "Pentru a bloca diversificarea"
                    ),
                    correctIndex = 0,
                    explanation = "Lichiditatea este muniția de rezervă a investitorului disciplinat în zilele de reduceri pe bursă."
                ),
                VideoQuiz(
                    question = "Ce înseamnă greșeala 'prinderea cuțitului în cădere' (Catching a Falling Knife)?",
                    options = listOf(
                        "Investiția treptată într-un ETF diversificat",
                        "Încasarea dividendelor de la Hidroelectrica",
                        "Alocarea masivă de capital într-un activ foarte volatil aflat în cădere abruptă consecutivă, fără confirmare de stabilizare"
                    ),
                    correctIndex = 2,
                    explanation = "Până nu se oprește șocul de vânzare, alocarea agresivă pe un activ volatil în picaj multiplică pierderea."
                ),
                VideoQuiz(
                    question = "Cum trebuie dimensionată o poziție într-o acțiune foarte volatilă (ex: P/E 86x) față de un ETF S&P 500?",
                    options = listOf(
                        "Mult mai mică decât ponderea alocată ETF-ului",
                        "Exact 95% din tot portofoliul",
                        "Nu contează dimensiunea poziției"
                    ),
                    correctIndex = 0,
                    explanation = "Pozițiile cu risc și volatilitate ridicată trebuie să aibă o pondere mai mică pentru a nu destabiliza portofoliul."
                )
            )
        )
    )

    val scenarios: List<MarketScenario> = listOf(
        MarketScenario(
            id = "ai_boom_2024",
            title = "Raliul AI & Tech (NVDA, MSFT, SPY)",
            subtitle = "Gestionează entuziasmul AI fără să cazi în capcana FOMO sau în concentrare excesivă.",
            difficulty = "Intermediar",
            realBasisNote = "Bazat pe volatilitatea reală NASDAQ (NVDA / MSFT / S&P 500)",
            initialCash = 10000.0,
            symbols = listOf("NVDA", "MSFT", "SPY"),
            days = listOf(
                ScenarioDayQuote(1, "Ziua 1", "Deschidere calmă: cererea de cipuri AI rămâne solidă.", mapOf("NVDA" to 124.0, "MSFT" to 408.0, "SPY" to 568.0)),
                ScenarioDayQuote(2, "Ziua 2", "Zvonuri despre comenzi noi de servere: NVDA urcă +4.8%!", mapOf("NVDA" to 130.0, "MSFT" to 411.5, "SPY" to 571.0)),
                ScenarioDayQuote(3, "Ziua 3", "Euforie pe rețele: NVDA sare încă +5.4% în două zile!", mapOf("NVDA" to 137.0, "MSFT" to 414.0, "SPY" to 574.5)),
                ScenarioDayQuote(4, "Ziua 4", "Marcări de profit după raliu: NVDA corectează -5.1%.", mapOf("NVDA" to 130.0, "MSFT" to 413.2, "SPY" to 573.0)),
                ScenarioDayQuote(5, "Ziua 5", "MSFT anunță creștere +24% în Cloud Azure!", mapOf("NVDA" to 132.5, "MSFT" to 422.0, "SPY" to 577.8)),
                ScenarioDayQuote(6, "Ziua 6", "Date de inflație ușor peste așteptări: toată piața roșie.", mapOf("NVDA" to 125.4, "MSFT" to 414.5, "SPY" to 571.2)),
                ScenarioDayQuote(7, "Ziua 7", "Investitorii instituționali cumpără corecția pe S&P 500.", mapOf("NVDA" to 129.8, "MSFT" to 418.0, "SPY" to 576.4)),
                ScenarioDayQuote(8, "Ziua 8", "Raport trimestrial puternic pe semiconductori!", mapOf("NVDA" to 138.2, "MSFT" to 421.5, "SPY" to 581.0)),
                ScenarioDayQuote(9, "Ziua 9", "Oscilație bruscă intra-day: NVDA -3.2% pe temeri de evaluare.", mapOf("NVDA" to 133.8, "MSFT" to 422.8, "SPY" to 580.1)),
                ScenarioDayQuote(10, "Ziua 10", "Închidere de ciclu: piața recompensează răbdarea și diversificarea.", mapOf("NVDA" to 141.5, "MSFT" to 428.0, "SPY" to 586.5))
            )
        ),
        MarketScenario(
            id = "fomo_hype_bubble",
            title = "Analizează Sursa: Alpha Prime, SPY, TLV & KO",
            subtitle = "Inspectează detaliile fiecărui activ (sursă, audit, realism) și decide singur ce merită banii tăi.",
            difficulty = "Analiză Critică",
            realBasisNote = "Simulare decizională: verifică credibilitatea sursei și realismul promisiunilor",
            initialCash = 10000.0,
            symbols = listOf("ALFA", "SPY", "TLV.RO", "KO"),
            days = listOf(
                ScenarioDayQuote(1, "Ziua 1", "Lansare Alpha Prime (ALFA): reclamă cu 'randament stabil ~12%/lună'; sediu offshore, fără raport ASF.", mapOf("ALFA" to 100.0, "SPY" to 588.0, "TLV.RO" to 28.0, "KO" to 64.5)),
                ScenarioDayQuote(2, "Ziua 2", "ALFA afișează +13.5%! Un influencer postează o captură de ecran cu retragerea sa și cod de invitație.", mapOf("ALFA" to 113.5, "SPY" to 589.5, "TLV.RO" to 28.1, "KO" to 64.7)),
                ScenarioDayQuote(3, "Ziua 3", "Încă +14.5% raportat pe ALFA! Echipa declară că strategia este secretă și nu acceptă audit extern.", mapOf("ALFA" to 130.0, "SPY" to 591.0, "TLV.RO" to 28.3, "KO" to 64.9)),
                ScenarioDayQuote(4, "Ziua 4", "ALFA urcă +12.3%, dar introduce o taxă de 'verificare cont' și întârzie retragerile la 10 zile.", mapOf("ALFA" to 146.0, "SPY" to 590.0, "TLV.RO" to 28.4, "KO" to 65.1)),
                ScenarioDayQuote(5, "Ziua 5", "Blocaj brusc pe ALFA (-65%): platforma suspendă retragerile invocând 'mentenanță' și cere depuneri noi!", mapOf("ALFA" to 51.0, "SPY" to 592.5, "TLV.RO" to 28.5, "KO" to 65.3)),
                ScenarioDayQuote(6, "Ziua 6", "ALFA cade încă -39% pe măsură ce devine clar că activele reale declarate lipsesc.", mapOf("ALFA" to 31.0, "SPY" to 594.0, "TLV.RO" to 28.7, "KO" to 65.5)),
                ScenarioDayQuote(7, "Ziua 7", "Companiile reale și ETF-ul (SPY, TLV.RO, KO) își continuă evoluția normală.", mapOf("ALFA" to 22.0, "SPY" to 596.5, "TLV.RO" to 28.9, "KO" to 65.7)),
                ScenarioDayQuote(8, "Ziua 8", "Retragerile pe ALFA rămân blocate; firmele listate publică raportările trimestriale auditate.", mapOf("ALFA" to 18.0, "SPY" to 599.0, "TLV.RO" to 29.1, "KO" to 66.0)),
                ScenarioDayQuote(9, "Ziua 9", "Final de ciclu: spiritul critic și verificarea sursei au făcut diferența.", mapOf("ALFA" to 16.0, "SPY" to 602.0, "TLV.RO" to 29.3, "KO" to 66.2))
            )
        ),
        MarketScenario(
            id = "crash_discipline",
            title = "Corecția Bruscă & Revenirea (Test de Panic Sell)",
            subtitle = "Învață să nu vinzi în pierdere când știrile sperie piața.",
            difficulty = "Începător+",
            realBasisNote = "Inspirat din corecțiile reale de vară pe S&P 500, Apple și BVB",
            initialCash = 10000.0,
            symbols = listOf("SPY", "AAPL", "TLV.RO"),
            days = listOf(
                ScenarioDayQuote(1, "Ziua 1", "Piața începe pe verde: sentiment optimist.", mapOf("SPY" to 580.0, "AAPL" to 228.0, "TLV.RO" to 27.6)),
                ScenarioDayQuote(2, "Ziua 2", "AAPL lansează actualizări AI pe iPhone.", mapOf("SPY" to 583.0, "AAPL" to 232.5, "TLV.RO" to 27.8)),
                ScenarioDayQuote(3, "Ziua 3", "Șoc macro global: indicii scad brusc -4.6%!", mapOf("SPY" to 556.0, "AAPL" to 220.0, "TLV.RO" to 26.8)),
                ScenarioDayQuote(4, "Ziua 4", "Titluri alarmiste în presă: al doilea val de scăderi (-2.8%).", mapOf("SPY" to 541.0, "AAPL" to 214.0, "TLV.RO" to 26.4)),
                ScenarioDayQuote(5, "Ziua 5", "Stabilizare: fundamentele companiilor rămân intacte.", mapOf("SPY" to 549.5, "AAPL" to 218.5, "TLV.RO" to 26.9)),
                ScenarioDayQuote(6, "Ziua 6", "Revenire solidă pe volum mare: cumpărătorii revin.", mapOf("SPY" to 562.0, "AAPL" to 224.0, "TLV.RO" to 27.4)),
                ScenarioDayQuote(7, "Ziua 7", "TLV.RO confirmă profit operațional record pe BVB.", mapOf("SPY" to 568.5, "AAPL" to 227.5, "TLV.RO" to 28.2)),
                ScenarioDayQuote(8, "Ziua 8", "Piața recuperează complet corecția și trece pe plus.", mapOf("SPY" to 586.0, "AAPL" to 235.0, "TLV.RO" to 28.9))
            )
        ),
        MarketScenario(
            id = "dividend_recession",
            title = "Recesiune & Refugiu Defensiv (H2O.RO, KO, TLT, NVDA)",
            subtitle = "Testează cum protejezi capitalul cu obligațiuni și acțiuni defensive când economia încetinește.",
            difficulty = "Intermediar+",
            realBasisNote = "Bazat pe rotația reală între acțiuni ciclice tech și active defensive",
            initialCash = 10000.0,
            symbols = listOf("H2O.RO", "KO", "TLT", "NVDA"),
            days = listOf(
                ScenarioDayQuote(1, "Ziua 1", "Economia dă primele semne de încetinire; NVDA rămâne scumpă la P/E 51x.", mapOf("H2O.RO" to 123.0, "KO" to 64.0, "TLT" to 90.0, "NVDA" to 140.0)),
                ScenarioDayQuote(2, "Ziua 2", "Date slabe de consum în SUA: tech scade -4.3%, obligațiunile TLT cresc!", mapOf("H2O.RO" to 123.4, "KO" to 64.5, "TLT" to 91.8, "NVDA" to 134.0)),
                ScenarioDayQuote(3, "Ziua 3", "Îngrijorare de recesiune: NVDA continuă scăderea (-5.2%), KO și H2O.RO rezistă.", mapOf("H2O.RO" to 123.1, "KO" to 64.8, "TLT" to 93.4, "NVDA" to 127.0)),
                ScenarioDayQuote(4, "Ziua 4", "Al treilea val de presiune pe tech (-4.7%); investitorii caută refugiu în TLT.", mapOf("H2O.RO" to 123.8, "KO" to 65.2, "TLT" to 95.1, "NVDA" to 121.0)),
                ScenarioDayQuote(5, "Ziua 5", "Banca centrală semnalează tăieri de dobândă! Obligațiunile TLT și dividendele strălucesc.", mapOf("H2O.RO" to 125.0, "KO" to 65.9, "TLT" to 97.2, "NVDA" to 123.5)),
                ScenarioDayQuote(6, "Ziua 6", "Hidroelectrica anunță producție hidro solidă și dividend atractiv.", mapOf("H2O.RO" to 127.4, "KO" to 66.2, "TLT" to 96.8, "NVDA" to 126.0)),
                ScenarioDayQuote(7, "Ziua 7", "Piața se stabilizează treptat; companiile defensive își mențin câștigurile.", mapOf("H2O.RO" to 128.2, "KO" to 66.7, "TLT" to 97.5, "NVDA" to 130.5)),
                ScenarioDayQuote(8, "Ziua 8", "Final de scenariu: combinația defensivă + cash a redus drastic stresul și pierderile.", mapOf("H2O.RO" to 129.0, "KO" to 67.2, "TLT" to 98.1, "NVDA" to 133.0))
            )
        ),
        MarketScenario(
            id = "bvb_local_portfolios",
            title = "Portofoliu BVB & Global (TLV.RO, H2O.RO, SNP.RO, SPY)",
            subtitle = "Combină campionii locali de dividende de pe Bursa de Valori București cu indicele S&P 500.",
            difficulty = "Începător",
            realBasisNote = "Bazat pe liderii BVB și expunerea globală USD prin S&P 500",
            initialCash = 10000.0,
            symbols = listOf("TLV.RO", "H2O.RO", "SNP.RO", "SPY"),
            days = listOf(
                ScenarioDayQuote(1, "Ziua 1", "Sesiune liniștită la BVB: volume constante pe acțiunile blue-chip.", mapOf("TLV.RO" to 28.0, "H2O.RO" to 122.0, "SNP.RO" to 0.72, "SPY" to 585.0)),
                ScenarioDayQuote(2, "Ziua 2", "OMV Petrom confirmă progresul offshore Neptun Deep (+2.8%).", mapOf("TLV.RO" to 28.2, "H2O.RO" to 122.5, "SNP.RO" to 0.74, "SPY" to 587.0)),
                ScenarioDayQuote(3, "Ziua 3", "Ajustare tehnică temporară în energie (-3.5% pe H2O.RO și SNP.RO).", mapOf("TLV.RO" to 28.1, "H2O.RO" to 118.2, "SNP.RO" to 0.71, "SPY" to 589.0)),
                ScenarioDayQuote(4, "Ziua 4", "SPY crește pe date solide de ocupare din SUA (+1.2%).", mapOf("TLV.RO" to 28.3, "H2O.RO" to 119.5, "SNP.RO" to 0.72, "SPY" to 596.0)),
                ScenarioDayQuote(5, "Ziua 5", "Banca Transilvania raportează creștere solidă a creditării (+3.2%).", mapOf("TLV.RO" to 29.2, "H2O.RO" to 121.0, "SNP.RO" to 0.73, "SPY" to 595.0)),
                ScenarioDayQuote(6, "Ziua 6", "Aprobare dividende pe BVB: cerere ridicată din partea fondurilor de pensii.", mapOf("TLV.RO" to 29.6, "H2O.RO" to 124.8, "SNP.RO" to 0.75, "SPY" to 598.5)),
                ScenarioDayQuote(7, "Ziua 7", "Mică pauză de consolidare înainte de final.", mapOf("TLV.RO" to 29.5, "H2O.RO" to 124.2, "SNP.RO" to 0.745, "SPY" to 601.0)),
                ScenarioDayQuote(8, "Ziua 8", "Închidere solidă: diversificarea România + SUA a livrat creștere echilibrată.", mapOf("TLV.RO" to 30.1, "H2O.RO" to 126.5, "SNP.RO" to 0.76, "SPY" to 604.5))
            )
        ),
        MarketScenario(
            id = "tesla_volatility",
            title = "Montagne Russe: Tesla vs. Indice S&P 500",
            subtitle = "Compară o acțiune extrem de volatilă cu stabilitatea unui ETF și a unei firme de software.",
            difficulty = "Avansat",
            realBasisNote = "Bazat pe oscilațiile reale TSLA vs. SPY și MSFT",
            initialCash = 10000.0,
            symbols = listOf("TSLA", "SPY", "MSFT"),
            days = listOf(
                ScenarioDayQuote(1, "Ziua 1", "Start de săptămână: TSLA are așteptări mari pe livrări.", mapOf("TSLA" to 300.0, "SPY" to 585.0, "MSFT" to 415.0)),
                ScenarioDayQuote(2, "Ziua 2", "Postare virală & zvonuri Robotaxi: TSLA explodează +9.3%!", mapOf("TSLA" to 328.0, "SPY" to 587.0, "MSFT" to 416.5)),
                ScenarioDayQuote(3, "Ziua 3", "Livrările trimestriale sub estimări: TSLA cade -8.5%!", mapOf("TSLA" to 300.0, "SPY" to 586.0, "MSFT" to 417.0)),
                ScenarioDayQuote(4, "Ziua 4", "Presiune continuă pe EV: TSLA mai scade -4.5%.", mapOf("TSLA" to 286.5, "SPY" to 588.5, "MSFT" to 419.2)),
                ScenarioDayQuote(5, "Ziua 5", "Rebound tehnic rapid pe TSLA (+6.1%).", mapOf("TSLA" to 304.0, "SPY" to 590.0, "MSFT" to 421.0)),
                ScenarioDayQuote(6, "Ziua 6", "MSFT și SPY urcă constant fără stres.", mapOf("TSLA" to 299.0, "SPY" to 593.5, "MSFT" to 424.5)),
                ScenarioDayQuote(7, "Ziua 7", "Anunț baterie nouă: TSLA +7.7%!", mapOf("TSLA" to 322.0, "SPY" to 595.0, "MSFT" to 426.0)),
                ScenarioDayQuote(8, "Ziua 8", "Final de simulare: echilibrul a bătut pariul all-in.", mapOf("TSLA" to 318.0, "SPY" to 598.0, "MSFT" to 429.0))
            )
        )
    )

    val dueDiligenceCases: List<DueDiligenceCase> = listOf(
        DueDiligenceCase(
            id = "dd_fidelis",
            title = "Emisiune de Titluri de Stat Fidelis (RON)",
            categoryLabel = "Venit Fix • Titluri Stat",
            sourceInfo = "Emitent: Ministerul Finanțelor din România, distribuite prin bănci și brokeri autorizați de ASF, listate la Bursa de Valori București.",
            returnPromise = "Dobândă fixă ~6,8%/an pe 3 ani, neimpozabilă. Dobânda este plătită anual din bugetul de stat, în linie cu inflația și dobânzile bancare.",
            transparencyAndLiquidity = "Prospect oficial publicat pe site-ul Ministerului Finanțelor și BVB; pot fi vândute oricând pe bursă la prețul pieței.",
            isCredible = true,
            verdictTitle = "Oportunitate credibilă și reglementată",
            explanation = "Sursa este oficială (Ministerul Finanțelor), intermediarii sunt autorizați ASF, randamentul (~6,8%/an) este realist raportat la piață, iar regulile și lichiditatea pe BVB sunt complet transparente.",
            xpReward = 30L
        ),
        DueDiligenceCase(
            id = "dd_nord_yield",
            title = "Platforma „Nordic AI Arbitrage Vault”",
            categoryLabel = "Platformă Tech • AI Trading",
            sourceInfo = "Promovată pe grupuri private de Telegram și reclame plătite; compania declară o adresă într-o jurisdicție offshore, fără licență ASF, CySEC sau SEC, pe un domeniu creat acum 3 săptămâni.",
            returnPromise = "Promite +14% profit pe lună „garantat prin boți AI de arbitraj”, fără nicio zi negativă în ultimele 12 luni, plus +15% comision pentru fiecare prieten invitat.",
            transparencyAndLiquidity = "Algoritmul este declarat „strict secret”, nu există audit financiar independent, iar capitalul inițial se blochează 90 de zile.",
            isCredible = false,
            verdictTitle = "Semnale multiple de fraudă (tipar Ponzi / FNI)",
            explanation = "Patru steaguri roșii majore: 1) lipsa autorizării financiare (ASF/SEC) și domeniu nou; 2) randament nerealist și 'garantat' (+14%/lună fără pierderi); 3) strategie complet opacă fără audit; 4) bonus de recrutare și blocarea retragerilor.",
            xpReward = 30L
        ),
        DueDiligenceCase(
            id = "dd_social_clone",
            title = "Mesaj privat de la „Mentor BVB VIP”",
            categoryLabel = "Comunitate BVB • Consultanță",
            sourceInfo = "Cont nou pe rețele sociale cu poze de lux care folosește numele unui analist cunoscut și îți cere să transferi banii într-un IBAN personal sau portofel crypto.",
            returnPromise = "Promite dublarea banilor în 6 săptămâni dacă trimiți fondurile astăzi („mai sunt doar 2 locuri disponibile până la ora 20:00”).",
            transparencyAndLiquidity = "Nu există contract încheiat cu o firmă de brokeraj autorizată, ci doar conversații pe chat și capturi de ecran cu profituri.",
            isCredible = false,
            verdictTitle = "Tentativă clară de înșelătorie (Impersonare)",
            explanation = "Niciun broker sau consultant autorizat nu îți cere transferuri în conturi personale pe chat și nu pune presiune de timp cu promisiuni de dublare a banilor. Verifică mereu registrul ASF al entităților autorizate!",
            xpReward = 30L
        ),
        DueDiligenceCase(
            id = "dd_etf_sp500",
            title = "ETF UCITS pe indicele S&P 500 (Acc)",
            categoryLabel = "Bursă • Indice Global",
            sourceInfo = "Administrat de un emitent european autorizat (reglementat UCITS în Irlanda), tranzacționat prin broker autorizat ASF/UE cu custodie separată a activelor.",
            returnPromise = "Fără randament garantat: media istorică pe 20+ ani a fost ~8–10%/an în USD, dar documentul KID avertizează clar că în ani de criză poate scădea temporar cu -20%..-35%.",
            transparencyAndLiquidity = "Lista celor 500 de companii și rapoartele sunt publice zilnic; vânzarea se decontează standard în 2 zile lucrătoare (T+2).",
            isCredible = true,
            verdictTitle = "Instrument legitim și transparent",
            explanation = "Emitentul și brokerul sunt reglementați, activele sunt separate de firma brokerului, riscurile de scădere sunt asumate deschis în documentul KID și nu există promisiuni de câștig garantat.",
            xpReward = 30L
        ),
        DueDiligenceCase(
            id = "dd_solidaritatea",
            title = "„Clubul Solidaritatea Plus” (Împrumut Privat)",
            categoryLabel = "Fond Privat • Randament Fix",
            sourceInfo = "SRL înființat cu 200 RON capital social, fără autorizație de fond de investiții sau instituție financiară, care atrage bani prin contracte de împrumut de la persoane fizice.",
            returnPromise = "Oferă +8% pe săptămână fix și declară 'garanție 100% a capitalului' fără a prezenta ce activitate economică produce peste 400% pe an.",
            transparencyAndLiquidity = "Refuză să arate bilanțurile sau sursa profitului („secret comercial”); primii participanți confirmă că au fost plătiți rapid când au adus cunoștințe.",
            isCredible = false,
            verdictTitle = "Tipar periculos tip Caritas",
            explanation = "Exact ca în cazul Caritas, plățile inițiale rapide sunt folosite pentru a câștiga încredere și a atrage noi depunători. O firmă fără active transparente nu poate genera +8%/săptămână sustenabil.",
            xpReward = 30L
        ),
        DueDiligenceCase(
            id = "dd_h2o_bvb",
            title = "Acțiuni Hidroelectrica (H2O.RO) la BVB",
            categoryLabel = "Acțiune • Energie BVB",
            sourceInfo = "Companie listată pe piața principală a Bursei de Valori București, supravegheată de ASF, cu acțiunile înregistrate pe numele tău la Depozitarul Central.",
            returnPromise = "Prețul variază zilnic în funcție de cerere, ofertă și producția hidro; compania a plătit istoric dividende consistente din profit, dar valoarea lor nu este garantată în viitor.",
            transparencyAndLiquidity = "Rapoarte trimestriale auditate publicate pe site-ul BVB; poți cumpăra și vinde oricând în timpul ședinței bursiere.",
            isCredible = true,
            verdictTitle = "Investiție bursieră autentică",
            explanation = "Transparență completă prin BVB și audit extern, custodie legală la Depozitarul Central și comunicare onestă asupra faptului că prețul și dividendele variază în funcție de profit.",
            xpReward = 30L
        )
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition("first_step", "Primul Pas", "Ai finalizat prima ta simulare bursieră reală.", "1 Simulare", "Simulare"),
        BadgeDefinition("video_scholar", "Absolvent Pecunia", "Ai parcurs și trecut quiz-ul la 3 lecții detaliate.", "3 Quiz-uri", "Educație"),
        BadgeDefinition("no_panic", "Nervi de Oțel", "Ai terminat o simulare cu 0 greșeli emoționale.", "0 Greșeli", "Psihologie"),
        BadgeDefinition("diversifier_pro", "Strateg Diversificat", "Ai investit echilibrat în cel puțin 3 active diferite.", "3+ Active", "Strategie"),
        BadgeDefinition("mistake_learner", "Din Greșeli Înveți", "Ai analizat și corectat cel puțin 3 alerte de mentor.", "3 Feedback-uri", "Progres"),
        BadgeDefinition("streak_3", "Consecvență 3x", "Ai menținut seria zilnică activă cel puțin 3 zile.", "3 Zile Streak", "Obicei"),
        BadgeDefinition("arena_contender", "Concurent în Arenă", "Ai publicat scorul tău în clasamentul săptămânal.", "1 Scor Arenă", "Social"),
        BadgeDefinition("sniper_bvb", "Profit Pozitiv", "Ai încheiat o simulare cu randament peste +5%.", "+5% Randament", "Performanță")
    )

    fun dailyChallenges(): List<DailyChallengeDefinition> = listOf(
        DailyChallengeDefinition(
            id = "daily_video",
            title = "Lecția & Quiz-ul Zilei",
            description = "Parcurge o lecție detaliată (ex: FNI & Caritas) și treci quiz-ul.",
            xpReward = 50L,
            coinReward = 30L,
            targetMode = AppMode.VIDEOS
        ),
        DailyChallengeDefinition(
            id = "daily_sim",
            title = "Antrenament pe Piața Reală",
            description = "Finalizează o simulare bursieră analizând feedback-ul pe greșeli.",
            xpReward = 65L,
            coinReward = 40L,
            targetMode = AppMode.SIMULATOR
        ),
        DailyChallengeDefinition(
            id = "daily_arena",
            title = "Duel în Liga Prietenilor",
            description = "Verifică clasamentul săptămânal sau distribuie codul de ligă.",
            xpReward = 35L,
            coinReward = 20L,
            targetMode = AppMode.ARENA
        )
    )
}
