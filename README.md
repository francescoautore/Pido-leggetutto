# Pido Leggetutto 2.1

[Scarica PidoLeggetutto.apk](https://github.com/francescoautore/Pido-leggetutto/raw/refs/heads/main/PidoLeggetutto.apk)

Apri un PDF oppure seleziona un testo e usa Condividi → Pido Leggetutto. Per un link HTTPS scegli Carica articolo e conferma il sito. Premi Play e usa la notifica per pausa, ripresa, velocità e stop. Comando rapido aggiunge alla tendina un collegamento al lettore.

La versione 2.1 non utilizza il servizio di accessibilità e non scorre altre app. Richiede una voce italiana offline. I PDF vengono convertiti in testo prima della lettura (massimo 1.500.000 caratteri). Le scansioni senza testo non sono supportate. La rete serve per scaricare su richiesta la pagina indicata, senza eseguire script. I link JW possono seguire fino a cinque rimandi HTTPS sul dominio jw.org. Limite HTML di 4 MB. Se il sito richiede login, JavaScript o reindirizzamento, condividi direttamente il testo.

Android 10 o successivo. Compilazione di prova con JDK 17, SDK 35, Gradle 8.9 e gradle :app:assembleDebug. Il pacchetto debug ha un identificativo separato. Dipendenze PDFBox-Android 2.0.27.0 e jsoup 1.18.3.

## Libri e schermata

APK per telefoni ARM64. Per una pagina di JW Library, apri il libro e premi Pido nella tendina, quindi Leggi pagina. Dopo il consenso attendi sulla pagina. Pido acquisisce una schermata, termina la proiezione e avvia il riconoscimento locale italiano. Evita schermate riservate. Menu o note potrebbero essere letti. In alternativa condividi una schermata o un testo. Le finestre protette possono risultare illeggibili.

Per ascoltare capitoli consecutivi, usa PDF / EPUB e scegli un EPUB senza DRM con testo, oppure un PDF testuale. Nessun accesso all'archivio privato o ai file interni di JW Library. Il progetto usa tess-two 9.1.0 e il modello italiano Tesseract 3.04.00 (Apache 2.0), scaricato e verificato durante la compilazione. Progetto indipendente.
