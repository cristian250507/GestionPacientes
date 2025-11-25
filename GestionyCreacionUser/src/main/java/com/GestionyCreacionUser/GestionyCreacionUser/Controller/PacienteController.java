package com.GestionyCreacionUser.GestionyCreacionUser.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.GestionyCreacionUser.GestionyCreacionUser.Model.Paciente;
import com.GestionyCreacionUser.GestionyCreacionUser.Service.PacienteService;

@RestController
@RequestMapping("/pacientes")
@CrossOrigin(origins = "http://s3-cpma-app-react.s3-website-us-east-1.amazonaws.com") // permite llamadas desde tu
                                                                                      // frontend
public class PacienteController {
    @Autowired
    private PacienteService pacienteService;

    @GetMapping("/listar")
    public ResponseEntity<List<Paciente>> listarPacientes() {
        List<Paciente> pacientes = pacienteService.listarPacientes();
        if (pacientes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(pacientes);
    }

    @PostMapping("/guardar")
    public ResponseEntity<String> guardarPaciente(@RequestBody Paciente paciente) {
        if (paciente.getRut().isEmpty() ||
                paciente.getNombre().isEmpty() ||
                paciente.getCorreo().isEmpty() ||
                paciente.getContraseña().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Todos los campos son obligatorios.");
        }

        Paciente pacienteExistente = pacienteService.buscarPorRut(paciente.getRut());
        if (pacienteExistente != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El paciente con RUT " + paciente.getRut() + " ya existe.");
        }

        String mensaje = pacienteService.guardarPaciente(paciente);
        return ResponseEntity.status(HttpStatus.CREATED).body(mensaje);
    }

    @PostMapping("/guardar-multiple")
    public ResponseEntity<String> guardarPacientes(@RequestBody List<Paciente> pacientes) {
        if (pacientes.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("La lista de pacientes está vacía.");
        }

        for (Paciente paciente : pacientes) {
            if (paciente.getRut().isEmpty() ||
                    paciente.getNombre().isEmpty() ||
                    paciente.getCorreo().isEmpty() ||
                    paciente.getContraseña().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Datos incompletos de algún paciente.");
            }

            Paciente pacienteExistente = pacienteService.buscarPorRut(paciente.getRut());
            if (pacienteExistente != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Ya existe un paciente con el RUT " + paciente.getRut());
            }
        }

        String mensaje = pacienteService.guardarPacientes(pacientes);
        return ResponseEntity.status(HttpStatus.CREATED).body(mensaje);
    }

    @PutMapping("/actualizar")
    public ResponseEntity<String> actualizarPaciente(@RequestBody Paciente paciente) {
        Paciente pacienteExistente = pacienteService.buscarPorRut(paciente.getRut());
        if (pacienteExistente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Paciente con RUT " + paciente.getRut() + " no encontrado.");
        }

        if (paciente.getNombre().isEmpty() ||
                paciente.getCorreo().isEmpty() ||
                paciente.getContraseña().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Correo, fono, nombre e historial médico son obligatorios.");
        }

        pacienteExistente.setNombre(paciente.getNombre());
        pacienteExistente.setCorreo(paciente.getCorreo());
        pacienteExistente.setContraseña(paciente.getContraseña());

        String mensaje = pacienteService.actualizarPaciente(pacienteExistente);
        return ResponseEntity.ok(mensaje);
    }

    @DeleteMapping("/eliminar/{rut}")
    public ResponseEntity<String> eliminarPaciente(@PathVariable String rut) {
        Paciente pacienteExistente = pacienteService.buscarPorRut(rut);
        if (pacienteExistente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Paciente con RUT " + rut + " no encontrado.");
        }

        String mensaje = pacienteService.eliminarPaciente(rut);
        return ResponseEntity.ok(mensaje);
    }

    @GetMapping("/buscar/rut/{rut}")
    public ResponseEntity<Paciente> buscarPorRut(@PathVariable String rut) {
        Paciente paciente = pacienteService.buscarPorRut(rut);
        if (paciente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(paciente);
    }

    @GetMapping("/buscar/nombre/{nombre}")
    public ResponseEntity<List<Paciente>> buscarPorNombre(@PathVariable String nombre) {
        List<Paciente> pacientes = pacienteService.buscarPorNombre(nombre);
        return ResponseEntity.ok(pacientes);
    }

    @GetMapping("/buscar/nombre-parcial/{nombre}")
    public ResponseEntity<List<Paciente>> buscarPorNombreParcial(@PathVariable String nombre) {
        List<Paciente> pacientes = pacienteService.buscarPorNombreParcial(nombre);
        return ResponseEntity.ok(pacientes);
    }
}
