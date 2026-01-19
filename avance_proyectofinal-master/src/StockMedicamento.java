public class StockMedicamento {
    private String cedulaPaciente;
    private String medicamento;
    private int cantidadDisponible;
    private int unidadesPorToma;

    public StockMedicamento(String cedulaPaciente, String medicamento, int cantidadDisponible, int unidadesPorToma) {
        this.cedulaPaciente = cedulaPaciente;
        this.medicamento = medicamento;
        this.cantidadDisponible = cantidadDisponible;
        this.unidadesPorToma = (unidadesPorToma <= 0) ? 1 : unidadesPorToma;
    }

    public String getCedulaPaciente() {
        return cedulaPaciente;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public int getUnidadesPorToma() {
        return unidadesPorToma;
    }

    @Override
    public String toString() {
        return "Stock | " + medicamento +
                " | Cantidad: " + cantidadDisponible +
                " | Unid/toma: " + unidadesPorToma;
    }
}
