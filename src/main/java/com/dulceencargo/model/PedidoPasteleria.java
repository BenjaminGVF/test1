package com.dulceencargo.model;

/**
 * Elemento principal del negocio (C1).
 *
 * Es abstracta porque no existe un "pedido genérico": todo pedido es una
 * Torta, unos Cupcakes o unas GalletasDecoradas. Esta clase guarda los datos
 * comunes y obliga a cada tipo a definir su propio precio (C2).
 *
 * Implementa Preparable: la clase abstracta firma el contrato, pero no
 * escribe el método; cada subclase está obligada a implementarlo.
 */
public abstract class PedidoPasteleria implements Preparable {

    // Listas cerradas de opciones (C7)
    public static final String[] SABORES = {"Chocolate", "Vainilla", "Frutilla", "Manjar"};
    public static final String[] TIPOS_ENTREGA = {"Retiro en local", "Despacho a domicilio"};

    // Estados en su orden definido (C6). Todo pedido nuevo parte en el primero.
    public static final String[] ESTADOS = {"Recibido", "En preparación", "Listo", "Entregado"};

    private String codigo;
    private String descripcion;
    private String sabor;
    private String tipoEntrega;
    private String estado;
    private Cliente cliente;

    /**
     * Constructor para un pedido nuevo: queda en el primer estado ("Recibido").
     */
    public PedidoPasteleria(String codigo, String descripcion, String sabor, String tipoEntrega, Cliente cliente) {
        this(codigo, descripcion, sabor, tipoEntrega, ESTADOS[0], cliente);
    }

    /**
     * Constructor completo: se usa al editar o al leer el pedido desde la base de datos.
     */
    public PedidoPasteleria(String codigo, String descripcion, String sabor, String tipoEntrega,
                            String estado, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        setDescripcion(descripcion);
        setSabor(sabor);
        setTipoEntrega(tipoEntrega);
        setEstado(estado);
        setCliente(cliente);
    }

    // ---------- Métodos que cada tipo debe definir (polimorfismo) ----------

    /** Precio del pedido en pesos, según la regla de cada tipo (C2). */
    public abstract int calcularPrecio();

    /** Nombre del tipo, para la tabla y para guardar en la base de datos. */
    public abstract String getTipo();

    // ---------- Métodos comunes ----------

    /** Dato del cliente para la columna de la tabla. */
    public String getNombreCliente() {
        return cliente.getNombre();
    }

    // ---------- Validaciones que usan también las subclases ----------

    /** Revisa que un número esté dentro de su rango. */
    protected static int validarRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException("El campo " + campo + " debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    /** Revisa que el valor sea una de las opciones de la lista cerrada. */
    protected static String validarOpcion(String valor, String[] opciones, String campo) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return valor;
            }
        }
        throw new IllegalArgumentException("Debes seleccionar una opción válida en " + campo + ".");
    }

    /** C5: PED- seguido de 4 dígitos. */
    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del pedido es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();

        // Debe tener 8 caracteres: "PED-" (4) + 4 dígitos.
        // substring(4) entrega lo que viene después de "PED-".
        if (limpio.length() != 8 || !limpio.startsWith("PED-") || !esSoloDigitos(limpio.substring(4))) {
            throw new IllegalArgumentException("El código debe ser PED- seguido de 4 dígitos (ej: PED-0001).");
        }
        return limpio;
    }

    /** Devuelve true si todos los caracteres del texto son dígitos del 0 al 9. */
    private boolean esSoloDigitos(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i);
            if (caracter < '0' || caracter > '9') {
                return false;
            }
        }
        return true;
    }

    // ---------- Getters y setters ----------

    // El código no tiene setter: no puede modificarse una vez registrado (C5).
    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del pedido es obligatoria.");
        }
        if (descripcion.trim().length() > 100) {
            throw new IllegalArgumentException("La descripción admite como máximo 100 caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = validarOpcion(sabor, SABORES, "Sabor");
    }

    public String getTipoEntrega() {
        return tipoEntrega;
    }

    public void setTipoEntrega(String tipoEntrega) {
        this.tipoEntrega = validarOpcion(tipoEntrega, TIPOS_ENTREGA, "Tipo de entrega");
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = validarOpcion(estado, ESTADOS, "Estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debes seleccionar un cliente o registrar uno nuevo.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + descripcion + " - $" + calcularPrecio();
    }
}
