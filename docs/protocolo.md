# Protocolo de Comunicação

## 1. Identificação do projeto

- Instituição de ensino: PUC Goiás
- Curso: Análise e Desenvolvimento de Sistemas
- Disciplina: Projeto Integrador III-A
- Versão do protocolo: 1.0
- Status: MVP integrado, em validação final

## 2. Objetivo

Estabelecer um padrão de comunicação segura entre o cliente e o servidor para permitir a consulta de procedimentos e serviços escolares do Colégio Mater Dei.

## 3. Tecnologias

- Linguagem: Java 21 LTS
- Comunicação: sockets TCP protegidos por TLS
- Interface: linha de comando
- Armazenamento: arquivo CSV no servidor
- Codificação: UTF-8
- Endereço local: 127.0.0.1 (localhost)
- Porta: 5000
- Versionamento: Git e GitHub
- Concorrência: Threads e Semaphore

## 4. Arquitetura

O sistema utiliza uma arquitetura cliente-servidor, com separação de responsabilidades entre seus componentes.

O cliente é responsável por receber comandos do usuário, enviar solicitações e apresentar as respostas.

O servidor é responsável por autenticar os clientes, receber, validar e processar os comandos, consultar os dados e retornar as informações correspondentes.

As regras de negócio e os dados permanecem no servidor, sendo os procedimentos escolares armazenados no arquivo `dados/servicos.csv`.

O servidor utiliza threads individuais para atender conexões simultâneas.

## 5. Comandos disponíveis

| Comando | Descrição | Exemplo |
|---|---|---|
| LISTAR | Listar todos os serviços | LISTAR |
| BUSCAR | Buscar por palavra-chave | BUSCAR matrícula |
| DETALHAR | Consultar um serviço pelo ID | DETALHAR 1 |
| AUTENTICAR | Informar a senha de acesso antes dos demais comandos | AUTENTICAR senha |
| AJUDA | Exibir comandos disponíveis | AJUDA |
| SAIR | Encerrar a conexão | SAIR |

## 6. Formato das solicitações

Cada solicitação é enviada como uma linha de texto, contendo o comando e, quando necessário, seu argumento.

O cliente aguarda o término da resposta antes de enviar uma nova solicitação.

## 7. Formato das respostas

- Primeira linha: OK ou ERRO acompanhado do motivo.
- Linhas intermediárias: informações solicitadas, quando houver.
- Última linha: FIM.

O marcador FIM informa ao cliente que a resposta foi concluída.

Quando uma pesquisa não encontra resultados, o servidor retorna OK e FIM, sem registros intermediários.

## 8. Regras de comunicação

- Utilizar UTF-8 para preservar caracteres especiais e acentos.
- Validar os comandos no servidor.
- Tratar argumentos inválidos.
- Tratar comandos desconhecidos.
- Tratar falhas de conexão.
- Exigir autenticação antes das consultas.
- Para SAIR, enviar OK e FIM antes de fechar a conexão.
- Não disponibilizar dados pessoais de alunos ou responsáveis por meio das consultas.

## 9. Segurança da informação

### 9.1. Comunicação protegida

A comunicação entre cliente e servidor utiliza TLS sobre TCP, proporcionando confidencialidade e integridade dos dados em trânsito.

Foi utilizado um certificado digital autoassinado com chave RSA de 2048 bits, destinado ao ambiente acadêmico local.

O servidor utiliza um keystore e o cliente utiliza um truststore, ambos no formato PKCS12.

### 9.2. Autenticação

Logo após conectar, o cliente envia `AUTENTICAR <senha>` pelo canal TLS.

O servidor responde OK e FIM quando a senha está correta, ou ERRO acesso negado e FIM quando está incorreta.

Após três tentativas inválidas na mesma conexão, o servidor encerra a sessão.

A senha é configurada por meio da variável de ambiente `SENHA_ACESSO`, sem necessidade de incluí-la no código-fonte.

O servidor impede sua inicialização quando a variável está ausente, vazia ou contém apenas espaços.

A comparação das credenciais utiliza `MessageDigest.isEqual`, reduzindo a exposição a diferenças de tempo durante a comparação dos bytes. Esse mecanismo não realiza o hash da senha.

### 9.3. Restrição de acesso à rede

O servidor está vinculado ao endereço 127.0.0.1, restringindo as conexões diretas ao ambiente local.

### 9.4. Timeout de leitura

Foi configurado um timeout de leitura de 60 segundos por conexão.

Quando o tempo de espera pela leitura é excedido, a conexão é encerrada e os recursos correspondentes são liberados.

### 9.5. Limite de conexões simultâneas

O servidor utiliza Semaphore para limitar o atendimento a 20 conexões simultâneas.

Conexões excedentes são recusadas, reduzindo o risco de consumo excessivo de recursos computacionais.

As permissões são liberadas após o encerramento do atendimento.

### 9.6. Proteção de credenciais

Os arquivos PKCS12, as chaves privadas e os arquivos de ambiente são contemplados pelas regras de exclusão do `.gitignore`.

Senhas, credenciais e chaves privadas não devem ser versionadas no GitHub.

### 9.7. Limitações da implementação

O sistema foi desenvolvido como um MVP acadêmico para execução e demonstração em ambiente local.

A autenticação utiliza uma senha compartilhada, com limite de tentativas por conexão, sem gerenciamento individual de usuários.

As medidas implementadas reduzem riscos, mas não representam uma proteção completa contra todos os tipos de ataques.

## 10. Responsabilidades

### Servidor

Responsável: Matheus.

- Receber conexões.
- Processar comandos.
- Validar solicitações.
- Consultar os dados.
- Enviar respostas.
- Implementar a segurança do lado servidor.

### Cliente

Responsável: Antônio.

- Conectar ao servidor.
- Receber comandos do usuário.
- Enviar solicitações.
- Interpretar e apresentar respostas.
- Tratar falhas de comunicação.
- Implementar a segurança do lado cliente.

## 11. Regras de colaboração

- Branch principal: main
- Branch do servidor: feature/servidor
- Branch do cliente: feature/cliente
- Branch de integração: integration/mvp
- Branch de segurança: feature/seguranca-servidor
- Utilizar commits pequenos e descritivos.
- Integrar alterações por Pull Requests.
- Revisar e testar antes de realizar o Merge.
- Preservar o histórico das contribuições.
- Acordar alterações no protocolo entre os desenvolvedores.

A integração da versão funcional foi realizada por meio do Pull Request #2 na branch main.

## 12. Referências

- Projeto Integrador III-A — Aula 01: Apresentação do Projeto.
- Projeto Integrador III-A — Aula 02: Implementação inicial em Java.
- Projeto Integrador III-A — Aula 03: Segurança da Informação.
- Proposta do Projeto Integrador Extensionista — PUC Goiás.