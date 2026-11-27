# Aula 13 - Computação em Nuvem - Deploy na Railway com Dockerfile

API REST de Produtos em Spring Boot (Java 21), empacotada com um Dockerfile multi-stage e publicada na Railway.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/` | Página inicial da API |
| GET | `/produtos` | Lista todos os produtos |
| GET | `/produtos/{id}` | Busca um produto |
| POST | `/produtos` | Cadastra um produto (o `id` é gerado se não for enviado) |
| PUT | `/produtos/{id}` | Atualiza os campos enviados (`nome`, `quantidade`, `preco`) |
| DELETE | `/produtos/{id}` | Remove um produto |

Exemplo de corpo para o POST:

```json
{ "nome": "Mac M6", "quantidade": 3, "preco": 12000 }
```

Os dados ficam em memória: quando a aplicação reinicia, voltam os 3 produtos iniciais.

## Porta

`application.properties` usa `server.port=${PORT:8081}`: na Railway a porta vem da variável `PORT`; localmente usa 8081.

## Docker

O `Dockerfile` usa multi-stage build: a etapa `build` compila com Maven e a etapa final leva só o JRE e o `app.jar`.

```
docker build -t api-produtos:1.0 .
docker run -d --name api-senai -p 8081:8081 api-produtos:1.0
docker ps
docker stop api-senai
docker rm api-senai
```

## Rodar sem Docker

```
./mvnw spring-boot:run
```
