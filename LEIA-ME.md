# Imagens para PDF (Android)

App que junta várias imagens (JPG, PNG, WebP, GIF, BMP, AVIF) em um único PDF, sem compressão,
cada página com o tamanho exato da imagem e sem margens. O PDF é salvo na pasta Downloads.

JPG e PNG entram com os dados originais. WebP, GIF, BMP e AVIF são decodificados e guardados
com todos os pixels, sem perdas.

## Como gerar o APK

### Opção 1: GitHub (não precisa instalar nada)
1. Crie um repositório no GitHub e envie todo o conteúdo desta pasta (inclusive `.github`).
2. Abra a aba **Actions**. O workflow "Compilar APK" roda sozinho (ou use "Run workflow").
3. Quando terminar (uns 3 a 5 minutos), baixe o arquivo **ImagensPdf-apk** na parte de baixo da execução.
4. Descompacte o zip e instale o `.apk` no celular.

### Opção 2: Android Studio
1. Abra esta pasta no Android Studio e aguarde a sincronização do Gradle.
2. Menu **Build > Build APK(s)** (ou rode `gradle assembleRelease`).
3. O arquivo fica em `app/build/outputs/apk/release/`.

## Requisitos
Android 5.0 ou mais novo. Veja o histórico de versões em `CHANGELOG.md`.

## Instalando no celular
Copie o `.apk` para o celular e toque nele. O Android vai pedir para permitir a instalação de
apps do navegador ou do gerenciador de arquivos que você usou. O Play Protect pode avisar que o
app não é conhecido, porque ele é assinado com uma chave de teste e não está na Play Store.

## Observação
O app é uma casca (WebView) que roda a página `app/src/main/assets/index.html` offline,
mais um trecho em Kotlin para escolher as imagens e gravar o PDF em Downloads.
