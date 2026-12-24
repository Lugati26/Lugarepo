# Zbritja

Lojë horror 3D në shfletues, në shqip.

- `index.html` – faqja prezantuese
- `loja/` – vetë loja
- `img/` – pamje nga loja

## Provoje lokalisht

Loja i ngarkon modelet me `fetch`, prandaj nuk punon duke e hapur skedarin direkt:

    python3 -m http.server 8000

Pastaj hape http://localhost:8000

## Publikimi

Faqe statike, pa build: ngarkoji të gjithë skedarët në çdo hosting (GitHub Pages, Cloudflare Pages, Hostinger etj.).
Për pamjen kur ndahet linku, `og:image` në `index.html` duhet bërë URL e plotë pasi të dihet domeni.
