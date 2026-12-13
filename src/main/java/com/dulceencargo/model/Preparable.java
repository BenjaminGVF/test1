package com.dulceencargo.model;

/**
 * Comportamiento común (C3): todo pedido necesita horas de trabajo en la cocina,
 * pero cada tipo las calcula a su manera.
 * La implementan Torta, Cupcakes y GalletasDecoradas.
 */
public interface Preparable {

    /**
     * Estima las horas de trabajo que necesita el pedido.
     */
    int calcularHorasPreparacion();
}
