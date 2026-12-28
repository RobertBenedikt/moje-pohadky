# Moje pohádky 1.6

[Stáhnout Moje pohádky 1.6 pro Android](https://raw.githubusercontent.com/RobertBenedikt/moje-pohadky/main/Pohadky.apk)

Android 6 a novější. Otevři Nastavit knihovnu, nastav čtyřmístný PIN a potvrď ho. Vyber konkrétní složku s pohádkami na SD kartě a potvrď Použít tuto složku. Na nových verzích Androidu nelze vybrat kořen karty.

Klepnutím na obrázek spustíš video. Hvězdička na obrázku ukládá oblíbené, horní hvězdička je filtruje. × vrátí všechny tituly. ↻ znovu načte obsah karty. Při přehrávání klepni na obraz pro ovládání. Domeček se vrátí do knihovny, ↺ vrátí video na začátek.

Podrž název Moje pohádky a zadej PIN pro změnu složky nebo PINu. PIN chrání nastavení uvnitř aplikace. Při zapomenutí PINu vymazání dat aplikace obnoví úvodní nastavení a smaže oblíbené a pozice. Videa na kartě zůstanou.

Podpora závisí na kodecích zařízení. Doporučený formát je MP4 s H.264 a AAC.

## Výběr scény z videa (připravovaná aktualizace po 1.6)

Po odemčení rodičovského nastavení zavřete nabídku, podržte obrázek pohádky a klikněte na **Z videa**. Luna postupně nabídne až šest snímků z různých částí videa. Kliknutím na jeden obrázek ho nastavíte jako náhled. Zavřením bez výběru se nic nezmění.

- **Vybere Luna** ponechá výběr snímku z videa na aplikaci.
- **Automaticky** znovu povolí místní obal i případné automatické hledání přes TMDB.
- Snímky vznikají přímo v zařízení. Vybraný JPEG se ukládá do soukromých souborů aplikace mimo mezipaměť. Změnou volby se nahradí nebo odstraní.

Výběr zkouší až 12 pozic, přeskakuje tmavé a nevýrazné snímky a porovnává otisky zmenšených obrázků. Při testu na tabletu ověřte konkrétní scénu po restartu a vyčištění mezipaměti, změnu scény, zavření bez výběru i vypršení rodičovského odemčení.

## Verze 1.6 – náhled přímo z videa

Odemkněte rodičovské nastavení PINem, zavřete nabídku a podržte obrázek pohádky. Klikněte na **Z videa**. U této pohádky se zruší ruční obal a aplikace bude používat snímek z videa i po restartu. Automatické hledání ji přeskočí. Ostatní díly se stejným názvem si ponechají své obaly. Sdílený obrázek TMDB se proto z mezipaměti nemaže.

Pro návrat podržte obrázek a zvolte **Automaticky**. Pokud obal chybí, obnovte knihovnu se zapnutým stahováním. Také můžete rovnou vyhledat a vybrat jiný obal.

Hotové obrázky se načítají odděleně od výběru snímků. Výběr začne až po 110 ms na stále zobrazené kartě. Spuštění videa zneplatní čekající práci bez čekání na dekodér. Už zahájený systémový požadavek na snímek může doběhnout. Paměť obrázků zabírá nejvýše osminu dostupné haldy, maximálně 32 MiB. Při načtení knihovny se disková mezipaměť snímků promaže na 48 MiB. Klíč tvoří URI, velikost a čas změny videa. Bez času změny se snímek na disk neukládá.

Na tabletu ověřte změnu u jednoho dílu, restart, návrat k automatice a spuštění videa během rychlého posouvání při prvním i opakovaném průchodu.

## Verze 1.5 – název a obal přímo z knihovny

Po zadání PINu zavřete rodičovskou nabídku. Dokud svítí otevřený zámek, podržte obrázek pohádky. Otevře se vyhledávání obalu přímo pro vybrané video. Krátké kliknutí dál spouští přehrávání.

Například místo VID 001 napište Prasátko Peppa S01E01 a klikněte na **Uložit název**. Pro výběr obrázku klikněte na **Hledat** a vyberte obal. Samotné hledání název nemění. Při zapnuté automatice se nový název použije při příštím načtení knihovny. Ručně vybraný obrázek má nadále přednost.

**Obnovit název** vrátí pojmenování odvozené ze souboru. **Původní obal** zruší pouze ručně vybraný obrázek. Videa se nepřejmenovávají. Hledání v knihovně zná oba názvy. Oblíbené i místo přerušení zůstávají spojené s původním videem.

## Verze 1.4 – Luna, ruční obaly a rodičovský zámek

- Podržte název a zadejte PIN. Dalších pět minut stačí na název kliknout. Otevřený zámek ukazuje zbývající čas a kliknutím nastavení zamkne. Čas se neprodlužuje. Zamknutí nastane i po spuštění videa, opuštění aplikace nebo změně PINu. Neuložený výběr velikosti se zruší.
- Pokud je automatické stahování zapnuté, při načtení knihovny Luna ukazuje procenta, počet zpracovaných videí a nových obalů. Souhrn zůstává 12 sekund a lze ho zavřít kliknutím. Rozlišuje nové, uložené a místní obaly, chybějící shody, chyby i nedokončené položky. Po výpadku zkuste ↻.
- V rodičovském menu zvolte **Vybrat obal pohádky**, najděte video, přepište název a klikněte na **Hledat**. Volitelně připojte rok nebo S01E01. Teprve hledání odešle tento dotaz přes KlikTel do TMDB, i když je automatika vypnutá. Obrázky se načítají z TMDB. Vybraný obrázek uložíte kliknutím. Tlačítko **Původní** ruční volbu odstraní.
- Ručně vybraný obal patří ke konkrétnímu videu. Má přednost před obrázkem ve složce, automatickou shodou i snímkem. Soubor videa ani místní obrázky se nemění. Vypnutí automatiky nemaže ruční volbu. Po vypršení platnosti obrázku jej automatika obnoví podle uloženého výběru, pokud je zapnutá.

## Verze 1.3 – automatické obaly

Podržte název **Moje pohádky**, zadejte rodičovský PIN a otevřete **Obaly a informace o TMDB**. Zaškrtněte **Automaticky doplňovat obaly** a klikněte na **Uložit**. Vlastní účet ani klíč nepotřebujete. První načtení může chvíli trvat. Další hledání proběhne při otevření aplikace nebo po kliknutí na ↻.

- Film pojmenujte například `Ledové království (2013).mp4`. Rok pomáhá rozlišit stejnojmenné filmy.
- Pro seriál použijte `Prasátko Peppa S01E01.mp4`. Aplikace vyžaduje obrázek dané epizody.
- Vlastní obal ve složce má přednost. Pokud název nemá jednoznačnou shodu, zůstane snímek z videa. Přesná shoda názvu nezaručuje vhodnost obrázku pro děti. První načtení doporučujeme rodičům zkontrolovat.
- Pro odebrání stažených obrázků vypněte volbu a uložte. Po změně složky se souhlas vyžádá znovu.

### Soukromí a zdroj dat

Funkce je výchozím nastavením vypnutá. Po zapnutí posílá aplikace názvy souborů bez přípony pro videa bez vlastního obrázku na kliktel.cz. Služba předá hledaný název TMDB. Vyhněte se zapnutí pro složky se soukromými záznamy. Videa, jejich obsah, celé cesty, PIN ani oblíbené položky aplikace neodesílá. Vlastní obrázky se neodesílají. K přímému stažení obrázku použije zařízení image.tmdb.org. Provozovatelé při připojení vidí IP adresu. Mohou se čerpat mobilní data. Uložené obrázky fungují offline a obnovují se po 120 dnech. Neúspěšná shoda se zkontroluje znovu po 7 dnech. Čištění místního úložiště probíhá při načtení a po dokončení dávky, s limitem 100 MiB.

[TMDB](https://www.themoviedb.org/) poskytuje obrázky a informace. This product uses the TMDB API but is not endorsed or certified by TMDB. [Logo a pravidla použití](https://www.themoviedb.org/about/logos-attribution) · [Ochrana osobních údajů TMDB](https://www.themoviedb.org/privacy-policy) · [Provoz služby](server/README.md)

## Sovička Luna a velikost náhledů

Sovička Luna na měsíci vítá děti při prvním spuštění a doprovází je v záhlaví knihovny. Hvězdy a obláčky se kreslí přímo v aplikaci. Při přehrávání zůstává pozadí černé.

Po výběru složky podržte název **Moje pohádky**, zadejte rodičovský PIN a vyberte **Velikost náhledů**. Zvolte Malé, Střední, Velké nebo Největší a potvrďte **Uložit**. V režimu náhledu se dole zobrazí čtyři volby. Každé kliknutí ihned přeskupí knihovnu. Můžete ji posouvat a několikrát změnit velikost bez opakovaného PINu. Přehrávání a změna oblíbených jsou při zkoušení vypnuté. Až budete spokojení, klikněte na Uložit. Zrušit, návrat zpět nebo opuštění aplikace neuložený výběr zahodí. Volba zůstává uložená v zařízení. Zrušit ponechá předchozí nastavení.

Výchozí Střední zachovávají původní minimální šířku 140 dp. Ostatní velikosti používají 112, 200 a 280 dp. Počet sloupců závisí na šířce displeje, takže na úzkém telefonu mohou dvě volby vycházet stejně. Obrázek má poměr 16∶9 s minimální výškou 78 dp.

## Sestavení

Ověřeno s JDK 25, Android SDK 35, Build Tools 35.0.0 v PATH a zip. Nastavte ANDROID na cestu k platforms/android-35/android.jar. Příkaz `bash build.sh --unsigned` spustí testy názvů, PINu, rozměrů, párování obalů a hodnocení snímků a vytvoří out/aligned.apk. Pro vydání použijte `bash build.sh` s KEY a PASS v soukromém prostředí podpisové stanice. Podepsaný soubor se do kořene kopíruje až po kontrole certifikátu. Soukromé soubory do repozitáře nepatří.

Při testu aktualizace na tabletu ověřte zachování vybrané složky, oblíbených a rozkoukaných filmů, změnu všech velikostí v obou orientacích a opětovné spuštění aplikace.

## Verze 1.2 – místní obaly

K souboru Krtek.01.mp4 lze do stejné složky uložit Krtek.01.jpg, Krtek.01-fanart.jpg nebo Krtek.01-poster.jpg (v tomto pořadí). Podporovány jsou JPG, JPEG, PNG a WebP. Po přidání obnovte knihovnu šipkou ↻. Když obal chybí nebo nejde dekódovat, aplikace porovná až pět snímků podle jasu, kontrastu a barevnosti. Pokud nevyhoví žádný, zůstane ikona. Při vypnuté automatice se odesílá jen dotaz, který rodič spustí ručně.
