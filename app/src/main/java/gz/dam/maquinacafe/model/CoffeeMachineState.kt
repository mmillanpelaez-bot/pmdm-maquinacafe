package gz.dam.maquinacafe.model

/**
 * Estados posibles de la máquina de café bajo arquitectura MVVM.
 */
sealed class CoffeeMachineState {
    /** Esperando monedas o selección de bebida. */
    object Idle : CoffeeMachineState()

    /** Preparando el café seleccionado. */
    data class MakingCoffee(val cafe: CoffeeType) : CoffeeMachineState()

    /** Café listo para recoger, mostrando el cambio devuelto. */
    data class ServingCoffee(val cafe: CoffeeType, val cambio: Double) : CoffeeMachineState()

    /** Error de validación (ej. saldo insuficiente). */
    data class Error(val mensaje: String) : CoffeeMachineState()
}