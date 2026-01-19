import java.util.ArrayList;

public class Receta {

    private String cedulaPaciente;
    private String fechaEmision;   // AAAA-MM-DD
    private String fechaVigencia;  // AAAA-MM-DD
    private ArrayList<String> medicamentos;

    public Receta(String cedulaPaciente, String fechaEmision, String fechaVigencia, ArrayList<String> medicamentos) {
        this.cedulaPaciente = cedulaPaciente;
        this.fechaEmision = fechaEmision;
        this.fechaVigencia = fechaVigencia;
        this.medicamentos = medicamentos;
    }

    public String getCedulaPaciente() {
        return cedulaPaciente;
    }

    public String getFechaEmision() {
        return fechaEmision;
    }

    public String getFechaVigencia() {
        return fechaVigencia;
    }

    public ArrayList<String> getMedicamentos() {
        return medicamentos;
    }


    public boolean estaVigente(String hoy) {

        return hoy.compareTo(fechaVigencia) <= 0;
    }

    @Override
    public String toString() {
        return "Receta | Emisión: " + fechaEmision +
                " | Vigencia: " + fechaVigencia +
                " | Medicamentos: " + medicamentos;
    }
}
