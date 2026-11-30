
public class ProcessadorPedidos {

    private double ultimoTotal = 0;
    private boolean aprovado = false;

    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {

        if (pagamento == null || subtotal < 0 || !Double.isFinite(subtotal)) {
            throw new IllegalArgumentException("Dados de pagamento invalidos.");
        }

        if (parcelas < 1) {
            throw new IllegalArgumentException("A quantidade de parcelas deve ser positiva.");
        }

        switch (pagamento) {
            case "PIX":
                return 0;

            case "CREDITO":
                if (parcelas > 1) {
                    return subtotal * 0.08;
                } else {
                    return subtotal * 0.03;
                }

            default:
                throw new IllegalArgumentException("Forma de pagamento invalida.");
        }
    }

    public boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {

        ultimoTotal = 0;
        aprovado = false;

        if (precos == null) {
            throw new IllegalArgumentException("A lista de precos nao pode ser nula.");
        }

        double subtotal = 0;

        for (int i = 0; i < precos.length; i++) {

            if (!Double.isFinite(precos[i]) || precos[i] < 0) {
                throw new IllegalArgumentException("Preco invalido.");
            }

            subtotal += precos[i];
        }

        if (!Double.isFinite(subtotal)) {
            throw new IllegalArgumentException("Subtotal invalido.");
        }

        if (vip && subtotal > 100) {
            subtotal = subtotal * 0.90;
        }

        double total = subtotal + calcularAcrescimo(
                pagamento, subtotal, parcelas
        );

        if (!Double.isFinite(total)) {
            throw new IllegalArgumentException("Total invalido.");
        }

        if (total >= 0) {
            ultimoTotal = total;
            aprovado = true;
        }

        return aprovado;
    }

    public double getUltimoTotal() {
        return ultimoTotal;
    }
}
