/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

/**
 * Este es la ventana del tablero principal, la caja, prestamos y el gerente
 * @author alond
 */
public class FrmDashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmDashboard.class.getName());
    
    //Atributos de sesion (el formato csv: nombre, direccion, telefono, rfc, cuenta, saldo, deuda)
    private String[] datosCliente;
    private boolean esGerente;
    
    /**
     * Creates new form FrmDashboard
     */
    public FrmDashboard() {
        initComponents();
    }
    
    public FrmDashboard(String[] datosCliente, boolean esGerente) {
        initComponents();
        //Esto es para que el usuario no pueda editar las tablas
        tblHistorial.setDefaultEditor(Object.class, null);
        tblAmortizacion.setDefaultEditor(Object.class, null);
        tblClientesGerente.setDefaultEditor(Object.class, null);
        //Esto aumento el alto de las filas para mejorar la lectura
        tblHistorial.setRowHeight(28);
        tblAmortizacion.setRowHeight(28);
        tblClientesGerente.setRowHeight(28);
        
        //Esto es para que las columnas de dinero queden alineadas a la derecha como un estado de cuenta bancario
        javax.swing.table.DefaultTableCellRenderer alinearDerecha = new javax.swing.table.DefaultTableCellRenderer();
        alinearDerecha.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        // Aplicar alineación a la derecha en las columnas de dinero de tblHistorial (ajusta los índices 2 y 3 si tienes más o menos columnas)
        if (tblHistorial.getColumnCount() >= 4) {
            tblHistorial.getColumnModel().getColumn(2).setCellRenderer(alinearDerecha);
            tblHistorial.getColumnModel().getColumn(3).setCellRenderer(alinearDerecha);
        }
        
        this.datosCliente = datosCliente;
        this.esGerente = esGerente;
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        // Guardado automático al cerrar ventana con la X
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                guardarClienteCSV();
                System.exit(0);
            }
        });

        if (esGerente) {
            lblBienvenida.setText("Panel de Administración - Gerente");
            lblSaldo.setText("");
            lblDeuda.setText("");
            cargarTablaGerente();
            cargarTodosLosHistorialesGerente();
        } else if (datosCliente != null) {
            lblBienvenida.setText("Bienvenido, " + datosCliente[0] + " | Cuenta #" + datosCliente[4]);
            actualizarLabelsYHistorial();
            actualizarTablaAmortizacionPorDeuda(Double.parseDouble(datosCliente[6]));
        }
    }
    
    //Metodos auxiliares
    private void actualizarLabelsYHistorial() {
        double saldo = Double.parseDouble(datosCliente[5]);
        double deuda = Double.parseDouble(datosCliente[6]);
        lblSaldo.setText(String.format("Saldo: $%.2f", saldo));
        lblDeuda.setText(String.format("Deuda: $%.2f", deuda));

        // Llenar tblHistorial desde Historial/Historial_XXXX.csv
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblHistorial.getModel();
        modelo.setRowCount(0);
        java.io.File f = new java.io.File("Historial/Historial_" + datosCliente[4] + ".csv");
        if (f.exists()) {
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(f))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] d = linea.split(",");
                    if (d.length >= 4 && !d[0].equalsIgnoreCase("Fecha")) {
                        modelo.addRow(new Object[]{d[0], d[1], d[2], d[3]});
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    private void registrarMovimientoCSV(String numCuenta, String tipo, double monto, double saldoResultante) {
        java.io.File dir = new java.io.File("Historial");
        if (!dir.exists()) dir.mkdirs();
        java.io.File f = new java.io.File(dir, "Historial_" + numCuenta + ".csv");
        String fecha = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(f, true))) {
            pw.println(fecha + "," + tipo + "," + String.format("%.2f", monto) + "," + String.format("%.2f", saldoResultante));
        } catch (Exception ignored) {}
    }

    private void guardarClienteCSV() {
        if (datosCliente == null) return;
        // 1. Guardar archivo individual (ej. 1001.csv)
        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(datosCliente[4] + ".csv"))) {
            pw.println("Nombre,Direccion,Telefono,RFC,Cuenta,Saldo,Deuda");
            pw.println(String.join(",", datosCliente));
        } catch (Exception ignored) {}

        // 2. Actualizar también la fila correspondiente en Clientes.csv
        java.io.File archivoClientes = new java.io.File("Clientes.csv");
        
        if (archivoClientes.exists()) {
            java.util.List<String> lineas = new java.util.ArrayList<>();
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(archivoClientes))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] d = linea.split(",");
                    if (d.length >= 5 && d[4].equals(datosCliente[4])) {
                        lineas.add(String.join(",", datosCliente));
                    } else {
                        lineas.add(linea);
                    }
                }
            } catch (Exception ignored) {}

            try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(archivoClientes))) {
                for (String l : lineas) pw.println(l);
            } catch (Exception ignored) {}
        }
        cargarTablaGerente();
    }

    private void cargarTablaGerente() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblClientesGerente.getModel();
        modelo.setRowCount(0);
        java.io.File[] archivos = new java.io.File(".").listFiles((dir, name) -> name.matches("\\d+\\.csv"));
        if (archivos != null) {
            for (java.io.File f : archivos) {
                try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(f))) {
                    br.readLine();
                    String linea = br.readLine();
                    if (linea != null) {
                        String[] d = linea.split(",");
                        modelo.addRow(new Object[]{d[4], d[0], d[5], d[6]});
                    }
                } catch (Exception ignored) {}
            }
        }
    }
    
    private void cargarTodosLosHistorialesGerente() {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblHistorial.getModel();
        modelo.setRowCount(0);

        java.io.File carpetaHistorial = new java.io.File("Historial");
        java.io.File[] archivos = carpetaHistorial.listFiles((dir, name) -> name.matches("Historial_\\d+\\.csv"));

        if (archivos != null) {
            // Ordenar los archivos por número de cuenta (1001, 1002, etc.)
            java.util.Arrays.sort(archivos, java.util.Comparator.comparing(java.io.File::getName));

            for (java.io.File f : archivos) {
                // Extraer el número de cuenta del nombre: "Historial_1001.csv" -> "1001"
                String numCuenta = f.getName().replace("Historial_", "").replace(".csv", "");

                try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(f))) {
                    String linea;
                    while ((linea = br.readLine()) != null) {
                        String[] d = linea.split(",");
                        if (d.length >= 4 && !d[0].equalsIgnoreCase("Fecha")) {
                            // Muestra la cuenta junto al movimiento para distinguir de quién es cada registro
                            modelo.addRow(new Object[]{
                                d[0],
                                "Cta #" + numCuenta + " - " + d[1],
                                d[2],
                                d[3]
                            });
                        }
                    }
                } catch (Exception ignored) {}
            }
        }
    }
    
    private void actualizarTablaAmortizacionPorDeuda(double deudaRestante) {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblAmortizacion.getModel();
        modelo.setRowCount(0);

        if (deudaRestante <= 0) {
            return; // Si ya liquidó la deuda, deja la tabla limpia
        }

        int anios = 1;
        try {
            int aniosIngresados = Integer.parseInt(txtAniosPrestamo.getText().trim());
            if (aniosIngresados >= 1 && aniosIngresados <= 6) {
                anios = aniosIngresados;
            }
        } catch (NumberFormatException ignored) {}

        int meses = anios * 12;
        double tasaMensual = (12.9 / 12.0) / 100.0;
        double cuota = (deudaRestante * tasaMensual) / (1.0 - Math.pow(1.0 + tasaMensual, -meses));
        double seguro = deudaRestante * 0.01;
        double saldo = deudaRestante;

        for (int i = 1; i <= meses; i++) {
            double interes = saldo * tasaMensual;
            double amort = cuota - interes;
            saldo -= amort;
            if (saldo < 0.01) saldo = 0;
            modelo.addRow(new Object[]{
                i,
                String.format(java.util.Locale.US, "%.2f", interes),
                String.format(java.util.Locale.US, "%.2f", amort),
                String.format(java.util.Locale.US, "%.2f", seguro),
                String.format(java.util.Locale.US, "%.2f", cuota + seguro),
                String.format(java.util.Locale.US, "%.2f", saldo)
            });
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblBienvenida = new javax.swing.JLabel();
        lblSaldo = new javax.swing.JLabel();
        lblDeuda = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        txtCuentaGerente = new javax.swing.JTextField();
        txtAbonoGerente = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnCargarPago = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblClientesGerente = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        txtMontoCaja = new javax.swing.JTextField();
        btnDepositar = new javax.swing.JButton();
        btnRetirar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHistorial = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        txtMontoPrestamo = new javax.swing.JTextField();
        txtAniosPrestamo = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnSimular = new javax.swing.JButton();
        btnAceptarPrestamo = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblAmortizacion = new javax.swing.JTable();
        btnGuardarCSV = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(15, 32, 65));

        lblBienvenida.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBienvenida.setText("Bienvenido, Cliente");

        lblSaldo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblSaldo.setForeground(new java.awt.Color(0, 102, 51));
        lblSaldo.setText("Saldo: ");

        lblDeuda.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblDeuda.setForeground(new java.awt.Color(102, 0, 0));
        lblDeuda.setText("Deuda:");

        jPanel3.setBackground(new java.awt.Color(214, 214, 244));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Cuenta de Gerente");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Abono");

        btnCargarPago.setBackground(new java.awt.Color(0, 0, 71));
        btnCargarPago.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCargarPago.setForeground(new java.awt.Color(255, 255, 255));
        btnCargarPago.setText("Cargar Pago");
        btnCargarPago.addActionListener(this::btnCargarPagoActionPerformed);

        tblClientesGerente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Cuenta", "Nombre", "Saldo", "Deuda"
            }
        ));
        jScrollPane3.setViewportView(tblClientesGerente);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4)
                            .addComponent(btnCargarPago)
                            .addComponent(txtCuentaGerente, javax.swing.GroupLayout.DEFAULT_SIZE, 124, Short.MAX_VALUE)
                            .addComponent(txtAbonoGerente))
                        .addGap(182, 182, 182)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 587, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(202, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txtCuentaGerente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(22, 22, 22)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtAbonoGerente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(btnCargarPago))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(7, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Panel Gerente", jPanel3);

        jPanel1.setBackground(new java.awt.Color(214, 214, 244));

        btnDepositar.setBackground(new java.awt.Color(0, 0, 71));
        btnDepositar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnDepositar.setForeground(new java.awt.Color(255, 255, 255));
        btnDepositar.setText("Depositar");
        btnDepositar.addActionListener(this::btnDepositarActionPerformed);

        btnRetirar.setBackground(new java.awt.Color(0, 0, 51));
        btnRetirar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRetirar.setForeground(new java.awt.Color(255, 255, 255));
        btnRetirar.setText("Retirar");
        btnRetirar.addActionListener(this::btnRetirarActionPerformed);

        tblHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Fecha", "Movimiento", "Monto", "Saldo Resultante"
            }
        ));
        jScrollPane1.setViewportView(tblHistorial);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Monto a Depositar/Retirar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtMontoCaja, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnRetirar)
                            .addComponent(btnDepositar))
                        .addGap(137, 137, 137)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 639, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(184, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtMontoCaja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnDepositar)
                        .addGap(18, 18, 18)
                        .addComponent(btnRetirar)))
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Caja e Historial", jPanel1);

        jPanel2.setBackground(new java.awt.Color(214, 214, 244));

        txtMontoPrestamo.addActionListener(this::txtMontoPrestamoActionPerformed);

        txtAniosPrestamo.addActionListener(this::txtAniosPrestamoActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Monto del prestamo");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Años ");

        btnSimular.setBackground(new java.awt.Color(0, 0, 71));
        btnSimular.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSimular.setForeground(new java.awt.Color(255, 255, 255));
        btnSimular.setText("Simular Tabla");
        btnSimular.addActionListener(this::btnSimularActionPerformed);

        btnAceptarPrestamo.setBackground(new java.awt.Color(0, 0, 71));
        btnAceptarPrestamo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAceptarPrestamo.setForeground(new java.awt.Color(255, 255, 255));
        btnAceptarPrestamo.setText("Aceptar Préstamo");
        btnAceptarPrestamo.addActionListener(this::btnAceptarPrestamoActionPerformed);

        tblAmortizacion.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mes", "Interes", "Amortización", "Seguro", "Pago Total", "Saldo"
            }
        ));
        jScrollPane2.setViewportView(tblAmortizacion);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(btnSimular)
                    .addComponent(btnAceptarPrestamo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtMontoPrestamo)
                    .addComponent(txtAniosPrestamo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 89, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 662, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(162, 162, 162))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(66, 66, 66)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(txtMontoPrestamo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel2)
                        .addGap(18, 18, 18)
                        .addComponent(txtAniosPrestamo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(56, 56, 56)
                        .addComponent(btnSimular)
                        .addGap(18, 18, 18)
                        .addComponent(btnAceptarPrestamo)))
                .addContainerGap(13, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Préstamos y Amortización", jPanel2);

        btnGuardarCSV.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnGuardarCSV.setText("Guardar CSV");
        btnGuardarCSV.addActionListener(this::btnGuardarCSVActionPerformed);

        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnCerrarSesion.setText("Cerrar Sesión");
        btnCerrarSesion.addActionListener(this::btnCerrarSesionActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(lblBienvenida)
                        .addGap(163, 163, 163)
                        .addComponent(lblSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(85, 85, 85)
                        .addComponent(lblDeuda, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(405, 405, 405)
                        .addComponent(btnGuardarCSV)
                        .addGap(127, 127, 127)
                        .addComponent(btnCerrarSesion))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(55, 55, 55)
                        .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1101, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(442, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBienvenida)
                    .addComponent(lblSaldo)
                    .addComponent(lblDeuda))
                .addGap(52, 52, 52)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 431, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarCSV)
                    .addComponent(btnCerrarSesion))
                .addContainerGap(376, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtAniosPrestamoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAniosPrestamoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAniosPrestamoActionPerformed

    private void txtMontoPrestamoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMontoPrestamoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMontoPrestamoActionPerformed

    private void btnAceptarPrestamoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAceptarPrestamoActionPerformed
        // TODO add your handling code here:
        
       btnSimularActionPerformed(evt); // Llena primero la tabla de amortización en pantalla
        try {
            double monto = Double.parseDouble(txtMontoPrestamo.getText().trim());
            int anios = Integer.parseInt(txtAniosPrestamo.getText().trim());
            if (monto <= 0 || anios < 1 || anios > 6) return;

            int meses = anios * 12;
            double tasaMensual = (12.9 / 12.0) / 100.0;
            double cuota = (monto * tasaMensual) / (1.0 - Math.pow(1.0 + tasaMensual, -meses));
            double seguro = monto * 0.01;
            double deudaTotal = (cuota + seguro) * meses;

            double nuevoSaldo = Double.parseDouble(datosCliente[5]) + monto;
            double nuevaDeuda = Double.parseDouble(datosCliente[6]) + deudaTotal;

            datosCliente[5] = String.format("%.2f", nuevoSaldo);
            datosCliente[6] = String.format("%.2f", nuevaDeuda);

            registrarMovimientoCSV(datosCliente[4], "PRESTAMO", monto, nuevoSaldo);
            guardarClienteCSV();
            actualizarLabelsYHistorial();
            
            javax.swing.JOptionPane.showMessageDialog(this, "Préstamo aprobado y abonado a su cuenta.");
        } catch (NumberFormatException ignored) {} 
    }//GEN-LAST:event_btnAceptarPrestamoActionPerformed

    private void btnDepositarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDepositarActionPerformed
        // TODO add your handling code here:
        
        try {
            double monto = Double.parseDouble(txtMontoCaja.getText().trim());
            if (monto <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un monto mayor a 0.");
                return;
            }
            double nuevoSaldo = Double.parseDouble(datosCliente[5]) + monto;
            datosCliente[5] = String.format("%.2f", nuevoSaldo);
            registrarMovimientoCSV(datosCliente[4], "DEPOSITO", monto, nuevoSaldo);
            txtMontoCaja.setText("");
            actualizarLabelsYHistorial();
            guardarClienteCSV();
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un número válido.");
        }
    }//GEN-LAST:event_btnDepositarActionPerformed

    private void btnRetirarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRetirarActionPerformed
        // TODO add your handling code here:
        
        try {
            double monto = Double.parseDouble(txtMontoCaja.getText().trim());
            double saldoActual = Double.parseDouble(datosCliente[5]);
            if (monto <= 0 || monto > saldoActual) {
                javax.swing.JOptionPane.showMessageDialog(this, "Monto inválido o fondos insuficientes (no se permiten sobregiros).");
                return;
            }
            double nuevoSaldo = saldoActual - monto;
            datosCliente[5] = String.format("%.2f", nuevoSaldo);
            registrarMovimientoCSV(datosCliente[4], "RETIRO", monto, nuevoSaldo);
            txtMontoCaja.setText("");
            actualizarLabelsYHistorial();
            guardarClienteCSV();
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un número válido.");
        }
    }//GEN-LAST:event_btnRetirarActionPerformed

    private void btnSimularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimularActionPerformed
        // TODO add your handling code here:
        try {
            double monto = Double.parseDouble(txtMontoPrestamo.getText().trim());
            int anios = Integer.parseInt(txtAniosPrestamo.getText().trim());
            if (monto <= 0 || anios < 1 || anios > 6) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingrese monto válido y plazo de 1 a 6 años.");
                return;
            }
            int meses = anios * 12;
            double tasaMensual = (12.9 / 12.0) / 100.0;
            double cuota = (monto * tasaMensual) / (1.0 - Math.pow(1.0 + tasaMensual, -meses));
            double seguro = monto * 0.01;
            double saldo = monto;

            javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblAmortizacion.getModel();
            modelo.setRowCount(0);
            for (int i = 1; i <= meses; i++) {
                double interes = saldo * tasaMensual;
                double amort = cuota - interes;
                saldo -= amort;
                if (saldo < 0.01) saldo = 0;
                modelo.addRow(new Object[]{
                    i, String.format("%.2f", interes), String.format("%.2f", amort),
                    String.format("%.2f", seguro), String.format("%.2f", cuota + seguro), String.format("%.2f", saldo)
                });
            }
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Verifique los datos numéricos.");
        }
    }//GEN-LAST:event_btnSimularActionPerformed

    private void btnCargarPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarPagoActionPerformed
        // TODO add your handling code here:
        String cuenta = txtCuentaGerente.getText().trim();
        java.io.File archivo = new java.io.File(cuenta + ".csv");
        if (!archivo.exists()) {
            javax.swing.JOptionPane.showMessageDialog(this, "La cuenta #" + cuenta + " no existe.");
            return;
        }
        try {
            double abono = Double.parseDouble(txtAbonoGerente.getText().trim());
            if (abono <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un abono mayor a 0.");
                return;
            }

            String[] d;
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(archivo))) {
                br.readLine();
                d = br.readLine().split(",");
            }

            double deudaActual = Double.parseDouble(d[6]);
            if (deudaActual <= 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "El cliente no tiene deuda activa.");
                return;
            }

            // Si abona más de lo que debe, solo se descuenta el total de la deuda
            double abonoReal = Math.min(abono, deudaActual);
            double nuevaDeuda = Math.max(0.0, deudaActual - abonoReal);
            d[6] = String.format(java.util.Locale.US, "%.2f", nuevaDeuda);

            // Guardar en el archivo individual (ej. 1001.csv)
            try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(archivo))) {
                pw.println("Nombre,Direccion,Telefono,RFC,Cuenta,Saldo,Deuda");
                pw.println(String.join(",", d));
            }

            // Si la cuenta abonada es la del cliente actualmente logueado, refrescar su sesión y pantalla
            if (datosCliente != null && datosCliente[4].equals(cuenta)) {
                datosCliente[6] = d[6];
                actualizarLabelsYHistorial();
                guardarClienteCSV();
            } else {
                // Sincronizar también Clientes.csv para otra cuenta
                java.io.File archivoClientes = new java.io.File("Clientes.csv");
                if (archivoClientes.exists()) {
                    java.util.List<String> lineas = new java.util.ArrayList<>();
                    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(archivoClientes))) {
                        String linea;
                        while ((linea = br.readLine()) != null) {
                            String[] fila = linea.split(",");
                            if (fila.length >= 5 && fila[4].equals(cuenta)) {
                                lineas.add(String.join(",", d));
                            } else {
                                lineas.add(linea);
                            }
                        }
                    }
                    try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(archivoClientes))) {
                        for (String l : lineas) pw.println(l);
                    }
                }
                cargarTablaGerente();
            }

            registrarMovimientoCSV(cuenta, "PAGO_PRESTAMO", abonoReal, Double.parseDouble(d[5]));
            if (esGerente) {
                cargarTodosLosHistorialesGerente();
            } else if (datosCliente != null && datosCliente[4].equals(cuenta)) {
                actualizarLabelsYHistorial();
            }

            // Regenerar la tabla de amortización con la deuda restante
            actualizarTablaAmortizacionPorDeuda(nuevaDeuda);

            txtCuentaGerente.setText("");
            txtAbonoGerente.setText("");
            javax.swing.JOptionPane.showMessageDialog(this, "Pago aplicado correctamente a la cuenta #" + cuenta
                    + "\nDeuda restante: $" + String.format("%.2f", nuevaDeuda));

            // Cambiar a la pestaña "Préstamos y Amortización" para ver la tabla actualizada
            jTabbedPane1.setSelectedIndex(2);

        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ingrese una cantidad numérica válida para el abono.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al procesar pago: " + ex.getMessage());
        }
       
    }//GEN-LAST:event_btnCargarPagoActionPerformed

    private void btnGuardarCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarCSVActionPerformed
        // TODO add your handling code here:
        guardarClienteCSV();
javax.swing.JOptionPane.showMessageDialog(this, "Datos guardados correctamente en el archivo CSV.");
    }//GEN-LAST:event_btnGuardarCSVActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        // TODO add your handling code here:
        guardarClienteCSV();
    new FrmLogin().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmDashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAceptarPrestamo;
    private javax.swing.JButton btnCargarPago;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnDepositar;
    private javax.swing.JButton btnGuardarCSV;
    private javax.swing.JButton btnRetirar;
    private javax.swing.JButton btnSimular;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblDeuda;
    private javax.swing.JLabel lblSaldo;
    private javax.swing.JTable tblAmortizacion;
    private javax.swing.JTable tblClientesGerente;
    private javax.swing.JTable tblHistorial;
    private javax.swing.JTextField txtAbonoGerente;
    private javax.swing.JTextField txtAniosPrestamo;
    private javax.swing.JTextField txtCuentaGerente;
    private javax.swing.JTextField txtMontoCaja;
    private javax.swing.JTextField txtMontoPrestamo;
    // End of variables declaration//GEN-END:variables
}
