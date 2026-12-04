# projeto-integrador-iii-a
Aplicação cliente-servidor em Java para consulta segura de procedimentos escolares. Projeto Integrador III-A — ADS PUC Goiás.


## Executando com TLS

Os keystores (`certs/*.p12`) não são versionados. Para gerar um certificado autoassinado, na raiz do projeto:

```
mkdir certs
keytool -genkeypair -alias servidor -keyalg RSA -keysize 2048 -validity 365 -dname "CN=localhost" -ext san=dns:localhost,ip:127.0.0.1 -keystore certs/servidor.p12 -storetype PKCS12 -storepass SUA_SENHA
keytool -exportcert -alias servidor -keystore certs/servidor.p12 -storepass SUA_SENHA -file certs/servidor.cer
keytool -importcert -noprompt -alias servidor -file certs/servidor.cer -keystore certs/cliente.p12 -storetype PKCS12 -storepass SUA_SENHA
```

Defina a senha de acesso (não versionada) antes de iniciar o servidor:

```
export SENHA_ACESSO=sua_senha        # Linux/macOS
$env:SENHA_ACESSO="sua_senha"        # PowerShell
```

Compilar e executar:

```
javac -d out src/*/*.java
java -Djavax.net.ssl.keyStore=certs/servidor.p12 -Djavax.net.ssl.keyStorePassword=SUA_SENHA -cp out servidor.Servidor
java -Djavax.net.ssl.trustStore=certs/cliente.p12 -Djavax.net.ssl.trustStorePassword=SUA_SENHA -cp out cliente.Cliente
```
