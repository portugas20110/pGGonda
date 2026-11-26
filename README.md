# pGGonda

Plugin para Paper que implementa o evento **Onda GG**: o administrador inicia a onda, os jogadores escrevem `gg` no chat e, quando o tempo acaba, todos os participantes recebem a recompensa.

## Download

O JAR pronto para uso está em [`builds/pGGonda.jar`](builds/pGGonda.jar).

Coloque o arquivo na pasta `plugins` do servidor e reinicie.

## Como funciona

- `/gg` inicia a Onda GG e anuncia no chat.
- Aparece um título colorido com **ONDA GG** e a instrução para falar `gg`.
- Cada jogador participa uma vez por onda.
- Ao falar `gg`, o jogador recebe um som e uma mensagem privada. Nada é enviado ao chat global.
- Ao fim do tempo configurado, as recompensas são entregues.

## Comandos

- `/gg` — inicia a Onda GG.
- `/gg parar` — encerra a onda e entrega recompensas.
- `/gg recarregar` — recarrega os arquivos de configuração.
- `/gg status` — mostra o estado atual.

Permissões: `pggonda.start` e `pggonda.admin`.

## Configuração

`config.yml`:

```yaml
evento:
  duracao-segundos: 60
  cooldown-segundos: 30
  titulo: '<b><gradient:#E7E1E1:#555555>ONDA GG</gradient></b>'
  subtitulo: '<gradient:#FFE600:#39FF14>FALE GG PARA GANHAR UMA RECOMPENSA</gradient>'
```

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

O JAR é gerado em `target/pGGonda.jar`.
