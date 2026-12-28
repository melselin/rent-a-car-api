package com.melselin.rentacar.services;

import com.melselin.rentacar.core.errors.ConflictException;
import com.melselin.rentacar.core.errors.NotFoundException;
import com.melselin.rentacar.dtos.NameRequest;
import com.melselin.rentacar.dtos.NameResponse;
import com.melselin.rentacar.entities.NamedEntity;
import com.melselin.rentacar.repositories.NamedRepository;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

/** The rules brands, colours and departments share: a name exists only once, whatever its capitals. */
@Transactional
public abstract class NamedService<T extends NamedEntity> {

    private final NamedRepository<T> repository;
    private final Supplier<T> newEntity;
    private final String label;

    protected NamedService(NamedRepository<T> repository, Supplier<T> newEntity, String label) {
        this.repository = repository;
        this.newEntity = newEntity;
        this.label = label;
    }

    @Transactional(readOnly = true)
    public List<NameResponse> getAll() {
        return repository.findAll(Sort.by("name")).stream().map(NameResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public NameResponse getById(int id) {
        return NameResponse.of(find(id));
    }

    public NameResponse add(NameRequest request) {
        String name = request.name().strip();
        if (repository.existsByNameIgnoreCase(name)) {
            throw alreadyThere(name);
        }
        T entity = newEntity.get();
        entity.setName(name);
        return NameResponse.of(repository.saveAndFlush(entity));
    }

    public NameResponse update(int id, NameRequest request) {
        T entity = find(id);
        String name = request.name().strip();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw alreadyThere(name);
        }
        entity.setName(name);
        return NameResponse.of(repository.saveAndFlush(entity));
    }

    public void delete(int id) {
        repository.delete(find(id));
        repository.flush();
    }

    T find(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("There is no " + label + " with the number " + id + "."));
    }

    private ConflictException alreadyThere(String name) {
        return new ConflictException("The " + label + " \"" + name + "\" already exists.");
    }
}
