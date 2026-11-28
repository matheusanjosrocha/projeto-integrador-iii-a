package servidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Servidor {

    public static void main(String[] args) throws IOException {

        int porta = 5000;
        var processador = new ProcessadorComandos(
                new RepositorioServicos(Path.of("dados/servicos.csv")));

        try (ServerSocket servidor = new ServerSocket(porta)) {
            System.out.println("Servidor aguardando conexões na porta " + porta);
            while (true) {
                Socket cliente = servidor.accept();
                new Thread(() -> atender(cliente, processador)).start();
            }
        }
    }

    private static void atender(Socket socket, ProcessadorComandos processador) {

        try (socket) {
            var entrada = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));

            var saida = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8);

            String linha;

            while ((linha = entrada.readLine()) != null) {
                if (linha.trim().equalsIgnoreCase("SAIR")) break;

                processador.processar(linha).forEach(saida::println);
                saida.println("FIM");
            }

        } catch (IOException e) {
            System.err.println("Erro na comunicação: " + e.getMessage());
        }
    }
}