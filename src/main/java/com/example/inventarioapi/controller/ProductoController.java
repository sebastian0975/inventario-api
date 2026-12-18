package com.example.inventarioapi.controller;

import com.example.inventarioapi.model.Producto;
import com.example.inventarioapi.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin
public class ProductoController {

    private final ProductoRepository repositorio;

    public ProductoController(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Producto> obtenerProductos() {
        return repositorio.findAll();
    }

    @PostMapping
    public Producto crearProducto(@RequestBody Producto producto) {
        validar(producto);
        return repositorio.save(producto);
    }

    @PutMapping("/{id}")
    public Producto actualizarProducto(
            @PathVariable Long id,
            @RequestBody Producto producto) {

        validar(producto);

        Producto existente = repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        existente.setNombre(producto.getNombre());
        existente.setStock(producto.getStock());
        existente.setMinimo(producto.getMinimo());

        return repositorio.save(existente);
    }

    @DeleteMapping("/{id}")
    public void eliminarProducto(@PathVariable Long id) {
        repositorio.deleteById(id);
    }

    // Reglas minimas en el servidor, por si la llamada no viene de la app
    private void validar(Producto producto) {
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (producto.getStock() < 0 || producto.getMinimo() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock y el minimo no pueden ser negativos");
        }
    }
}
