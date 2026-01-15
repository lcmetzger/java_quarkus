# Exemplo Completo de Aplicação Quarkus

Este é um exemplo completo e funcional de uma aplicação Quarkus que demonstra:
- CRUD completo (Create, Read, Update, Delete)
- Múltiplos endpoints REST
- Endpoints de relatórios
- Endpoints de download de arquivos
- Validação de dados
- Persistência com Hibernate ORM e Panache
- Banco de dados H2 em memória

Para maiores detalhes, veja o artigo em [Artigo_Java_Quarkus.md](Artigo_Java_Quarkus.md).

## Tecnologias Utilizadas

- **Quarkus**
- **RESTEasy Reactive** (REST API)
- **Hibernate ORM com Panache** (Persistência)
- **H2 Database** (Banco de dados em memória)
- **Bean Validation** (Validação de dados)
- **Jackson** (Serialização JSON)

## Estrutura do Projeto

```
src/main/java/br/com/exemplo/
├── model/
│   └── Produto.java          # Entidade JPA
├── repository/
│   └── ProdutoRepository.java # Repositório Panache
├── service/
│   └── ProdutoService.java   # Lógica de negócio
├── resource/
│   ├── ProdutoResource.java   # Endpoints CRUD
│   ├── RelatorioResource.java # Endpoints de relatórios
│   └── DownloadResource.java # Endpoints de download
└── config/
    └── DataInitializer.java   # Inicialização de dados
```

## Como Executar

### Pré-requisitos
- Java 17 ou superior
- Maven 3.8+ instalado

### Executar a aplicação

```bash
# Modo desenvolvimento (com hot reload)
./mvnw quarkus:dev

# Ou se tiver Maven instalado globalmente
mvn quarkus:dev
```

A aplicação estará disponível em: `http://localhost:8888`

## Endpoints Disponíveis

### CRUD de Produtos

#### 1. GET - Listar todos os produtos (com paginação e HATEOAS)
```
GET http://localhost:8888/api/produtos?page=0&size=10
```

**Parâmetros de Query:**
- `page` (opcional, padrão: 0): Número da página (começa em 0)
- `size` (opcional, padrão: 10): Tamanho da página

**Resposta (RESTful Nível 3 - HATEOAS):**
```json
{
  "content": [...],
  "page": {
    "number": 0,
    "size": 10,
    "totalElements": 7,
    "totalPages": 1,
    "first": true,
    "last": true,
    "hasNext": false,
    "hasPrevious": false
  },
  "links": [
    {"href": "http://localhost:8888/api/produtos?page=0&size=10", "rel": "self", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos?page=0&size=10", "rel": "first", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos", "rel": "create", "method": "POST", "type": "application/json"}
  ]
}
```

#### 2. GET - Buscar produto por ID (com HATEOAS)
```
GET http://localhost:8888/api/produtos/{id}
```
Exemplo: `GET http://localhost:8888/api/produtos/1`

**Resposta (RESTful Nível 3 - HATEOAS):**
```json
{
  "data": {
    "id": 1,
    "nome": "Notebook Dell",
    ...
  },
  "links": [
    {"href": "http://localhost:8888/api/produtos/1", "rel": "self", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos", "rel": "collection", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos/1", "rel": "update", "method": "PUT", "type": "application/json"},
    {"href": "http://localhost:8888/api/produtos/1", "rel": "delete", "method": "DELETE"}
  ]
}
```

#### 3. GET - Buscar produtos por categoria (com paginação e HATEOAS)
```
GET http://localhost:8888/api/produtos/categoria/{categoria}?page=0&size=10
```
Exemplo: `GET http://localhost:8888/api/produtos/categoria/Periféricos?page=0&size=10`

**Parâmetros de Query:**
- `page` (opcional, padrão: 0): Número da página
- `size` (opcional, padrão: 10): Tamanho da página

#### 4. GET - Buscar produtos por nome (com paginação e HATEOAS)
```
GET http://localhost:8888/api/produtos/buscar?nome={nome}&page=0&size=10
```
Exemplo: `GET http://localhost:8888/api/produtos/buscar?nome=Mouse&page=0&size=10`

**Parâmetros de Query:**
- `nome` (obrigatório): Nome do produto a buscar
- `page` (opcional, padrão: 0): Número da página
- `size` (opcional, padrão: 10): Tamanho da página

#### 5. POST - Criar novo produto (com HATEOAS)
```
POST http://localhost:8888/api/produtos
Content-Type: application/json

{
  "nome": "Novo Produto",
  "descricao": "Descrição do produto",
  "preco": 199.90,
  "quantidadeEstoque": 50,
  "categoria": "Eletrônicos"
}
```

**Resposta (RESTful Nível 3 - HATEOAS):**
```json
{
  "data": {
    "id": 8,
    "nome": "Novo Produto",
    ...
  },
  "links": [
    {"href": "http://localhost:8888/api/produtos/8", "rel": "self", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos", "rel": "collection", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos/8", "rel": "update", "method": "PUT", "type": "application/json"},
    {"href": "http://localhost:8888/api/produtos/8", "rel": "delete", "method": "DELETE"}
  ]
}
```

#### 6. PUT - Atualizar produto (com HATEOAS)
```
PUT http://localhost:8888/api/produtos/{id}
Content-Type: application/json

{
  "nome": "Produto Atualizado",
  "descricao": "Nova descrição",
  "preco": 299.90,
  "quantidadeEstoque": 30,
  "categoria": "Eletrônicos"
}
```

#### 7. DELETE - Deletar produto (com HATEOAS)
```
DELETE http://localhost:8888/api/produtos/{id}
```

### Endpoints de Relatórios

#### 8. GET - Relatório geral (com HATEOAS)
```
GET http://localhost:8888/api/relatorios/geral
```
Retorna estatísticas completas: total de produtos, valor total do estoque, produtos por categoria, etc.

**Resposta inclui links HATEOAS para:**
- `self`: Link para o próprio relatório
- `estoque-baixo`: Link para relatório de estoque baixo
- `produtos`: Link para lista de produtos

#### 9. GET - Relatório de estoque baixo (com HATEOAS)
```
GET http://localhost:8888/api/relatorios/estoque-baixo?limite=10
```
Retorna produtos com estoque igual ou menor que o limite especificado (padrão: 10).

#### 10. GET - Relatório por categoria (com HATEOAS)
```
GET http://localhost:8888/api/relatorios/categoria/{categoria}
```
Exemplo: `GET http://localhost:8888/api/relatorios/categoria/Periféricos`

### Endpoints de Download

#### 11. GET - Download CSV de produtos
```
GET http://localhost:8888/api/download/produtos-csv
```
Faz download de um arquivo CSV com todos os produtos.

#### 12. GET - Download TXT de produtos
```
GET http://localhost:8888/api/download/produtos-txt
```
Faz download de um arquivo TXT formatado com todos os produtos.

#### 13. GET - Download exemplo JSON
```
GET http://localhost:8888/api/download/exemplo-json
```
Faz download de um arquivo JSON de exemplo.

## Exemplos de Uso no Postman

### Coleção Postman

Você pode importar os seguintes exemplos no Postman:

#### Criar Produto (POST)
- **URL**: `http://localhost:8888/api/produtos`
- **Method**: POST
- **Headers**: 
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "nome": "Smartphone Samsung",
  "descricao": "Smartphone Samsung Galaxy S23",
  "preco": 3499.90,
  "quantidadeEstoque": 25,
  "categoria": "Eletrônicos"
}
```

#### Listar Todos (GET) - Com Paginação
- **URL**: `http://localhost:8888/api/produtos?page=0&size=10`
- **Method**: GET
- **Query Params**: 
  - `page=0` (número da página, começa em 0)
  - `size=10` (tamanho da página)

#### Buscar por ID (GET)
- **URL**: `http://localhost:8888/api/produtos/1`
- **Method**: GET

#### Atualizar Produto (PUT)
- **URL**: `http://localhost:8888/api/produtos/1`
- **Method**: PUT
- **Headers**: 
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "nome": "Smartphone Samsung Atualizado",
  "descricao": "Smartphone Samsung Galaxy S23 Ultra",
  "preco": 3999.90,
  "quantidadeEstoque": 20,
  "categoria": "Eletrônicos"
}
```

#### Deletar Produto (DELETE)
- **URL**: `http://localhost:8888/api/produtos/1`
- **Method**: DELETE

#### Relatório Geral (GET)
- **URL**: `http://localhost:8888/api/relatorios/geral`
- **Method**: GET

#### Download CSV (GET)
- **URL**: `http://localhost:8888/api/download/produtos-csv`
- **Method**: GET
- **Send and Download**: O Postman automaticamente fará o download do arquivo

## Dados Iniciais

A aplicação cria automaticamente 7 produtos de exemplo ao iniciar:
- Notebook Dell
- Mouse Logitech
- Teclado Mecânico
- Monitor LG 27"
- Webcam HD
- SSD 1TB
- Memória RAM 16GB

## Validações

A aplicação valida automaticamente:
- Nome: obrigatório, não pode estar vazio
- Preço: obrigatório, deve ser maior que 0.01
- Quantidade em Estoque: obrigatória

## Banco de Dados

O projeto usa H2 Database em memória. Os dados são perdidos quando a aplicação é encerrada.

Para visualizar o banco durante a execução, acesse:
- Console H2: `http://localhost:8080/h2-console` (se habilitado)
- JDBC URL: `jdbc:h2:mem:produtosdb`
- Usuário: `sa`
- Senha: (vazia)

## Compilar e Executar

```bash
# Compilar
mvn clean package

# Executar JAR gerado
java -jar target/quarkus-app/quarkus-run.jar
```

## Docker

### Pré-requisitos
- Docker instalado
- Docker Compose instalado (opcional, mas recomendado)

### 1. Build da Imagem Docker

```bash
# Build da imagem
docker build -t quarkus-exemplo1:latest .

# Verificar se a imagem foi criada
docker images | grep quarkus-exemplo1
```

**Ou use o script automatizado:**
```bash
./build-docker.sh
```

### 2. Executar Container Docker

```bash
# Executar container
docker run -d \
  --name quarkus-api \
  -p 8888:8888 \
  -e JAVA_OPTS="-Djava.util.logging.manager=org.jboss.logmanager.LogManager -Dnet.bytebuddy.experimental=true" \
  quarkus-exemplo1:latest

# Verificar logs
docker logs -f quarkus-api

# Parar container
docker stop quarkus-api

# Remover container
docker rm quarkus-api
```

### 3. Usando Docker Compose (Recomendado)

```bash
# Subir a aplicação
docker-compose up -d

# Ver logs
docker-compose logs -f

# Parar a aplicação
docker-compose down

# Rebuild e subir
docker-compose up -d --build
```

A aplicação estará disponível em: `http://localhost:8888`

### 4. Testar a API

```bash
# Testar endpoint
curl http://localhost:8888/api/produtos?page=0&size=5

# Verificar saúde
curl http://localhost:8888/api/produtos/1
```

## Build Docker - Ultra-Minimal

Este projeto usa build nativo ultra-minimal para produzir a menor imagem Docker possível.

### 📊 Características da Imagem

| Característica | Valor |
|----------------|-------|
| **Tamanho** | ~30-50 MB |
| **Tempo de Build** | 10-20 minutos |
| **Tempo de Inicialização** | <100ms |
| **Tipo** | Build Nativo (sem JVM) |
| **Base** | Distroless Static (sem libc, sem shell) |

### 🎯 Vantagens

- ✅ Imagem muito pequena (~30-50 MB) - menor possível
- ✅ Inicialização ultra-rápida (<100ms)
- ✅ Menor uso de memória
- ✅ Máxima segurança (distroless static - sem libc, sem shell)
- ✅ Não precisa de JVM

### ⚠️ Desvantagens

- ⚠️ Build muito mais lento (10-20 minutos)
- ⚠️ Requer mais memória durante build (4GB+)
- ⚠️ Algumas limitações de reflexão
- ⚠️ Build deve ser feito em container (não local)
- ⚠️ Pode ter problemas com algumas bibliotecas que dependem de libc

### 🚀 Como Usar

#### Build da Imagem

```bash
./build-docker.sh
```

Ou diretamente com Docker:

```bash
docker build -t quarkus-exemplo1:latest .
```

#### Executar

```bash
docker run -d --name quarkus-api -p 8888:8888 quarkus-exemplo1:latest
```

Ou com docker-compose (recomendado):

```bash
docker-compose up -d
```

### 🔍 Verificar Tamanho da Imagem

```bash
docker images quarkus-exemplo1
```

### 🔧 Otimizações Aplicadas

As seguintes otimizações foram aplicadas para reduzir o tamanho da imagem:

1. **Multi-stage Build:** Build com Maven separado do build nativo
2. **Cache de Layers Maven:** Dependências baixadas em layer separada
3. **.dockerignore:** Reduz contexto de build excluindo arquivos desnecessários
4. **Otimização de COPY:** Usa `--chown` para evitar layers extras
5. **Limpeza de Cache:** Remove caches do sistema após instalação
6. **Build Nativo Otimizado:** Flag `--gc=G1` para menor tamanho
7. **Distroless Static:** Usa distroless static (sem libc, sem shell)
8. **Propriedades Maven:** Configurações no `pom.xml` para builds menores
9. **Maven 3.9.6:** Instalação manual da versão mais recente

### ⚙️ Configurações Adicionais

#### Para Build Nativo Local (opcional)

Se quiser fazer build nativo localmente antes do Docker:

```bash
mvn clean package -DskipTests -Pnative
```

Isso requer GraalVM instalado localmente. Para produção, recomenda-se usar o Dockerfile que faz tudo no container.

### 📝 Notas Importantes

- **Build Nativo:** Primeira build pode demorar muito (10-20 min), builds subsequentes são mais rápidos (cache)
- **Distroless Static:** Não tem shell, então debug é mais difícil. Aplicação inicia muito rápido (<100ms)
- **Memória:** Requer pelo menos 4GB de RAM disponível durante o build
- **.dockerignore:** Criado para reduzir o contexto de build, acelerando builds e reduzindo tamanho
- **Cache Maven:** Dependências são baixadas em layer separada para melhor cache do Docker
- **Healthcheck:** Removido do docker-compose.yml pois distroless static não tem wget/curl

## Kubernetes

### Pré-requisitos
- Kubernetes cluster local configurado (Minikube ou Kind)
- kubectl instalado e configurado

### 1. Preparar a Imagem para Kubernetes

```bash
# Configurar Docker para usar Minikube
eval $(minikube docker-env)

# Build da imagem no ambiente Minikube
docker build -t quarkus-exemplo1:latest .

# Verificar
docker images | grep quarkus-exemplo1
```

### 2. Aplicar Configurações Kubernetes

```bash
# Aplicar ConfigMap (opcional, se quiser sobrescrever configurações)
kubectl apply -f kubernetes/configmap.yaml

# Aplicar Deployment e Service
kubectl apply -f kubernetes/deployment.yaml

# Verificar pods
kubectl get pods -l app=quarkus-exemplo1

# Verificar serviços
kubectl get svc quarkus-exemplo1-service

# Ver logs
kubectl logs -f deployment/quarkus-exemplo1
```

**Ou use o script automatizado:**
```bash
./deploy-k8s.sh
```

### 3. Acessar a Aplicação

```bash
# Criar port forward
kubectl port-forward svc/quarkus-exemplo1-service 8888:80

# Acessar em outro terminal
curl http://localhost:8888/api/produtos?page=0&size=5
```

### 4. Escalar a Aplicação

```bash
# Escalar para 3 réplicas
kubectl scale deployment quarkus-exemplo1 --replicas=3

# Verificar pods
kubectl get pods -l app=quarkus-exemplo1

# Verificar distribuição de requisições
kubectl get endpoints quarkus-exemplo1-service
```

### 5. Atualizar a Aplicação (Rolling Update)

```bash
# Atualizar imagem
docker build -t quarkus-exemplo1:v1.1.0 .
kubectl set image deployment/quarkus-exemplo1 quarkus-api=quarkus-exemplo1:v1.1.0

# Verificar rollout
kubectl rollout status deployment/quarkus-exemplo1

# Reverter se necessário
kubectl rollout undo deployment/quarkus-exemplo1
```

### 6. Monitoramento e Debug

```bash
# Descrever deployment
kubectl describe deployment quarkus-exemplo1

# Descrever pod
kubectl describe pod <pod-name>

# Executar comando no pod
kubectl exec -it <pod-name> -- /bin/sh

# Ver eventos
kubectl get events --sort-by='.lastTimestamp'
```

## Configurações Avançadas

### Variáveis de Ambiente no Kubernetes

Edite o `deployment.yaml` para adicionar variáveis:

```yaml
env:
- name: QUARKUS_HTTP_PORT
  value: "8888"
- name: QUARKUS_DATASOURCE_JDBC_URL
  value: "jdbc:h2:mem:produtosdb"
```

### Health Checks

A aplicação já inclui health checks configurados:
- **Liveness Probe**: Verifica se a aplicação está viva
- **Readiness Probe**: Verifica se a aplicação está pronta para receber tráfego

## Comandos Úteis

### Docker

```bash
# Ver containers rodando
docker ps

# Ver todos os containers
docker ps -a

# Ver logs
docker logs quarkus-api

# Entrar no container
docker exec -it quarkus-api sh

# Remover tudo
docker stop quarkus-api && docker rm quarkus-api
docker rmi quarkus-exemplo1:latest
```

### Kubernetes

```bash
# Listar recursos
kubectl get all -l app=quarkus-exemplo1

# Deletar tudo
kubectl delete -f kubernetes/deployment.yaml
kubectl delete -f kubernetes/configmap.yaml

# Ver logs de todos os pods
kubectl logs -l app=quarkus-exemplo1 --tail=100

# Ver recursos e uso
kubectl top pods -l app=quarkus-exemplo1
```

## Notas Importantes sobre Docker e Kubernetes

1. **Banco de Dados**: A aplicação usa H2 em memória. Os dados são perdidos quando o container é encerrado.

2. **Porta**: A aplicação está configurada para porta 8888. Ajuste conforme necessário.

3. **Recursos**: Ajuste `requests` e `limits` no deployment.yaml conforme suas necessidades.

4. **Replicas**: O deployment está configurado com 2 réplicas. Ajuste conforme necessário.

5. **Health Checks**: Os probes estão configurados para verificar o endpoint `/api/produtos`. Ajuste se necessário.

## Troubleshooting Docker e Kubernetes

### Container não inicia

```bash
# Ver logs detalhados
docker logs quarkus-api

# Verificar se a porta está livre
lsof -i :8888
```

### Pod não fica Ready no Kubernetes

```bash
# Verificar eventos
kubectl describe pod <pod-name>

# Ver logs
kubectl logs <pod-name>

# Verificar se o endpoint responde
kubectl exec <pod-name> -- wget -qO- http://localhost:8888/api/produtos?page=0&size=1
```

### Problemas de memória

Ajuste os recursos no `deployment.yaml`:
```yaml
resources:
  requests:
    memory: "512Mi"  # Aumentar se necessário
  limits:
    memory: "1Gi"   # Aumentar se necessário
```

## Testes

```bash
# Executar testes
mvn test
```

## Recursos Adicionais

- **Swagger UI**: Disponível em `http://localhost:8080/q/swagger-ui` (se adicionar a dependência)
- **Health Check**: Disponível em `http://localhost:8080/q/health` (se adicionar a dependência)

## Estrutura de Resposta JSON

### Produto
```json
{
  "id": 1,
  "nome": "Notebook Dell",
  "descricao": "Notebook Dell Inspiron 15 com 8GB RAM",
  "preco": 3299.90,
  "quantidadeEstoque": 15,
  "categoria": "Eletrônicos",
  "dataCriacao": "2024-01-01T10:00:00",
  "dataAtualizacao": "2024-01-01T10:00:00"
}
```

### Relatório Geral
```json
{
  "totalProdutos": 7,
  "valorTotalEstoque": 12345.67,
  "totalItensEstoque": 175,
  "produtosPorCategoria": {
    "Eletrônicos": 1,
    "Periféricos": 3,
    "Monitores": 1,
    "Armazenamento": 1,
    "Componentes": 1
  },
  "produtos": [...]
}
```

## RESTful Nível 3 (HATEOAS)

A API implementa **RESTful Nível 3 (HATEOAS - Hypermedia as the Engine of Application State)**, onde todas as respostas incluem links para recursos relacionados, permitindo que o cliente navegue pela API sem conhecimento prévio das URLs.

### Exemplo de Resposta com HATEOAS:

```json
{
  "data": {
    "id": 1,
    "nome": "Notebook Dell",
    ...
  },
  "links": [
    {"href": "http://localhost:8888/api/produtos/1", "rel": "self", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos", "rel": "collection", "method": "GET"},
    {"href": "http://localhost:8888/api/produtos/1", "rel": "update", "method": "PUT", "type": "application/json"},
    {"href": "http://localhost:8888/api/produtos/1", "rel": "delete", "method": "DELETE"}
  ]
}
```

### Tipos de Links:

- `self`: Link para o próprio recurso
- `collection`: Link para a coleção de recursos
- `first`: Primeira página (em respostas paginadas)
- `next`: Próxima página (em respostas paginadas)
- `prev`: Página anterior (em respostas paginadas)
- `last`: Última página (em respostas paginadas)
- `create`: Link para criar novo recurso
- `update`: Link para atualizar o recurso
- `delete`: Link para deletar o recurso

## Paginação

Todos os endpoints de listagem suportam paginação através dos parâmetros de query:
- `page`: Número da página (começa em 0, padrão: 0)
- `size`: Tamanho da página (padrão: 10)

### Exemplo de Resposta Paginada:

```json
{
  "content": [...],
  "page": {
    "number": 0,
    "size": 10,
    "totalElements": 25,
    "totalPages": 3,
    "first": true,
    "last": false,
    "hasNext": true,
    "hasPrevious": false
  },
  "links": [
    {"href": "...", "rel": "self", "method": "GET"},
    {"href": "...", "rel": "first", "method": "GET"},
    {"href": "...", "rel": "next", "method": "GET"},
    {"href": "...", "rel": "last", "method": "GET"}
  ]
}
```

## Observações

- Todos os endpoints retornam JSON, exceto os de download que retornam arquivos
- A aplicação usa validação Bean Validation
- As datas são automaticamente gerenciadas (criação e atualização)
- O banco de dados é recriado a cada inicialização (drop-and-create)
- **API implementa RESTful Nível 3 (HATEOAS)** com links em todas as respostas
- **Paginação** disponível em todos os endpoints de listagem