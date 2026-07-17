

import java.io.IOException;
import java.net.InetSocketAddress;
import com.sun.net.httpserver.HttpServer;
import com.sistema.severs.appServer;

public class Main {
    public static void main(String[] args) {
        try {
        HttpServer sv = HttpServer.create(new InetSocketAddress(8050),0);
        appServer.carregarRoots(sv);
        sv.setExecutor(null);
        sv.start();
        System.out.println("Servidor ligado");
        }catch (IOException e){
            System.err.println("Servidor não foi aberto" + e.getMessage());
        }
    }
}
