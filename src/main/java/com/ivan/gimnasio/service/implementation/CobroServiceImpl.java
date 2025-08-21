package com.ivan.gimnasio.service.implementation;
import com.ivan.gimnasio.persistence.entity.Cobro;
import com.ivan.gimnasio.persistence.repository.CobroRepository;
import com.ivan.gimnasio.service.interfaces.ICobroService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CobroServiceImpl implements ICobroService {
    private final CobroRepository cobroRepository;
    public CobroServiceImpl(CobroRepository cobroRepository) {
        this.cobroRepository = cobroRepository;
    }
    @Override
    public Cobro registrarCobro(Cobro cobro) {
        return cobroRepository.save(cobro);
    }

    @Override
    public List<Cobro> listarCobros() {
        return cobroRepository.findAll();
    }

    @Override
    public Cobro obtenerPorId(Long id) {
        return cobroRepository.findById(id).orElse(null);
    }

    @Override
    public void eliminarCobro(Long id) {
        cobroRepository.deleteById(id);
    }
}
