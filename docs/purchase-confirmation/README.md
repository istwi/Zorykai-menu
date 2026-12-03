> Versão mais recente: [layout simplificado 1.4.1 e instalação](REDESIGN-1.4.1.md). As instruções abaixo documentam a versão 1.4.0.

# Confirmar compra — ZorykaiMenus 1.4.0

Somente a **confirmação de COMPRA** recebe o novo layout. Menus comuns, página da
loja, baús, inventário do jogador, tela de venda e confirmação de venda continuam
com os renderizadores anteriores. Base: `fix/shop-inventory-save`, commit `74ab8e9`.
A branch nova é `feature/purchase-confirmation-pack`; as branches anteriores foram preservadas.

## Arquivos

- [JAR instalável](../../dist/v1.4.0/zorykaimenus-1.4.0.jar).
- [Resource pack separado](../../dist/v1.4.0/Zorykai-Purchase-1.4.0.zip).
- [SHA-1 do pack](../../dist/v1.4.0/RESOURCEPACK-SHA1.txt).
- [SHA-256 dos artefatos](../../dist/v1.4.0/SHA256SUMS).
- [PNG original da interface](../../resource-pack/assets/zorykaimenus_purchase/textures/gui/purchase_confirm.png).
- [Fonte bitmap JSON](../../resource-pack/assets/zorykaimenus_purchase/font/ui.json).
- [Prévia ampliada da textura, sem itens](../purchase-preview.png).
- [Resultados e limites dos testes](VALIDACAO.md).

## Instalar o mod

1. Faça backup do mundo e de `config/zorykaimenus`, incluindo `internal/pending.sqlite`.
2. Pare o servidor e substitua o JAR anterior pelo 1.4.0; deixe apenas uma versão.
3. Mantenha Fabric/Minecraft **1.21.1**, Java 21, Fabric API e Impactor 5.3.5 compatíveis.
4. Reinicie. Não apague journal, dados ou configurações. Nenhuma migração financeira é necessária.

Cobblemon é opcional: Poké Ball, Friend Ball, Premier Ball e Eject Button são usados
quando registrados. Sem eles, os controles usam itens vanilla. O produto é uma cópia
do item realmente comprado, com seus componentes, não uma representação configurada
independente. Apenas a cópia de exibição recebe nome/lore da interface.

## Já usa o pack do Breed?

Use o [pack combinado e o passo a passo de UUID compartilhado](COMBINED-BREED.md), em vez de oferecer dois ZIPs.

## Instalar o resource pack no servidor

O ZIP é um pack vanilla completo, **pack_format 34**, sem OptiFine ou mod cliente.
O mod continua sendo somente servidor. Hospede o ZIP em URL pública de download direto.
O GitHub desta branch já contém uma cópia:

```properties
resource-pack=https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.0/Zorykai-Purchase-1.4.0.zip
resource-pack-sha1=4681b7ea89ac4cc90ff5c97012d0f7d809bb6d4f
resource-pack-id=b052456f-b276-40e5-9dfc-622d67f4697f
require-resource-pack=false
resource-pack-prompt={"text":"Zorykai - visual exclusivo de confirmar compra","color":"blue"}
```

Reinicie e reconecte para que o servidor ofereça o pack. Aceite o download.
O ZIP deve conter `pack.mcmeta` e `assets` diretamente na raiz; não extraia e
recompacte uma pasta adicional acima deles. O SHA-1 é do ZIP exato, não dos PNGs.
Se alterar/combinar o pack, calcule novamente `sha1sum arquivo.zip` e atualize a URL e o hash.

O mod espera esse UUID **exato** e o status vanilla `SUCCESSFULLY_LOADED` do cliente.
Outro resource pack não ativa o tema. Se o servidor já usa outro pack, combine os
arquivos desta pasta `assets/zorykaimenus_purchase` com ele, mantenha `pack_format 34`
e configure um UUID compartilhado no servidor e no mod:

```json
"purchaseConfirmation": {
  "resourcePackEnabled": true,
  "resourcePackId": "b052456f-b276-40e5-9dfc-622d67f4697f"
}
```

Esse bloco é opcional e deve ser acrescentado ao `config.json` existente; não substitui
as outras propriedades. Instalações antigas usam esses defaults sem resetar nada.
`resourcePackEnabled: false` força o layout vanilla. Um pack apenas colocado manualmente
no cliente não é detectável por um mod somente servidor: o servidor precisa oferecê-lo
com o UUID configurado. Após aceitar/carregar, abra novamente a confirmação para usar o tema.

## Isolamento visual

- Fonte `zorykaimenus_purchase:ui`, glifo privado U+E000 e espaçamento U+E100 de **-8 px**.
- O glifo aparece somente no título da confirmação de compra, depois da confirmação de carga.
- Painel escuro, bordas **#5555FF**, equivalente a `&9`, e áreas alinhadas aos slots reais.
- O PNG tem alpha zero abaixo da área superior de 126 px: não redesenha o inventário inferior.
- **Não existe pasta `assets/minecraft` no pack.** Não altera textura de baú, inventário,
  fonte padrão, modelos de papel, CustomModelData nem assets de outros mods.
- As PNGs foram desenhadas proceduralmente para este projeto. Os itens Cobblemon são
  os itens nativos; não há redistribuição de suas texturas no pack.

## Controles e valores

- x1, x16, x32, x64, máximo; a opção selecionada recebe brilho nativo.
- -10, -1, +1, +10 e quantidade no centro; mínimo 1 e limite configurado do produto.
- Voltar, confirmar e cancelar ocupam três slots reais cada; clicar na parte visual
  ampliada também aciona o callback correspondente. Não há botão fora do inventário.
- Alterar quantidades atualiza o **mesmo handler e syncId**, sem fechar/reabrir a tela.
- Selecionar máximo/quantidade não chama débito. Somente confirmar chama `Trades.submit`.

**Os valores financeiros ficam nos tooltips nativos dos indicadores à direita**:
preço unitário, saldo consultado, percentual VIP, total e saldo estimado. O produto
e a quantidade também mostram o resumo completo. Passe o mouse nos ícones.
A quantidade aparece também na contagem do item quando cabe em uma pilha; para
quantidades maiores, consulte seu nome/lore exatos, sem mostrar uma contagem parcial falsa.

Essa decisão preserva a compatibilidade vanilla e a atualização sem piscar: o
Minecraft 1.21.1 não tem pacote vanilla para redesenhar números arbitrários no título
sem reabrir a tela. O pack desenha a moldura/legendas estáticas; slots e tooltips são
os dados vivos. A imagem de referência orienta o tema/disposição, não é uma reprodução
pixel a pixel com números dinâmicos impressos no fundo. A prévia é da textura, não
uma captura de um cliente gráfico.

## Comprar máximo e segurança

O máximo consulta saldo fresco, preço efetivo com VIP, `maxQuantity` global/produto,
capacidade dos 36 slots principais, tamanho das pilhas e igualdade de componentes do
item. Pilhas incompatíveis por nome/componentes/NBT não oferecem espaço de combinação.
O resultado é somente selecionado: ainda exige confirmar. Se não cabe uma unidade ou
não há saldo, mantém a seleção e não cobra. Resposta assíncrona de um máximo antigo
não substitui uma seleção mais recente.

O preço mostrado fica congelado para aquela quantidade; o serviço financeiro existente
valida de novo revisão, permissões, desconto/preço, saldo e espaço. Mudanças exigem
nova confirmação. Pacotes com revisão anterior à quantidade exibida são recusados e recebem sincronização atual antes de confirmar. Cliques repetidos continuam sujeitos ao bloqueio do handler, ao
estado da tela e à trava/journal de `Trades`.

`Trades`, `Journal`, `InventoryPlan`, `DurableInventory` e `LockedMenu` ficaram
**byte a byte iguais** à base. Os caminhos de débito, crédito, entrega, estorno,
recuperação e conferência foram exercitados pela suíte financeira existente.

## Fallback

Quem recusa, falha o download ou não recebe o pack vê título vanilla azul e os mesmos
controles organizados em 54 slots. Sem glifo privado, modelo customizado ou ícone
invisível. O desenho muda, as regras de compra não. O status de pack de outro mod é
ignorado; uma nova confirmação reconhece a disponibilidade atual do pack.

## Reproduzir build e assets

```sh
python3 tools/prepare_dependencies.py
./gradlew build remapIntegrationJar
python3 -m pip install Pillow
python3 tools/build_purchase_pack.py
python3 tools/test_purchase_pack.py
```

O Python/Pillow é usado para regenerar/verificar o pack; não é dependência do mod.
O build Gradle gera JAR instalável e fixture separados. Nunca instale o JAR `-checks`
no servidor dos jogadores. Os testes nativos exigem servidor descartável configurado
em loopback, mods indicados na validação e `-Dzorykai.purchaseChecks=true` /
`-Dzorykai.integrationTest=true`. A fixture cria fundos, muda permissões e desconecta
o cliente de teste; não deve ser executada em produção.
