# Changelog

O aplicativo se chama **imgpdf**. As versões seguem o formato `MAIOR.MENOR.CORREÇÃO` (veja "Versionamento" no `LEIA-ME.md`).

## imgpdf 1.2.0 — 2026-12-27
- Configurações: nova opção para escolher a pasta onde os PDFs são salvos (ou voltar para Downloads).
- Os botões "Galeria" e "Arquivos" viraram ícones (imagem e pasta).
- Modo grade: ver as imagens escolhidas em grade, com o nome do arquivo embaixo de cada uma. Alternância lista/grade na barra de ferramentas.
- Tocar na miniatura abre a imagem ampliada, com botões anterior/próxima, deslizar para trocar de imagem e botão de zoom.
- Novo layout dos botões de ordenação por nome e por data, com ícones e seta mostrando a direção (crescente ou decrescente).
- Ícones de subir, descer e remover trocados por ícones desenhados.
- O aplicativo passa a se chamar imgpdf.
- Mensagem de salvamento informa em qual pasta o PDF foi salvo.

## imgpdf 1.1.0 — 2026-12-27
- Menu no topo com botão de tema claro/escuro e botão de configurações.
- Tela de configurações: idioma (Português, English, Español, Français, Deutsch, Italiano ou automático), tema (automático, claro, escuro), tamanho da página (igual à imagem, A4, Carta), margem, nome padrão do arquivo e exibição da data dos arquivos.
- Botão "Galeria" (seletor de fotos do sistema) ao lado do botão "Arquivos".
- Compatível com Android 5.0 ou mais novo, em qualquer processador (inclusive armeabi). Em Android 5 a 9 o PDF é gravado direto em Downloads.
- Barra de status do Android acompanha o tema do app.
- O botão voltar do Android fecha as configurações antes de sair.
- Pede permissão de acesso às fotos ao abrir.
- Removida a mensagem de diagnóstico que aparecia depois de escolher as imagens.

## imgpdf 1.0.0 — 2026-12-20
- Primeira versão funcional: junta várias imagens (JPG, PNG, WebP, GIF, BMP, AVIF) em um único PDF.
- Sem compressão: JPG e PNG entram com os dados originais; WebP e outros são salvos sem perdas.
- Cada página com o tamanho exato da imagem, sem margens.
- Ordenar as imagens por nome ou por data e reordenar manualmente.
- Mostra o tamanho total das imagens e o tamanho do PDF gerado.
- Importação de imagens corrigida: seletor de arquivos trocado por `ACTION_OPEN_DOCUMENT`.
- O PDF é salvo na pasta Downloads.

## imgpdf 0.1.2 — 2026-12-20
- Versão de teste: pede permissão de acesso às fotos e mostra diagnóstico do seletor.

## imgpdf 0.1.1 — 2026-12-20
- Versão de teste: tentativa de correção da importação de imagens (filtro de arquivos mais flexível).

## imgpdf 0.1.0 — 2026-12-20
- Primeira versão de teste do aplicativo Android. Não importava as imagens em alguns aparelhos.
