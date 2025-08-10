# Literalura

Aplicação Java com Spring Boot que consome a API pública [Gutendex](https://gutendex.com/) para buscar livros, armazená-los em um banco PostgreSQL e permitir consultas interativas via console.

## Funcionalidades

- **Buscar livro pelo título** na API Gutendex e salvar no banco (evitando duplicatas).
- **Listar todos os livros registrados** no banco de dados.
- **Listar todos os autores registrados**.
- **Listar autores vivos** em um determinado ano.
- **Listar livros por idioma** (pt, en, es, fr).

# Configuração do application.properties

O projeto está configurado para utilizar variáveis de ambiente para o usuário e senha do banco.
Defina as variaveis no terminal antes de executar:

```
export DB_USERNAME=seu_usuario
export DB_PASSWORD=sua_senha
```
