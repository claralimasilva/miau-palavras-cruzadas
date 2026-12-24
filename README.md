# Miau Cruzadas (Android)
Versão **0.1.2**, código 3. Android 8/API26 ou superior. Pacote app.clarals.miaupalavrascruzadas. Jogo nativo Java, jogável offline, sem conta, anúncios, serviços persistentes ou permissões de rede. O armazenamento privado local contém apenas as respostas do usuário e a fase ativa; desinstalar/limpar dados elimina progresso, backup cloud desativado.

## Como jogar
Escolha uma fase: três fáceis (7×7), três médias (9×9) e três difíceis (11×11), 71 pistas originais. Toque numa casa para selecionar a pista. Toque novamente na interseção ou use Alternar para mudar direção. Abra Todas as pistas e escolha uma para começar pela primeira casa. Arraste horizontalmente e role verticalmente para navegar na grade. Toque na própria casa da grade e digite pelo teclado Android (sugestão de locale PT-BR; respeita teclado instalado). Cada letra avança automaticamente na direção selecionada. Apagar limpa a casa ou volta à anterior quando vazia. A pista fica compacta acima do tabuleiro e muda para logo acima do teclado quando aberto; as setas percorrem as pistas por número e mantêm a edição. A grade rola independentemente; números e letras têm regiões separadas. As dicas custam pontos virtuais locais: cada fase começa com 10, revelar letra custa 1 e palavra custa 3, com confirmação e sem compras. Á/Ã e A equivalem a A; Ç a C. As letras são gravadas ao inserir/apagar e retomadas a cada fase. Conferir informa somente contagens, sem exibir respostas. Reiniciar exige confirmação, restaura os 10 pontos e afeta apenas a fase escolhida. As letras gravadas em 0.1.0 continuam no mesmo formato e os pontos começam em 10 ao atualizar.

## SDK Miau
Referência revisada commit 0526e72396a363bfe700a9812f7b69bcc4406812 (README, AGENTS, padrão novos apps, padrão técnico, tema, spacing, CI kit). O SDK é Flutter/Dart: este jogo usa equivalentes Java nativos. Fundo original #FFF3F7 ou #191419, card #FFFFFF ou #302630, acento #C0447B com variante de contraste no texto; fonte Nunito e títulos Quicksand extraídos byte-exatos das fontes OFL do SDK (licenças inclusas), ícone MIAU/CAT oficial aprovado pela autora, com versão legacy full bleed e a mesma arte em área segura adaptativa (camada 108dp/arte 66dp, máscara do sistema sem bordas desenhadas); espaçamento 8dp, grupos 12dp e alvos 48dp; dica de teclado PT-BR, grade com descrição de casa, posição, número, letra e estado. Rolagem horizontal da grade, vertical do conjunto e texto escalado nativamente. Sem loops, rede, timer ou wake lock. Conta, push e sincronização não se aplicam; atualização automática interna fica pendente de canal oficial e novo escopo. Instalação inicial por APK assinado. Não há versão Web.

## Verificar
```sh
python3 -B tests/static_checks.py
java app/src/main/java/app/clarals/miaupalavrascruzadas/Crossword.java
gradle --no-daemon --max-workers=2 :app:lintRelease :app:assembleRelease
```
Java puro confere nove grades, conectividade/cruzamentos, pistas e numeração, preenchimento completo, erros, reversão, persistência codificada, letras normalizadas e overflow. Verificações estáticas conferem manifesto/permissões, fontes e API mínima. O workflow autorizado é exclusivamente candidato unsigned, sem release, assinatura ou segredo no repositório. Após build, verificar APK package/minSDK/digest/alinhamento e assinar com chave exclusiva permanente fora do repositório. Testes em dispositivo físico (instalação, 320dp, teclado Português/acentos, rotações, fonte 2x, TalkBack, modo claro/escuro, retomada de processo e conclusão) continuam obrigatórios e não estão simulados.

Desenvolvido por: Clara Cavalcante

