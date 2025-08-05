package com.ivan.gimnasio.service.interfaces;

import com.ivan.gimnasio.persistence.entity.Horario;
import com.ivan.gimnasio.persistence.entity.Membresia;

import java.util.List;


public interface IHorarioService {
    void guardarHorariosParaMembresia(Membresia membresia, List<Horario> horarios);
    List<Horario> obtenerPorMembresia(Long membresiaId);

}
