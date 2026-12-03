# Refinamento visual do pack 1.4.2

Compatível com o JAR ZorykaiMenus **1.4.1**, sem atualização de código ou posições de botões. Mantém quadro grande, controles e rodapé. Ajusta sombreamento das bordas, contraste dos botões, acabamento externo, separador mais curto e rótulo Máximo.

![Textura sem ícones nativos](../purchase-preview.png)

Atualize somente os campos abaixo na configuração do Breed, preservando as outras opções. Reconecte e aceite o pack atualizado. O UUID do menu permanece `cd77918b-6448-4bb4-8c7f-de4fda6a318a`.

```json
{
  "resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.2/combined/Zorykai-Breed-Purchase-1.4.2.zip",
  "resourcePackSha1": "1ca5d6b8e68307e5b738a51635427c7c6bc1926f"
}
```

[Configuração completa do Breed](../../dist/v1.4.2/combined/breed-config.example.json). [JAR compatível](../../dist/v1.4.1/zorykaimenus-1.4.1.jar). [Pack separado](../../dist/v1.4.2/Zorykai-Purchase-1.4.2.zip), SHA-1 `45c3bdc0b4b28f5e1d60b1d1b99850de90e6a594`.

Validação estrutural aprovada: formato 34, fonte privada, transparência abaixo da área da compra e rótulos sem sobreposição aos ícones. Comparação com o combinado anterior: somente o PNG da confirmação mudou; mesmos arquivos, fonte, UUID e 2033 recursos originais do Breed intactos. Lógica, JAR, fallback e testes financeiros da versão 1.4.1 permanecem aplicáveis. Inspeção do PNG realizada; não foi executado cliente gráfico Minecraft nesta revisão.
