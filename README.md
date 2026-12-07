# pGGonda

Plugin para Paper que implementa o evento **Onda GG**: o administrador inicia a onda, os jogadores escrevem `gg` no chat e, quando o tempo acaba, todos os participantes recebem a recompensa.

## Download

O JAR pronto para uso está em [`builds/pGGwave.jar`](builds/pGGwave.jar).

Coloque o arquivo na pasta `plugins` do servidor e reinicie.

## Como funciona

- `/ggwave` inicia a Onda GG e anuncia no chat.
- Aparece um título colorido com a mensagem do evento e a instrução para falar `gg`.
- Cada jogador participa uma vez por onda.
- Ao falar `gg`, o jogador recebe um som e uma mensagem privada. Nada é enviado ao chat global.
- Ao fim do tempo configurado, as recompensas são entregues.

## Comandos

- `/ggwave` — inicia a Onda GG.
- `/ggwave stop` — encerra a onda e entrega recompensas.
- `/ggwave reload` — recarrega os arquivos de configuração.
- `/ggwave status` — mostra o estado atual.
- `/ggwave help` — mostra a lista de comandos.

Os aliases `/gg`, `/ggonda` e `/pggonda` também funcionam.

Permissões: `pggonda.start` e `pggonda.admin`.

## Configuração

`config.yml`:

```yaml
idioma: en
evento:
  duracao-segundos: 60
  cooldown-segundos: 30
```

O plugin vem em inglês por padrão. Os textos ficam em `menssage.yml`, com as seções `en` e `pt_br`. Para usar português, altere `idioma` para `pt_br` e rode `/ggwave reload`.

`recompensas.yml`:

```yaml
recompensas:
  - tipo: dinheiro
    quantidade: 1000
  - tipo: item
    itens:
      - material: DIAMOND
        quantidade: 2
  - tipo: chave
    comando: 'excellentcrates:key give %player% comum 1'
    quantidade: 1
```

Tipos disponíveis: `dinheiro`, `item`, `chave`, `caixa` e `comando`.

Integrações: Vault para dinheiro, nChat para o chat e ExcellentCrates para chaves/caixas via comando.

## Compilação

Requer JDK 21 e Maven.

```bash
mvn clean package
```

O JAR é gerado em `target/pGGwave.jar`.
