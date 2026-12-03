package servidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.concurrent.Semaphore;

public class Servidor {

    private static final String SENHA = System.getenv("SENHA_ACESSO");
    private static final Semaphore LIMITE_CONEXOES = new Semaphore(20);

    public static void main(String[] args) throws IOException {

        if (SENHA == null || SENHA.isBlank()) {
            System.err.println("ERRO: variável SENHA_ACESSO não configurada.");
            return;
        }

        int porta = 5000;
        InetAddress endereco = InetAddress.getByName("127.0.0.1");
        var processador = new ProcessadorComandos(
                new RepositorioServicos(Path.of("dados/servicos.csv")));

        try (var servidor = SSLServerSocketFactory.getDefault().createServerSocket(porta, 50, endereco)) {
            System.out.println("Servidor TLS aguardando conexões na porta " + porta);
            while (true) {
                Socket cliente = servidor.accept();
                if (!LIMITE_CONEXOES.tryAcquire()) {
                    System.err.println("Limite de conexões atingido.");
                    try {
                        cliente.close();
                    } catch (IOException e) {
                        System.err.println("Erro ao fechar conexão recusada");
                    }
                    continue;
                }
                try {
                    new Thread(() -> atender(cliente, processador)).start();
                } catch (RuntimeException | Error e) {
                    System.err.println("Erro ao iniciar atendimento do cliente.");
                    try {
                        cliente.close();
                    } catch (IOException ex) {
                        System.err.println("erro ao fechar conexão.");
                    } finally {
                        LIMITE_CONEXOES.release();
                    }
                    if (e instanceof Error erro) throw erro;
                }
            }
        }
    }

    private static void atender(Socket socket, ProcessadorComandos processador) {

        try (socket) {
            socket.setSoTimeout(60000);
            var entrada = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));

            var saida = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8);

            if (!autenticar(entrada, saida)) return;

            String linha;

            while ((linha = entrada.readLine()) != null) {
                if (linha.trim().equalsIgnoreCase("SAIR")) {
                    saida.println("OK");
                    saida.println("FIM");
                    break;
                }

                processador.processar(linha).forEach(saida::println);
                saida.println("FIM");
            }
        } catch (SocketTimeoutException e) {
            System.err.println("Conexão encerrada por inatividade.");
        } catch (IOException e) {
            System.err.println("Erro na comunicação: " + e.getMessage());
        } finally {
            LIMITE_CONEXOES.release();
        }
    }

    private static boolean autenticar(BufferedReader entrada, PrintWriter saida) throws IOException {
        for (int i = 0; i < 3; i++) {
            String linha = entrada.readLine();
            if (linha == null) return false;

            String[] partes = linha.trim().split("\\s+", 2);
            boolean ok = partes[0].equalsIgnoreCase("AUTENTICAR") && partes.length > 1
                    && MessageDigest.isEqual(partes[1].getBytes(StandardCharsets.UTF_8),
                    SENHA.getBytes(StandardCharsets.UTF_8));

            saida.println(ok ? "OK" : "ERRO acesso negado");
            saida.println("FIM");
            if (ok) return true;
        }
        return false;
    }
}