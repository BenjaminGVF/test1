package com.dulceencargo.model;

/**
 * Entidad relacionada (C4). Un cliente puede tener varios pedidos.
 * Cada PedidoPasteleria guarda una referencia a su Cliente.
 */
public class Cliente {

    // R2: máximo de pedidos que puede tener un mismo cliente
    public static final int MAX_PEDIDOS = 3;

    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = validarRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    // El RUT identifica al cliente, por eso no tiene setter.
    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (nombre.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre del cliente admite como máximo 80 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio.");
        }
        String limpio = telefono.replace(" ", "");

        // Debe tener 12 caracteres: "+569" (4) + 8 dígitos.
        // substring(4) entrega lo que viene después de "+569".
        if (limpio.length() != 12 || !limpio.startsWith("+569") || !esSoloDigitos(limpio.substring(4))) {
            throw new IllegalArgumentException("El teléfono debe ser +569 seguido de 8 dígitos (ej: +56912345678).");
        }
        this.telefono = limpio;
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

    /**
     * Valida un RUT chileno. Acepta "12.345.678-5" o "12345678-5"
     * y lo devuelve sin puntos y con K mayúscula.
     */
    private String validarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        String limpio = rut.trim().replace(".", "").toUpperCase();
        String mensajeFormato = "El RUT debe tener el formato 12345678-9 (con o sin puntos).";

        // 1. Debe tener un guion, y después del guion un solo carácter (el dígito verificador).
        //    indexOf devuelve -1 si no encuentra el guion.
        int posicionGuion = limpio.indexOf("-");
        if (posicionGuion == -1 || posicionGuion != limpio.length() - 2) {
            throw new IllegalArgumentException(mensajeFormato);
        }

        // 2. Lo que está antes del guion (el cuerpo) debe tener 7 u 8 dígitos.
        String cuerpo = limpio.substring(0, posicionGuion);
        if (cuerpo.length() < 7 || cuerpo.length() > 8 || !esSoloDigitos(cuerpo)) {
            throw new IllegalArgumentException(mensajeFormato);
        }

        // 3. El dígito verificador ingresado debe coincidir con el calculado.
        char dvIngresado = limpio.charAt(limpio.length() - 1);
        if (dvIngresado != calcularDigitoVerificador(cuerpo)) {
            throw new IllegalArgumentException("El RUT " + rut.trim() + " no es válido: revisa el dígito verificador.");
        }
        return limpio;
    }

    /**
     * Algoritmo módulo 11: se recorren los dígitos de derecha a izquierda,
     * multiplicándolos por 2, 3, 4, 5, 6, 7 y se vuelve a partir en 2.
     */
    private char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            int digito = cuerpo.charAt(i) - '0';
            suma = suma + digito * multiplicador;
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }

    // Así se muestra el cliente en el ComboBox del formulario.
    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
