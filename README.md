# EcoRecicla

Sistema Full Stack para consulta, cadastro e analise de dados sobre geracao de residuos e taxas de reciclagem por municipio.

O projeto foi desenvolvido com Spring Boot no backend, React no frontend e banco H2 em memoria. A carga inicial de dados e feita por CSV usando OpenCSV.

## Tecnologias

- Java 17
- Spring Boot
- Spring Data JPA
- H2 Database
- OpenCSV
- React
- Vite
- Lucide React

## Como executar

### Backend

```bash
cd backend
mvn spring-boot:run
```

API:

```text
http://localhost:8081
```

H2 Console:

```text
http://localhost:8081/h2-console
```

Dados para acessar o H2:

| Campo | Valor |
| --- | --- |
| JDBC URL | `jdbc:h2:mem:ecorecicla` |
| User Name | `sa` |
| Password | deixar vazio |

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Interface:

```text
http://localhost:5173
```

## Dicionario de Dados

| Campo | Tipo | Descricao |
| --- | --- | --- |
| `id` | Long | Identificador unico gerado automaticamente pelo banco. |
| `municipio` | String | Nome do municipio referente ao registro ambiental. |
| `estado` | String | Sigla da Unidade Federativa, como SP, RJ ou MG. |
| `quantidadeGerada` | Double | Quantidade anual de residuos gerados em toneladas. |
| `taxaReciclagem` | Double | Percentual de residuos reciclados no municipio. |
| `ano` | Integer | Ano de referencia dos dados coletados. |

## Mapeamento de Rotas

| Metodo | Rota | Descricao | Status esperado |
| --- | --- | --- | --- |
| GET | `/api/registros` | Lista todos os registros. | 200 OK |
| GET | `/api/registros/{id}` | Busca um registro pelo ID. | 200 OK ou 404 Not Found |
| GET | `/api/registros/estado/{estado}` | Lista registros filtrados por estado. | 200 OK |
| GET | `/api/registros/abaixo-meta?meta=30` | Lista municipios com taxa abaixo da meta informada. | 200 OK |
| GET | `/api/registros/acima-taxa?taxa=30` | Lista municipios com taxa acima do percentual informado. | 200 OK |
| POST | `/api/registros` | Cadastra um novo registro. | 201 Created |
| PUT | `/api/registros/{id}` | Atualiza um registro existente. | 200 OK ou 404 Not Found |
| DELETE | `/api/registros/{id}` | Exclui um registro. | 204 No Content ou 404 Not Found |
| POST | `/api/registros/carga-csv` | Executa a carga de dados do CSV. | 201 Created |

## Carga de Dados CSV

O arquivo de entrada fica em:

```text
backend/src/main/resources/dados/residuos.csv
```

Ao iniciar a aplicacao, a classe `DataLoader` chama o metodo `carregarCsvInicial()` do service. Esse metodo usa a biblioteca OpenCSV para ler as linhas do arquivo e salvar os registros no banco H2.

## Justificativa Tecnica: uso do Optional

O projeto usa `Optional<RegistroResiduo>` nos metodos de busca e atualizacao por ID. Isso evita acessar diretamente um objeto que pode nao existir no banco, reduzindo o risco de `NullPointerException`.

No controller, o `Optional` permite retornar respostas HTTP adequadas:

- Se o registro existe, retorna `200 OK`.
- Se o registro nao existe, retorna `404 Not Found`.

Exemplo usado no controller:

```java
return service.buscarPorId(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
```

## Separacao de Camadas

| Camada | Pasta | Responsabilidade |
| --- | --- | --- |
| Model | `model` | Define a entidade `RegistroResiduo` com `@Entity`. |
| Repository | `repository` | Acessa o banco usando `JpaRepository` e metodos customizados. |
| Service | `service` | Centraliza regras de negocio, CRUD e leitura do CSV. |
| Controller | `controller` | Expoe os endpoints REST com `ResponseEntity`. |
| Config | `config` | Executa a carga inicial de dados ao iniciar o sistema. |

## Anotacoes e Injecao de Dependencia

O projeto utiliza as anotacoes do Spring Framework para organizar e conectar as camadas. Cada anotacao tem uma responsabilidade especifica:

### `@Entity`

Indica que a classe `RegistroResiduo` e uma entidade JPA, ou seja, representa uma tabela no banco de dados. O Spring cria a tabela automaticamente com base nos atributos da classe.

```java
@Entity
public class RegistroResiduo { ... }
```

### `@Repository`

Marca a interface `RegistroResiduoRepository` como um componente de acesso a dados. Alem de habilitar o bean do Spring, essa anotacao faz com que excecoes de persistencia sejam traduzidas para o padrao do Spring.

```java
@Repository
public interface RegistroResiduoRepository extends JpaRepository<RegistroResiduo, Long> { ... }
```

### `@Service`

Marca a classe `RegistroResiduoService` como um servico de negocio. Deixa claro que aquela classe contem a logica da aplicacao e nao acesso direto ao banco nem endpoints HTTP.

```java
@Service
public class RegistroResiduoService { ... }
```

### `@RestController`

Combina `@Controller` e `@ResponseBody`. Indica que a classe `RegistroResiduoController` recebe requisicoes HTTP e retorna os dados diretamente no corpo da resposta (normalmente em JSON), sem precisar de paginas HTML.

```java
@RestController
@RequestMapping("/api/registros")
public class RegistroResiduoController { ... }
```

### `@Autowired`

Realiza a **injecao de dependencia**: o Spring detecta qual objeto deve ser passado para o construtor e o injeta automaticamente. Isso evita criar instancias manualmente com `new` e permite que as camadas sejam testadas de forma independente.

```java
@Autowired
public RegistroResiduoService(RegistroResiduoRepository repository) {
    this.repository = repository;
}
```

No projeto, `@Autowired` e usado nos construtores do `Service`, do `Controller` e do `DataLoader`, conectando as camadas de forma automatica pelo Spring.

## Prints para Entrega

Adicionar nesta secao os prints antes da entrega final:

- Tela do dashboard React em `http://localhost:5173`.
- Cadastro de um novo registro pelo formulario.
- Edicao de um registro pelo botao de lapis na tabela.
- Exclusao de um registro pelo botao de lixeira na tabela.
- Consulta `GET /api/registros` no Postman ou Insomnia.
- Consulta `GET /api/registros/9999` mostrando `404 Not Found`.
- H2 Console exibindo a tabela `REGISTRO_RESIDUO`.

## Roteiro de Apresentacao

1. Explicar a estrutura de pastas do backend e as anotacoes `@Entity`, `@Repository`, `@Service`, `@RestController` e `@Autowired`.
2. Mostrar a carga automatica do CSV no metodo `carregarCsvInicial()`.
3. Abrir o frontend, cadastrar um novo registro e atualizar a tabela.
4. Abrir o H2 Console e validar que o registro foi persistido.
5. No Postman ou navegador, acessar `/api/registros/9999` para demonstrar o retorno `404 Not Found`.
