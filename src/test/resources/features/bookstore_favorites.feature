@bookstore
Feature: Fluxo de favoritos na Book Store (DemoQA)

  Background:
    Given que acesso a página inicial do DemoQA
    And navego até o módulo "Book Store Application"

  @captcha
  Scenario: Cenário A — Registro e Login bem-sucedido
    Given não estou autenticado
    And acesso a página de "Login"
    When escolho "New User" para me registrar
    And preencho os campos obrigatórios com dados válidos
    And confirmo o registro
    And retorno à página de "Login"
    And informo minhas credenciais válidas
    Then devo ver a área autenticada do usuário carregada
    And o meu "User Name" deve estar visível no perfil

  
  Scenario: Cenário B — Login com credenciais inválidas
    Given acesso a página de "Login"
    When informo credenciais inválidas
    And confirmo o login
    Then devo ver uma mensagem de erro informando que o login falhou
    And devo permanecer na página de "Login"

  @focus
Scenario: Cenário C — Adicionar um livro aos favoritos (coleção)
    Given estou autenticado
    And acesso a "Book Store"
    When pesquiso por um livro existente pelo título
    And abro a página de detalhes do livro
    And aciono "Add To Your Collection"
    Then devo ver um feedback de sucesso

  
  Scenario: Cenário D — Verificar livro favorito no perfil
    Given estou autenticado
    When acesso a página "Profile"
    Then devo ver o livro previamente adicionado listado na minha coleção
    And o título do livro deve corresponder ao que foi favoritado

  
  Scenario: Cenário E — Persistência após logout/login
    Given tenho pelo menos um livro na minha coleção
    When faço "Logout"
    And faço "Login"
    And acesso a página "Profile"
    Then o livro favoritado deve permanecer na minha coleção

 
  Scenario: Cenário F — Remover livro da coleção
    Given estou autenticado
    And tenho um livro na minha coleção
    When removo o livro da coleção
    Then o livro não deve mais aparecer listado no meu "Profile"

  # Único cenário SEM login (pode rodar sempre)
  Scenario: Cenário G — Acesso protegido sem autenticação
    Given não estou autenticado
    When tento acessar diretamente a página "Profile"
    Then devo ser redirecionado para a página de "Login" ou ver bloqueio de acesso

  
  Scenario: Extra — Busca por livro inexistente
    Given estou autenticado
    And acesso a "Book Store"
    When pesquiso por um livro inexistente pelo título "This Book Does Not Exist 123456"
    Then devo ver a grid sem resultados
