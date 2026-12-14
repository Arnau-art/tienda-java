package com.tienda.service;

import com.tienda.entity.Team;
import com.tienda.repository.TeamRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TeamService {

    private final TeamRepository repository;

    public TeamService(TeamRepository repository) {
        this.repository = repository;
    }

    public List<Team> getTeam() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Optional<Team> getMember(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Team save(Team member) {
        return repository.save(member);
    }

    @Transactional
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
