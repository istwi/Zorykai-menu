> Versão mais recente: [layout simplificado 1.4.1 e instalação](REDESIGN-1.4.1.md). As instruções abaixo documentam a versão 1.4.0.

# Pack combinado: Breed + confirmação de compra

[Baixar ZIP combinado](../../dist/v1.4.0/combined/Zorykai-Breed-Purchase-1.4.0.zip)

A base é exatamente o ZIP fornecido pelo usuário, com SHA-1
`44487b383398cd6f827750295bd5b026f436d1b9`. Foram preservados **todos os 2.033
arquivos originais byte a byte**, incluindo metadata, ícone, créditos, licenças e
os recursos dos packs que já estavam incorporados. Foram adicionados apenas:

```text
assets/zorykaimenus_purchase/font/ui.json
assets/zorykaimenus_purchase/textures/gui/purchase_confirm.png
```

Nenhum arquivo original foi substituído. A fonte nova tem namespace próprio; não
sobrescreve fontes, texturas de itens, baús ou inventários existentes.
[Validação completa da combinação](../../dist/v1.4.0/combined/Zorykai-Breed-Purchase-1.4.0.validation.json).
Não foi realizado teste visual em cliente gráfico; a comparação garante a preservação
exata dos arquivos existentes e a integridade do ZIP/fontes.

## Usar somente o Breed para oferecer o pack combinado

Mantenha o JAR ZorykaiMenus 1.4.0 e seus demais mods instalados. Não é necessário
recompilar ou trocar o JAR para usar a combinação. Pare o servidor antes de editar.

### 1. Configuração atual do Breed

No mesmo JSON do Breed mostrado pelo usuário, altere somente estas duas propriedades:

```json
"resourcePackUrl": "https://raw.githubusercontent.com/istwi/Zorykai-menu/feature/purchase-confirmation-pack/dist/v1.4.0/combined/Zorykai-Breed-Purchase-1.4.0.zip",
"resourcePackSha1": "98b3e4150860c198e905e5523f0682a6938cb080"
```

Mantenha `resourcePackEnabled: true` e todos os seus slots, tempos, permissões e
configurações financeiras. [Exemplo completo com os valores que você forneceu](../../dist/v1.4.0/combined/breed-config.example.json).

### 2. Configuração do ZorykaiMenus

Em `config/zorykaimenus/config.json`, acrescente ou atualize somente este bloco:

```json
"purchaseConfirmation": {
  "resourcePackEnabled": true,
  "resourcePackId": "cd77918b-6448-4bb4-8c7f-de4fda6a318a"
}
```

[Fragmento JSON](../../dist/v1.4.0/combined/menu-config.fragment.json). Não substitua
seu `config.json` inteiro pelo fragmento; preserve as outras propriedades e as
vírgulas entre elas. Esse UUID é o identificador fixo usado pelo controlador de packs
do Breed. O ZorykaiMenus precisa esperar o **UUID do pack enviado pelo Breed**, não
o UUID do pack avulso de compra.

O UUID foi conferido no JAR publicado `shirokai-daycare-0.1.14-dev-zorykai-automation.jar`.
O blob Git do arquivo inspecionado é `7f89e830d58ff3b6ba2b4219501c5728d3a4c154`,
idêntico ao arquivo publicado na branch `zorykai` do Shirokai-Breed.

### 3. Evitar dois envios

Se você também colocou o pack avulso de compras no `server.properties` seguindo a
instrução anterior, remova esse envio duplicado deixando:

```properties
resource-pack=
resource-pack-sha1=
resource-pack-id=
require-resource-pack=false
```

O Breed passa a enviar sozinho o ZIP completo. Não altere outras propriedades do
servidor. Se sua instalação usa outro gerenciador de packs, coordene a configuração
com ele; não mantenha outro envio do ZIP antigo ao mesmo tempo.

### 4. Reiniciar e aceitar

Reinicie o servidor, reconecte, aceite o pack combinado e aguarde carregar. Depois
abra uma nova confirmação de compra. O visual existente do Breed continua no mesmo
ZIP e o ZorykaiMenus reconhece a confirmação de carga pelo UUID compartilhado.
Quem recusar o pack continua usando o fallback vanilla.

## Hash e reprodução

SHA-1 do ZIP combinado:

```text
98b3e4150860c198e905e5523f0682a6938cb080
```

A verificação compara os arquivos descomprimidos, não apenas nomes ou tamanhos.
O CRC do ZIP também foi conferido. Metadata e créditos originais são mantidos sem
reescrita. O gerador usa ordenação/timestamps fixos:

```sh
python3 tools/merge_breed_purchase_pack.py Breed-original.zip \
  dist/v1.4.0/Zorykai-Purchase-1.4.0.zip \
  dist/v1.4.0/combined/Zorykai-Breed-Purchase-1.4.0.zip
```
