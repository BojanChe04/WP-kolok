package mk.ukim.finki.wp.kol2025g2.service.impl;

import mk.ukim.finki.wp.kol2025g2.model.SkiResort;
import mk.ukim.finki.wp.kol2025g2.model.SkiSlope;
import mk.ukim.finki.wp.kol2025g2.model.SlopeDifficulty;
import mk.ukim.finki.wp.kol2025g2.model.exceptions.InvalidSkiSlopeIdException;
import mk.ukim.finki.wp.kol2025g2.repository.SkiResortRepository;
import mk.ukim.finki.wp.kol2025g2.repository.SkiSlopeRepository;
import mk.ukim.finki.wp.kol2025g2.service.SkiSlopeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import static mk.ukim.finki.wp.kol2025g2.service.FieldFilterSpecification.*;

import java.util.List;


@Service
public class SkiSlopeServiceImpl implements SkiSlopeService {

    private final SkiSlopeRepository skiSlopeRepository;
    private final SkiResortRepository skiResortRepository;
    public SkiSlopeServiceImpl(SkiSlopeRepository skiSlopeRepository, SkiResortRepository skiResortRepository) {
        this.skiSlopeRepository = skiSlopeRepository;
        this.skiResortRepository = skiResortRepository;
    }

    @Override
    public List<SkiSlope> listAll() {
        return skiSlopeRepository.findAll();
    }

    @Override
    public SkiSlope findById(Long id) {
        return skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
    }

    @Override
    public SkiSlope create(String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        if(name == null || name.trim().isEmpty() || length == null
                || length <= 0 || difficulty == null) {
            throw new InvalidSkiSlopeIdException();
        }
        SkiResort skiResort1 = skiResortRepository.findById(skiResort).orElseThrow();
        SkiSlope skiSlope = new SkiSlope(name, length, difficulty, skiResort1);
        return skiSlopeRepository.save(skiSlope);
    }

    @Override
    public SkiSlope update(Long id, String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        if(name == null || name.trim().isEmpty() || length == null
        || length <= 0 || difficulty == null) {
            throw new InvalidSkiSlopeIdException();
        }
        SkiResort skiResort1 = skiResortRepository.findById(skiResort).orElseThrow();
        SkiSlope skiSlope = skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
        skiSlope.setName(name);
        skiSlope.setLength(length);
        skiSlope.setDifficulty(difficulty);
        skiSlope.setSkiResort(skiResort1);
        return skiSlopeRepository.save(skiSlope);
    }

    @Override
    public SkiSlope delete(Long id) {
        SkiSlope skiSlope = skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
        skiSlopeRepository.delete(skiSlope);
        return skiSlope;
    }

    @Override
    public SkiSlope close(Long id) {
        SkiSlope skiSlope = skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
        skiSlope.setClosed(true);
        return skiSlopeRepository.save(skiSlope);
    }

    @Override
    public Page<SkiSlope> findPage(String name, Integer length, SlopeDifficulty difficulty, Long skiResort, int pageNum, int pageSize) {
        Specification<SkiSlope> specification = Specification.allOf(
                filterContainsText(SkiSlope.class, "name", name),
                greaterThan(SkiSlope.class, "length", length),
                filterEqualsV(SkiSlope.class, "difficulty", difficulty),
                filterEquals(SkiSlope.class, "skiResort.id", skiResort)
        );

        return this.skiSlopeRepository.findAll(
                specification,
//                PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.DESC, "name")));
        PageRequest.of(pageNum, pageSize));

    }
}
