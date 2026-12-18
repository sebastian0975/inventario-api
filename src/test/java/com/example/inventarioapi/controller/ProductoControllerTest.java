package com.example.inventarioapi.controller;

import com.example.inventarioapi.model.Producto;
import com.example.inventarioapi.repository.ProductoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductoControllerTest {

    private ProductoRepository repositorio;
    private ProductoController controlador;

    @BeforeEach
    void preparar() {
        repositorio = mock(ProductoRepository.class);
        controlador = new ProductoController(repositorio);
    }

    @Test
    void probarObtenerProductos() {
        controlador.obtenerProductos();

        verify(repositorio).findAll();
    }

    @Test
    void probarCrearProducto() {
        Producto producto = new Producto();
        producto.setNombre("Mouse");
        producto.setStock(10);
        producto.setMinimo(2);

        when(repositorio.save(producto)).thenReturn(producto);

        Producto resultado = controlador.crearProducto(producto);

        assertEquals("Mouse", resultado.getNombre());
        verify(repositorio).save(producto);
    }

    @Test
    void probarActualizarProducto() {
        Producto producto = new Producto();
        producto.setNombre("Mouse");
        producto.setStock(10);
        producto.setMinimo(2);

        when(repositorio.findById(1L)).thenReturn(Optional.of(producto));
        when(repositorio.save(producto)).thenReturn(producto);

        Producto nuevo = new Producto();
        nuevo.setNombre("Teclado");
        nuevo.setStock(5);
        nuevo.setMinimo(1);

        Producto resultado = controlador.actualizarProducto(1L, nuevo);

        assertEquals("Teclado", resultado.getNombre());
        verify(repositorio).save(producto);
    }

    @Test
    void probarEliminarProducto() {
        controlador.eliminarProducto(1L);

        verify(repositorio).deleteById(1L);
    }

    @Test
    void probarActualizarProductoNoExistenteDa404() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        Producto datos = new Producto();
        datos.setNombre("Mouse");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controlador.actualizarProducto(99L, datos));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    void probarCrearProductoSinNombreDa400() {
        Producto producto = new Producto();
        producto.setNombre(" ");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controlador.crearProducto(producto));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    void probarCrearProductoConStockNegativoDa400() {
        Producto producto = new Producto();
        producto.setNombre("Mouse");
        producto.setStock(-1);

        assertThrows(ResponseStatusException.class, () -> controlador.crearProducto(producto));
        verify(repositorio, never()).save(any());
    }
}
