# Compras repetidas e layout 1.4.3

Limite de **64 unidades por compra**, inclusive ao usar Comprar máximo ou chamar o serviço de compra diretamente. Limites menores configurados no produto continuam valendo. As pilhas físicas respeitam o limite nativo do item; a mudança não permite empilhar espadas ou outros itens não empilháveis.

A confirmação fica aberta após cada compra concluída, mantendo a quantidade escolhida. Exemplo: selecionar 64 e confirmar três vezes, após cada conclusão, compra 192 unidades com três transações independentes. Cliques enquanto uma transação está em andamento não iniciam outra cobrança; não existe fila automática. Saldo, desconto, preço, permissões, revisão e espaço são validados em cada compra. O total e o saldo dos tooltips são atualizados na mesma tela.

Falha de saldo ou inventário cheio mantém a tela e não cobra. Uma alteração de configuração exige reabrir a loja. Resultado financeiro incerto continua protegido pelo journal e recuperação existentes; nunca é repetido automaticamente. Navegar ou fechar manualmente não reabre o menu quando uma transação termina. A venda conserva seu fluxo anterior.

Rodapé: **Comprar à esquerda, Cancelar no centro, Voltar à direita**. Os ícones e todos os slots reais das ações seguem essa ordem. Quadro do produto com borda interna em profundidade, rótulos de quantidade centralizados no espaço livre ao lado das Poké Balls e rodapé alinhado.

![Textura, sem os ícones nativos](../purchase-preview.png)

## Atualização

1. Pare o servidor, remova o JAR antigo do ZorykaiMenus e instale [zorykaimenus-1.4.3.jar](../../dist/v1.4.3/zorykaimenus-1.4.3.jar). Preserve configurações, journal e dados.
2. Atualize os dois campos abaixo na configuração do Breed. Preserve as demais opções. [Exemplo completo](../../dist/v1.4.3/combined/breed-config.example.json).
3. Mantenha no menu o UUID `cd77918b-6448-4bb4-8c7f-de4fda6a318a`, com `purchaseConfirmation.resourcePackEnabled: true`.
4. Reinicie o servidor e reconecte para carregar o pack novo. JAR e pack precisam ser 1.4.3 para que as ações correspondam aos rótulos.

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.3/combined/Zorykai-Breed-Purchase-1.4.3.zip",
  "resourcePackSha1": "d58c9f0416164d729d62f3d433cf0d70177bfaac"
}
```

[Pack separado](../../dist/v1.4.3/Zorykai-Purchase-1.4.3.zip), SHA-1 `ec59029e914339a8869361ea5278e0c3e259aa8a`. O combinado preserva os 2033 arquivos originais do Breed. A fonte permanece a mesma; só o PNG do menu muda em relação ao pack anterior. Não altera baús, inventário, venda ou outros menus.

Sem pack, permanecem os botões nativos com nomes/tooltips. Minecraft Fabric 1.21.1, pack_format 34, sem addon cliente ou OptiFine. A prévia é uma inspeção do PNG, não uma captura em cliente gráfico Minecraft.

## Validação

Build e remap Java21 aprovados; 70 testes unitários sem falhas. Servidor Fabric 1.21.1 com Cobblemon e Impactor reais: 59 verificações da confirmação e 36 cenários financeiros aprovados. Inclui três compras consecutivas de64, mesma tela/quantidade, limite64 com saldo/espaço abundantes, rejeição de compra direta65, inventário cheio na segunda tentativa sem débito extra, ordem dos botões, saldo insuficiente, VIP, revisão, duplicação simultânea e recuperação do journal.

[Resultados](../../evidence/purchase-confirmation-1.4.3/summary.json). PNG inspecionado, métricas de fonte e ausência de sobreposição de texto/ícones validadas; sem cliente gráfico Minecraft nesta execução.
