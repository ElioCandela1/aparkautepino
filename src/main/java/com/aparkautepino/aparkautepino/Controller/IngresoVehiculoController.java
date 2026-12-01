package com.aparkautepino.aparkautepino.Controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.aparkautepino.aparkautepino.Model.Entity.CategoriaEspacio;
import com.aparkautepino.aparkautepino.Model.Entity.Espacio;
import com.aparkautepino.aparkautepino.Model.Entity.EstadoEspacio;
import com.aparkautepino.aparkautepino.Model.Entity.Movimiento;
import com.aparkautepino.aparkautepino.Model.Entity.Vehiculo;
import com.aparkautepino.aparkautepino.Model.Service.BusquedaService;
import com.aparkautepino.aparkautepino.Model.Service.MovimientoService;
import com.aparkautepino.aparkautepino.Model.Service.AsignacionEspacioStrategy.AsignarEspacioService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class IngresoVehiculoController {

    private final MovimientoService movimientoService;
    private final BusquedaService busquedaService;
    private final AsignarEspacioService asignarEspacioService;

    public IngresoVehiculoController(BusquedaService busquedaService, MovimientoService movimientoService,
            AsignarEspacioService asignarEspacioService) {
        this.movimientoService = movimientoService;
        this.busquedaService = busquedaService;
        this.asignarEspacioService = asignarEspacioService;
    }

    // Atributo global para este controller
    @ModelAttribute
    public Movimiento cargarMovimiento() {
        return new Movimiento();
    }

    @GetMapping("/ingreso-vehiculo")
    public String mostrarIngresoVehiculo() {
        return "ingreso-vehiculo";
    }

    @PostMapping("/ingresos/manual")
    public String ingresarVehiculo(@Valid @ModelAttribute("movimiento") Movimiento movimiento,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            String mensaje = bindingResult.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("tipoModal", "notificacion");
            redirectAttributes.addFlashAttribute("mensaje", mensaje);
            return "redirect:/ingresos/manual";
        }

        // ObjectMapper mapper = new ObjectMapper();
        // System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(movimiento));

        try {
            Integer idVehiculo = movimiento.getVehiculo().getId();
            Integer idEspacio = movimiento.getEspacio().getId();

            movimientoService.ingresarVehiculo(idVehiculo, idEspacio);
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("tipoModal", "notificacion");
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
            System.out.println(e.getMessage());
        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute("tipoModal", "notificacion");
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("tipoModal", "notificacion");
            redirectAttributes.addFlashAttribute("mensaje", "Error al registrar el ingreso del vehiculo");
            System.out.println(e.getMessage());
        }

        return "redirect:/ingreso-vehiculo";
    }

    @GetMapping("/ingresos/automatico/{numeroDocumento}")
    @Transactional
    @ResponseBody
    public String ingresarVehiculo(@PathVariable String numeroDocumento,
            RedirectAttributes redirectAttributes) {
        try {
            movimientoService.ingresarVehiculo(numeroDocumento);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("tipoModal", "notificacion");
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
        }
        return "Ok";
    }

    @GetMapping("/ingresos/buscar-vehiculos")
    public String buscarVehiculos(@RequestParam(name = "criterio", required = false) String criterio,
            Model model) {

        try {

            List<Vehiculo> vehiculos = busquedaService.buscar(criterio);
            List<Espacio> espacios = asignarEspacioService.listarEspaciosDisponibles(CategoriaEspacio.GRANDE,
                    EstadoEspacio.DISPONIBLE);

            model.addAttribute("listaVehiculos", vehiculos);
            model.addAttribute("espacios", espacios);

            model.addAttribute("fechaActual", LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd-MM-yyyy' 'HH:mm")));

            return "ingreso-vehiculo";

        } catch (NoSuchElementException e) {
            model.addAttribute("tipoModal", "notificacion");
            model.addAttribute("mensaje", e.getMessage());
            return "ingreso-vehiculo";
        } catch (Exception e) {

            System.out.println(e);
            model.addAttribute("tipoModal", "notificacion");
            model.addAttribute("mensaje", "Error al buscar vehiculo");
            return "ingreso-vehiculo";
        }

    }
}
