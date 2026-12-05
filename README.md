# Projeto Integrador III-A

Aplicação cliente-servidor em Java para consulta segura de procedimentos escolares do Colégio Mater Dei.

## 1. Identificação

- Instituição: PUC Goiás
- Curso: Análise e Desenvolvimento de Sistemas
- Disciplina: Projeto Integrador III-A
- Versão: MVP 1.0

## 2. Objetivo

Centralizar informações sobre serviços e procedimentos escolares, permitindo consultas por meio de uma aplicação cliente-servidor com comunicação protegida.

## 3. Tecnologias utilizadas

- Java 21 LTS
- Sockets TCP
- TLS
- Certificado digital RSA de 2048 bits
- PKCS12
- Threads
- Semaphore
- Arquivos CSV
- UTF-8
- Git e GitHub

## 4. Estrutura do projeto

| Arquivo ou diretório | Responsabilidade |
|---|---|
| Cliente.java | Interface e comunicação com o servidor |
| Servidor.java | Conexões, autenticação e segurança |
| ProcessadorComandos.java | Interpretação e processamento dos comandos |
| RepositorioServicos.java | Carregamento e consulta dos serviços |
| Servico.java | Modelo de representação dos serviços |
| dados/servicos.csv | Armazenamento dos procedimentos escolares |
| docs/protocolo.md | Especificação do protocolo de comunicação |
| testes/ | Classes de testes |
| certs/ | Certificados e arquivos PKCS12 locais |
| out/ | Arquivos compilados |

Os dados são carregados do arquivo CSV para uma lista de objetos Servico na memória do servidor durante a inicialização.

## 5. Funcionalidades

| Comando | Descrição |
|---|---|
| LISTAR | Lista todos os serviços |
| BUSCAR matrícula | Pesquisa por palavra-chave |
| DETALHAR 1 | Exibe os detalhes de um serviço |
| AJUDA | Apresenta os comandos disponíveis |
| SAIR | Encerra a conexão |

O sistema possui operações de consulta, sem funcionalidades de cadastro, alteração ou exclusão de registros pelo cliente.

## 6. Mecanismos de segurança

- Comunicação criptografada por TLS.
- Certificado digital autoassinado com RSA de 2048 bits.
- Autenticação obrigatória por senha.
- Limite de três tentativas de autenticação por conexão.
- Senha configurada por variável de ambiente.
- Bloqueio da inicialização sem senha configurada.
- Comparação de credenciais com MessageDigest.isEqual.
- Restrição de conexões ao endereço 127.0.0.1.
- Timeout de leitura de 60 segundos.
- Limite de 20 conexões simultâneas com Semaphore.
- Exclusão de arquivos sensíveis do versionamento.
- Validação de comandos e argumentos.
- Encerramento controlado das conexões.

## 7. Pré-requisitos

- JDK 21 instalado.
- Java, javac e keytool disponíveis no terminal.
- Windows PowerShell para os comandos apresentados abaixo.
- Dois terminais independentes.

Todos os comandos devem ser executados na raiz do projeto.

## 8. Configuração dos certificados

Execute esta etapa somente se os arquivos de certificados ainda não existirem.

Crie o diretório:

```powershell
New-Item -ItemType Directory -Force certs
```

Gere o keystore do servidor:

```powershell
keytool -genkeypair -alias servidor -keyalg RSA -keysize 2048 -validity 365 -dname "CN=localhost" -ext "san=dns:localhost,ip:127.0.0.1" -keystore certs/servidor.p12 -storetype PKCS12
```

Exporte o certificado público:

```powershell
keytool -exportcert -alias servidor -keystore certs/servidor.p12 -file certs/servidor.cer
```

Importe o certificado público para o truststore do cliente:

```powershell
keytool -importcert -alias servidor -file certs/servidor.cer -keystore certs/cliente.p12 -storetype PKCS12
```

Confira o certificado apresentado antes de confirmar sua importação.

As senhas serão solicitadas pelo keytool.

Os arquivos do diretório certs não devem ser enviados ao GitHub.

## 9. Compilação

No terminal do servidor, execute:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
```

## 10. Inicialização do servidor

No primeiro terminal, configure a senha de acesso:

```powershell
$env:SENHA_ACESSO = [System.Net.NetworkCredential]::new("", (Read-Host "Defina a senha de acesso" -AsSecureString)).Password
```

Informe a senha do keystore:

```powershell
$senhaKeystore = [System.Net.NetworkCredential]::new("", (Read-Host "Informe a senha do keystore" -AsSecureString)).Password
```

Inicialize o servidor:

```powershell
java "-Djavax.net.ssl.keyStore=certs/servidor.p12" "-Djavax.net.ssl.keyStorePassword=$senhaKeystore" "-Djavax.net.ssl.keyStoreType=PKCS12" -cp out servidor.Servidor
```

Mensagem esperada:

Servidor TLS aguardando conexões na porta 5000

Mantenha esse terminal em execução.

## 11. Inicialização do cliente

Abra um segundo terminal na raiz do projeto.

Informe a senha do truststore:

```powershell
$senhaTruststore = [System.Net.NetworkCredential]::new("", (Read-Host "Informe a senha do truststore" -AsSecureString)).Password
```

Inicialize o cliente:

```powershell
java "-Djavax.net.ssl.trustStore=certs/cliente.p12" "-Djavax.net.ssl.trustStorePassword=$senhaTruststore" "-Djavax.net.ssl.trustStoreType=PKCS12" -cp out cliente.Cliente
```

Quando solicitado, informe a senha de acesso definida no servidor.

Após a autenticação, utilize os comandos disponíveis.

## 12. Testes funcionais

- Listagem de serviços.
- Pesquisa por palavra-chave.
- Pesquisa sem resultados.
- Detalhamento por ID.
- Tratamento de IDs inválidos.
- Tratamento de comandos desconhecidos.
- Exibição dos comandos disponíveis.
- Encerramento pelo comando SAIR.

## 13. Testes de segurança

- Inicialização sem senha configurada.
- Inicialização com senha em branco.
- Autenticação com senha correta.
- Autenticação com senha incorreta.
- Encerramento após três tentativas inválidas.
- Restrição de conexões ao localhost.
- Encerramento por timeout.
- Limite de conexões TCP simultâneas.
- Recuperação do atendimento após liberação das conexões.
- Verificação dos arquivos ignorados pelo Git.

## 14. Organização do versionamento

- main: versão integrada.
- feature/servidor: desenvolvimento do servidor.
- feature/cliente: desenvolvimento do cliente.
- integration/mvp: integração inicial.
- feature/seguranca-servidor: melhorias de segurança.

A versão funcional foi integrada por meio do Pull Request #2.

## 15. Documentação complementar

Consulte o [Protocolo de Comunicação](docs/protocolo.md) para conhecer as especificações técnicas do sistema.

## 16. Limitações

Este projeto foi desenvolvido para fins acadêmicos e demonstração em ambiente local.

A autenticação utiliza uma senha compartilhada, sem gerenciamento individual de usuários.

A comparação com MessageDigest.isEqual não realiza hash da senha.

O TLS protege os dados em trânsito, não o conteúdo do arquivo CSV armazenado em disco.

As senhas digitadas no PowerShell são ocultadas durante a entrada, mas permanecem disponíveis em memória durante a execução.

O sistema não deve ser considerado uma aplicação pronta para produção.

No Windows PowerShell, recomenda-se executar `chcp 65001` antes de iniciar o cliente para permitir pesquisas com caracteres acentuados. Dependendo da configuração do terminal, alguns acentos poderão ser exibidos incorretamente, sem comprometer os resultados das consultas nos testes realizados.