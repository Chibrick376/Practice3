package org.example.bank.ports;

import org.example.bank.domain.Identifiable;

public interface Repository<ID, T extends Identifiable<ID>>
        extends RepositoryReader<ID, T>
{
    void save(T value);
    boolean existsById(ID id);
    boolean deleteById(ID id);
    int size();
}
