<p align="center"><img src="icon.png" alt="Norte" width="140"></p>

# Norte

App pessoal de Android para foco, hábitos, objetivos, treino e meditação. Feita por Alexandre Serras para uso próprio e partilhada com quem quiser experimentar.

Visual escuro em vidro fosco verde, com lima, vermelho suave e lilás. Também tem modo claro.

**Versão atual: 2.0**

## O que faz

- **Hoje**: uma só prioridade por dia, pontuação do dia numa barra com líquido, tarefas, hábitos de hoje e resumo da semana.
- **Foco**: sessões de 15 a 60 minutos com pausas limitadas a 3. Bloquear o ecrã não conta como distração; sair da app conta.
- **Hábitos**: marcar o que cumpriste hoje e ver as sequências.
- **Objetivos**: com prazo e passos. Os que expiram ficam cinzentos e podem ser retomados.
- **Diário**: calendário com o humor e a pontuação de cada dia, gráfico de 30 dias.
- **Treino**: circuitos guiados de 40 s de esforço e 20 s de descanso, com um boneco animado em silhueta de luz a mostrar cada exercício, e meta semanal.
- **Meditação**: respiração guiada (Calma, Caixa, 4-7-8, Coerência) de 3, 5 ou 10 minutos, com música calma e um anel que cresce quando inspiras.
- **Relatório do dia às 22h30** (obrigatório), revisão semanal e relatório mensal.
- **Alarmes** com o som do telemóvel, **widget** para o ecrã inicial e **tempo de ecrã por app**, lido do próprio Android.

## Privacidade

Tudo fica guardado **no teu telemóvel**. A app não tem conta, não envia dados para nenhum servidor e não tem anúncios.

A app guarda cópias automáticas diárias e, todas as semanas, um ficheiro de cópia em **Transferências/Norte**. Esse ficheiro sobrevive se desinstalares a app e pode ser restaurado no perfil.

### Porque pede estas permissões

- **Acesso ao uso**: para mostrar o tempo de ecrã de cada app. Só é lido no telemóvel.
- **Notificações e alarmes exatos**: para os lembretes, o relatório das 22h30 e os alarmes.
- **Rede**: vem do Capacitor, a base da app. A Norte não envia nada para a internet.

## Instalar (Android)

1. Vai ao separador **Releases** deste repositório e descarrega o ficheiro `.apk` da versão mais recente.
2. Abre o ficheiro no telemóvel. O Android vai pedir para permitires "instalar apps desconhecidas" à app de onde o abriste (Ficheiros, Chrome, etc.). Ativa.
3. Se aparecer o aviso do Play Protect ("app não verificada"), escolhe **Instalar mesmo assim**. É normal: a app não está na Play Store.
4. Na primeira abertura, escreve o teu nome.
5. Para ver o tempo de ecrã, carrega em **Ativar** e dá "Acesso ao uso" à Norte. Permite também as notificações, para os lembretes avisarem. Se o Android não deixar ativar ("definição restrita"), vai a Definições, Apps, Norte, menu ⋮ e escolhe **Permitir definições restritas**.

### Atualizar de uma versão anterior

Instala o APK novo por cima do antigo: os teus dados ficam. Se o Android disser "App não instalada", faz primeiro uma cópia no perfil (ou confirma que tens o ficheiro em Transferências/Norte), desinstala a versão antiga, instala a nova e restaura a cópia no perfil.

Só funciona em Android. Não há versão para iPhone.

## Aviso

É um projeto pessoal, feito sem equipa e testado em poucos aparelhos. Pode ter falhas. Se encontrares uma, abre uma **Issue** com uma captura de ecrã e o modelo do telemóvel.

## Como foi feita (para curiosos)

- A app inteira é um único ficheiro `index.html` (HTML, CSS e JavaScript, sem frameworks).
- É empacotada para Android com [Capacitor](https://capacitorjs.com/).
- O APK é compilado automaticamente pelo GitHub Actions (`.github/workflows/apk.yml`) a cada alteração.
- O tempo de ecrã vem de um pequeno plugin nativo em Java, na pasta `native/`.

Para compilares tu mesmo: faz fork deste repositório, ativa as Actions e corre o workflow **Compilar APK**. O APK fica em *Artifacts*.
