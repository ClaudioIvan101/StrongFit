package com.ivan.gimnasio.service.implementation;

import com.ivan.gimnasio.persistence.entity.Horario;
import com.ivan.gimnasio.persistence.entity.Membresia;
import com.ivan.gimnasio.persistence.repository.HorarioRepository;
import com.ivan.gimnasio.service.interfaces.IHorarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HorarioServiceImpl implements IHorarioService {
    @Autowired
    private HorarioRepository horarioRepository;

    @Transactional
    public void guardarHorariosParaMembresia(Membresia membresia, List<Horario> horarios) {
        // Usar el nombre correcto del método
        horarioRepository.eliminarPorMembresia(membresia.getId());

        // Setear relaciones e ID nuevo
        for (Horario horario : horarios) {
            horario.setId(null);  // para que JPA genere ID nuevo
            horario.setMembresia(membresia);
        }

        horarioRepository.saveAll(horarios);
    }

    @Transactional(readOnly = true)
    public List<Horario> obtenerPorMembresia(Long membresiaId) {
        return horarioRepository.findHorariosActivosPorMembresia(membresiaId);
    }

}
