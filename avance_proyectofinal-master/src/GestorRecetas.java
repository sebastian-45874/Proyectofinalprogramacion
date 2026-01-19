import java.util.ArrayList;

public class GestorRecetas {

    private ArrayList<Receta> recetas;

    public GestorRecetas() {
        recetas = new ArrayList<Receta>();
    }

    public void registrarReceta(Receta r) {
        recetas.add(r);
    }

    public ArrayList<Receta> getPorCedula(String cedula) {
        ArrayList<Receta> out = new ArrayList<Receta>();
        for (int i = 0; i < recetas.size(); i++) {
            Receta r = recetas.get(i);
            if (r.getCedulaPaciente().equals(cedula)) {
                out.add(r);
            }
        }
        return out;
    }

    public ArrayList<Receta> getVigentes(String cedula, String hoy) {
        ArrayList<Receta> out = new ArrayList<Receta>();
        ArrayList<Receta> lista = getPorCedula(cedula);

        for (int i = 0; i < lista.size(); i++) {
            Receta r = lista.get(i);
            if (r.estaVigente(hoy)) out.add(r);
        }
        return out;
    }

    public ArrayList<Receta> getVencidas(String cedula, String hoy) {
        ArrayList<Receta> out = new ArrayList<Receta>();
        ArrayList<Receta> lista = getPorCedula(cedula);

        for (int i = 0; i < lista.size(); i++) {
            Receta r = lista.get(i);
            if (!r.estaVigente(hoy)) out.add(r);
        }
        return out;
    }
}
