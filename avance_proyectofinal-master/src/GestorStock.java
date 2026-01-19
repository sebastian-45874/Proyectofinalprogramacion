import java.util.ArrayList;

public class GestorStock {

    private ArrayList<StockMedicamento> stocks;

    public GestorStock() {
        stocks = new ArrayList<StockMedicamento>();
    }

    public void registrarStock(StockMedicamento s) {
        // si ya existe stock para esa cédula+medicamento => actualiza
        for (int i = 0; i < stocks.size(); i++) {
            StockMedicamento x = stocks.get(i);
            if (x.getCedulaPaciente().equals(s.getCedulaPaciente())
                    && x.getMedicamento().equalsIgnoreCase(s.getMedicamento())) {
                x.setCantidadDisponible(s.getCantidadDisponible());
                return;
            }
        }
        stocks.add(s);
    }

    public StockMedicamento buscar(String cedula, String medicamento) {
        for (int i = 0; i < stocks.size(); i++) {
            StockMedicamento s = stocks.get(i);
            if (s.getCedulaPaciente().equals(cedula)
                    && s.getMedicamento().equalsIgnoreCase(medicamento)) {
                return s;
            }
        }
        return null;
    }

    public ArrayList<StockMedicamento> getPorCedula(String cedula) {
        ArrayList<StockMedicamento> out = new ArrayList<StockMedicamento>();
        for (int i = 0; i < stocks.size(); i++) {
            StockMedicamento s = stocks.get(i);
            if (s.getCedulaPaciente().equals(cedula)) out.add(s);
        }
        return out;
    }


    public int calcularDiasRestantes(StockMedicamento stock, Tratamiento t) {
        if (stock == null || t == null) return 0;

        int cadaHoras = t.getCadaHoras();
        if (cadaHoras <= 0) cadaHoras = 24;

        // tomas por día (correcto con ceil)
        int tomasPorDia = (int) Math.ceil(24.0 / cadaHoras);

        int consumoDiario = tomasPorDia * stock.getUnidadesPorToma();
        if (consumoDiario <= 0) return 0;

        return stock.getCantidadDisponible() / consumoDiario; // días completos
    }

}
