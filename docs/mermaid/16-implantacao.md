flowchart LR
    Usuario(["Usuário da farmácia"])
    Navegador["Navegador web<br/>telas em HTML, CSS e JavaScript, com o token no sessionStorage"]

    subgraph Maquina["Máquina do servidor"]
        direction TB
        App["Aplicação Spring Boot 4.1.2 com Java 25<br/>porta 8080, telas estáticas, API REST e Actuator<br/>executada pelo Maven Wrapper ou pela imagem do Dockerfile"]
        subgraph Compose["Docker Compose"]
            direction TB
            Postgres[("Contêiner PostgreSQL 18")]
            Prometheus["Contêiner Prometheus v3.16.0"]
        end
    end

    subgraph CI["GitHub Actions"]
        direction TB
        Job["Job Backend<br/>Java 25 Temurin e ./mvnw verify com Spotless, Checkstyle, compilação e testes"]
        PostgresCI[("Contêiner PostgreSQL 18 temporário")]
    end

    Usuario --> Navegador
    Navegador -->|"HTTP na porta 8080, JSON e token JWT"| App
    App -->|"JDBC e migrações Flyway"| Postgres
    Prometheus -->|"coleta as métricas a cada 5 s"| App
    Job -->|"testes com banco real"| PostgresCI
