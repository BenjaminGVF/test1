package com.dulceencargo.model;

public class GalletasDecoradas extends PedidoPasteleria {

    public static final String TIPO = "Galletas Decoradas";
    public static final String[] EMPAQUES = {"Bolsa", "Caja de regalo"};

    private static final int PRECIO_POR_DOCENA = 8000;
    private static final int RECARGO_CAJA = 3000;

    private int docenas;
    private String empaque;

    /** Pedido de galletas nuevo (queda en estado "Recibido"). */
    public GalletasDecoradas(String codigo, String descripcion, String sabor, String tipoEntrega,
                             Cliente cliente, int docenas, String empaque) {
        super(codigo, descripcion, sabor, tipoEntrega, cliente);
        setDocenas(docenas);
        setEmpaque(empaque);
    }

    /** Pedido de galletas con su estado (al editar o al leer desde la base de datos). */
    public GalletasDecoradas(String codigo, String descripcion, String sabor, String tipoEntrega,
                             String estado, Cliente cliente, int docenas, String empaque) {
        super(codigo, descripcion, sabor, tipoEntrega, estado, cliente);
        setDocenas(docenas);
        setEmpaque(empaque);
    }

    /** $8.000 por docena, más $3.000 si el empaque es caja de regalo. */
    @Override
    public int calcularPrecio() {
        int precio = PRECIO_POR_DOCENA * docenas;
        if (empaque.equals("Caja de regalo")) {
            precio = precio + RECARGO_CAJA;
        }
        return precio;
    }

    /** 2 horas base, más 1 hora por docena. */
    @Override
    public int calcularHorasPreparacion() {
        return 2 + docenas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getDocenas() {
        return docenas;
    }

    public void setDocenas(int docenas) {
        this.docenas = validarRango(docenas, 1, 10, "Docenas");
    }

    public String getEmpaque() {
        return empaque;
    }

    public void setEmpaque(String empaque) {
        this.empaque = validarOpcion(empaque, EMPAQUES, "Empaque");
    }
}
