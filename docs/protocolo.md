# Protocolo de Comunicação

## 1. Identificação do projeto

- Instituição de ensino: PUC Goiás
- Curso: Análise e Desenvolvimento de Sistemas
- Disciplina: Projeto Integrador III-A
- Versão do protocolo: 0.1
- Status: especificação inicial do MVP

## 2. Objetivo

Estabelecer um padrão de comunicação entre o cliente e o servidor para permitir o desenvolvimento independente e a integração das aplicações.

## 3. Tecnologias

- Linguagem: Java 21 LTS
- Comunicação inicial: Sockets TCP
- Interface: linha de comando
- Armazenamento: arquivos CSV no servidor
- Codificação: UTF-8
- Endereço de teste local: localhost
- Porta inicial: 5000

## 4. Arquitetura

O cliente será responsável por receber comandos do usuário, enviar solicitações pela rede e apresentar as respostas.

O servidor será responsável por receber, validar e processar os comandos, consultar os dados e retornar as informações correspondentes.

As regras de negócio e os dados ficarão no servidor.

## 5. Comandos disponíveis

| Comando | Descrição | Exemplo |
|---|---|---|
| LISTAR | Listar todos os serviços | LISTAR |
| BUSCAR | Buscar por palavra-chave | BUSCAR matrícula |
| DETALHAR | Consultar um serviço pelo ID | DETALHAR 1 |
| AUTENTICAR | Informar a senha de acesso (obrigatório antes dos demais comandos) | AUTENTICAR senha |
| AJUDA | Exibir comandos disponíveis | AJUDA |
| SAIR | Encerrar a conexão | SAIR |

## 6. Formato das solicitações

Cada solicitação será enviada como uma linha de texto, contendo o comando e, quando necessário, seu argumento.

O cliente deverá aguardar o término da resposta antes de enviar uma nova solicitação.

## 7. Formato das respostas

- Primeira linha: OK ou ERRO acompanhado do motivo.
- Linhas intermediárias: informações solicitadas, quando houver.
- Última linha: FIM.

O marcador FIM informa ao cliente que a resposta foi concluída.

## 8. Regras de comunicação

- Utilizar UTF-8 para preservar caracteres especiais e acentos.
- Validar os comandos no servidor.
- Tratar argumentos inválidos.
- Tratar comandos desconhecidos.
- Tratar falhas de conexão.
- Para SAIR, o servidor deverá enviar a confirmação de encerramento e o marcador FIM antes de fechar a conexão.
- Não transmitir informações pessoais ou sensíveis.

## 9. Segurança da informação

Autenticação: logo após conectar, o cliente deve enviar `AUTENTICAR <senha>`. O servidor responde `OK` + `FIM` se a senha estiver correta, ou `ERRO acesso negado` + `FIM` caso contrário. Após 3 tentativas inválidas, o servidor encerra a conexão. A senha é definida na variável de ambiente `SENHA_ACESSO` do servidor e nunca é versionada.

A comunicação inicial por TCP será utilizada exclusivamente para desenvolvimento e testes controlados, sem informações sensíveis.

A versão final deverá possuir um mecanismo de proteção da comunicação entre cliente e servidor, utilizando recursos de segurança existentes.

A implementação de TLS e os requisitos de autenticação deverão ser definidos em conjunto, considerando as orientações da Aula 03.

Senhas, credenciais e chaves privadas não deverão ser versionadas no GitHub.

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
- Utilizar commits pequenos e descritivos.
- Integrar alterações por Pull Requests.
- Revisar e testar antes de realizar o Merge.
- Alterações neste protocolo deverão ser acordadas entre os desenvolvedores.

## 12. Referências

- Projeto Integrador III-A — Aula 01: Apresentação do Projeto.
- Projeto Integrador III-A — Aula 02: Implementação inicial em Java.
- Proposta do Projeto Integrador Extensionista — PUC Goiás.