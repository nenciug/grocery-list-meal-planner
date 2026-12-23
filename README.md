# Grocery List & Meal Planner

**Nume pentru Google Play (SEO, cuvinte foarte căutate, fără brand existent):**
`Grocery List & Meal Planner` (27 caractere — limita Play pentru titlu e 30;
„fridge recipes” trece în descrierea scurtă, limita 80)
Nume în română: **Listă Cumpărături & Meniu** (25 caractere)

Pachet: `com.gabriel.grocerymealplanner` · Kotlin + Jetpack Compose (Material 3) · 100% offline

Aplicație tip Listonic + meniuri din ce ai în frigider, **fără costuri recurente**:
fără server, fără AI online, fără cont, fără reclame, fără analytics.
Toate datele rămân pe telefonul utilizatorului (DataStore local).
Nu are permisiune de internet. Singura permisiune cerută e CAMERA, doar la
scanarea bonului / codului de bare / pozei frigiderului / datei de expirare
(ML Kit pe dispozitiv); fără ea, scanarea merge din galerie.

## Ce conține

### 🛒 Liste de cumpărături
- Produs cu pictogramă colorată (emoji per produs/categorie), nume, cantitate + unitate
  (buc/kg/g/l/ml/pachet/cutie), **preț unitar editabil**, cantitate editabilă cu +/− și câmp numeric
- **Cost total listă, cost total bifat (cumpărat), cost total nebifat (rămas)** — actualizate live
- Buget setabil per listă, cu bară de progres animată și „mai ai / depășit cu”
- Categorii (Legume & Fructe, Lactate & Ouă, Carne & Pește, Panificație, Băcănie,
  Băuturi, Dulciuri, Congelate, Curățenie, Altele) cu **subtotal per categorie**
- Adăugare rapidă cu căutare în catalogul inclus (**813 produse** comune în România
  și internaționale, nume RO + EN, subcategorii, prețuri orientative în RON editabile,
  căutare fără diacritice în ambele limbi) + produsele proprii ale utilizatorului
- Liste multiple: creare, redenumire, ștergere, duplicare, finalizare + arhivare (istoric)
- Partajare listă ca text prin WhatsApp / orice aplicație (intent Android), fără cont
- **Preț memorat per produs**: ultimul preț folosit revine automat
- Bifare animată, ștergere cu swipe, editare produs

### 🧊 Frigider / Cămară
- Ingrediente cu cantități, dată de expirare opțională, alertă vizuală „expiră azi/mâine”
- Adăugare din catalog (813 produse) + produse proprii, sau liber; scădere cantitate / consumat
- Produsele bifate în lista de cumpărături intră automat în frigider
  (se poate dezactiva din Setări)
- **📷 Poză frigider → produse**: ML Kit Image Labeling
  (`com.google.mlkit:image-labeling:17.0.9`) + Object Detection
  (`com.google.mlkit:object-detection:17.0.2`), modele incluse în APK, offline.
  Etichetele EN se mapează pe produse din catalog (dicționar inclus, ~90 de produse).
  **Revizuire obligatorie**: încredere afișată, bifare, cantitate editabilă,
  adăugare manuală, ștergere propuneri greșite; text onest în UI:
  „Verifică lista — poza poate rata produse ascunse”. După salvare, buton direct
  **„Vezi meniuri din ce ai acum”**.
- **📅 Data de expirare din poză**: buton „Scanează data de expirare” la adăugarea/
  editarea produsului din frigider; OCR local + parser de date europene
  (dd.mm.yyyy, dd/mm/yy, EXP, „a se consuma până la”, „best before”, lună/an,
  nume de luni RO/EN); la mai mulți candidați alegi tu; editabilă manual oricând.

### 🧺 Produsele mele
- Fiecare utilizator își adaugă produse proprii: nume, categorie, unitate, preț,
  **poză opțională** (cameră/galerie) sau automat **pictograma categoriei corecte**
- Persistă local, apar în căutare/sugestii peste tot (liste, frigider, rețete,
  scanare bon/cod de bare), pot fi editate/șterse (Mai mult → Produsele mele)
- Produsele noi scrise liber în liste/frigider se salvează automat și aici
- Nutriție opțională per 100 g/ml (kcal/proteine/carbohidrați/grăsimi)

### 🔥 Nutrienți (estimări)
- Valori per 100 g/ml pentru alimentele din catalog: kcal, proteine, carbohidrați,
  grăsimi, fibre, zahăr, sare — valori standard aproximative, marcate ca estimări
- Calcul per rețetă și per porție din cantitățile ingredientelor (cu gramaje
  implicite pentru buc/pachet/cutie); cardul rețetei arată kcal + proteine/porție
- Detaliul rețetei: tabel nutrienți (per porție + total) și bară proteine/carbo/grăsimi
- Rețete proprii: calcul automat din catalog/produse proprii sau câmpuri manuale
  kcal/proteine per porție; meniu săptămânal: total kcal/proteine/carbo/grăsimi pe zi
- **🎯 Ținte zilnice** setabile (kcal, proteine, carbohidrați, grăsimi, opțional
  fibre/zahăr/sare) cu presetări rapide (slăbire, menținere, masă musculară, bogat
  în proteine, sărac în grăsimi/carbo) + valori manuale; **generare meniu de azi**
  și **săptămână întreagă** după ținte (întâi din frigider, apoi lipsuri pe listă),
  bare de progres total vs țintă cu diferența rămasă; filtre rapide pe rețete
  (sub 400/600 kcal, proteine 25/40 g+, grăsimi sub 15 g). Doar cifrele utilizatorului,
  marcate ca estimări, fără sfaturi medicale.
- **📷 Rețetă din poză**: fotografiezi o rețetă scrisă (carte/foaie/ecran) → OCR local
  separă titlu, ingrediente (cantități/unități, potrivite cu catalogul, inclusiv
  linguri/căni/fracții) și pași → revizuire editabilă → salvare ca rețetă proprie,
  cu verificare vs frigider și lipsuri pe lista de cumpărături.

### 🍽️ Meniuri din ce ai
- **100 de rețete incluse** (românești + internaționale simple, traduse complet EN), cu ingrediente + cantități,
  timp, porții, pași, dificultate, etichete (rapid / ieftin / vegetarian / fără gluten)
- Sortate după câte ingrediente ai deja: „✓ Poți găti acum”, „Îți lipsește 1 ingredient” etc.
- Buton **„Verifică ce am și adaugă lipsurile în listă”** — lipsurile trec automat
  pe lista de cumpărături aleasă, cu cantități (minus ce ai în frigider)
- Porții ajustabile (cantitățile se scalează), favorite, filtre, căutare
- Antet vizual per rețetă: gradient cald + emoji mare (offline, fără descărcări)

### 👩‍🍳 Rețete proprii
- Utilizatorul adaugă rețeta lui: nume, **poză din galerie** (Photo Picker), emoji,
  ingrediente cu cantități (din catalog sau libere), pași, timp, porții
- Aceeași verificare cu frigiderul + adăugarea lipsurilor în lista de cumpărături
- Editare / ștergere / favorite / partajare ca text

### 🧾 Scanare bon de cumpărături (ML Kit, pe dispozitiv)
- Buton **„Scanează bonul”** în Liste și Frigider: cameră (cu permisiune cerută
  la folosire, cu explicație) sau poză din galerie (Photo Picker)
- Citire text cu **ML Kit Text Recognition v2**, model inclus în APK
  (`com.google.mlkit:text-recognition:16.0.1`, varianta „bundled”): gratuit,
  offline din prima, fără chei API, poza nu părăsește telefonul
- Parser pentru bonuri românești: produs + preț (12,99 / 12.99),
  cantitate × preț unitar (inclusiv kg), totalul bonului detectat;
  liniile TVA/subtotal/numerar/rest/CIF/casă de marcat etc. sunt ignorate
- Produsele se potrivesc cu catalogul inclus (normalizare fără diacritice,
  potrivire parțială) și preiau nume curat, categorie și emoji; cele
  nerecunoscute rămân cu numele de pe bon, categoria „Altele”
- **Ecran de revizuire obligatoriu**: nume/cantitate/preț editabile, bifare
  includere, total selectat vs totalul de pe bon; salvare la alegere în
  frigider/cămară, ca listă bifată arhivată (istoric/cheltuieli/statistici)
  sau ambele. Nimic nu se salvează fără confirmarea utilizatorului.
  Prețurile salvate intră și în memoria de prețuri.

### 🏷️ Scanare cod de bare (ML Kit, pe dispozitiv)
- Buton **„Cod de bare”** în Liste și Frigider: cameră sau galerie,
  **ML Kit Barcode Scanning** (`com.google.mlkit:barcode-scanning:17.3.0`, bundled)
- Fără bază de date online de produse (ar cere internet/costuri): codurile se
  **învață pe telefonul utilizatorului**. Prima dată cere numele, categoria,
  unitatea și prețul (cu sugestii din catalog) și salvează asocierea
  cod → produs în datele locale; data viitoare produsul e recunoscut instant,
  cu prețul memorat, și se adaugă în frigider sau în lista de cumpărături aleasă.

### 📅 Meniu săptămânal (Premium)
- Planificare pe zile din rețete; generare listă de cumpărături din meniu,
  minus ce ai deja în frigider

### 📊 Statistici (Premium)
- Cheltuieli pe lună și pe categorii, din listele finalizate; grafic desenat în Compose

### ⚙️ Setări / limbi / monede / unități
- **Interfață completă RO + EN** (toate ecranele, dialogurile și scanările),
  comutator de limbă în Setări; la prima pornire limba se detectează din dispozitiv
  (română → RO, altfel EN). Catalogul are nume EN pentru toate cele 813 produse,
  iar cele 100 de rețete incluse sunt traduse complet EN (titlu/ingrediente/pași,
  `data/RecipesEn.kt` + `data/RecipesExtra.kt`). Rămân în limba utilizatorului: rețetele/produsele/listele
  create de el și numele lunilor din statistici (din datele salvate).
- **Monede RON/EUR/USD/GBP**: prețurile orientative din catalog (RON) se convertesc
  aproximativ (EUR = RON/5, USD = RON/4,6, GBP = RON/5,9); prețurile scrise de
  utilizator nu se convertesc.
- **Unități metrice + imperiale opțional** (oz/lb/fl oz la afișare; datele rămân
  salvate metric, fără pierderi)
- Mod întunecat, intrare automată în frigider on/off

### 🔗 Partajare prin cod (fără server)
- Export liste / frigider / rețete proprii ca **cod text compact** (JSON comprimat
  GZIP + Base64, prefix de versiune `GLMP1:`) + **cod QR generat local** (ZXing
  core 3.5.4) când codul încape lizibil într-un QR; altfel cod text + share sheet
  (WhatsApp etc.) și copiere în clipboard
- Import prin **lipire cod** sau **scanare QR** (ML Kit barcode existent, cameră/galerie),
  cu **previzualizare** (ce liste/produse/rețete vin) și alegere **Adaugă copie**
  (nimic nu se pierde) sau **Suprascrie** secțiunile din cod, cu confirmare
- Onest: e o **copie la moment, nu sincronizare live** — modificările ulterioare
  nu se propagă între telefoane

### 👑 Premium (freemium) + trial 7 zile
- **Trial 7 zile cu toate opțiunile active** de la prima deschidere, cu banner
  clar „trial: X zile rămase"; la expirare funcțiile Premium se blochează fără
  abonament, dar **listele/frigiderul de bază rămân utilizabile** (datele
  utilizatorului nu se blochează), cu ecran de abonare Premium ~3 €/lună
- Anti-resetare fără server: data primei instalări (`firstInstallTime`, deci
  ștergerea datelor nu resetează o instalare nouă), marcaj persistent în
  DataStore + fișier în spațiul aplicației (cel mai vechi câștigă), verificare
  monotonă a datei (ceas dat înapoi = trialul nu se prelungește). Limită onestă:
  dezinstalarea + reinstalarea resetează marcajele locale; la publicare se
  activează **trialul oficial Google Play** (offer cu free trial pe abonamentul
  `premium_monthly`) — codul e pregătit: abonamentul Play activ (inclusiv în
  trialul lui) deblochează totul indiferent de trialul local
- După trial, gratuit: max. 3 liste active, max. 10 rețete proprii, fără meniu săptămânal/statistici
- Premium ~3 €/lună: totul nelimitat
- Integrare **Google Play Billing** reală (produs de abonament `premium_monthly`):
  achiziție, restaurare, confirmare (acknowledge). Dacă produsul nu e configurat
  în Play Console, aplicația funcționează normal în varianta gratuită
  (degradare grațioasă, mesaj clar în ecranul Premium)
- **Mod test Premium (dezvoltator)** în ecranul Premium: comutator clar etichetat,
  ca Gabriel să testeze tot fără plată. De dezactivat/scos înainte de publicarea finală,
  dacă se dorește.

### Design
Material 3, temă caldă crem/verde/portocaliu (ca în mockupul aprobat), colțuri rotunjite
mari, carduri cu umbre moi, animații (tranziții între taburi, bifare, bară de buget,
`animateContentSize`), navigare jos cu 5 taburi: Liste, Frigider, Meniuri, Rețete, Mai mult.
Iconiță proprie (coș de cumpărături, vector drawable). Splash simplu (fundal crem).

## Structura proiectului

```
lista-cumparaturi-app/
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── gradle/wrapper/gradle-wrapper.properties   (Gradle 8.11.1)
├── gradlew / gradlew.bat                      (vezi nota despre wrapper jar)
├── ci/build-apk.yml                           (workflow GitHub Actions, gata de copiat)
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml                (fără INTERNET; CAMERA + FileProvider)
        ├── res/                               (temă, culori, iconiță adaptivă,
        │                                       xml/file_paths pentru poze temporare)
        └── java/com/gabriel/grocerymealplanner/
            ├── MainActivity.kt
            ├── model/   Models.kt (date + JSON), Logic.kt (totaluri, potrivire frigider, partajare, statistici),
            │            Nutrition.kt (calcul nutrienți per rețetă/porție/zi)
            ├── data/    Catalog.kt (813 produse RO+EN + nutriție), Recipes.kt + RecipesExtra.kt (100 rețete),
            │            RecipesEn.kt (traduceri EN complete), ProductSearch.kt
            │            (căutare unificată produse proprii + catalog), Store.kt (DataStore)
            ├── billing/ Billing.kt (Google Play Billing)
            ├── scan/    ScanEngine.kt (ML Kit OCR + cod de bare + etichete/obiecte frigider),
            │            ReceiptParser.kt (parser bonuri + potrivire catalog/produse proprii),
            │            FridgeLabels.kt (etichete EN → produse catalog),
            │            ExpiryParser.kt (parser date de expirare din OCR)
            └── ui/      Theme, Components, App (navigare), I18n (RO/EN), ImagePick
                         (cameră/galerie reutilizabil), ListsScreen, FridgeScreen
                         (+ scanare expirare), FridgePhotoUi (poză frigider + revizuire),
                         UserProductsUi (Produsele mele), RecipesScreen
                         (Meniuri + Rețete + nutriție + editor), MoreScreen
                         (săptămânal + nutriție/zi, statistici, istoric, setări, Premium),
                         ScanUi.kt (butoane scanare, revizuire bon, cod de bare)
```

Versiuni (aceleași combinații care au compilat în proiectul anterior):
Kotlin 2.3.20, AGP 8.7.3, Compose BOM 2025.09.00, Gradle 8.11.1, JDK 17,
compileSdk/targetSdk 35, minSdk 26.

## Cum se compilează și se testează

**Varianta recomandată — GitHub Actions (ca la proiectul anterior):**
1. Se creează un repo GitHub nou (doar cu acordul lui Gabriel) și se urcă proiectul.
2. Workflow-ul e deja în `.github/workflows/build-apk.yml` (copie în `ci/`).
3. La fiecare push pe `main` (sau manual, *Run workflow*), GitHub compilează
   `gradle assembleDebug` pe ubuntu-latest, JDK 17, SDK preinstalat.
4. APK-ul apare la **Actions → rularea respectivă → Artifacts →
   `grocery-meal-planner-debug-apk`**. Gabriel îl descarcă și îl instalează pe telefon
   (permite instalarea din surse necunoscute pentru aplicația cu care deschide fișierul).
5. Gabriel testează pe telefonul lui; erorile de compilare, dacă apar, se citesc din log
   și se repară pe cauză verificată.

**Local, cu Android Studio:** se deschide folderul proiectului, Android Studio
sincronizează Gradle și generează `gradle-wrapper.jar` (nu e inclus în proiect,
fiind binar); apoi *Run* pe telefon/emulator sau *Build → Build APK(s)*.
Din linie de comandă, cu Gradle instalat: `gradle assembleDebug`
(APK în `app/build/outputs/apk/debug/app-debug.apk`).

## Cum se publică pe Google Play

1. Cont de dezvoltator Google Play: **25 USD o singură dată**
   (play.google.com/console). Verificarea identității poate dura câteva zile.
2. În Play Console: *Create app* → nume, limbă implicită română, aplicație gratuită.
3. **Abonament Premium:** *Monetize → Products → Subscriptions* → creează produsul cu
   ID-ul exact **`premium_monthly`**, preț ~3 €/lună (Google convertește pe țări),
   activează-l. Fără acest pas, butonul de abonare afișează mesajul de indisponibilitate,
   restul aplicației merge normal.
4. Build de release semnat: în Android Studio *Build → Generate Signed App Bundle*
   (creează keystore-ul și **păstrează-l în siguranță** — fără el nu mai poți actualiza
   aplicația). Se urcă fișierul `.aab` în *Production* (sau întâi *Internal testing*,
   recomandat: testezi cu câțiva oameni înainte de lansarea publică).
   Notă: conturile noi de dezvoltator personal trebuie de obicei să treacă printr-o
   perioadă de testare închisă (closed testing) înainte de producție — Play Console
   îți arată cerința exactă pentru contul tău.
5. Completează fișa magazinului (texte gata mai jos), capturi de ecran de pe telefon,
   iconiță 512×512, politică de confidențialitate (o pagină simplă: aplicația nu colectează
   date, totul rămâne pe telefon), chestionarul de clasificare a conținutului și
   secțiunea *Data safety* (nu se colectează date; permisiunea CAMERA e folosită
   doar local, pentru scanarea bonului/codului de bare, pozele nu părăsesc telefonul).
6. Trimite spre revizuire. Google ia comision 15% din abonamente pentru dezvoltatorii mici
   (sub 1M USD/an, prin programul de comision redus — de înscris în Play Console).

**Important, onest:** publicarea nu garantează descărcări sau venit. Aplicația e construită
să coste zero după publicare (în afara contului de 25 USD), dar vizibilitatea în magazin
depinde de nume, capturi, recenzii și promovare.

## Texte Play Store gata de copiat

### Română
**Titlu:** Listă Cumpărături & Meniu
**Descriere scurtă:** Listă de cumpărături cu prețuri, buget și rețete din frigider. Offline.
**Descriere lungă:**
> 🛒 Listă de cumpărături inteligentă: produse cu poze, cantități, prețuri editabile,
> total, cumpărat și rămas, buget cu bară de progres, categorii cu subtotaluri.
> Prețul fiecărui produs e memorat pentru data viitoare.
>
> 🧊 Frigider & cămară: notează ce ai acasă, cu alerte de expirare. Produsele bifate
> la cumpărături intră automat în frigider.
>
> 🍽️ Meniuri din ce ai: 100 de rețete incluse, sortate după ingredientele pe care le ai deja.
> 🎯 Ținte zilnice kcal/proteine/carbo/grăsimi cu meniu generat după ele.
> „Poți găti acum” sau „îți lipsește 1 ingredient” — lipsurile trec automat pe lista de cumpărături.
>
> 👩‍🍳 Rețetele tale: adaugă rețeta cu poză, verifică dacă ai tot ce îți trebuie,
> restul ajunge pe lista de cumpărături.
>
> 🧾 Scanează bonul de cumpărături: produsele și prețurile intră automat în
> frigider și istoric, după verificarea ta. 🏷️ Scanează codul de bare:
> produsul e recunoscut pe telefonul tău, fără internet.
>
> 📷 Poză frigider → produse recunoscute automat, cu verificare înainte de salvare.
> 🔥 Calorii și proteine estimate per rețetă și porție. Catalog cu 813 produse,
> produse proprii cu poză, română + engleză, RON/EUR/USD/GBP.
>
> 📅 Meniu săptămânal și 📊 statistici de cheltuieli (Premium).
>
> Funcționează 100% offline, fără cont, fără reclame. Datele rămân doar pe telefonul tău.

### English
**Title:** Grocery List & Meal Planner
**Short description:** Grocery list with prices, budget & fridge recipes. Scan receipts, offline.
**Long description:**
> 🛒 Smart grocery list: products with pictures, quantities, editable prices,
> total / bought / remaining, budget progress bar, categories with subtotals.
> Prices are remembered for next time.
>
> 🧊 Fridge & pantry: track what you have at home with expiry alerts.
> Checked-off groceries move into your fridge automatically.
>
> 🍽️ Meals from what you have: 100 built-in recipes sorted by the ingredients you
> already own. "Cook now" or "missing 1 ingredient" — missing items go straight
> to your shopping list. 🎯 Daily kcal/protein/carb/fat targets with generated menus.
>
> 👩‍🍳 Your own recipes: add a recipe with a photo, check if you have everything,
> the rest lands on your shopping list.
>
> 🧾 Scan your shopping receipt: items and prices land in your fridge and
> history after your review. 🏷️ Scan a barcode: the product is recognised
> on your phone, no internet needed.
>
> 📷 Fridge photo → products recognised automatically, with review before saving.
> 🔥 Estimated calories and protein per recipe and serving. 813-product catalog,
> your own products with photos, Romanian + English, RON/EUR/USD/GBP.
>
> 📅 Weekly meal plan and 📊 spending statistics (Premium).
>
> 100% offline, no account, no ads. Your data stays on your phone.

## Limite cunoscute (onest)

- **Compilarea se verifică pe GitHub Actions** la fiecare push (mediul de scriere
  nu are Java/Android SDK); codul e revizuit manual fișier cu fișier înainte de push
  (importuri, coliziuni de nume în același pachet, resurse, versiuni ML Kit bundled).
  Testul real pe telefon rămâne la Gabriel.
- `gradle-wrapper.jar` nu e inclus (binar); CI folosește Gradle instalat,
  Android Studio îl generează la prima sincronizare.
- Pozele rețetelor incluse sunt antete desenate (gradient + emoji), nu fotografii;
  rețetele proprii pot avea poză reală din galerie. Fotografii reale pentru rețetele
  incluse ar mări aplicația și ar cere drepturi de folosire.
- Engleza acoperă interfața completă, catalogul și rețetele incluse; conținutul
  creat de utilizator rămâne în limba lui. Subcategoriile catalogului sunt în română.
- **Recunoașterea din poza frigiderului e imperfectă**: prinde produse ambalate și
  fructe/legume vizibile, poate rata produse ascunse și poate propune greșit;
  de aceea revizuirea manuală e obligatorie și nimic nu se salvează fără confirmare.
- Valorile nutriționale și prețurile din catalog sunt estimări orientative,
  nu etichete oficiale; conversia valutară e aproximativă, fără curs live (offline).
- Potrivirea ingredientelor cu frigiderul e după nume (normalizat, fără diacritice);
  cantitățile în unități neconvertibile se compară direct.
- Mod test Premium e inclus pentru testare; de scos înainte de lansarea publică finală.
- Fără sincronizare între telefoane / partajare live a listei (ar cere server = costuri);
  partajarea se face ca text.
- **OCR-ul de bon e imperfect** pe bonuri șifonate, șterse sau fotografiate strâmb:
  de aceea revizuirea manuală înainte de salvare e pasul de siguranță, iar totalul
  selectat e comparat cu totalul citit de pe bon. Denumirile prescurtate de pe bon
  pot rămâne nerecunoscute în catalog (categoria „Altele”, editabile la revizuire).
- Codurile de bare nu au bază online de produse: prima scanare a unui produs cere
  completarea manuală o singură dată; asocierea rămâne doar pe telefonul utilizatorului.
- Modelele ML Kit incluse în APK măresc aplicația cu câțiva MB, în schimb scanarea
  merge offline din prima, fără descărcări prin Play services.
- **Gemini Nano nu e inclus**: API-ul ML Kit GenAI e încă beta și merge doar pe
  telefoane noi de top; riscă build-ul fără beneficiu pentru majoritatea
  utilizatorilor. Poza frigiderului folosește Image Labeling + Object Detection
  bundled, care merg pe aproape orice telefon. Pas viitor posibil: Gemini Nano
  cu activare doar pe dispozitivele care îl suportă (checkStatus) și degradare
  grațioasă pe restul.
