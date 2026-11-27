// Esta es la lista enlazada que se usa para guardar reportes y hallazgos. Aquí se ve cómo
// agregar, buscar, recorrer y borrar datos. La T indica qué tipo de objeto guarda cada lista.

import java.util.function.Consumer;
import java.util.function.Predicate;

public class ListaSimple<T> {
    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamano;

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public void agregarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            cabeza = nuevo;
        } else {
            cola.siguiente = nuevo;
        }
        cola = nuevo;
        tamano++;
    }

    public T buscar(Predicate<T> coincide) {
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            if (coincide.test(actual.dato)) {
                return actual.dato;
            }
        }
        return null;
    }

    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException(indice);
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public void recorrer(Consumer<T> accion) {
        recorrerSi(dato -> true, accion);
    }

    public int recorrerSi(Predicate<T> coincide, Consumer<T> accion) {
        int visitados = 0;
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            if (coincide.test(actual.dato)) {
                accion.accept(actual.dato);
                visitados++;
            }
        }
        return visitados;
    }

    public boolean eliminar(Predicate<T> coincide) {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        while (actual != null && !coincide.test(actual.dato)) {
            anterior = actual;
            actual = actual.siguiente;
        }
        if (actual == null) {
            return false;
        }
        if (anterior == null) {
            cabeza = actual.siguiente;
        } else {
            anterior.siguiente = actual.siguiente;
        }
        if (actual == cola) {
            cola = anterior;
        }
        actual.siguiente = null;
        tamano--;
        return true;
    }
}
