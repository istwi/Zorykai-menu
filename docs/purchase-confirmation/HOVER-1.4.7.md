# Realce nativo alinhado — 1.4.7

Remove os deslocamentos dos modelos do baú e dos três botões do rodapé. Ícones, slots de mouse e realce branco voltam a compartilhar as coordenadas nativas. O JAR deixa de aplicar CustomModelData aos botões; o pack não fornece modelos ou seletores de itens, apenas fonte e PNG exclusivos da compra.

O realce normal de16×16 do Minecraft continua visível ao passar o mouse, alinhado ao ícone. Ele é desenhado pelo cliente e não pode ser desativado só no servidor/resource pack. A correção elimina o recorte assimétrico causado pelo deslocamento dos ícones; não promete remover o realce nativo.

O texto Máximo aproxima-se do baú com6 pixels de espaço, respeitando o slot fixo. O conjunto fica um pouco à esquerda do centro geométrico do painel, pois não há deslocamento de modelo. Comprar/Cancelar/Voltar permanecem centralizados horizontalmente abaixo dos respectivos ícones, com o vão reduzido pelo texto3 pixels acima. Bordas, quadro ampliado do produto e transição ao inventário permanecem iguais. Controles: -1/-10 à esquerda e +1/+10 à direita; limite64 e compras repetidas preservados.

## Atualização

Pare o servidor, substitua o JAR antigo do ZorykaiMenus pelo [JAR1.4.7](../../dist/v1.4.7/zorykaimenus-1.4.7.jar). Atualize apenas estes campos no Breed:

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.7/combined/Zorykai-Breed-Purchase-1.4.7.zip",
  "resourcePackSha1": "62f91322aadf1155662bbb4e8815c2b0442d607e"
}
```

[Configuração completa](../../dist/v1.4.7/combined/breed-config.example.json). UUID do menu permanece `cd77918b-6448-4bb4-8c7f-de4fda6a318a`. Reinicie e reconecte. Os2033 arquivos originais do Breed são preservados. O combinado acrescenta somente a fonte e o PNG do menu.

[Pack separado](../../dist/v1.4.7/Zorykai-Purchase-1.4.7.zip), SHA1 `faa26bd2a207eb90f7f16ffc5a636315b6366fcd`. Minecraft/Fabric1.21.1, sem mod cliente ou OptiFine.

O fallback sem pack usa os mesmos ícones nativos. Menu principal, venda e outros menus não recebem a fonte personalizada. A imagem de prévia é do PNG; não foi executado cliente gráfico Minecraft nesta revisão.

Build e remap Java21 aprovados:70 testes unitários,65 verificações da compra e36 cenários financeiros. Verificada ausência de marcadores de modelo nos botões com/sem pack, ausência de modelos no ZIP, colisões de rótulos, margens dos ícones, compra repetida, limite64 e regressões financeiras. [Evidências](../../evidence/purchase-confirmation-1.4.7/summary.json).
