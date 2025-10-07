# Projeto Biblioteca Online - Spring Boot

Como usar:
1. Abra o projeto no IntelliJ (importar como projeto Maven).
2. Execute a classe `com.example.biblioteca.BibliotecaApplication`.
3. Acesse `http://localhost:8080` no navegador.
4. H2 Console disponível em `/h2-console` (URL: jdbc:h2:mem:biblioteca).

Funcionalidades implementadas:
- Cadastro, edição e exclusão de livros.
- Cadastro e listagem de usuários.
- Registro de empréstimos (marca livro como emprestado).
- Devolução de empréstimos (marca livro como disponível).
- Lista de livros disponíveis e empréstimos ativos.

Validações:
- Livro: título obrigatório.
- Usuário: e-mail válido.
- Empréstimo: data prevista deve ser posterior à data de retirada.
