package com.ivan.gimnasio.service.interfaces;


import com.ivan.gimnasio.persistence.entity.Cobro;

import java.util.List;

public interface ICobroService {
    Cobro registrarCobro(Cobro cobro);
    List<Cobro> listarCobros();
    Cobro obtenerPorId(Long id);
    void eliminarCobro(Long id);
}
