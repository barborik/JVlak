# Uživatelská příručka sady programů JVLAK
<img width="802" height="632" alt="obrazek" src="https://github.com/user-attachments/assets/7066cafb-b613-418f-83d2-40992372e2cb" />

## Úvod

JVLAK je hra silně inspirovaná titulem **Vlak** z roku 1993, tehdy běžící pod MS DOS. Hráči v ní ovládají vláček, který sbírá náklad a musí efektivně navigovat scénáři, tak aby nenarazili do překážek, či vlastních vagónů a po sesbírání všech předmětů projeli bránou. Koncept je velmi podobný známé hře Snake, kde had sbírá ovoce a přitom roste, což přidává na obtížnosti.

JVLAK se od původní předlohy velmi neliší. Náplň a cíl hry je stejný, JVLAK však přináší řadu vylepšení.
V první řadě si uživatel může vytvářet a následně hrát vlastní scény. Více o tvorbě vlastních scén v [Scény](#scény). Hlavním vylepšením hry oproti originálu je síťový multiplayer pro až 4 hráče, kteří mají barevně odlišené vlakové soupravy a pokud to scéna dovoluje tak i barevně odlišené tunely (JVLAK obdoba brány z původní hry).

Multiplayer je zamýšlený jako kooperatvní, kde hráči pracují společně k sesbírání všech předmětu a následně projedou tunelem k dokončení scény. Hráčí se však mohou ať už úmyslně nebo ne ohrožovat ostatní hráče. Kolize hráčovy lokomotivy s vlakovou soupravou jiného hráče (nebo klidně vlastní) je stejně smrtelná jako kolize s jakoukoliv jinou překážkou. Je tak pouze na hráčích jakým stylem chtějí hru hrát.

Když hráč narazí do překážky jeho vlak se rozbije a z jeho vagónů vypadnou všechny předměty které sesbíral. Je tak úkolem ostatních hráčů tyto předměty opět sesbírat pro otevření tunelů.

## Scény
K hraní jsou potřeba externí soubory zvané scény. Scény jsou textové soubory obsahující pouze znaky ze základní (7-bitové) sady ASCII s příponou ```.scn```. Ve hře jsou scény sestavené z políček, které drží tzv. scénové elementy. Na jednom políčku může být vždy jen jeden element, jinak dojde ke kolizi. Proto při vytváření vlastní scény uživatel vlastně řeší rozmístění těchto elementů, spíše než políček samotných.

Scény je možné shlukovat do tzv. kampaní, což jsou pouze adresáře v souborovém systému se soubory scén.

### Formát
| Řádek  | Obsah  |
| ------ | ------ |
| 1.     | Šířka scény |
| 2.     | Výška scény |
| 3.     | TRUE nebo FALSE, podle toho zda mají být tunely barevně rozlišené či nikoliv |
| 4. - N.| Matice znaků (rozměru šířka * výška), kde jeden znak = jedno políčko |

### Dostupné znaky
| Název | Funkce | Znak |
| ------ | ----- |------|
| Zeď    | Překážka | X |
| Prázdno| Bezpečné pro průjezd | . |
| Spawn lokomotivy | Výchozí políčko | S |
| Tunel | Cílové políčko | O |
| Mince | Předmět | C |
| Taco | Předmět | T |
| Dřevo | Předmět | W |
| Zlato | Předmět | G |
| Rubín | Předmět | R |
| Logo Javy | Předmět | L |

### Příklad
```
10
10
FALSE
XX.XXXXX.X
XO.......X
X........X
X........X
X...G....X
X........X
.....W....
X........X
X.S.....SX
XX.XXXXX.X
```


## Klient

Po spuštění herního klienta se zobrazí hlavní menu. Ve hře jsou celkem 4 různé menu. Jejich hierarchie vypadá následovně:

```
Hlavní menu  
├── Singleplayer menu (HRA JEDNOHO HRÁČE)  
│   └── Hra  
└── Multiplayer připojení menu (HRA VÍCE HRÁČŮ)  
    └── Lobby menu  
        └── Hra  
```

Z každého menu se lze dostat na menu předchozí. Pokud hráč opustí hru klávesou ```Escape``` je vrácen zpět do hlavního menu.

V menu pro připojení k serveru lze zadat adresu nebo název hostitele serveru a port ve standardní notaci ```hostname:port```. Pokud připojení k serveru proběhne úspěšně je uživateli zobrazeno tzv. lobby. V lobby
jsou vidět všichni připojení hráči a jejich stav.

<img width="802" height="632" alt="obrazek" src="https://github.com/user-attachments/assets/4b492a87-d483-4380-a265-675c81772e49" />

Pokud jsou všichni hráči ve stavu **připraven** hra začíná. Po dokončení hry jsou hráči navráceni opět do lobby a čeká se až všichni potvrdí, že jsou připraveni. Pokud se na serveru hraje kampaň a hráči úspěšně dokončili předchozí scénu hraje se další scéna v pořadí. Pokud žádný z hráčů nedokončil předchozí scénu tak se scéna opakuje.

### Příznaky

| Příznak | Zkratka | Argument | Popis |
| ------- | ------- |----------|-------|
| --resolution | -r | *výška*x*šířka* (například: 800x600) | Nastaví rozlišení okna |
| --no-logging | -n | | Vypne logování |

### Ovládání

#### V menu
| Klávesa | Funkce |
| ------- | ------ |
| Šipky   | Výběr položky |
| Enter   | Potvrzení výběru |
| J a K   | Pohyb nahoru/dolu při výběru scény pro hraní hry jednoho hráče |

#### Ve hře
| Klávesa | Funkce |
| ------- | ------ |
| Šipky  | Změna směru |
| Mezerník | Přichycení kamery na lokomotivu |
| Escape | Opuštení hry |
| Kolečko myši | Přibližování kamery |
| Levé tlačítko myši + pohyb myši | Pohyb kamery |

Změny směru se na serveru ukládají do fronty. Je možné si tedy cestu naplánovat dopředu a mačkat šipky v takovém pořadí v jakém se má vláček pohybovat.

## Server

Ač je JVLAK sada dvou programů (Klient a Server) překládaných zvlášť, jediné co se ve výsledném JAR souboru liší je vstupní bod programu. Obě komponenty se balí společně. To je důležité mít na paměti při nasazování JVLAK serveru pod operační systém, který běží kompletně bez grafického uživatelského rozhraní (headless). I přes to, že JVLAK server při svém běhu nevytváří žádná okna, tak je zabalený společně s klientskou částí kódu a JVM bude požadovat nativní OpenGL knihovny, které (většinou) nejsou součástí základní instalace pro headless operační systémy.

### Příznaky

| Příznak | Zkratka | Argument | Popis |
| ------- | ------- |----------|-------|
| --scene | -s | Cesta k souboru nebo složce scény/kampaně | Nastaví scénu nebo kampaň |
| --port | -p | Číslo portu | Zapne server na specifikovaném portu |
| --no-logging | -n | | Vypne logování |

## Logování
Logování obou programů probíhá na standardní výstup. Lze ho přesměrovat do souboru při použití operátoru pro přesměrování ```>```, který je dostupný jak na Linuxu (a ostatních POSIX kompatibilních systémech) ve standardním shellu ```sh``` tak na Windows v příkazovém řádku ```cmd```.

Například:
```
java -jar JVLAK_server.jar > log.txt
```
