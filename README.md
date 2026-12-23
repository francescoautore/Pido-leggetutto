# Pido Leggetutto 2.0

[Scarica PidoLeggetutto.apk](https://github.com/francescoautore/Pido-leggetutto/raw/refs/heads/main/PidoLeggetutto.apk)

Apri un PDF oppure seleziona un testo e usa Condividi → Pido Leggetutto. Per un link HTTPS scegli Carica articolo e conferma il sito. Premi Play e usa la notifica per pausa, ripresa, velocità e stop. Comando rapido aggiunge alla tendina un collegamento al lettore.

La versione 2.0 non usa il servizio di accessibilità e non legge né scorre altre app. Richiede una voce italiana offline. I PDF vengono convertiti in testo prima della lettura (massimo 1.500.000 caratteri). Le scansioni senza testo non sono supportate. La rete serve per scaricare su richiesta la pagina indicata, senza eseguire script o seguire reindirizzamenti. Limite HTML di 4 MB. Se il sito richiede login, JavaScript o reindirizzamento, condividi direttamente il testo.

Android 10 o successivo. Compilazione di prova con JDK 17, SDK 35, Gradle 8.9 e gradle :app:assembleDebug. Il pacchetto debug ha un identificativo separato. Dipendenze PDFBox-Android 2.0.27.0 e jsoup 1.18.3.
