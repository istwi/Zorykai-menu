# Correção de bordas e alinhamento 1.4.4

Remove o contorno externo desenhado pelo glifo: a moldura original do Minecraft e a transição para o inventário ficam intactas. O pack agora pinta somente o interior da confirmação, sem uma linha horizontal fechando uma segunda janela sobre o inventário.

Os ícones do rodapé sobem para a metade superior dos botões, com o rótulo abaixo, ambos centralizados. Assim os blocos verde/vermelho e Voltar ficam afastados da borda inferior. Ordem mantida: Comprar, Cancelar, Voltar.

O baú de Máximo passa ao slot22 e o conjunto baú + rótulo é centralizado no painel inteiro. A borda inferior desse painel tem margem para não ser coberta pelo ícone. Controles de quantidade também têm margem inferior corrigida.

Limite64, compras repetidas na mesma tela e toda a lógica financeira da versão1.4.3 permanecem intactos. O JAR precisa ser atualizado porque as posições dos ícones mudaram.

## Atualização

Pare o servidor, remova somente o JAR antigo do ZorykaiMenus e coloque [o JAR1.4.4](../../dist/v1.4.4/zorykaimenus-1.4.4.jar). Preserve configurações e dados.

Na configuração do Breed, atualize apenas os campos abaixo. Mantenha o UUID do menu `cd77918b-6448-4bb4-8c7f-de4fda6a318a`, reinicie e reconecte para carregar o novo pack.

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.4/combined/Zorykai-Breed-Purchase-1.4.4.zip",
  "resourcePackSha1": "e0d726619b7764f7d7b513c4d4f7f53a6c4e444b"
}
```

[Exemplo completo do Breed](../../dist/v1.4.4/combined/breed-config.example.json). [Pack separado](../../dist/v1.4.4/Zorykai-Purchase-1.4.4.zip), SHA-1 `9a47fc62b1dfc2295f36ca340ad61099d37e2a7a`.

A fonte privada continua exclusiva da compra. Os 2033 arquivos originais do Breed são preservados byte por byte; inventário, baús, menus comuns e venda não recebem texturas globais. Sem o pack há fallback com os mesmos ícones e ações, identificados pelos tooltips.

A validação geométrica verifica ícones estritamente dentro das bordas, ausência de sobreposição dos rótulos, centralização conjunta de Máximo e transparência nas laterais e a partir da linha126, preservando a moldura nativa. Inspeção do PNG realizada; não foi executado cliente gráfico Minecraft nesta revisão.

Build e remap aprovados. 70 testes unitários, 59 verificações da compra e 36 cenários financeiros passaram no servidor Fabric1.21.1 com Cobblemon1.8.3 e Impactor5.3.5. [Resultados](../../evidence/purchase-confirmation-1.4.4/summary.json).
