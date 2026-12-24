# Miau Palavras Cruzadas
Leia o [Miau SDK: padrão para novos apps](https://github.com/claralimasilva/miau-sdk/blob/0526e72396a363bfe700a9812f7b69bcc4406812/docs/padrao-novos-apps.md), AGENTS.md e os módulos pertinentes. Este app Android Java offline segue contratos nativos, sem importar Flutter. Preserve app.clarals.miaupalavrascruzadas e a assinatura exclusiva; nunca inclua chaves/segredos. Não acrescente rede, conta, publicidade ou rastreamento sem autorização explícita.
- Padrão Original, Nunito, Quicksand, 8dp entre ações, 12dp entre grupos, controles de 48dp, tema sistema.
- Teste Java puro com java app/src/main/java/app/clarals/miaupalavrascruzadas/Crossword.java e python3 -B tests/static_checks.py. Build Android lintRelease/assembleRelease somente quando autorizado, valide instalação física/tema/acessibilidade antes de afirmar.
- Preserve IDs imutáveis das fases e grades para não redefinir progresso. Numeração e pistas derivadas de sequências reais, sem palavras isoladas/duplicatas.
- Coordenação: para trabalho autorizado, consulte a ponte privada Miau Tarefas conforme o AGENTS.md do SDK, registre início/testes/bloqueios no protocolo. Nunca exponha dados da ponte ou credenciais. PR, merge, publicação e infraestrutura segundo autorização de Clara. Não editar tasks.json diretamente.

