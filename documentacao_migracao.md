# Documentação de Migração e Contexto

Este documento resume o trabalho realizado para a separação do serviço
monolítico em microsserviços e detalha os próximos passos técnicos necessários
após a criação dos novos repositórios.

## 1. Contexto e Objetivo

O objetivo é dividir o atual monólito `service-route` em três serviços distintos
para melhorar a arquitetura e desacoplamento:

1. **Route Service** (Existente): Foca apenas no planejamento e cadastro de
   rotas.
2. **Trip Service** (Novo): Gerencia a execução de viagens, visitas e
   monitoramento.
3. **Alert Service** (Novo): Centraliza a gestão de alertas.

## 2. O Que Já Foi Feito

- **Planejamento**: Definição da divisão de componentes e tabelas
  (`planejamento.md`).
- **Design**: Diagramas de componentes de cada servoço já foram criados
  (`*-service-component.txt`).
- **Banco de Dados**: Scripts SQL já criados (`route-service-db.sql`,
  `trip-service-db.sql`, `alert-service-db.sql`).
- **Refatoração Preparatória (Decoupling)**:
  - Criação de **Gateways** para isolar chamadas entre domínios.
  - `RouteGateway`: Abstrai o acesso a dados de Rota/Waypoint. O `ViagemService`
    e `VisitasService` agora dependem dessa interface, não mais dos repositórios
    de Rota.
  - `AlertGateway`: Abstrai o envio de alertas. O `VisitasMonitorService`
    depende dessa interface.
  - _Estado Atual_: As implementações atuais (`RouteGatewayImpl`,
    `AlertGatewayImpl`) ainda fazem chamadas locais. Isso facilita a migração,
    pois o contrato já está definido.

## 3. Próximos Passos (Pós-Criação dos Repositórios)

Ao criar os novos projetos Java (Spring Boot) para **Trip Service** e **Alert
Service**, siga este guia:

### A. Trip Service (Novo Repositório)

1. **Copiar Arquivos**:
   - **Model**: `Viagem`, `Visitas`.
   - **Repository**: `ViagemRepository`, `VisitasRepository`.
   - **DTOs**: Todos os DTOs usados por Viagem/Visitas.
   - **Controller**: `ViagemController`, `VisitasController`,
     `RelatorioController`.
   - **Service**: `ViagemService`, `VisitasService`, `VisitasMonitorService`,
     `RelatorioService`.
   - **Integration**: `RouteGateway` (interface), `AlertGateway` (interface).
2. **Ajustes Críticos**:
   - **Implementar RouteGateway Remoto**: Exclua a `RouteGatewayImpl` atual.
     Crie uma nova implementação que use **Feign Client** para chamar a API do
     _Route Service_ (`GET /rotas/{id}`, `GET /rotas/{id}/waypoints`).
   - **Implementar AlertGateway Remoto**: Exclua a `AlertGatewayImpl` atual.
     Crie uma implementação que envie um POST para o _Alert Service_ ou publique
     uma mensagem no RabbitMQ/Kafka.
3. **Configuração**:
   - Adicionar dependência `spring-cloud-starter-openfeign`.
   - Configurar URLs dos outros serviços no `application.properties`.

### B. Alert Service (Novo Repositório)

1. **Copiar Arquivos**:
   - **Model**: `Alertas`, Enum `AlertaTipo`.
   - **Repository**: `AlertasRepository`.
   - **Service**: `AlertaService`.
2. **Novas Implementações**:
   - **Controller**: Criar um `AlertaController` com endpoint `POST /alertas`
     para receber notificações do Trip Service.
   - _Opcional_: Se usar mensageria, criar um `AlertConsumer`.

### C. Route Service (Repositório Original)

1. **Limpeza**:
   - Após validar que os novos serviços estão rodando, **exclua** todo o código
     movido (Viagem/Visita/Alerta controllers, services, models, repos).
   - Exclua os Gateways e implementações locais.
   - Mantenha apenas o domínio de Rota, Cliente e Waypoint.

## 4. Configuração de Comunicação Sugerida

### Síncrona (Recomendada para começar)

Utilize **Spring Cloud OpenFeign** no Trip Service para consultar dados do Route
Service.

Exemplo `RouteClient`:

```java
@FeignClient(name = "route-service", url = "${app.services.route.url}")
public interface RouteClient {
    @GetMapping("/rotas/{id}")
    RotaDTO getRota(@PathVariable("id") UUID id);
}
```

### Assíncrona (Para Alertas)

Para envio de alertas, recomenda-se uso de fila (RabbitMQ) para evitar que o
monitoramento trave caso o Alert Service esteja fora do ar.

---

**Nota**: Lembre-se de rodar os scripts SQL correspondentes em cada banco de
dados novo antes de iniciar as aplicações.
