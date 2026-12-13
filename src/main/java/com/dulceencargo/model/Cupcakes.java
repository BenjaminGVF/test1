package com.dulceencargo.model;

public class Cupcakes extends PedidoPasteleria {

    public static final String TIPO = "Cupcakes";

    private static final int PRECIO_POR_UNIDAD = 1200;
    private static final int RECARGO_DECORACION = 6000;

    private int unidades;
    private boolean decoracionPersonalizada;

    /** Pedido de cupcakes nuevo (queda en estado "Recibido"). */
    public Cupcakes(String codigo, String descripcion, String sabor, String tipoEntrega, Cliente cliente,
                    int unidades, boolean decoracionPersonalizada) {
        super(codigo, descripcion, sabor, tipoEntrega, cliente);
        setUnidades(unidades);
        setDecoracionPersonalizada(decoracionPersonalizada);
    }

    /** Pedido de cupcakes con su estado (al editar o al leer desde la base de datos). */
    public Cupcakes(String codigo, String descripcion, String sabor, String tipoEntrega, String estado,
                    Cliente cliente, int unidades, boolean decoracionPersonalizada) {
        super(codigo, descripcion, sabor, tipoEntrega, estado, cliente);
        setUnidades(unidades);
        setDecoracionPersonalizada(decoracionPersonalizada);
    }

    /** $1.200 por unidad, más $6.000 si lleva decoración personalizada. */
    @Override
    public int calcularPrecio() {
        int precio = PRECIO_POR_UNIDAD * unidades;
        if (decoracionPersonalizada) {
            precio = precio + RECARGO_DECORACION;
        }
        return precio;
    }

    /** 1 hora base, más 1 hora por cada 12 unidades. */
    @Override
    public int calcularHorasPreparacion() {
        return 1 + unidades / 12;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getUnidades() {
        return unidades;
    }

    public void setUnidades(int unidades) {
        this.unidades = validarRango(unidades, 6, 48, "Unidades");
    }

    public boolean isDecoracionPersonalizada() {
        return decoracionPersonalizada;
    }

    // Un boolean solo puede ser true (Sí) o false (No), así que no necesita validación.
    public void setDecoracionPersonalizada(boolean decoracionPersonalizada) {
        this.decoracionPersonalizada = decoracionPersonalizada;
    }
}
