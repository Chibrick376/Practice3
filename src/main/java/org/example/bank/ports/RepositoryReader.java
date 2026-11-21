package org.example.bank.ports;

import java.util.List;

/**
 * Чтение сохранённых сущностей по идентификатору или списком.
 */
public interface RepositoryReader<ID, T>
{
    T findById(ID id);

    List<T> findAll();
}
