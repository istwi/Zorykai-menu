# Confirmação de compra 1.4.1

Implementa a opção visual 1 aprovada: fundo cinza #c6c6c6, molduras com relevo claro/escuro, quadro grande para o produto, divisões amplas e rodapé Voltar / Comprar / Cancelar. O ícone do produto continua sendo o item nativo de 16 × 16 pixels, com a quantidade selecionada. O quadro não amplia o modelo do item.

![Textura sem os ícones nativos](../purchase-preview.png)

Foram removidos os papéis x1/x16/x32/x64, o indicador central de quantidade e os seis quadros financeiros. Permanecem -10, -1, +1, +10 e Comprar máximo. Nome, preço unitário, desconto VIP, saldo, total e saldo estimado ficam no tooltip do produto; a confirmação também informa quantidade e total. Só Confirmar compra efetua cobrança.

As alterações de quantidade atualizam o mesmo menu. Máximo mantém limites de saldo, desconto, produto, espaço, componentes e tamanho das pilhas. O brilho indica a seleção de máximo. Cada painel clicável corresponde a slots reais. Journal, entrega, recuperação e confirmação de venda permanecem preservados.

## Instalação com o Breed

1. Pare o servidor e substitua o JAR antigo do ZorykaiMenus pelo [JAR 1.4.1](../../dist/v1.4.1/zorykaimenus-1.4.1.jar). Não deixe duas versões do mod.
2. No arquivo de configuração do Breed que já fornece o pack, troque apenas URL e SHA-1 pelos valores abaixo. Preserve as demais opções.
3. No `config/zorykaimenus/config.json`, mantenha `purchaseConfirmation.resourcePackEnabled` como `true` e `purchaseConfirmation.resourcePackId` como `cd77918b-6448-4bb4-8c7f-de4fda6a318a`.
4. Inicie o servidor; os jogadores devem reconectar e aceitar o pack atualizado. Use somente o Breed como provedor deste ZIP combinado, evitando uma oferta duplicada por server.properties.

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.1/combined/Zorykai-Breed-Purchase-1.4.1.zip",
  "resourcePackSha1": "cb73b2d437cbc7bbd0af74a2d0d21318d5f0ec2c"
}
```

O fragmento acima não substitui o arquivo inteiro. [Exemplo completo com as opções fornecidas](../../dist/v1.4.1/combined/breed-config.example.json). [Fragmento do menu](../../dist/v1.4.1/combined/menu-config.fragment.json).

O ZIP combinado preserva byte por byte os 2033 arquivos do pack original do Breed, incluindo seus recursos existentes, metadados, créditos e licenças. Acrescenta somente a fonte e a textura do menu em namespace exclusivo. [Relatório de comparação](../../dist/v1.4.1/combined/Zorykai-Breed-Purchase-1.4.1.validation.json).

## Pack separado e fallback

[Pack somente do menu](../../dist/v1.4.1/Zorykai-Purchase-1.4.1.zip), SHA-1 `44fa99d0d02b5713c0398f8239f252f7b591bd34`. Para a instalação separada, siga a configuração de provedor/UUID documentada em [1.4.0](README.md), usando os arquivos e hash 1.4.1. Não misture o pack antigo com o novo JAR: os botões mudaram de posição.

Sem carregar o pack correspondente ao UUID configurado, o menu usa o título textual e os nove ícones nativos nas mesmas posições, com nomes e tooltips explicativos. As ações permanecem disponíveis; as molduras e rótulos de fundo não aparecem. Não requer OptiFine nem mod cliente. Fabric / Minecraft 1.21.1, pack_format 34.

## Fontes e texturas

[PNG](../../resource-pack/assets/zorykaimenus_purchase/textures/gui/purchase_confirm.png) · [Fonte JSON](../../resource-pack/assets/zorykaimenus_purchase/font/ui.json) · [Gerador](../../tools/build_purchase_pack.py).

A fonte privada e o glifo de fundo só são usados no título da confirmação de compra. Sem substituição global de baú, inventário ou arquivos de outros mods. Venda, confirmação de venda e demais menus não usam esta textura.

## Validação

Build e remap concluídos com Java 21; 70 testes unitários sem falhas. Servidor Fabric 1.21.1 com cliente de protocolo local: 48 verificações da compra e 36 cenários financeiros aprovados, incluindo cliques repetidos, revisão de configuração, recuperação, saldo insuficiente, VIP, espaço/componentes, fallback e preservação dos demais menus. O contador de 2304 unidades passa pelo codec nativo; a cópia visual é bloqueada contra retirada.

[Resultados e ambiente](../../evidence/purchase-confirmation-1.4.1/summary.json). A textura foi inspecionada como PNG e validada para não sobrepor rótulos aos ícones. Não foi feita inspeção em cliente gráfico Minecraft; a imagem acima mostra a textura sem os ícones do jogo.
