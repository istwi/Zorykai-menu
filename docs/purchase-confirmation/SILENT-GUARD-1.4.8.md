# Proteção silenciosa contra cliques atrasados — 1.4.8

Remove somente a mensagem amarela “A seleção foi atualizada. Confira a quantidade e confirme novamente.”. A verificação de revisão permanece idêntica: um clique recebido com revisão anterior à seleção, ou maior que a revisão atual do menu, continua rejeitado. A sincronização da tela continua acontecendo antes de retornar false. Não há nova cobrança ou reenvio automático do clique.

Mensagens de saldo insuficiente/débito recusado, erros de compra e configuração alterada permanecem intactas. Journal, proteção de inventário, limite64, compras repetidas e layout permanecem iguais.

## Instalação

Pare o servidor e substitua o JAR antigo do ZorykaiMenus pelo [JAR1.4.8](../../dist/v1.4.8/zorykaimenus-1.4.8.jar), deixando somente uma versão. Reinicie. Mantenha o resource pack1.4.7, sua URL, SHA1, UUID e demais configurações atuais. Não há pack novo nesta versão.

[Resource pack compatível e configuração](HOVER-1.4.7.md).

## Validação

Build/remap Java21 aprovados;70 testes unitários,65 verificações da compra e36 cenários financeiros passaram no servidor Fabric1.21.1 com Cobblemon1.8.3 e Impactor5.3.5. O clique com revisão antiga continua recusado sem débito; o clique com revisão atual confirma a cotação correta. O cliente de protocolo recebeu mensagens de erro de saldo e nenhum aviso de seleção atualizada. [Evidências](../../evidence/purchase-confirmation-1.4.8/summary.json).
