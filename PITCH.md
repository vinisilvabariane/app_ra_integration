# Toca Aí: professor de música de bolso

> Você toca, ele escuta. Gratuito, offline e em português, para quem não pode pagar aula nem tem internet boa.

## O problema

- A Lei 11.769/2008 tornou a música conteúdo obrigatório na educação básica, e a Lei 13.278/2016
  manteve a música dentro de Artes. Na prática, muitas escolas não têm professor de música nem
  instrumentos suficientes. **[inserir dado: % de escolas sem professor de música, com fonte]**
- Aula particular custa caro, e os vídeos gratuitos ensinam, mas não corrigem: o aluno não sabe se
  está tocando certo.
- Os apps que ouvem o instrumento costumam cobrar assinatura e precisar de internet. O Duolingo
  Music ensina teoria tocando na tela, não no instrumento. **[confirmar preços e requisitos dos
  concorrentes antes de apresentar]**

## A solução

Uma trilha de lições curtas, no estilo Duolingo, em que o celular **escuta o instrumento de verdade**:

1. A lição pede: "Toque Lá menor". Aparece o diagrama e dá para ouvir como soa.
2. A pessoa toca no violão. O app reconhece o acorde pelo microfone em ~0,3 s e comemora.
3. A teoria (notas, ritmo, escalas, modos, CAGED, harmonia) vem junto, sempre com som e diagrama.

Para inclusão, o afinador tem um **modo por vibração**, pensado para pessoas surdas ou com deficiência
auditiva: vibração longa quando a corda está grave, tremidinho quando está aguda e dois toques
quando afina. O texto GRAVE / AGUDO / AFINADO aparece em letras grandes.

## Por que é diferente

| | Toca Aí | Vídeo-aula | App de assinatura |
|---|---|---|---|
| Corrige o que você toca | Sim, pelo microfone | Não | Sim |
| Funciona sem internet | Sim, 100% | Não | Em geral, não |
| Custo para o aluno | Zero | Zero | Assinatura mensal |
| Português e repertório brasileiro (samba, forró, sertanejo, cavaquinho) | Sim | Depende | Pouco |
| Acessível para surdos (afinação por vibração) | Sim | Não | Não |
| Roda em celular simples (Android 7+) | Sim | Sim | Varia |

## Tecnologia (tudo no aparelho, sem servidor)

- **Detecção de nota:** algoritmo YIN, com precisão abaixo de 1 cent, a ~43 leituras por segundo.
- **Reconhecimento de acorde:** FFT de 8192 pontos → cromagrama das 12 notas → comparação por cosseno
  com um modelo de cada acorde que já inclui os harmônicos da corda. Nos testes com acordes
  sintetizados, com desafinação e ruído, todos os acordes foram reconhecidos (510 de 510). As únicas
  confusões foram entre um acorde e a versão com sétima dele.
- **Posições de acorde geradas por algoritmo**, não tabeladas: funcionam para violão, ukulele,
  cavaquinho, baixo e violino.
- **Sons sintetizados na hora:** o app não tem arquivos de áudio e é leve.
- **Privacidade:** nada é gravado nem enviado. O app não pede permissão de internet.
- Arquitetura limpa em módulos, com testes automáticos das regras de áudio e teoria.

## Para quem

- **Escola pública:** o professor de Artes, mesmo sem formação musical, usa a trilha com a turma.
- **Projetos sociais e ONGs de música:** cada aluno pratica em casa e chega à aula sabendo os acordes.
- **Quem aprende sozinho:** precisa só de um violão e um celular.
- **Pessoas surdas ou com deficiência auditiva:** podem afinar pela vibração.

## Roteiro da demo ao vivo (60–90 s)

1. Abrir o app: splash, depois a trilha colorida. "Isso é um Duolingo de música, mas ele escuta."
2. Abrir **Seus primeiros acordes**. Na tela aparece "Toque Em".
3. Tocar Em no violão. O anel enche, o app mostra "Ouvi você tocar Em!" e soa o efeito de acerto.
4. Tocar o acorde errado de propósito. O app mostra "Ouvi Am" e não aceita.
5. No Afinador, ligar **Afinar pela vibração**, entregar o celular a alguém da banca e girar a tarraxa.
6. Fechar com: "Funciona sem internet, num celular de 400 reais, sem custo para o aluno."
   **[confirmar o valor]**

## Modelo de sustentabilidade (hipóteses a validar)

- O app é gratuito para o aluno.
- Licença institucional para redes de ensino e ONGs, com painel do professor, relatórios de
  progresso e trilhas alinhadas à BNCC.
- Parcerias com fabricantes e lojas de instrumentos (kit violão + app) e editais de cultura e
  educação.

## Métricas de impacto propostas

- Alunos ativos por semana e lições de prática concluídas, ou seja, acordes tocados de verdade.
- Tempo até o primeiro acorde reconhecido.
- Escolas e projetos parceiros.
- Uso do modo por vibração.

## Próximos passos

1. Piloto com 1 escola ou projeto social **[nome]** e medir as métricas acima por 4 semanas.
2. Modo professor, para acompanhar a turma sem internet e sincronizar quando houver conexão.
3. Reconhecimento de ritmo (batida no violão) e trilhas para cavaquinho e ukulele.
4. Teste com pessoas surdas para ajustar os padrões de vibração.

## Riscos e como lidamos

- **Barulho da sala:** a lição exige ~0,3 s seguidos no acorde certo e ignora o microfone enquanto o
  próprio app toca. Ainda falta calibrar com gravações reais de violão em sala.
- **Sem instrumento:** toda lição de prática tem "Não posso tocar agora", que pula a pergunta sem
  penalidade, e a teoria funciona sem instrumento.
