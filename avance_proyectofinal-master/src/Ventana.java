import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Ventana {

    private JPanel panel1;
    private JTabbedPane tabbedPane1;

    // ====== TAB 1: PACIENTE ======
    private JTextField txtNombrePaciente;
    private JTextField txtCedulaPaciente;
    private JTextField txtEdadPaciente;
    private JTextField txtContactoPaciente;
    private JComboBox<String> cboAlertaPaciente;
    private JButton btnRegistrarPaciente;

    // ====== TAB 1: CUIDADOR ======
    private JTextField txtNombreCuidador;
    private JTextField txtCedulaCuidador;
    private JTextField txtContactoCuidador;
    private JTextField txtCedulaDelPacienteCuidado;
    private JButton btnRegistrarCuidador;

    // ====== TAB 2: TRATAMIENTOS ======
    private JTextField txtCedulaCrearTratamiento;
    private JComboBox<String> comboBox2;
    private JButton btnAgregarMedicamento;
    private JButton btnReactivarTratamiento;
    private JButton btnFinalizarTratamiento;
    private JList lstGestion_Tratamientos;
    private JList lstReactivar;

    // ====== TAB 3: AGENDA ======
    private JList lstAgenda_Recordatorios;
    private JButton btnGenerarRecordatoriosAutomaticos;
    private JButton btnVisualizarAgendaDiariaSemanal;
    private JComboBox<String> cboRegistrarEstadoRecordatorio;
    private JTextField txtIngresarCedulaPaciente;
    private JButton btnRegistrarEstadoDeRecordatorio;

    // ====== TAB 4: EDITAR/ELIMINAR ======
    private JList lstEditarOEliminarRecordatorios;
    private JTextField txtIngresoCedulaPacienteBuscarOEliminar;
    private JButton btnEliminarRecordatorio;

    private JTextField txtIngresoEditarRecordatorio; // hora
    private JButton btnEditarRecordatorio;

    private JTextField txtEditarMedicamento;
    private JButton btnEditarMedicamento;

    private JTextField txtFechaInicioEditar;
    private JTextField txtFechaFinEditar;
    private JButton btnFechaInicioEditar;
    private JButton btnFechaFinEditar;

    // ====== TAB 5: KPIs ======
    private JTextField txtKpiCedula;
    private JTextField txtKpiFechaInicio;
    private JTextField txtKpiFechaFin;
    private JButton btnConsultarHistorial;
    private JButton btnCalcularKPIs;
    private JList lstHistorial;

    private JLabel lblPorcentajeCumplimiento;
    private JLabel lblTomasOmitidas;
    private JLabel lblDiasPerfectos;

    private JPanel panelGraficoKPIsContainer;

    // ====== TAB 6: RECETAS + STOCK ======
    private JTextField txtRecetaCedula;
    private JTextField txtRecetaEmision;
    private JTextField txtRecetaVigencia;
    private JTextField txtRecetaMedicamentos;
    private JButton btnRegistrarReceta;
    private JButton btnVerVencidas;
    private JButton btnVerVigentes;
    private JList lstRecetas;

    private JTextField txtStockCedula;
    private JTextField txtStockMedicamento;
    private JTextField txtStockCantidad;
    private JTextField txtStockUnidades;
    private JButton btnRegistrarStock;
    private JButton btnCalcularDiasRestantes;
    private JButton btnGenerarAlertas;
    private JList lstAlertas;
    private JLabel lblDiasRestantes;

    // ====== GESTORES ======
    private GestorPacientes gestorPacientes = new GestorPacientes();
    private GestorTratamientos gestorTratamientos = new GestorTratamientos();
    private GestorRecordatorios gestorRecordatorios = new GestorRecordatorios();

    // ====== GESTORES MÓDULO 6 ======
    private GestorRecetas gestorRecetas = new GestorRecetas();
    private GestorStock gestorStock = new GestorStock();

    private PanelGraficoKPIs panelGraficoKPIs = new PanelGraficoKPIs();

    // ==========================
    // ===== VALIDACIONES =======
    // ==========================
    private boolean esNumero(String texto) {
        if (texto == null || texto.length() == 0) return false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private boolean fechaValidaAAAA_MM_DD(String f) {
        try {
            LocalDate.parse(f);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==========================
    // ===== ACTUALIZAR LISTAS ==
    // ==========================
    private void actualizarListaTratamientos(String cedula) {
        if (!esNumero(cedula)) return;

        DefaultListModel modeloActivos = new DefaultListModel();
        DefaultListModel modeloInactivos = new DefaultListModel();

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
        for (Tratamiento t : activos) modeloActivos.addElement(t.toString());

        List<Tratamiento> inactivos = gestorTratamientos.obtenerPorEstado(cedula, "NO");
        for (Tratamiento t : inactivos) modeloInactivos.addElement(t.toString());

        lstGestion_Tratamientos.setModel(modeloActivos);
        lstReactivar.setModel(modeloInactivos);
    }

    private void mostrarTratamientosComoVistaPreviaEnAgenda(String cedula) {
        DefaultListModel modelo = new DefaultListModel();

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
        if (activos.isEmpty()) {
            modelo.addElement("No hay tratamientos activos para esta cédula.");
        } else {
            modelo.addElement("Tratamientos activos (aún sin generar recordatorios):");
            for (Tratamiento t : activos) {
                modelo.addElement("• " + t.toString());
            }
            modelo.addElement("Presione: GENERAR RECORDATORIOS AUTOMATICOS POR (HORA/FECHA)");
        }

        lstAgenda_Recordatorios.setModel(modelo);
    }

    private void actualizarListaAgendaPorCedula(String cedula) {
        if (!esNumero(cedula)) return;

        List<Recordatorio> lista = gestorRecordatorios.getPorCedula(cedula);
        DefaultListModel modelo = new DefaultListModel();

        if (lista.isEmpty()) {
            mostrarTratamientosComoVistaPreviaEnAgenda(cedula);
            return;
        }

        for (Recordatorio r : lista) modelo.addElement(r.toString());
        lstAgenda_Recordatorios.setModel(modelo);
    }

    private void actualizarListaEditar(String cedula) {
        if (!esNumero(cedula)) return;

        List<Recordatorio> lista = gestorRecordatorios.getPorCedula(cedula);
        DefaultListModel modelo = new DefaultListModel();
        for (Recordatorio r : lista) modelo.addElement(r.toString());
        lstEditarOEliminarRecordatorios.setModel(modelo);
    }

    private void actualizarHistorial(String cedula, String desde, String hasta) {
        List<Recordatorio> lista = gestorRecordatorios.getHistorialPorCedulaYRango(cedula, desde, hasta);
        DefaultListModel modelo = new DefaultListModel();
        if (lista.isEmpty()) {
            modelo.addElement("No existen registros en el rango seleccionado.");
        } else {
            for (Recordatorio r : lista) modelo.addElement(r.toString());
        }
        lstHistorial.setModel(modelo);
    }


    private void asegurarRecordatoriosParaRango(String cedula, String desde, String hasta) {

        List<Recordatorio> ya = gestorRecordatorios.getHistorialPorCedulaYRango(cedula, desde, hasta);
        if (ya != null && !ya.isEmpty()) return;

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
        if (activos == null || activos.isEmpty()) return;


        gestorRecordatorios.generarDesdeTratamientos(activos, desde, "08:00");


        actualizarListaAgendaPorCedula(cedula);
        actualizarListaEditar(cedula);
    }

    private void inicializarModulo4Grafico() {
        if (panelGraficoKPIsContainer == null) return;
        panelGraficoKPIsContainer.setLayout(new BorderLayout());
        panelGraficoKPIsContainer.removeAll();
        panelGraficoKPIsContainer.add(panelGraficoKPIs, BorderLayout.CENTER);
        panelGraficoKPIsContainer.revalidate();
        panelGraficoKPIsContainer.repaint();
    }


    private String hoyAAAA_MM_DD() {
        return LocalDate.now().toString();
    }

    private ArrayList<String> separarMedicamentos(String texto) {
        ArrayList<String> lista = new ArrayList<String>();
        if (texto == null) return lista;

        String[] parts = texto.split(",");
        for (int i = 0; i < parts.length; i++) {
            String x = parts[i].trim();
            if (!x.isEmpty()) lista.add(x);
        }
        return lista;
    }

    private void cargarJListRecetas(ArrayList<Receta> recetas) {
        DefaultListModel modelo = new DefaultListModel();
        if (recetas == null || recetas.isEmpty()) {
            modelo.addElement("No hay recetas para mostrar.");
        } else {
            for (int i = 0; i < recetas.size(); i++) {
                modelo.addElement(recetas.get(i).toString());
            }
        }
        lstRecetas.setModel(modelo);
    }

    private void cargarJListAlertas(ArrayList<String> alertas) {
        DefaultListModel modelo = new DefaultListModel();
        if (alertas == null || alertas.isEmpty()) {
            modelo.addElement("Sin alertas.");
        } else {
            for (int i = 0; i < alertas.size(); i++) {
                modelo.addElement(alertas.get(i));
            }
        }
        lstAlertas.setModel(modelo);
    }

    // ==========================
    // ===== DATOS PRUEBA =======
    // ==========================
    private void cargarDatosEjemplo() {

        if (cboAlertaPaciente != null && cboAlertaPaciente.getItemCount() == 0) {
            cboAlertaPaciente.addItem("ROJA");
            cboAlertaPaciente.addItem("AMARILLA");
            cboAlertaPaciente.addItem("VERDE");
        }

        if (comboBox2 != null && comboBox2.getItemCount() == 0) {
            comboBox2.addItem("SI");
            comboBox2.addItem("NO");
        }

        if (cboRegistrarEstadoRecordatorio != null && cboRegistrarEstadoRecordatorio.getItemCount() == 0) {
            cboRegistrarEstadoRecordatorio.addItem("TOMADO");
            cboRegistrarEstadoRecordatorio.addItem("OMITIDO");
            cboRegistrarEstadoRecordatorio.addItem("POSPUESTO");
        }


        Paciente p = new Paciente("1111", "Ana Perez", 30, "099111111", "ROJA");
        gestorPacientes.agregarPaciente(p);

        Cuidador c = new Cuidador("2222", "Carlos Lopez", "099222222");
        p.agregarCuidador(c);


        // Tratamientos ejemplo con días y rango
        gestorTratamientos.agregarTratamiento(new Tratamiento(
                "1111", "Paracetamol", "500mg", 8, 1,
                "1,2,3,4,5,6,7", "2026-01-08", "2026-01-12"
        ));
        gestorTratamientos.agregarTratamiento(new Tratamiento(
                "1111", "Enalapril", "10mg", 12, 1,
                "1,2,3,4,5", "2026-01-08", "2026-01-12"
        ));

        // Set campos iniciales
        if (txtCedulaCrearTratamiento != null) txtCedulaCrearTratamiento.setText("1111");
        if (txtIngresarCedulaPaciente != null) txtIngresarCedulaPaciente.setText("1111");
        if (txtIngresoCedulaPacienteBuscarOEliminar != null) txtIngresoCedulaPacienteBuscarOEliminar.setText("1111");

        if (txtKpiCedula != null) txtKpiCedula.setText("1111");
        if (txtKpiFechaInicio != null) txtKpiFechaInicio.setText("2026-01-08");
        if (txtKpiFechaFin != null) txtKpiFechaFin.setText("2026-01-12");

        // TAB 6 defaults (si existen en tu form)
        if (txtRecetaCedula != null) txtRecetaCedula.setText("1111");
        if (txtRecetaEmision != null) txtRecetaEmision.setText("2026-01-01");
        if (txtRecetaVigencia != null) txtRecetaVigencia.setText("2026-01-15");
        if (txtRecetaMedicamentos != null) txtRecetaMedicamentos.setText("Paracetamol, Enalapril");

        if (txtStockCedula != null) txtStockCedula.setText("1111");
        if (txtStockMedicamento != null) txtStockMedicamento.setText("Paracetamol");
        if (txtStockCantidad != null) txtStockCantidad.setText("12");
        if (txtStockUnidades != null) txtStockUnidades.setText("1");

        actualizarListaTratamientos("1111");

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado("1111", "SI");
        gestorRecordatorios.generarDesdeTratamientos(activos, "2026-01-08", "08:00");
        gestorRecordatorios.registrarEstado("1111", 0, "TOMADO");
        gestorRecordatorios.registrarEstado("1111", 1, "OMITIDO");
        gestorRecordatorios.registrarEstado("1111", 2, "POSPUESTO");
        gestorRecordatorios.registrarEstado("1111", 3, "TOMADO");

        actualizarListaAgendaPorCedula("1111");
        actualizarListaEditar("1111");

        // Datos ejemplo módulo 6 (si ya tienes las clases)
        try {
            ArrayList<String> meds = new ArrayList<String>();
            meds.add("Paracetamol");
            meds.add("Enalapril");
            gestorRecetas.registrarReceta(new Receta("1111", "2026-01-01", "2026-01-15", meds));
            cargarJListRecetas(gestorRecetas.getPorCedula("1111"));

            gestorStock.registrarStock(new StockMedicamento("1111", "Paracetamol", 12, 1));
        } catch (Exception ex) {
            // Si aún no creaste clases del módulo 6, no rompe la app
        }
    }

    public Ventana() {

        cargarDatosEjemplo();
        inicializarModulo4Grafico();


        btnRegistrarPaciente.addActionListener(e -> {

            String nombre = txtNombrePaciente.getText();
            String cedula = txtCedulaPaciente.getText();
            String edadTxt = txtEdadPaciente.getText();
            String contacto = txtContactoPaciente.getText();
            String alerta = cboAlertaPaciente.getSelectedItem().toString();

            if (nombre.isEmpty() || cedula.isEmpty() || edadTxt.isEmpty() || contacto.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Complete todos los campos");
                return;
            }

            if (!esNumero(cedula) || !esNumero(edadTxt) || !esNumero(contacto)) {
                JOptionPane.showMessageDialog(panel1, "Ingrese datos numéricos válidos");
                return;
            }

            Paciente p = new Paciente(
                    cedula,
                    nombre,
                    Integer.parseInt(edadTxt),
                    contacto,
                    alerta
            );

            int resultado = gestorPacientes.agregarPaciente(p);

            if (resultado == 1) {
                JOptionPane.showMessageDialog(panel1, "Paciente registrado correctamente");
            } else {
                JOptionPane.showMessageDialog(panel1, "La cédula ya existe");
            }
        });

        btnRegistrarCuidador.addActionListener(e -> {

            String nombre = txtNombreCuidador.getText().trim();
            String cedula = txtCedulaCuidador.getText().trim();
            String contacto = txtContactoCuidador.getText().trim();
            String cedPaciente = txtCedulaDelPacienteCuidado.getText().trim();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese el nombre del cuidador");
                return;
            }
            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Cédula del cuidador inválida");
                return;
            }
            if (!esNumero(contacto)) {
                JOptionPane.showMessageDialog(panel1, "Contacto inválido");
                return;
            }
            if (!esNumero(cedPaciente)) {
                JOptionPane.showMessageDialog(panel1, "Cédula del paciente cuidado inválida");
                return;
            }


            Cuidador c = new Cuidador(nombre, cedula, contacto);


            gestorPacientes.registrarCuidador(cedPaciente, c);

            JOptionPane.showMessageDialog(panel1, "Cuidador registrado correctamente ✅");

            txtNombreCuidador.setText("");
            txtCedulaCuidador.setText("");
            txtContactoCuidador.setText("");
            txtCedulaDelPacienteCuidado.setText("");
        });





        btnAgregarMedicamento.addActionListener(e -> {

            String cedula = txtCedulaCrearTratamiento.getText();

            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Ingrese cédula válida");
                return;
            }

            Paciente p = gestorPacientes.buscarPorCedula(cedula);
            if (p == null) {
                JOptionPane.showMessageDialog(panel1, "Paciente no encontrado");
                return;
            }

            String med = JOptionPane.showInputDialog(panel1, "Medicamento:");
            if (med == null || med.trim().isEmpty()) return;

            String dosis = JOptionPane.showInputDialog(panel1, "Dosis:");
            if (dosis == null || dosis.trim().isEmpty()) return;

            String cada = JOptionPane.showInputDialog(panel1, "Cada cuántas horas:");
            if (cada == null || cada.trim().isEmpty()) return;

            if (!esNumero(cada.trim())) {
                JOptionPane.showMessageDialog(panel1, "Las horas deben ser numéricas");
                return;
            }

            String dias = JOptionPane.showInputDialog(panel1,
                    "Días de toma (1=Lun ... 7=Dom) separados por coma.\nEj: 1,2,3,4,5");
            if (dias == null || dias.trim().isEmpty()) return;

            String[] parts = dias.split(",");
            for (String s : parts) {
                String t = s.trim();
                if (t.isEmpty() || !esNumero(t)) {
                    JOptionPane.showMessageDialog(panel1, "Días inválidos. Use 1-7 separados por coma.");
                    return;
                }
                int d = Integer.parseInt(t);
                if (d < 1 || d > 7) {
                    JOptionPane.showMessageDialog(panel1, "Días inválidos. Use números entre 1 y 7.");
                    return;
                }
            }

            String desde = JOptionPane.showInputDialog(panel1, "Desde (AAAA-MM-DD):");
            if (desde == null || desde.trim().isEmpty()) return;

            String hasta = JOptionPane.showInputDialog(panel1, "Hasta (AAAA-MM-DD):");
            if (hasta == null || hasta.trim().isEmpty()) return;

            desde = desde.trim();
            hasta = hasta.trim();

            if (!fechaValidaAAAA_MM_DD(desde) || !fechaValidaAAAA_MM_DD(hasta)) {
                JOptionPane.showMessageDialog(panel1, "Fechas inválidas (use AAAA-MM-DD)");
                return;
            }

            LocalDate f1 = LocalDate.parse(desde);
            LocalDate f2 = LocalDate.parse(hasta);

            if (f2.isBefore(f1)) {
                JOptionPane.showMessageDialog(panel1, "Hasta no puede ser menor que Desde");
                return;
            }

            int horas = Integer.parseInt(cada.trim());

            gestorTratamientos.agregarTratamiento(
                    new Tratamiento(cedula, med.trim(), dosis.trim(), horas, 1, dias.trim(), desde, hasta));

            actualizarListaTratamientos(cedula);

            if (txtIngresarCedulaPaciente != null) {
                String cedAgenda = txtIngresarCedulaPaciente.getText();
                if (cedAgenda != null && cedAgenda.equals(cedula)) {
                    actualizarListaAgendaPorCedula(cedula);
                }
            }

            if (txtIngresoCedulaPacienteBuscarOEliminar != null) {
                String cedEdit = txtIngresoCedulaPacienteBuscarOEliminar.getText();
                if (cedEdit != null && cedEdit.equals(cedula)) {
                    actualizarListaEditar(cedula);
                }
            }

            JOptionPane.showMessageDialog(panel1, "Medicamento agregado (con días y rango)");
        });

        // ==================== FINALIZAR / REACTIVAR ====================
        btnFinalizarTratamiento.addActionListener(e -> {
            String cedula = txtCedulaCrearTratamiento.getText();
            if (!esNumero(cedula)) return;

            int idx = lstGestion_Tratamientos.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un tratamiento activo");
                return;
            }
            gestorTratamientos.cambiarEstado(cedula, "SI", idx, 0);
            actualizarListaTratamientos(cedula);
            JOptionPane.showMessageDialog(panel1, "Tratamiento finalizado");
        });

        btnReactivarTratamiento.addActionListener(e -> {
            String cedula = txtCedulaCrearTratamiento.getText();
            if (!esNumero(cedula)) return;

            int idx = lstReactivar.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un tratamiento inactivo");
                return;
            }
            gestorTratamientos.cambiarEstado(cedula, "NO", idx, 1);
            actualizarListaTratamientos(cedula);
            JOptionPane.showMessageDialog(panel1, "Tratamiento reactivado");
        });


        btnGenerarRecordatoriosAutomaticos.addActionListener(e -> {
            String cedula = txtIngresarCedulaPaciente.getText();
            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }

            List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
            if (activos.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "El paciente no tiene tratamientos activos");
                return;
            }

            String fechaInicio = JOptionPane.showInputDialog(panel1, "Ingrese fecha de inicio (AAAA-MM-DD):");
            if (fechaInicio == null || fechaInicio.trim().isEmpty()) return;
            fechaInicio = fechaInicio.trim();
            if (!fechaValidaAAAA_MM_DD(fechaInicio)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (use AAAA-MM-DD)");
                return;
            }

            String hora = JOptionPane.showInputDialog(panel1, "Ingrese hora (HH:MM):");
            if (hora == null || hora.trim().isEmpty()) return;
            hora = hora.trim();

            gestorRecordatorios.generarDesdeTratamientos(activos, fechaInicio, hora);

            actualizarListaAgendaPorCedula(cedula);
            actualizarListaEditar(cedula);

            JOptionPane.showMessageDialog(panel1, "Recordatorios generados");
        });


        btnVisualizarAgendaDiariaSemanal.addActionListener(e -> {
            String cedula = txtIngresarCedulaPaciente.getText();
            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }

            String[] opciones = {"DIARIA", "SEMANAL"};
            String tipo = (String) JOptionPane.showInputDialog(
                    panel1, "Seleccione tipo de agenda:", "Agenda",
                    JOptionPane.QUESTION_MESSAGE, null, opciones, "DIARIA"
            );
            if (tipo == null) return;

            String fecha = JOptionPane.showInputDialog(panel1, "Ingrese fecha (AAAA-MM-DD):");
            if (fecha == null || fecha.trim().isEmpty()) return;
            fecha = fecha.trim();
            if (!fechaValidaAAAA_MM_DD(fecha)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (use AAAA-MM-DD)");
                return;
            }

            List<Recordatorio> lista;
            if (tipo.equals("DIARIA")) lista = gestorRecordatorios.getAgendaDiaria(cedula, fecha);
            else lista = gestorRecordatorios.getAgendaSemanal(cedula, fecha);

            DefaultListModel modelo = new DefaultListModel();
            if (lista.isEmpty()) modelo.addElement("No hay recordatorios para el filtro seleccionado.");
            else for (Recordatorio r : lista) modelo.addElement(r.toString());

            lstAgenda_Recordatorios.setModel(modelo);
        });


        btnRegistrarEstadoDeRecordatorio.addActionListener(e -> {
            String ced = txtIngresarCedulaPaciente.getText();
            if (!esNumero(ced)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }

            int idx = lstAgenda_Recordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String estado = (String) cboRegistrarEstadoRecordatorio.getSelectedItem();
            gestorRecordatorios.registrarEstado(ced, idx, estado);

            actualizarListaAgendaPorCedula(ced);
            actualizarListaEditar(ced);

            JOptionPane.showMessageDialog(panel1, "Estado actualizado");
        });


        txtIngresoCedulaPacienteBuscarOEliminar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
                if (!esNumero(ced)) return;
                actualizarListaEditar(ced);
            }
        });


        btnEliminarRecordatorio.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            gestorRecordatorios.eliminar(ced, idx);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Recordatorio eliminado");
        });


        btnEditarRecordatorio.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevaHora = txtIngresoEditarRecordatorio.getText();
            if (nuevaHora == null || nuevaHora.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese la nueva hora");
                return;
            }

            gestorRecordatorios.editarHora(ced, idx, nuevaHora);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Hora actualizada");
        });


        btnEditarMedicamento.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevoMed = txtEditarMedicamento.getText();
            if (nuevoMed == null || nuevoMed.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese el medicamento");
                return;
            }

            gestorRecordatorios.editar(ced, idx, nuevoMed);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Medicamento actualizado");
        });


        btnFechaInicioEditar.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevaFecha = txtFechaInicioEditar.getText();
            if (nuevaFecha == null || nuevaFecha.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese la fecha (AAAA-MM-DD)");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(nuevaFecha)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (AAAA-MM-DD)");
                return;
            }

            gestorRecordatorios.editarFecha(ced, idx, nuevaFecha);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Fecha actualizada");
        });

        btnFechaFinEditar.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevaFecha = txtFechaFinEditar.getText();
            if (nuevaFecha == null || nuevaFecha.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese la fecha (AAAA-MM-DD)");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(nuevaFecha)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (AAAA-MM-DD)");
                return;
            }

            gestorRecordatorios.editarFecha(ced, idx, nuevaFecha);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Fecha actualizada");
        });


        btnConsultarHistorial.addActionListener(e -> {
            String ced = txtKpiCedula.getText();
            String desde = txtKpiFechaInicio.getText();
            String hasta = txtKpiFechaFin.getText();

            if (!esNumero(ced)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(desde) || !fechaValidaAAAA_MM_DD(hasta)) {
                JOptionPane.showMessageDialog(panel1, "Fechas inválidas (AAAA-MM-DD)");
                return;
            }

            asegurarRecordatoriosParaRango(ced, desde, hasta);
            actualizarHistorial(ced, desde, hasta);
        });


        btnCalcularKPIs.addActionListener(e -> {
            String ced = txtKpiCedula.getText();
            String desde = txtKpiFechaInicio.getText();
            String hasta = txtKpiFechaFin.getText();

            if (!esNumero(ced)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(desde) || !fechaValidaAAAA_MM_DD(hasta)) {
                JOptionPane.showMessageDialog(panel1, "Fechas inválidas (AAAA-MM-DD)");
                return;
            }

            asegurarRecordatoriosParaRango(ced, desde, hasta);

            int tomados = gestorRecordatorios.contarEstadoPorCedulaYRango(ced, desde, hasta, "TOMADO");
            int omitidos = gestorRecordatorios.contarEstadoPorCedulaYRango(ced, desde, hasta, "OMITIDO");
            int posp = gestorRecordatorios.contarEstadoPorCedulaYRango(ced, desde, hasta, "POSPUESTO");

            int total = tomados + omitidos + posp;
            double porcentaje = (total == 0) ? 0.0 : (tomados * 100.0 / total);

            int diasPerfectos = gestorRecordatorios.calcularDiasPerfectos(ced, desde, hasta);

            lblPorcentajeCumplimiento.setText(String.format("%.2f", porcentaje) + "%");
            lblTomasOmitidas.setText(String.valueOf(omitidos));
            lblDiasPerfectos.setText(String.valueOf(diasPerfectos));

            panelGraficoKPIs.setDatos(tomados, omitidos, posp);
            actualizarHistorial(ced, desde, hasta);


            ArrayList<String> reporte = gestorRecordatorios.generarReporteDiario(ced, desde, hasta);
            ArrayList<String> criticos = gestorRecordatorios.listarDiasCriticos(ced, desde, hasta);

            StringBuilder sb = new StringBuilder();
            sb.append("REPORTE DIARIO (por fecha)\n");
            sb.append("---------------------------------\n");
            for (String s : reporte) sb.append(s).append("\n");

            sb.append("\nDÍAS CRÍTICOS\n");
            sb.append("---------------------------------\n");
            for (String s : criticos) sb.append(s).append("\n");

            int op = JOptionPane.showConfirmDialog(
                    panel1,
                    "¿Desea ver el reporte diario por fecha?",
                    "Reporte detallado",
                    JOptionPane.YES_NO_OPTION
            );

            if (op == JOptionPane.YES_OPTION) {

                JOptionPane optionPane = new JOptionPane(
                        sb.toString(),
                        JOptionPane.INFORMATION_MESSAGE
                );

                JDialog dialog = optionPane.createDialog(panel1, "Reporte diario por fecha");

                int x = panel1.getLocationOnScreen().x + panel1.getWidth() - 420;
                int y = panel1.getLocationOnScreen().y + 80;

                dialog.setLocation(x, y);
                dialog.setResizable(true);
                dialog.setVisible(true);
            }


        });


        txtIngresarCedulaPaciente.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String ced = txtIngresarCedulaPaciente.getText();
                if (esNumero(ced)) {
                    actualizarListaAgendaPorCedula(ced);
                } else {
                    lstAgenda_Recordatorios.setModel(new DefaultListModel());
                }
            }
        });

        tabbedPane1.addChangeListener(e -> {
            int idx = tabbedPane1.getSelectedIndex();
            String titulo = tabbedPane1.getTitleAt(idx);
            if (titulo != null && titulo.toLowerCase().contains("agenda")) {
                String ced = txtIngresarCedulaPaciente.getText();
                if (esNumero(ced)) actualizarListaAgendaPorCedula(ced);
            }
        });




        if (btnRegistrarReceta != null) {
            btnRegistrarReceta.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                    String ced = txtRecetaCedula.getText();
                    String emision = txtRecetaEmision.getText();
                    String vigencia = txtRecetaVigencia.getText();
                    String medsTxt = txtRecetaMedicamentos.getText();

                    if (!esNumero(ced)) {
                        JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                        return;
                    }
                    if (!fechaValidaAAAA_MM_DD(emision) || !fechaValidaAAAA_MM_DD(vigencia)) {
                        JOptionPane.showMessageDialog(panel1, "Fechas inválidas (AAAA-MM-DD)");
                        return;
                    }
                    if (vigencia.compareTo(emision) < 0) {
                        JOptionPane.showMessageDialog(panel1, "Vigencia no puede ser menor que emisión");
                        return;
                    }

                    ArrayList<String> meds = separarMedicamentos(medsTxt);
                    if (meds.isEmpty()) {
                        JOptionPane.showMessageDialog(panel1, "Ingrese medicamentos separados por coma");
                        return;
                    }

                    Receta r = new Receta(ced, emision, vigencia, meds);
                    gestorRecetas.registrarReceta(r);

                    cargarJListRecetas(gestorRecetas.getPorCedula(ced));
                    JOptionPane.showMessageDialog(panel1, "Receta registrada");
                }
            });
        }


        if (btnVerVigentes != null) {
            btnVerVigentes.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String ced = txtRecetaCedula.getText();
                    if (!esNumero(ced)) {
                        JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                        return;
                    }
                    cargarJListRecetas(gestorRecetas.getVigentes(ced, hoyAAAA_MM_DD()));
                }
            });
        }


        if (btnVerVencidas != null) {
            btnVerVencidas.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String ced = txtRecetaCedula.getText();
                    if (!esNumero(ced)) {
                        JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                        return;
                    }
                    cargarJListRecetas(gestorRecetas.getVencidas(ced, hoyAAAA_MM_DD()));
                }

            });
        }


        if (btnRegistrarStock != null) {
            btnRegistrarStock.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                    String ced = txtStockCedula.getText();
                    String med = txtStockMedicamento.getText();
                    String cantTxt = txtStockCantidad.getText();
                    String undTxt = txtStockUnidades.getText();

                    if (!esNumero(ced)) {
                        JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                        return;
                    }
                    if (med == null || med.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(panel1, "Ingrese medicamento");
                        return;
                    }
                    if (!esNumero(cantTxt)) {
                        JOptionPane.showMessageDialog(panel1, "Cantidad inválida");
                        return;
                    }

                    int cant = Integer.parseInt(cantTxt.trim());
                    int und = 1;
                    if (undTxt != null && !undTxt.trim().isEmpty()) {
                        if (!esNumero(undTxt.trim())) {
                            JOptionPane.showMessageDialog(panel1, "Unidades inválidas");
                            return;
                        }
                        und = Integer.parseInt(undTxt.trim());
                        if (und <= 0) und = 1;
                    }

                    gestorStock.registrarStock(new StockMedicamento(ced, med.trim(), cant, und));
                    JOptionPane.showMessageDialog(panel1, "Stock registrado");
                }
            });
        }


        if (btnCalcularDiasRestantes != null) {
            btnCalcularDiasRestantes.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                    String ced = txtStockCedula.getText();
                    String med = txtStockMedicamento.getText();

                    if (!esNumero(ced)) {
                        JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                        return;
                    }
                    if (med == null || med.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(panel1, "Ingrese medicamento");
                        return;
                    }

                    StockMedicamento stock = gestorStock.buscar(ced, med.trim());
                    if (stock == null) {
                        JOptionPane.showMessageDialog(panel1, "No hay stock registrado para ese medicamento");
                        return;
                    }

                    List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(ced, "SI");
                    Tratamiento tEncontrado = null;
                    for (int i = 0; i < activos.size(); i++) {
                        Tratamiento t = activos.get(i);
                        // Requiere getMedicamento() en Tratamiento
                        if (t.getMedicamento().equalsIgnoreCase(med.trim())) {
                            tEncontrado = t;
                            break;
                        }
                    }

                    if (tEncontrado == null) {
                        JOptionPane.showMessageDialog(panel1, "No hay tratamiento activo para ese medicamento");
                        return;
                    }

                    int dias = gestorStock.calcularDiasRestantes(stock, tEncontrado);
                    if (lblDiasRestantes != null) lblDiasRestantes.setText(String.valueOf(dias));
                }
            });
        }


        if (btnGenerarAlertas != null) {
            btnGenerarAlertas.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                    String ced = txtStockCedula.getText();
                    if (!esNumero(ced)) {
                        JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                        return;
                    }

                    ArrayList<String> alertas = new ArrayList<String>();
                    String hoy = hoyAAAA_MM_DD();


                    ArrayList<Receta> vigentes = gestorRecetas.getVigentes(ced, hoy);
                    for (int i = 0; i < vigentes.size(); i++) {
                        Receta r = vigentes.get(i);
                        LocalDate h = LocalDate.parse(hoy);
                        LocalDate v = LocalDate.parse(r.getFechaVigencia());
                        long dias = java.time.temporal.ChronoUnit.DAYS.between(h, v);
                        if (dias <= 3) {
                            alertas.add("ALERTA RECETA: Vence en " + dias + " día(s). " + r.toString());
                        }
                    }


                    List<StockMedicamento> stocks = gestorStock.getPorCedula(ced);
                    List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(ced, "SI");

                    for (int i = 0; i < stocks.size(); i++) {
                        StockMedicamento s = stocks.get(i);

                        Tratamiento match = null;
                        for (int j = 0; j < activos.size(); j++) {
                            Tratamiento t = activos.get(j);
                            if (t.getMedicamento().equalsIgnoreCase(s.getMedicamento())) {
                                match = t;
                                break;
                            }
                        }

                        if (match != null) {
                            int diasRest = gestorStock.calcularDiasRestantes(s, match);
                            if (diasRest <= 2) {
                                alertas.add("ALERTA STOCK: " + s.getMedicamento() +
                                        " queda para " + diasRest + " día(s). " + s.toString());
                            }
                        }
                    }

                    cargarJListAlertas(alertas);
                }
            });
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Sistema de Medicamentos");
        frame.setContentPane(new Ventana().panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
