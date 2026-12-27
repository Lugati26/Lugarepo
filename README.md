# Lugati

Lojë horror 3D në shqip, për shfletues dhe për Android.

- `index.html` – faqja prezantuese
- `loja/` – vetë loja
- `android/` – e njëjta lojë si aplikacion i vërtetë për Android (Kotlin dhe OpenGL ES, pa WebView); si ndërtohet: `android/README.md`
- `lugati.apk` – aplikacioni i gatshëm për instalim
- `img/` – pamje nga loja

## Provoje lokalisht

Loja i ngarkon modelet me `fetch`, prandaj nuk punon duke e hapur skedarin direkt:

    python3 -m http.server 8000

Pastaj hape http://localhost:8000

## Publikimi

Faqe statike, pa build: ngarkoji të gjithë skedarët në çdo hosting (GitHub Pages, Cloudflare Pages, Hostinger etj.).
Faqja është publike në https://lugati26.github.io/Lugarepo/ (nëse ndërrohet domeni, ndërro edhe `og:image` në `index.html`).

Para çdo publikimi nise `python3 ver.py`: e rifreskon `loja/ver.json`, që loja ta marrë vetë versionin e ri sa herë hapet.
