# LUGATI për Android

Loja e njëjtë si në faqe, e shkruar krejt nga e para në Kotlin me OpenGL ES 3. Brenda nuk ka shfletues, WebView, JavaScript apo motor të huaj: vetëm Kotlin dhe vetë Android-i. Nuk kërkon internet dhe e vetmja leje është dridhja.

Duhet Android 7 ose më i ri dhe karta grafike me OpenGL ES 3.0.

## Çka ka ku

| Dosja | Çka është |
|---|---|
| `core/src/lugati/m3` | matematika, skena 3D, skeletet, lëvizjet, fotot |
| `core/src/lugati/gl` | vizatimi me OpenGL ES: dritat, hijet, pasqyra, mjegulla, shkëlqimi, filmi |
| `core/src/lugati/bota` | lifti, korridoret, kamera, prozhektori |
| `core/src/lugati/njeri` | njerëzit dhe zombitë: trupi, ecja, duart, goja, plagët |
| `core/src/lugati/loja` | rregullat, radha e kateve, bisedat, krejt skenat, fundet, ruajtja |
| `core/src/lugati/ze` | leximi i MP3-ve, përzierja e zërave, jehona |
| `core/src/lugati/ui` | menyja me kamera, butonat, dritaret, titrat |
| `app/kod` | lidhja me telefonin: ekrani, prekja, altoparlanti, dridhja, ruajtja |
| `app/res`, `app/asete` | ikonat, ngjyrat, shkronjat |
| `pergatit` | i merr modelet, teksturat dhe zërat nga `loja/` dhe i sjell në formën që e lexon aplikacioni |
| `prova`, `app/prove` | provat: roboti që e luan lojën vetë dhe skenat; nuk hyjnë në APK-në e vërtetë |

`core` nuk varet nga Android-i, prandaj e njëjta lojë nis edhe në kompjuter për prova.

## Ndërtimi

Skedarët e lojës përgatiten një herë (dhe sa herë ndërron `loja/`):

```
python3 pergatit/pergatit.py ../loja asete
node pergatit/piq.js ../loja asete        # lyp playwright
python3 pergatit/ikonat.py                # vetëm kur ndërron ikona
```

APK-ja në faqe ndërtohet me `nderto.py`; në fillim të skedarit shkruan cilat vegla i duhen:

```
python3 nderto.py prove     # APK për prova, me robotin brenda
python3 nderto.py lesho     # APK e vërtetë, e nënshkruar me çelësin tënd
```

Kjo dosje ka edhe projekt Gradle për Android Studio (`build.gradle.kts`), por ai ende nuk është provuar.

Çelësi i nënshkrimit nuk ruhet këtu. Pa të njëjtin çelës, telefoni nuk e pranon versionin e ri mbi të vjetrin.

## Provat brenda telefonit

APK-ja e provës niset me urdhra të posaçëm:

```
A=io.github.lugati26.lugati/lugati.app.Aktiviteti
adb shell am start -n $A --es prova robot --es st mire --es ve normal --ei n 1 --el fara 7 --ei viz 10
adb shell am start -n $A --es prova skenat --es emrat menu,dera,plot,fit
adb logcat -s LUGATI
```

Deri tash është provuar në Android 7.1, 9 dhe 13 (kompjuter që e imiton telefonin), jo ende në telefon të vërtetë.

Taktikat e robotit (`st`): `mire`, `hap`, `mbyll`, `rastesi`, `vone`, `kap`, `shero`, `lere`, `flete`.

## Licencat

Burimet e modeleve, lëvizjeve dhe zërave shkruajnë te “Burimet” në menynë e lojës. Shkronjat Saira Semi Condensed dhe VT323 janë me licencën OFL (`app/asete/shkronja`).
