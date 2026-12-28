# Moje pohádky 1.0

[Stáhnout Moje pohádky 1.0 pro Android](https://raw.githubusercontent.com/RobertBenedikt/moje-pohadky/main/Pohadky.apk)

Android 6 a novější. Otevři Nastavit knihovnu, nastav čtyřmístný PIN a potvrď ho. Vyber konkrétní složku s pohádkami na SD kartě a potvrď Použít tuto složku. Na nových verzích Androidu nelze vybrat kořen karty.

Klepnutím na obrázek spustíš video. Hvězdička na obrázku ukládá oblíbené, horní hvězdička je filtruje. × vrátí všechny tituly. ↻ znovu načte obsah karty. Při přehrávání klepni na obraz pro ovládání. Domeček se vrátí do knihovny, ↺ vrátí video na začátek.

Podrž název Moje pohádky a zadej PIN pro změnu složky nebo PINu. PIN chrání nastavení uvnitř aplikace. Při zapomenutí PINu vymazání dat aplikace obnoví úvodní nastavení a smaže oblíbené a pozice. Videa na kartě zůstanou.

Podpora závisí na kodecích zařízení. Doporučený formát je MP4 s H.264 a AAC.

## Sestavení
JDK 21, Eclipse ECJ 3.37, Android Build Tools 34 v PATH, zip. Proměnné ECJ a ANDROID ukazují na ecj.jar a android.jar API 28. KEY je cesta k vlastnímu úložišti klíčů a PASS jeho heslo. Spusť bash build.sh.
