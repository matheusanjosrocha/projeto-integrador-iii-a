package cliente;

import java.util.Scanner;

import javax.net.ssl.SSLSocketFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class Cliente {

    public static void main(String[] args) {


        String host = "localhost";
        int porta = 5000;
        
        try (var socket = SSLSocketFactory.getDefault().createSocket(host, porta);
            var entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            var saida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            var teclado = new Scanner(System.in, StandardCharsets.UTF_8)) {
                
                if (!autenticar(entrada, saida, teclado)) {
                    System.out.println("Acesso negado.");
                    return;
                }

                while (true) {
                    System.out.print("> ");
                    String comando = teclado.nextLine();
                    saida.println(comando);
                    if (!exibirResposta(entrada)) break;
                    if (comando.trim().equalsIgnoreCase("SAIR")) break;
                }
            } catch (IOException e) {
                System.err.println("Não foi possível comunicar com o servidor " + host + ":" + porta
                    + ". Ele está em execução? (" + e.getMessage() + ")");
            }
    }

    private static boolean autenticar(BufferedReader entrada, PrintWriter saida, Scanner teclado) throws IOException {
        for (int i = 0; i < 3; i++) {
            var console = System.console();
            String senha;
            if (console != null) {
                senha = new String(console.readPassword("Senha: "));
            } else {
                System.out.println("Senha: ");
                senha = teclado.nextLine();
            }
            saida.println("AUTENTICAR " + senha);

            String linha = entrada.readLine();
            boolean ok = "OK".equals(linha);
            while (linha != null && !linha.equals("FIM")) linha = entrada.readLine();
            if (linha == null) return false;
            if (ok) return true;
            System.out.println("[!] Senha incorreta.");
        }
        return false;
    }

    private static boolean exibirResposta(BufferedReader entrada) throws IOException{
        String linha;
        boolean primeira = true;
        while ((linha = entrada.readLine()) != null) {
            System.out.println("--------------------");
            if (linha.equals("FIM")) {
                return true;
            }
            if (primeira && linha.startsWith("ERRO")) {
                System.out.println("[!] " + linha);
            } else if (primeira && linha.equals("OK")) {
                
            } else {
                System.out.println(linha);
            }
            System.out.println("--------------------");
            primeira = false;
        }
        System.err.println("Conexão encerrada antes do fim da resposta.");
        return false;
    }
    
}