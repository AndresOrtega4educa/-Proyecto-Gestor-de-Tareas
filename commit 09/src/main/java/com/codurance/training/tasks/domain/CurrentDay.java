package com.codurance.training.tasks.domain;

/**
 * Puerto del dominio para conocer el día actual. Permite fijar el reloj en las pruebas.
 */
public interface CurrentDay {
    Day today();
}
