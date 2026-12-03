# Ícones deslocados e controles por coluna — 1.4.6

O rodapé mantém os textos na posição anterior (y113). Os modelos dos ícones Comprar, Cancelar e Voltar descem **3 pixels**, sem mover os slots reais do contêiner. Isso reduz o vão entre ícone e nome. Comprar continua à esquerda, Cancelar ao centro e Voltar à direita.

O baú do Máximo avança7 pixels à direita e o texto7 à esquerda, reduzindo o vão de20 para6 pixels. O conjunto permanece centralizado no painel. Quadro do produto, base alinhada, moldura nativa e transição para inventário permanecem iguais.

Controles de quantidade:

| Linha | Esquerda | Direita |
|---|---|---|
| Superior | -1 | +1 |
| Inferior | -10 | +10 |

Ícones, nomes e callbacks seguem a mesma ordem. Limite64 e compras repetidas sem fechar a tela permanecem intactos.

## Atualização

Pare o servidor, substitua o JAR antigo do ZorykaiMenus pelo [JAR1.4.6](../../dist/v1.4.6/zorykaimenus-1.4.6.jar) e atualize no Breed apenas estes campos:

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.6/combined/Zorykai-Breed-Purchase-1.4.6.zip",
  "resourcePackSha1": "0dbba7c36036aa4602bc4018cf5defbeca923c94"
}
```

[Configuração completa](../../dist/v1.4.6/combined/breed-config.example.json). UUID do menu permanece `cd77918b-6448-4bb4-8c7f-de4fda6a318a`. Reinicie e reconecte para atualizar o pack. JAR e pack1.4.6 são necessários para os modelos e a nova ordem dos controles.

[Pack separado](../../dist/v1.4.6/Zorykai-Purchase-1.4.6.zip), SHA1 `f8879c98be0f09c6112998650671c5550ec8d1f1`.

## Como o deslocamento fica restrito à compra

Somente as cópias visuais dos quatro botões, quando o pack correspondente está carregado, recebem CustomModelData8910406. O produto e os itens entregues não recebem a marca. Sem pack os botões continuam com seus modelos normais.

O pack acrescenta seletores de modelo para lime_concrete, red_concrete, chest, arrow (fallback) e eject_button. Cada seletor conserva a definição original e usa dois limiares:8910406 escolhe o modelo deslocado e8910407 volta ao modelo original. Valores normais, menores ou maiores permanecem com a aparência original. Os modelos deslocados só alteram a translação GUI, preservando rotação, escala, texturas e transformações dos demais contextos. As cópias base do Minecraft1.21.1 e Cobblemon1.8.3 estão registradas em `tools/purchase_model_bases.json`.

Os2033 arquivos originais do Breed permanecem byte por byte. Os seletores não colidem com arquivos desse ZIP. Nenhuma textura global de baú, inventário ou blocos é substituída. Menus comuns e vendas não aplicam essa marca. Não requer addon cliente ou OptiFine; Fabric/Minecraft1.21.1.

A fonte privada continua restrita à confirmação de compra. A imagem `docs/purchase-preview.png` mostra o fundo sem renderizar os itens do jogo. As translações de modelo e o isolamento são validados em JSON; não foi executado cliente gráfico Minecraft nesta execução.

Build e remap Java21 aprovados. 70 testes unitários, 65 verificações da compra e36 cenários financeiros aprovados. Inclui os modelos restritos aos botões com pack carregado, produto/fallback sem marca, nova ordem dos controles, limite64, compra repetida, cliques simultâneos, saldo, capacidade, VIP, revisão e recuperação. A validação JSON testa o seletor com valores abaixo, iguais e acima do marcador, preservando os modelos normais. [Evidências](../../evidence/purchase-confirmation-1.4.6/summary.json).
