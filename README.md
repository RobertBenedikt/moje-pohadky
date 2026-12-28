# Moje pohádky 1.2

[Stáhnout Moje pohádky 1.2 pro Android](https://raw.githubusercontent.com/RobertBenedikt/moje-pohadky/main/Pohadky.apk)

Android 6 a novější. Otevři Nastavit knihovnu, nastav čtyřmístný PIN a potvrď ho. Vyber konkrétní složku s pohádkami na SD kartě a potvrď Použít tuto složku. Na nových verzích Androidu nelze vybrat kořen karty.

Klepnutím na obrázek spustíš video. Hvězdička na obrázku ukládá oblíbené, horní hvězdička je filtruje. × vrátí všechny tituly. ↻ znovu načte obsah karty. Při přehrávání klepni na obraz pro ovládání. Domeček se vrátí do knihovny, ↺ vrátí video na začátek.

Podrž název Moje pohádky a zadej PIN pro změnu složky nebo PINu. PIN chrání nastavení uvnitř aplikace. Při zapomenutí PINu vymazání dat aplikace obnoví úvodní nastavení a smaže oblíbené a pozice. Videa na kartě zůstanou.

Podpora závisí na kodecích zařízení. Doporučený formát je MP4 s H.264 a AAC.

## Sovička Luna a velikost náhledů

Sovička Luna na měsíci vítá děti při prvním spuštění a doprovází je v záhlaví knihovny. Hvězdy a obláčky se kreslí přímo v aplikaci. Při přehrávání zůstává pozadí černé.

Po výběru složky podržte název **Moje pohádky**, zadejte rodičovský PIN a vyberte **Velikost náhledů**. Zvolte Malé, Střední, Velké nebo Největší a potvrďte **Uložit**. V režimu náhledu se dole zobrazí čtyři volby. Každé kliknutí ihned přeskupí knihovnu. Můžete ji posouvat a několikrát změnit velikost bez opakovaného PINu. Přehrávání a změna oblíbených jsou při zkoušení vypnuté. Až budete spokojení, klikněte na Uložit. Zrušit, návrat zpět nebo opuštění aplikace neuložený výběr zahodí. Volba zůstává uložená v zařízení. Zrušit ponechá předchozí nastavení.

Výchozí Střední zachovávají původní minimální šířku 140 dp. Ostatní velikosti používají 112, 200 a 280 dp. Počet sloupců závisí na šířce displeje, takže na úzkém telefonu mohou dvě volby vycházet stejně. Obrázek má poměr 16∶9 s minimální výškou 78 dp.

## Sestavení

Ověřeno s JDK 25, Android SDK 35, Build Tools 35.0.0 v PATH a zip. Nastavte ANDROID na cestu k platforms/android-35/android.jar. Příkaz `bash build.sh --unsigned` spustí testy názvů, PINu, rozměrů, párování obalů a hodnocení snímků a vytvoří out/aligned.apk. Pro vydání použijte `bash build.sh` s KEY a PASS v soukromém prostředí podpisové stanice. Podepsaný soubor se do kořene kopíruje až po kontrole certifikátu. Soukromé soubory do repozitáře nepatří.

Při testu aktualizace na tabletu ověřte zachování vybrané složky, oblíbených a rozkoukaných filmů, změnu všech velikostí v obou orientacích a opětovné spuštění aplikace.

## Verze 1.2 – místní obaly

K souboru Krtek.01.mp4 lze do stejné složky uložit Krtek.01.jpg, Krtek.01-fanart.jpg nebo Krtek.01-poster.jpg (v tomto pořadí). Podporovány jsou JPG, JPEG, PNG a WebP. Po přidání obnovte knihovnu šipkou ↻. Když obal chybí nebo nejde dekódovat, aplikace porovná až pět snímků podle jasu, kontrastu a barevnosti. Pokud nevyhoví žádný, zůstane ikona. Nic se neodesílá na internet.
