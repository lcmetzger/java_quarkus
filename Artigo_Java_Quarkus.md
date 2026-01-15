# Como gerar uma API Java com Quarkus para hospedagem em nuvem

## Visão geral
Durante meus estudos do meu MBA de Inteligência Artificial, resolvi fazer um projeto usando Java e Quarkus para relembrar a linguagem de programação e, principalmente, por curiosidade de desenvolver uma API em Java com Quarkus para executar em nuvem. Este projeto serviu como base prática para entender uma API REST em Java com Quarkus, usando RESTEasy Reactive, Hibernate ORM com Panache, validação de dados e banco H2 em memória. A aplicação expõe endpoints de CRUD de produtos, relatórios e downloads, utiliza nível 3 de RESTful (HATEOAS) e foi preparada para empacotamento em contêiner e execução em ambientes de nuvem.

O foco deste artigo é explicar, com base no projeto, como gerar uma API com Quarkus e quais passos são essenciais para publicar na nuvem com eficiência e boa performance.

## Estrutura básica da API
O projeto segue uma organização simples:
- Camada de modelo (`Produto`) com validações e anotações JPA.
- Repositório com Panache para consultas e contagens.
- Serviço para orquestrar a lógica de negócio.
- Recursos REST para expor endpoints e aplicar HATEOAS.

Exemplo de entidade `Produto` com validações:
```java
@Entity
@Table(name = "produtos")
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotNull(message = "Preço é obrigatório")
    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;
}
```

Os endpoints principais estão em:
- `ProdutoResource` para CRUD e busca paginada.
- `RelatorioResource` para relatórios agregados.
- `DownloadResource` para exportação de arquivos.

Exemplo de endpoint REST com HATEOAS e paginação:
```java
@GET
public Response listarTodos(
        @QueryParam("page") @DefaultValue("0") int page,
        @QueryParam("size") @DefaultValue("10") int size) {
    Page panachePage = Page.of(page, size);
    List<Produto> produtos = produtoService.listarTodos(panachePage);
    long total = produtoService.countTodos();
    PageInfo pageInfo = new PageInfo(page, size, total);
    PagedResponse<Produto> pagedResponse = new PagedResponse<>(produtos, pageInfo);
    pagedResponse.addLink(uriInfo.getBaseUri() + "api/produtos", "create", "POST", MediaType.APPLICATION_JSON);
    return Response.ok(pagedResponse).build();
}
```

## Configuração do Quarkus
O arquivo `application.properties` configura o banco H2, o Hibernate e a porta HTTP. Essa configuração permite rodar rapidamente em desenvolvimento e também serve como base para ambientes de nuvem com override por variáveis de ambiente.

Exemplo de configuração básica:
```properties
quarkus.datasource.db-kind=h2
quarkus.datasource.jdbc.url=jdbc:h2:mem:produtosdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.http.port=8888
```

Na inicialização da API, alguns dados são populados automaticamente para facilitar os testes. Este exemplo usa banco de dados em memória, portanto qualquer dado inserido será perdido na próxima inicialização.

No `pom.xml`, as dependências essenciais incluem:
- `quarkus-rest` e `quarkus-rest-jackson` para APIs REST.
- `quarkus-hibernate-orm-panache` para persistência.
- `quarkus-jdbc-h2` para o banco H2.
- `quarkus-hibernate-validator` para validação.

## Gerando a API
1. Compile e execute localmente:
   - `mvn quarkus:dev` para desenvolvimento com hot reload.
   - `mvn clean package` para gerar o artefato final.
2. A aplicação inicia na porta `8888` conforme configurado.
3. Teste os endpoints com `curl` ou Postman, validando paginação e HATEOAS. O arquivo `Postman_Collection.json` pode ser importado no Postman para facilitar os testes.

## Containerização para nuvem
O `Dockerfile` usa build multi-stage e gera um executável nativo com Mandrel (GraalVM). Isso elimina a necessidade de JVM em tempo de execução e reduz o consumo de memória.

Exemplo de multi-stage build para gerar binário nativo:
```dockerfile
FROM quay.io/quarkus/ubi-quarkus-mandrel-builder-image:jdk-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -Pnative -DskipTests

FROM quay.io/quarkus/quarkus-micro-image:2.0
WORKDIR /work
COPY --from=build /build/target/*-runner /work/application
ENTRYPOINT ["/work/application", "-Dquarkus.http.host=0.0.0.0"]
```

O `docker-compose.yml` facilita a execução local de forma equivalente ao ambiente de nuvem.

## Como reduzir a imagem Docker para executar em nuvem
Este projeto aplica uma estratégia de redução baseada em build nativo e imagem de runtime mínima:
1. **Compilação nativa**: o Quarkus gera um binário nativo, removendo a JVM do contêiner.
2. **Build multi-stage**: a compilação ocorre em uma imagem de build, e apenas o binário final é copiado para a imagem de runtime.
3. **Imagem micro de execução**: o runtime usa `quay.io/quarkus/quarkus-micro-image`, que é menor e mais segura.
4. **Contexto de build enxuto**: uso de `COPY` direcionado e, quando aplicado, `.dockerignore`.
5. **Flags de otimização**: parâmetros de native-image no `Dockerfile` diminuem tamanho e evitam classes desnecessárias.

Com isso, a imagem final foi reduzida para 124 MB e inicia em menos de 100 ms, o que é ideal para nuvem e escalabilidade. Ainda é possível diminuir mais o tamanho se for usada uma imagem estática.

## Publicação em Kubernetes
O projeto inclui manifests em `kubernetes/`:
- `deployment.yaml` define réplicas, recursos e probes de saúde.
- `service.yaml` (no mesmo arquivo) expõe a aplicação internamente.
- `configmap.yaml` permite sobrescrever configurações do Quarkus.
- `ingress.yaml` disponibiliza acesso externo via ingress.

O script `deploy-k8s.sh` aplica tudo automaticamente, permitindo simular a publicação em nuvem e escalar réplicas.

## Observações
O deploy em cluster Kubernetes não foi testado de forma exaustiva neste projeto. Sinta-se à vontade para ajustar o que for necessário e abrir um Pull Request no meu repositório no GitHub.

## Boas práticas para nuvem
- Defina limites de CPU e memória no deployment.
- Use health checks com endpoints reais.
- Separe configurações por ambiente via variáveis de ambiente ou ConfigMap.
- Prefira compilação nativa quando a prioridade for desempenho e tamanho de imagem.

## Conclusão
O Quarkus permite criar APIs Java modernas e leves, com início rápido e baixo consumo. A combinação de endpoints REST, HATEOAS, persistência com Panache e containerização nativa prepara a aplicação para ambientes de nuvem com alta eficiência. A estratégia de redução de imagem Docker é um ponto central para custos menores e escalabilidade mais rápida.

A compilação pode ser demorada porque o processo nativo envolve compilação ahead-of-time com GraalVM/Mandrel, análise de classes e geração do binário, além do download de dependências e da criação das camadas do contêiner durante o build multi-stage. Esses passos aumentam o tempo, mas entregam runtime mais leve e rápido.
