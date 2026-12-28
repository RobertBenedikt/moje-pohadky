# Obaly Moje pohádky

Samostatná služba Python 3.12 přijímá přes HTTPS pouze POST na /pohadky/cover s názvem v text/plain, nejvýš 512 bajtů a 150 znaků. Apache přepisuje hlavičku s adresou klienta. Limit je 70 dotazů za minutu z jedné adresy a 240 celkem, nejvýše čtyři souběžné dotazy na TMDB. Vlastní služba nezapisuje názvy ani token do logu. Běžné přístupové logy webu mohou obsahovat IP a čas. Server přijímá pouze název a vrací cestu k obrázku, neumožňuje libovolné dotazy na TMDB. Kód 204 znamená chybějící nebo nejednoznačnou shodu, 429 omezení provozu a 503 problém s TMDB.

## Provoz na OVH

- Soubor covers.py patří do /opt/pohadky-covers, jednotka pohadky-covers.service do /etc/systemd/system. Služba běží pod dynamickým uživatelem na 127.0.0.1:18239.
- Token ke čtení patří výhradně do /etc/pohadky-covers/tmdb s vlastníkem root, adresář 0700, soubor 0600. Předává se přes LoadCredential. Po výměně restartujte pouze pohadky-covers.service.
- Po instalaci použijte systemctl daemon-reload a systemctl enable --now pohadky-covers. Nastavení route.conf patří do samostatného webového adresáře pohadky jako .htaccess. Vyžaduje Apache s rewrite, headers a proxy_http. Neměňte hlavní pravidla webu.
- Při výpadku zůstává místní přehrávání i výběr snímků. Pro odstavení odstraňte tuto samostatnou trasu a zastavte jednotku. Při ukončení licence vypněte integraci a zajistěte odstranění uloženého obsahu.

## Testy

Z kořene projektu s prostředím podle hlavního README spusťte následující příkazy. Poslední příkaz používá skutečný veřejný server a obrázky TMDB. Testovací náhrada BitmapFactory používá Java ImageIO, do APK nevstupuje.

    (cd server && python3 -B -m unittest)
    mkdir -p out/http
    javac -cp "$ANDROID" -d out/http server/tests/*.java Online.java
    java -ea -cp out/http cz.pohadky.mujkoutek.TestOnline 'Ledové království 2013' 'Prasátko Peppa S01E01' 'Tlapková patrola S01E01' 'VID_001'

Dne 28. 12. 2026 prošly testy shody včetně nejednoznačných, chybných a dospělých výsledků. Z veřejného rozhraní se načetly obrázky filmu a obou dílů. VID_001 nevrátil žádný obrázek. Instalace na fyzickém tabletu zatím nebyla ověřena.

### Ruční hledání od verze 1.4

POST /pohadky/choices přijímá text jako /pohadky/cover a vrací pole JSON s popisem label a relativní cestou path. Nabízí nejvýše šest titulů, pro každý nejvýše jeden široký obrázek a jeden plakát, případně navíc snímek konkrétního dílu. Limity jsou sdílené s automatikou. Při nasazení 28. 12. 2026 vrátil dotaz Prasátko Peppa S01E01 pět voleb. Ověřen i původní endpoint s klientem 1.3.
