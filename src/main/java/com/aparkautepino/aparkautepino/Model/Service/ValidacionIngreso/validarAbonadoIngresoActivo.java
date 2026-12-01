package com.aparkautepino.aparkautepino.Model.Service.ValidacionIngreso;

import org.springframework.stereotype.Component;

import com.aparkautepino.aparkautepino.Model.Entity.Abonado;
import com.aparkautepino.aparkautepino.Model.Entity.EstadoMovimiento;
import com.aparkautepino.aparkautepino.Model.Entity.Movimiento;
import com.aparkautepino.aparkautepino.Model.Entity.Vehiculo;
import com.aparkautepino.aparkautepino.Model.Repository.AbonadoRepository;
import com.aparkautepino.aparkautepino.Model.Repository.MovimientoRepository;
import com.aparkautepino.aparkautepino.Model.Service.AbonadoService;
import com.aparkautepino.aparkautepino.Model.Service.MovimientoService;

import lombok.AllArgsConstructor;

@Component 
@AllArgsConstructor 
public class validarAbonadoIngresoActivo implements ValidacionIngreso{

    private final MovimientoRepository movimientoRepository;
    private  final AbonadoService abonadoService;
    @Override
    public void validar(Vehiculo vehiculo) {

        Abonado abonado = abonadoService.buscarAbonado(vehiculo.getPropietario());
        Movimiento movimiento = movimientoRepository.findByAbonadoAndEstado(abonado, EstadoMovimiento.ACTIVO).orElse(null);
        

        if(movimiento != null){
            throw new IllegalStateException("El usuario cuenta con un ingreso activo");
        }        
    }

}
