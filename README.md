# pGGwave

Plugin para Paper que cria um evento de GG com recompensas automáticas. O administrador inicia a onda, os jogadores escrevem `GG` no chat e, quando o tempo termina, todos os participantes recebem as recompensas configuradas.

O plugin vem em inglês por padrão e também possui tradução completa para português.

## Download

O JAR pronto para uso está em [`builds/pGGwave.jar`](builds/pGGwave.jar).

Coloque o arquivo na pasta `plugins` do servidor e reinicie.

## Recursos

- Evento de GG com duração e cooldown configuráveis.
- Uma participação por jogador por onda.
- Palavras de gatilho configuráveis.
- Confirmação privada e som para cada participante.
- Nenhuma mensagem extra de participação no chat global.
- `GG` colorido no chat via nChat ou chat do Paper.
- Título e action bar com gradiente arco-íris animado.
- Suporte a MiniMessage e cores hexadecimais legadas.
- Entrega automática de recompensas ao final da onda.
- Jogadores offline recebem recompensas pendentes ao entrar novamente.
- Recompensas por dinheiro, item, chave, caixa e comando.
- Verificação de espaço no inventário para itens, chaves e caixas.
- Aviso privado quando o inventário está cheio.
- Mensagens em inglês e português.
- Comando de recarga para configuração, mensagens e recompensas.
- Sem banco de dados.

## Como funciona

1. O administrador executa `/ggwave`.
2. O plugin anuncia o início e mostra o título na tela.
3. Os jogadores escrevem `GG` no chat para participar.
4. Cada jogador participa apenas uma vez por onda.
5. Ao final do tempo, as recompensas são entregues aos participantes.
6. Jogadores que estavam offline recebem as recompensas quando entrarem novamente.

## Comandos

| Comando | Descrição |
|---|---|
| `/ggwave` | Inicia uma onda GG. |
| `/ggwave stop` | Encerra a onda e entrega as recompensas. |
| `/ggwave reload` | Recarrega configuração, mensagens e recompensas. |
| `/ggwave status` | Mostra se a onda está ativa e quantos jogadores participaram. |
| `/ggwave help` | Mostra a lista de comandos. |

Aliases: `/gg`, `/ggonda` e `/pggonda`.

Os subcomandos em português `/ggwave parar`, `/ggwave recarregar` e `/ggwave ajuda` também são aceitos.

## Permissões

| Permissão | Descrição | Padrão |
|---|---|---|
| `pggonda.start` | Permite iniciar uma onda GG. | OP |
| `pggonda.admin` | Permite parar, recarregar e ver o status. | OP |

## Requisitos

- Paper 1.21.11+ (compilado contra a API 1.21.11 do Paper).
- Java 21+.
- Opcional: Vault e um plugin de economia para recompensas em dinheiro.
- Opcional: nChat para colorir o GG e enviar anúncios pelo nChat.
- Opcional: ExcellentCrates para recompensas de chaves e caixas via comando.

## Instalação

1. Baixe o `pGGwave.jar`.
2. Coloque o arquivo na pasta `plugins` do servidor.
3. Reinicie o servidor.
4. Edite os arquivos gerados em `plugins/pGGonda/`.
5. Execute `/ggwave reload` após alterar os arquivos.

## Configuração

### `config.yml`

```yaml
idioma: en

evento:
  duracao-segundos: 60
  cooldown-segundos: 30
  cores-arco-iris:
    - '#FF2D2D'
    - '#FF9D00'
    - '#FFE600'
    - '#39FF14'
    - '#00E5FF'
    - '#2D6BFF'
    - '#B026FF'
  atualizar-a-cada-ticks: 2
  usar-titulo: true
  usar-actionbar: true
  som-inicio: ENTITY_ENDER_DRAGON_GROWL
  som-gg: ENTITY_PLAYER_LEVELUP
  som-fim: ENTITY_FIREWORK_ROCKET_BLAST

chat:
  usar-nchat: true
  palavras:
    - gg

integracoes:
  vault: true
  nchat-broadcast: false
  excellentcrates: true
  comando-chave: 'excellentcrates:key give %player% comum 1'
  comando-caixa: 'excellentcrates:crate give %player% %caixa% %quantidade%'
```

Use `idioma: pt_br` para mensagens em português.

### `menssage.yml`

Arquivo com todas as mensagens do evento, dividido em duas seções:

- `en` — inglês, usado por padrão.
- `pt_br` — português.

O arquivo inclui título, subtítulo, anúncios de início e fim, confirmação de participação, mensagem de recompensa, aviso de inventário cheio, ajuda dos comandos e mensagens de status.

### `recompensas.yml`

```yaml
recompensas:
  - tipo: dinheiro
    quantidade: 1000

  - tipo: item
    itens:
      - material: DIAMOND
        quantidade: 2
        nome: '&bGG Diamond'
        lore:
          - '&7Recompensa da Onda GG'
        encantamentos:
          EFFICIENCY: 3

  - tipo: chave
    comando: 'excellentcrates:key give %player% comum 1'
    quantidade: 1

  - tipo: caixa
    comando: 'excellentcrates:crate give %player% %caixa% %quantidade%'
    id: comum
    quantidade: 1

  - tipo: comando
    comandos:
      - 'say %player% recebeu a recompensa da Onda GG!'
```

## Tipos de recompensa

- `dinheiro` — deposita dinheiro via Vault.
- `item` — entrega itens com nome, lore e encantamentos opcionais.
- `chave` — executa um comando de console para dar uma chave.
- `caixa` — executa um comando de console para dar uma caixa.
- `comando` — executa um ou mais comandos de console.

Recompensas de item, chave e caixa verificam o espaço disponível no inventário. Se o jogador não tiver espaço suficiente, a recompensa é ignorada e ele recebe um aviso privado. Recompensas de dinheiro e comando continuam sendo processadas.

## Placeholders

- Mensagens: `%player%`, `%participantes%`, `%tempo%`, `%estado%`.
- Comandos de recompensa: `%player%`, `%nome%`, `%uuid%`, `%chave%`, `%caixa%`, `%quantidade%`.

## Integrações

- **Vault** — recompensas em dinheiro.
- **nChat** — coloração do GG no chat e anúncios opcionais via nChat.
- **ExcellentCrates** — chaves e caixas por comandos configuráveis.

Todas as integrações são opcionais. O plugin funciona sem elas.

## Compilação

Requer JDK 21 e Maven.

```bash
mvn clean package
```

O JAR é gerado em `target/pGGwave.jar`.

## Estrutura do projeto

```text
src/main/java/pggonda/     Código-fonte do plugin
src/main/resources/        config.yml, menssage.yml, plugin.yml e recompensas.yml
builds/pGGwave.jar         JAR pronto para download
pom.xml                    Configuração do Maven
```

## Código aberto

O código-fonte e a documentação estão disponíveis neste repositório:

https://github.com/portugas20110/pGGonda

Sinta-se à vontade para abrir issues e enviar pull requests.

## Suporte

Para dúvidas, sugestões ou problemas, abra uma issue no GitHub:

https://github.com/portugas20110/pGGonda/issues
