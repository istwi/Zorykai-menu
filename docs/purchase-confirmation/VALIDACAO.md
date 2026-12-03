# Validação da confirmação de compra 1.4.0

**70 testes JUnit, 54 verificações nativas da nova confirmação e 36 verificações
financeiras da suíte existente aprovados.** Build e remapeamento aprovados.

Base inspecionada entre todas as branches remotas: `74ab8e9` de
`fix/shop-inventory-save`, commit mais recente. Checkout inicial limpo. Implementação
em `feature/purchase-confirmation-pack`, sem reescrever outras branches.

## O que foi exercitado

- x1, x16, x32, x64; brilho apenas da opção selecionada.
- -10, -1, +1, +10, mínimo 1 e limites global/produto.
- Handler e syncId iguais antes/depois das seleções e do máximo.
- Máximo com saldo baixo, pilha parcialmente ocupada, inventário cheio e componentes
  incompatíveis. Capacidade nativa para item não empilhável também conferida.
- Desconto VIP real do LuckPerms e quote arredondado do Impactor.
- Nenhum débito ao navegar, selecionar, cancelar ou calcular máximo.
- Mudança de desconto ou revisão de configuração não cobra quote antigo.
- Pacote de clique antigo é recusado antes de cobrar a nova quantidade; pacote atual confirma exatamente o quote.
- Clique repetido debita/entrega uma vez; saldo insuficiente não altera inventário.
- Extração por shift, troca, descarte, clone e ações do inventário bloqueadas.
- UUID de outro pack não ativa o tema. Status de carga exato ativa a fonte exclusiva.
- Recusa do pack volta ao título e itens vanilla em nova confirmação.
- Layout de confirmação de venda, loja normal e menu normal idênticos com/sem pack.
- Voltar mantém página da loja e histórico anterior depois de alterar quantidade.

A suíte financeira anterior foi repetida com economia real: compra, venda, duplicidade,
componentes, permissões revogadas, reload inválido, moeda inexistente, componentes de
TM Cobblemon, resposta perdida após débito persistido, atestado/estorno, inventário que
fica cheio durante o débito, configuração que muda durante pagamento e desconexão
real do cliente durante a compra. Todas as 36 verificações passaram.

## Isolamento estrutural dos assets e código

`python3 tools/test_purchase_pack.py` confirma:

- `pack_format 34`, PNG 256×256 e alpha zero abaixo dos 126 px do painel superior;
- glifo privado e fonte próprios, com avanço negativo de -8 px;
- ausência total de `assets/minecraft`, modelos globais e textura de contêiner/inventário;
- renderizador de venda, renderizador/navegação dos menus comuns e `LockedMenu`
  iguais byte a byte à base;
- `Trades`, `Journal`, `InventoryPlan` e `DurableInventory` iguais byte a byte à base;
- estrutura do ZIP e SHA-1 correto.

O gerador de PNG/ZIP foi executado e o resultado inspecionado visualmente como textura
ampliada. O ZIP usa entradas e timestamps fixos para geração reproduzível.

## Ambiente real e limites

Servidor descartável local: Minecraft 1.21.1, Java 21.0.13, Fabric Loader 0.17.2,
Fabric API 0.116.6+1.21.1, Impactor 5.3.5, LuckPerms 5.4.140, Cobblemon 1.8.3 e
Text Placeholder API 2.4.2+1.21. Um cliente TCP 1.21.1 conectado em loopback;
a autenticação offline é exclusiva desse servidor de teste. Mods/hashes em
[evidence/purchase-confirmation/environment.json](../../evidence/purchase-confirmation/environment.json).

**Não houve cliente gráfico Minecraft.** Cliques usam o handler nativo no servidor; os testes de revisão entram pelo handler de pacote vanilla;
os status do pack são enviados ao handler vanilla pelo teste. Não foi validado o
download/aceite/renderização em um cliente gráfico com outras combinações de packs.
A prévia fornecida é da textura, não uma captura de gameplay. Os números vivos são
exibidos nos tooltips, conforme a documentação do fallback/limitação do cliente vanilla.

A suíte provoca intencionalmente uma resposta econômica perdida; o ERROR correspondente
no log é esperado e é seguido da recuperação/estorno verificados. Pilotos de setup
com dependência ausente foram corrigidos antes desta rodada final e não compõem
os números acima. Não foram modificados servidores de jogadores, dados reais ou
configurações externas. Não foram testadas falhas físicas de disco/perda de energia.

Os JSONs e logs da rodada final ficam em [evidence/purchase-confirmation](../../evidence/purchase-confirmation).
As fixtures ficam separadas em `src/integration`; o JAR `-checks` não faz parte da distribuição.
