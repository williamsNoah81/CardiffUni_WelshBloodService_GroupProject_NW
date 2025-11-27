package uk.ac.cf.spring.wbs.wbs_groupproject_team9.Service;

import uk.ac.cf.spring.wbs.wbs_groupproject_team9.Repository.OutcomeRepository;
import uk.ac.cf.spring.wbs.wbs_groupproject_team9.model.Outcome;
import org.springframework.stereotype.Service;

@Service
public class OutcomeService {

    private final OutcomeRepository outcomeRepository;

    public OutcomeService(OutcomeRepository outcomeRepository) {
        this.outcomeRepository = outcomeRepository;
    }

    public Outcome getByCode(String code) {
        if (code == null) {
            return null;
        }
        Outcome o = outcomeRepository.findByCode(code);
        if (o == null) {
            throw new RuntimeException("Outcome not found: " + code);
        }
        return o;
    }
}
