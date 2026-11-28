1- **O QUE É PAGINAÇÃO?**

R: É um método que permite nós dividirmos a quantidade de dados de uma requisição em páginas para a visualização do cliente.

2- **PARA QUE SERVE?**

R: Para evitar sobrecarga no BD, e falhas de segurança e disponibilidade.



3- **COMO FUNCIONA NO PROJETO?**

R: O cliente faz a requisição, O spring transforma a URL já num Pageable, A controller que recebe um parâmetro Pageable que pega essa requisição e torna um objeto de paginação, e esse objeto chega ao Service onde é aplicado a regra de ordenação permitida e a função de busca(findAll), e como o JPA já tem o método de busca paginada, ele já automaticamente busca a entidade pelo Repository, que puxa do BD e la é aplicado os limites e counts.O resultado é passado ao DTO (PageResponseDTO), que converte os dados do banco (entidades) em DTOs que retorna um JSON já montado com as informações e dado ao Controller e para o cliente.





