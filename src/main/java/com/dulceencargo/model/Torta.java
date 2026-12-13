package com.dulceencargo.model;

public class Torta extends PedidoPasteleria {

    public static final String TIPO = "Torta";
    public static final String[] COBERTURAS = {"Crema", "Fondant"};

    private static final int PRECIO_POR_PORCION = 1500;
    private static final int RECARGO_FONDANT = 10000;

    private int porciones;
    private String cobertura;

    /** Torta nueva (queda en estado "Recibido"). */
    public Torta(String codigo, String descripcion, String sabor, String tipoEntrega, Cliente cliente,
                 int porciones, String cobertura) {
        super(codigo, descripcion, sabor, tipoEntrega, cliente);
        setPorciones(porciones);
        setCobertura(cobertura);
    }

    /** Torta con su estado (al editar o al leer desde la base de datos). */
    public Torta(String codigo, String descripcion, String sabor, String tipoEntrega, String estado,
                 Cliente cliente, int porciones, String cobertura) {
        super(codigo, descripcion, sabor, tipoEntrega, estado, cliente);
        setPorciones(porciones);
        setCobertura(cobertura);
    }

    /** $1.500 por porción, más $10.000 si la cobertura es fondant. */
    @Override
    public int calcularPrecio() {
        int precio = PRECIO_POR_PORCION * porciones;
        if (cobertura.equals("Fondant")) {
            precio = precio + RECARGO_FONDANT;
        }
        return precio;
    }

    /** 3 horas base, más 1 hora por cada 20 porciones. */
    @Override
    public int calcularHorasPreparacion() {
        return 3 + porciones / 20;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        this.porciones = validarRango(porciones, 10, 60, "Porciones");
    }

    public String getCobertura() {
        return cobertura;
    }

    public void setCobertura(String cobertura) {
        this.cobertura = validarOpcion(cobertura, COBERTURAS, "Cobertura");
    }
}
