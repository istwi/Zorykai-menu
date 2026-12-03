# Pack1.4.5 — alinhamento superior e espaçamento

Compatível com o JAR1.4.4, sem alterações de código ou posições de slots. O quadro do produto foi ampliado de y70 até y73 para terminar exatamente na base do Máximo. O relevo interno acompanha a nova altura. Mantidos produto e controles nas posições nativas, baú + Máximo centralizados como conjunto e corrigido o alinhamento vertical do rótulo Máximo.

Os nomes Comprar/Cancelar/Voltar subiram3 pixels, reduzindo o vão até seus ícones. Os ícones não foram deslocados: o contêiner vanilla não oferece ajustes de poucos pixels aos slots via servidor. Rodapé, moldura nativa e transição para inventário preservados.

## Instalar

Mantenha o JAR1.4.4. Na configuração do Breed, atualize somente:

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.5/combined/Zorykai-Breed-Purchase-1.4.5.zip",
  "resourcePackSha1": "d617ed15104210d860f393ff3604149d9830d77a"
}
```

Reconecte para carregar o pack atualizado. UUID permanece `cd77918b-6448-4bb4-8c7f-de4fda6a318a`. [Exemplo completo](../../dist/v1.4.5/combined/breed-config.example.json).

[Pack separado](../../dist/v1.4.5/Zorykai-Purchase-1.4.5.zip), SHA1 `fc2adef398cba12d7723d61b1a981868e37d390c`.

Validação estrutural aprovada: pack_format34, fonte e glifo privados, bases dos painéis alinhadas, rótulos sem sobreposição e ícones dentro das bordas. Somente o PNG da compra mudou no combinado; preservados os2033 arquivos originais do Breed. JAR, compras repetidas, limite64 e fallback não mudam. PNG inspecionado sem executar cliente gráfico Minecraft.
