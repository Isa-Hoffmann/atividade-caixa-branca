
public class TestesProcessadorPedidos {

    public static void main(String[] args) {

        ProcessadorPedidos pedidos = new ProcessadorPedidos();

        testar("T01 - Pagamento PIX", () ->
            verificar(pedidos.calcularAcrescimo("PIX", 100, 1) == 0)
        );

        testar("T02 - Credito uma parcela", () ->
            verificar(pedidos.calcularAcrescimo("CREDITO", 100, 1) == 3)
        );

        testar("T03 - Credito parcelado", () ->
            verificar(pedidos.calcularAcrescimo("CREDITO", 100, 2) == 8)
        );

        testar("T04 - Pedido VIP", () -> {
            verificar(pedidos.processar(
                new double[]{50, 60}, "PIX", true, 1
            ));
            verificar(pedidos.getUltimoTotal() == 99);
        });

        testar("T05 - Pedido sem desconto", () -> {
            verificar(pedidos.processar(
                new double[]{50, 50}, "PIX", true, 1
            ));
            verificar(pedidos.getUltimoTotal() == 100);
        });

        testar("T06 - Vetor vazio", () -> {
            verificar(pedidos.processar(
                new double[]{}, "PIX", false, 1
            ));
            verificar(pedidos.getUltimoTotal() == 0);
        });

        testar("T07 - Preco negativo", () ->
            esperarErro(() -> pedidos.processar(
                new double[]{-10}, "PIX", false, 1
            ))
        );

        testar("T08 - Vetor nulo", () ->
            esperarErro(() -> pedidos.processar(
                null, "PIX", false, 1
            ))
        );

        testar("T09 - Pagamento invalido", () ->
            esperarErro(() -> pedidos.calcularAcrescimo(
                "BOLETO", 100, 1
            ))
        );

        testar("T10 - Parcelas invalidas", () ->
            esperarErro(() -> pedidos.calcularAcrescimo(
                "CREDITO", 100, 0
            ))
        );

        testar("T11 - Estado reiniciado", () -> {
            pedidos.processar(
                new double[]{100}, "PIX", false, 1
            );

            esperarErro(() -> pedidos.processar(
                null, "PIX", false, 1
            ));

            verificar(pedidos.getUltimoTotal() == 0);
        });
    }

    interface Teste {
        void executar();
    }

    private static void testar(String nome, Teste teste) {
        try {
            teste.executar();
            System.out.println("[PASSOU] " + nome);
        } catch (Throwable erro) {
            System.out.println("[FALHOU] " + nome
                + " - " + erro.getMessage());
        }
    }

    private static void verificar(boolean condicao) {
        if (!condicao) {
            throw new AssertionError("Resultado inesperado.");
        }
    }

    private static void esperarErro(Teste teste) {
        try {
            teste.executar();
            throw new AssertionError("Era esperada uma excecao.");
        } catch (IllegalArgumentException esperado) {
            // Excecao esperada.
        }
    }
}
