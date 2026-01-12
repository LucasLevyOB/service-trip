Planejamento de Separação de Microsserviços O objetivo deste documento é
planejar a extração de dois novos serviços ("Trip Service" e "Alert Service") a
partir do repositório atual ("Route Service"), visando atender a requisitos de
arquitetura e desacoplamento.

Introdução Atualmente, o sistema é um monólito que gerencia Rotas, Viagens e
Alertas no mesmo repositório e banco de dados. A separação visa:

Route Service (Atual): Focar exclusivamente no planejamento e gerenciamento de
rotas e waypoints. Trip Service (Novo): Gerenciar a execução das viagens,
visitas e monitoramento em tempo real. Alert Service (Novo): Centralizar o
recebimento, armazenamento e notificação de alertas. Mudanças Propostas

1. Separação do Banco de Dados Cada serviço terá seu próprio esquema de banco de
   dados. As tabelas atuais serão migradas conforme abaixo:

Route Service DB (Mantém no atual) As tabelas relacionadas à definição estática
da rota permanecem.

cliente rota waypoint rota_waypoint rota_legs Trip Service DB (Novo) Tabelas
relacionadas à execução dinâmica.

viagem visitas Nota: As Foreign Keys (FK) para tabelas do Route Service (ex:
visitas -> rota_waypoint, viagem -> rota) deixarão de existir fisicamente. A
integridade será lógica, armazenando apenas o UUID.

Alert Service DB (Novo) alertas Nota: A FK alertas -> visitas deixará de
existir. O Alerta armazenará o id_visita apenas como referência.

2. Migração de Código (Java) Os arquivos Java serão movidos ou modificados.

Componentes do Route Service (Permanecem) Este serviço manterá a lógica de
criação e otimização de rotas.

Controller: RotaController Service: RotaService, RotaWaypointService,
WaypointService, plannning/* Model: Rota, RotaWaypoint, Waypoint, RotaLeg,
Cliente Repository: RotaRepository, RotaWaypointRepository, WaypointRepository,
ClienteRepository Componentes do Trip Service (Extrair) Controller:
ViagemController, VisitasController, RelatorioController Service: ViagemService
VisitasService VisitasMonitorService (Lógica de monitoramento fica aqui)
RelatorioService Model: Viagem, Visitas Repository: ViagemRepository,
VisitasRepository Componentes do Alert Service (Extrair) Service: AlertaService
Model: Alertas Repository: AlertasRepository Novo Controller: Será necessário
criar um AlertaController (ou listener de fila) para receber solicitações de
criação de alerta vindas do Trip Service. 3. Integração e Comunicação Com a
separação, chamadas de método locais se tornarão chamadas de rede (HTTP Feign ou
Mensageria).

Trip -> Alert Cenário: O VisitasMonitorService detecta um atraso e precisa gerar
um alerta. Mudança: O método alertaService.registrarAtraso(...) será substituído
por uma chamada externa. Proposta: O Trip Service enviará um evento (ex:
VisitaAtrasadaEvent) ou fará uma requisição POST para o Alert Service. Devido à
simplicidade, pode-se iniciar com REST, mas mensageria é recomendada para
desacoplamento. Trip -> Route Cenário: O Trip Service precisa saber os detalhes
do RotaWaypoint para calcular atrasos (ex: etaPrevisto). Mudança: O Trip Service
não pode mais fazer join com rota_waypoint. Proposta: Ao criar a viagem, o Trip
Service busca e armazena os dados necessários da rota (cópia denormalizada). OU
O Trip Service consulta o Route Service via API para obter detalhes do waypoint
quando necessário (pode causar latência no monitoramento). Recomendação:
Armazenar etaPrevisto na tabela visitas ou ter uma tabela espelho de waypoints
no Trip Service, populada na criação da viagem.

Plano de Execução

1. Refatoração Preparatória (Opcional): Desacoplar chamadas diretas via
   interfaces onde possível.
2. Criação dos Projetos: Iniciar repositórios para Trip e Alert Service.
3. Migração de Código: Mover classes Java para os novos projetos.
4. Ajuste de Dependências: Remover imports cruzados e substituir por Clientes
   HTTP/Feign.
5. Migração de Dados: Executar scripts SQL.
6. Testes: Validar fluxos de Criar Rota -> Iniciar Viagem -> Monitorar -> Gerar
   Alerta entre os serviços.
